package com.example.data

object DefaultTimetableSeed {

    val facultyNames: Map<String, String> = mapOf(
        "PMC" to "Prof. Paromita Chakraborty",
        "KPS" to "Prof. K.P. Samal",
        "RC" to "Prof. Rana Chattaraj",
        "SN" to "Prof. Satyajeet Nanda",
        "PNN" to "Prof. Preety Nanda",
        "KS" to "Prof. Kundan Samal",
        "DKB" to "Prof. D.K. Bera",
        "SRS" to "Prof. Satya Ranjan Samal",
        "GU" to "Prof. Gaurav Udgata",
        "SM" to "Prof. Sanjib Moulick",
        "BP" to "Prof. B. Paikaray",
        "NM" to "Prof. Nishikant Mishra",
        "DN" to "Prof. D. Nisrutha",
        "JS" to "Prof. Jayalaxmi Samal",
        "TBM" to "Prof. T. Mohanty",
        "SKM" to "Prof. Satya K. Mishra",
        "MRM" to "Prof. Manas Ranjan Mohapatra",
        "JPP" to "Prof. Jyotiprakash Padhi",
        "SD" to "Prof. Subhra Debdas",
        "TB" to "Prof. Tapaswini Biswal"
    )

    val subjectFullNames: Map<String, String> = mapOf(
        "SM" to "Soil Mechanics",
        "SA" to "Structural Analysis",
        "VPCA" to "Vectors, PDEs & Complex Analysis",
        "WRE" to "Water Resources Engineering",
        "I4T" to "Industry 4.0 Technologies",
        "HASS-II" to "Humanities, Arts & Social Sciences II",
        "SMLab" to "Soil Mechanics Laboratory",
        "FMLab" to "Fluid Mechanics Laboratory",
        "SFWLab" to "Surveying Field Work",
        "WSSUD" to "Water Supply & Urban Drainage"
    )

    // Display order in the '+' teacher & class setup sheet
    val subjectOrder: List<String> = listOf(
        "SM",
        "SA",
        "VPCA",
        "WRE",
        "I4T",
        "HASS-II",
        "SMLab",
        "FMLab",
        "SFWLab",
        "WSSUD"
    )

    private fun slot(
        day: Int,
        startHour: Int,
        endHour: Int,
        subjectCode: String,
        teacherCode: String,
        section: String,
        optionGroup: String = section,
        isLab: Boolean = false
    ): TimetableSlotEntity {
        return TimetableSlotEntity(
            dayOfWeek = day,
            startMinutes = startHour * 60,
            endMinutes = endHour * 60,
            subjectCode = subjectCode,
            subjectName = subjectFullNames[subjectCode] ?: subjectCode,
            teacherCode = teacherCode,
            teacherName = facultyNames[teacherCode] ?: teacherCode,
            section = section,
            optionKey = "$teacherCode|$optionGroup",
            isLab = isLab,
            isCustom = false
        )
    }

