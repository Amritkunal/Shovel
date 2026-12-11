package com.example.data

import kotlinx.coroutines.flow.Flow

class TimetableRepository(private val dao: TimetableDao) {

    val allSlots: Flow<List<TimetableSlotEntity>> = dao.getAllSlots()
    val allPreferences: Flow<List<SubjectPreferenceEntity>> = dao.getAllPreferences()

    suspend fun ensureSeeded() {
        dao.seedIfEmpty(
            slots = DefaultTimetableSeed.defaultSlots(),
            preferences = DefaultTimetableSeed.defaultPreferences()
        )
    }

    suspend fun selectTeacherForSubject(subjectCode: String, optionKey: String) {
        dao.upsertPreference(
            SubjectPreferenceEntity(
                subjectCode = subjectCode,
                selectedOptionKey = optionKey
            )
        )
    }

    suspend fun swapSlot(currentSlot: TimetableSlotEntity, alternative: TimetableSlotEntity) {
        val replacedSubject = if (!currentSlot.isCustom &&
            currentSlot.subjectCode != alternative.subjectCode
        ) {
            currentSlot.subjectCode
        } else {
            null
        }
        dao.swapSlotPreference(
            replacedSubjectCode = replacedSubject,
            newSubjectCode = alternative.subjectCode,
            newOptionKey = alternative.optionKey
        )
    }

    suspend fun applyTheorySectionPreset(section: String) {
        val target = DefaultTimetableSeed.defaultSlots()
            .filter { !it.isLab && it.section == section }
            .distinctBy { it.subjectCode }
            .map { SubjectPreferenceEntity(it.subjectCode, it.optionKey) }
        dao.upsertPreferences(target)
    }

    suspend fun applyLabGroupPreset(group: String) {
        val target = DefaultTimetableSeed.defaultSlots()
            .filter { it.isLab && it.optionKey.endsWith("|$group") }
            .distinctBy { it.subjectCode }
            .map { SubjectPreferenceEntity(it.subjectCode, it.optionKey) }
        dao.upsertPreferences(target)
    }

    suspend fun saveSlot(slot: TimetableSlotEntity) {
        dao.upsertSlot(slot)
        if (!slot.isCustom) {
            dao.upsertPreference(
                SubjectPreferenceEntity(
                    subjectCode = slot.subjectCode,
                    selectedOptionKey = slot.optionKey
                )
            )
        }
    }

    suspend fun deleteSlot(slotId: Long) {
        dao.deleteSlotById(slotId)
    }

    suspend fun resetToDefaults() {
        dao.resetAll(
            slots = DefaultTimetableSeed.defaultSlots(),
            preferences = DefaultTimetableSeed.defaultPreferences()
        )
    }
}
