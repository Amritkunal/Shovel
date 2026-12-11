package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultTimetableSeed
import com.example.data.ShovelDatabase
import com.example.data.SubjectPreferenceEntity
import com.example.data.TimetableRepository
import com.example.data.TimetableSlotEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@Immutable
data class TeacherOption(
    val optionKey: String,
    val teacherCode: String,
    val teacherName: String,
    val section: String,
    val scheduleHint: String
)

@Immutable
data class SubjectTeacherConfig(
    val subjectCode: String,
    val subjectName: String,
    val isLab: Boolean,
    val selectedOptionKey: String,
    val options: List<TeacherOption>
)

@Immutable
data class DayScheduleSummary(
    val dayOfWeek: Int,
    val shortName: String,
    val fullName: String,
    val classCount: Int,
    val firstStartMinutes: Int?,
    val lastEndMinutes: Int?,
    val firstSubjectCode: String?
)

@Immutable
data class TimetableUiState(
    val isLoading: Boolean = true,
    val selectedDay: Int = currentSchoolDay(),
    val todayDayOfWeek: Int = currentSchoolDay(),
    val isWeekend: Boolean = isTodayWeekend(),
    val currentTimeMinutes: Int = currentMinutesOfDay(),
    val searchQuery: String = "",
    val showAllSections: Boolean = false,
    val dayClasses: List<TimetableSlotEntity> = emptyList(),
    val todayClasses: List<TimetableSlotEntity> = emptyList(),
    val allSlotsRaw: List<TimetableSlotEntity> = emptyList(),
    val currentClass: TimetableSlotEntity? = null,
    val nextClass: TimetableSlotEntity? = null,
    val nextClassDayOfWeek: Int = currentSchoolDay(),
    val minutesUntilNext: Int? = null,
    val weekSummary: List<DayScheduleSummary> = emptyList(),
    val subjectConfigs: List<SubjectTeacherConfig> = emptyList()
)

private data class ClockSnapshot(
    val dayOfWeek: Int,
    val isWeekend: Boolean,
    val minutesOfDay: Int
)

private data class UserControls(
    val selectedDay: Int,
    val searchQuery: String,
    val showAllSections: Boolean,
    val isSeeded: Boolean
)

class TimetableViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TimetableRepository(
        ShovelDatabase.getInstance(application).timetableDao()
    )

    private val _selectedDay = MutableStateFlow(currentSchoolDay())
    private val _searchQuery = MutableStateFlow("")
    private val _showAllSections = MutableStateFlow(false)
    private val _isSeeded = MutableStateFlow(false)
    private val _clock = MutableStateFlow(readClockSnapshot())

    private val controlsFlow = combine(
        _selectedDay,
        _searchQuery,
        _showAllSections,
        _isSeeded
    ) { day, query, showAll, seeded ->
        UserControls(day, query, showAll, seeded)
    }

    val uiState: StateFlow<TimetableUiState> = combine(
        repository.allSlots,
        repository.allPreferences,
        controlsFlow,
        _clock
    ) { allSlots, prefList, controls, clock ->
        buildUiState(allSlots, prefList, controls, clock)
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TimetableUiState()
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                val updated = readClockSnapshot()
                if (_clock.value != updated) {
                    _clock.value = updated
                }
            }
        }
    }

    fun selectDay(dayOfWeek: Int) {
        val clamped = dayOfWeek.coerceIn(1, 5)
        if (_selectedDay.value != clamped) {
            _selectedDay.value = clamped
        }
    }

    fun jumpToToday() {
        val snap = readClockSnapshot()
        _clock.value = snap
        _selectedDay.value = snap.dayOfWeek
    }

    fun updateSearchQuery(query: String) {
        if (_searchQuery.value != query) {
            _searchQuery.value = query
        }
    }

    fun toggleShowAllSections() {
        _showAllSections.value = !_showAllSections.value
    }

    fun selectTeacherForSubject(subjectCode: String, optionKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.selectTeacherForSubject(subjectCode, optionKey)
        }
    }

    fun applyTheorySectionPreset(section: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.applyTheorySectionPreset(section)
        }
    }

    fun applyLabGroupPreset(group: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.applyLabGroupPreset(group)
        }
    }

    fun saveSlot(slot: TimetableSlotEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSlot(slot)
        }
    }

    fun swapToAlternativeSlot(currentSlot: TimetableSlotEntity, alternative: TimetableSlotEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.swapSlot(currentSlot, alternative)
        }
    }

    fun deleteSlot(slotId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSlot(slotId)
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetToDefaults()
        }
    }

    fun getAlternativeSlotsFor(slot: TimetableSlotEntity): List<TimetableSlotEntity> {
        val state = uiState.value
        return state.allSlotsRaw
            .filter { other ->
                other.id != slot.id &&
                    other.dayOfWeek == slot.dayOfWeek &&
                    other.startMinutes == slot.startMinutes
            }
            .sortedByDescending { it.subjectCode == slot.subjectCode }
    }

    private fun buildUiState(
        allSlots: List<TimetableSlotEntity>,
        prefList: List<SubjectPreferenceEntity>,
        controls: UserControls,
        clock: ClockSnapshot
    ): TimetableUiState {
        if (!controls.isSeeded && allSlots.isEmpty()) {
            return TimetableUiState(isLoading = true, selectedDay = controls.selectedDay)
        }

        val prefMap = HashMap<String, String>(prefList.size)
        for (pref in prefList) {
            prefMap[pref.subjectCode] = pref.selectedOptionKey
        }

        // Personalized pool: only user's chosen teacher/section per subject + custom edited/added classes
        val personalSlots = allSlots.filter { slot ->
            slot.isCustom || prefMap[slot.subjectCode] == slot.optionKey
        }

        val visiblePool = if (controls.showAllSections) allSlots else personalSlots

        val normalizedQuery = controls.searchQuery.trim().lowercase()
        val dayClasses = visiblePool
            .filter { slot ->
                if (normalizedQuery.isNotEmpty()) {
                    slot.subjectCode.lowercase().contains(normalizedQuery) ||
                        slot.subjectName.lowercase().contains(normalizedQuery) ||
                        slot.teacherCode.lowercase().contains(normalizedQuery) ||
                        slot.teacherName.lowercase().contains(normalizedQuery) ||
                        slot.section.lowercase().contains(normalizedQuery) ||
                        DefaultTimetableSeed.dayFullName(slot.dayOfWeek)
                            .lowercase().contains(normalizedQuery)
                } else {
                    slot.dayOfWeek == controls.selectedDay
                }
            }
            .sortedWith(compareBy<TimetableSlotEntity> { it.dayOfWeek }.thenBy { it.startMinutes })

        val personalByDay = personalSlots.groupBy { it.dayOfWeek }
        val todayClasses = personalByDay[clock.dayOfWeek]
            ?.sortedBy { it.startMinutes }
            .orEmpty()

        val currentClass = if (!clock.isWeekend) {
            todayClasses.firstOrNull {
                clock.minutesOfDay in it.startMinutes until it.endMinutes
            }
        } else null

        var nextClass: TimetableSlotEntity? = null
        var nextClassDay = clock.dayOfWeek
        var minutesUntilNext: Int? = null

        if (!clock.isWeekend) {
            val upcomingToday = todayClasses.firstOrNull { it.startMinutes > clock.minutesOfDay }
            if (upcomingToday != null) {
                nextClass = upcomingToday
                nextClassDay = clock.dayOfWeek
                minutesUntilNext = upcomingToday.startMinutes - clock.minutesOfDay
            }
        }

        if (nextClass == null) {
            val startSearchDay = if (clock.isWeekend) 1 else (clock.dayOfWeek % 5) + 1
            for (offset in 0 until 5) {
                val candidateDay = ((startSearchDay - 1 + offset) % 5) + 1
                val firstOnDay = personalByDay[candidateDay]?.minByOrNull { it.startMinutes }
                if (firstOnDay != null) {
                    nextClass = firstOnDay
                    nextClassDay = candidateDay
                    break
                }
            }
        }

        val weekSummary = (1..5).map { day ->
            val classes = personalByDay[day]?.sortedBy { it.startMinutes }.orEmpty()
            DayScheduleSummary(
                dayOfWeek = day,
                shortName = DefaultTimetableSeed.dayShortName(day),
                fullName = DefaultTimetableSeed.dayFullName(day),
                classCount = classes.size,
                firstStartMinutes = classes.firstOrNull()?.startMinutes,
                lastEndMinutes = classes.maxOfOrNull { it.endMinutes },
                firstSubjectCode = classes.firstOrNull()?.subjectCode
            )
        }

        val groupedBySubject = allSlots.filter { !it.isCustom }.groupBy { it.subjectCode }
        val orderedCodes = (DefaultTimetableSeed.subjectOrder + groupedBySubject.keys).distinct()
        val subjectConfigs = orderedCodes.mapNotNull { code ->
            val slotsForSubj = groupedBySubject[code] ?: return@mapNotNull null
            val first = slotsForSubj.first()
            val options = slotsForSubj
                .groupBy { it.optionKey }
                .values
                .map { optSlots ->
                    val sample = optSlots.first()
                    val daysHint = optSlots
                        .sortedBy { it.dayOfWeek }
                        .map { DefaultTimetableSeed.dayShortName(it.dayOfWeek) }
                        .distinct()
                        .joinToString(", ")
                    TeacherOption(
                        optionKey = sample.optionKey,
                        teacherCode = sample.teacherCode,
                        teacherName = sample.teacherName,
                        section = sample.section,
                        scheduleHint = daysHint
                    )
                }
                .sortedBy { it.section }

            SubjectTeacherConfig(
                subjectCode = code,
                subjectName = first.subjectName,
                isLab = first.isLab,
                selectedOptionKey = prefMap[code].orEmpty(),
                options = options
            )
        }

        return TimetableUiState(
            isLoading = false,
            selectedDay = controls.selectedDay,
            todayDayOfWeek = clock.dayOfWeek,
            isWeekend = clock.isWeekend,
            currentTimeMinutes = clock.minutesOfDay,
            searchQuery = controls.searchQuery,
            showAllSections = controls.showAllSections,
            dayClasses = dayClasses,
            todayClasses = todayClasses,
            allSlotsRaw = allSlots,
            currentClass = currentClass,
            nextClass = nextClass,
            nextClassDayOfWeek = nextClassDay,
            minutesUntilNext = minutesUntilNext,
            weekSummary = weekSummary,
            subjectConfigs = subjectConfigs
        )
    }

    private fun readClockSnapshot(): ClockSnapshot {
        val cal = Calendar.getInstance()
        val calDay = cal.get(Calendar.DAY_OF_WEEK)
        val isWeekend = calDay == Calendar.SATURDAY || calDay == Calendar.SUNDAY
        val schoolDay = when (calDay) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            else -> 1
        }
        val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return ClockSnapshot(schoolDay, isWeekend, minutes)
    }
}

private fun currentSchoolDay(): Int {
    return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        else -> 1
    }
}

private fun isTodayWeekend(): Boolean {
    val d = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    return d == Calendar.SATURDAY || d == Calendar.SUNDAY
}

private fun currentMinutesOfDay(): Int {
    val cal = Calendar.getInstance()
    return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
}