    fun defaultSlots(): List<TimetableSlotEntity> = listOf(
        // ==================== MONDAY (1) ====================
        slot(1, 9, 10, "SM", "RC", "C1"),
        slot(1, 9, 10, "SM", "SN", "C2"),
        slot(1, 10, 12, "SA", "TBM", "C1"),
        slot(1, 10, 12, "SA", "DKB", "C2"),
        slot(1, 12, 13, "VPCA", "SKM", "C1"),
        slot(1, 12, 13, "VPCA", "MRM", "C2"),

        // ==================== TUESDAY (2) ====================
        slot(2, 9, 10, "VPCA", "SKM", "C1"),
        slot(2, 9, 10, "VPCA", "MRM", "C2"),
        slot(2, 10, 12, "WRE", "KPS", "C1"),
        slot(2, 10, 12, "WRE", "JPP", "C2"),
        slot(2, 12, 14, "SMLab", "RC", "GR-1", "GR-1", isLab = true),
        slot(2, 12, 14, "FMLab", "PMC", "GR-2", "GR-2", isLab = true),
        slot(2, 12, 14, "WSSUD", "KS", "GR-3 · C1", "GR-3", isLab = true),
        slot(2, 16, 18, "I4T", "SD", "C1"),
        slot(2, 16, 18, "I4T", "TB", "C2"),

        // ==================== WEDNESDAY (3) ====================
        slot(3, 9, 10, "WRE", "KPS", "C1"),
        slot(3, 9, 10, "WRE", "JPP", "C2"),
        slot(3, 10, 11, "SM", "RC", "C1"),
        slot(3, 10, 11, "SM", "SN", "C2"),
        slot(3, 11, 12, "SA", "TBM", "C1"),
        slot(3, 11, 12, "SA", "DKB", "C2"),
        slot(3, 12, 14, "SFWLab", "GU", "GR-1", "GR-1", isLab = true),
        slot(3, 12, 14, "FMLab", "JPP", "GR-3", "GR-3", isLab = true),
        slot(3, 12, 14, "WSSUD", "KS", "GR-2 · C1", "GR-2", isLab = true),

        // ==================== THURSDAY (4) ====================
        slot(4, 9, 10, "SA", "TBM", "C1"),
        slot(4, 9, 10, "SA", "DKB", "C2"),
        slot(4, 10, 11, "WRE", "KPS", "C1"),
        slot(4, 10, 11, "WRE", "JPP", "C2"),
        slot(4, 11, 12, "VPCA", "SKM", "C1"),
        slot(4, 11, 12, "VPCA", "MRM", "C2"),
        slot(4, 12, 14, "SMLab", "BP", "GR-2", "GR-2", isLab = true),
        slot(4, 12, 14, "FMLab", "KPS", "GR-1", "GR-1", isLab = true),
        slot(4, 12, 14, "SFWLab", "SRS", "GR-3", "GR-3", isLab = true),
        slot(4, 16, 18, "HASS-II", "JS", "C1"),
        slot(4, 16, 18, "HASS-II", "DN", "C2"),

        // ==================== FRIDAY (5) ====================
        slot(5, 9, 10, "HASS-II", "JS", "C1"),
        slot(5, 9, 10, "HASS-II", "DN", "C2"),
        slot(5, 10, 11, "SM", "RC", "C1"),
        slot(5, 10, 11, "SM", "SN", "C2"),
        slot(5, 11, 12, "VPCA", "SKM", "C1"),
        slot(5, 11, 12, "VPCA", "MRM", "C2"),
        slot(5, 12, 14, "SMLab", "SN", "GR-3", "GR-3", isLab = true),
        slot(5, 12, 14, "SFWLab", "PNN", "GR-2", "GR-2", isLab = true),
        slot(5, 12, 14, "WSSUD", "SM", "GR-1 · C1", "GR-1", isLab = true)
    )

    // Default C1 + GR-1 selection so first launch is immediately crisp and uncluttered
    fun defaultPreferences(): List<SubjectPreferenceEntity> = listOf(
        SubjectPreferenceEntity("SM", "RC|C1"),
        SubjectPreferenceEntity("SA", "TBM|C1"),
        SubjectPreferenceEntity("VPCA", "SKM|C1"),
        SubjectPreferenceEntity("WRE", "KPS|C1"),
        SubjectPreferenceEntity("I4T", "SD|C1"),
        SubjectPreferenceEntity("HASS-II", "JS|C1"),
        SubjectPreferenceEntity("SMLab", "RC|GR-1"),
        SubjectPreferenceEntity("FMLab", "KPS|GR-1"),
        SubjectPreferenceEntity("SFWLab", "GU|GR-1"),
        SubjectPreferenceEntity("WSSUD", "SM|GR-1")
    )

    fun dayFullName(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Monday"
    }

    fun dayShortName(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "Mon"
    }

    fun formatTime12Hour(totalMinutes: Int): String {
        val h24 = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return if (m == 0) "$h12:00 $suffix" else "$h12:${m.toString().padStart(2, '0')} $suffix"
    }

    fun formatHeroDigits(totalMinutes: Int): Pair<String, String> {
        val h24 = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "$h12:${m.toString().padStart(2, '0')}" to suffix
    }

    fun formatCompactHour(totalMinutes: Int): String {
        val h24 = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return if (m == 0) "$h12 $suffix" else "$h12:${m.toString().padStart(2, '0')}"
    }

    fun formatDuration(startMinutes: Int, endMinutes: Int): String {
        val diff = (endMinutes - startMinutes).coerceAtLeast(15)
        val hours = diff / 60
        val mins = diff % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours == 1 -> "1 hr"
            hours > 1 -> "$hours hrs"
            else -> "$mins min"
        }
    }
}
