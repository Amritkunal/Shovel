package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayOfWeek: Int, // 1 = Monday .. 5 = Friday
    val startMinutes: Int, // Minutes since midnight, e.g., 540 = 9:00 AM
    val endMinutes: Int, // Minutes since midnight, e.g., 600 = 10:00 AM
    val subjectCode: String,
    val subjectName: String,
    val teacherCode: String,
    val teacherName: String,
    val section: String, // e.g., "C1", "C2", "GR-1", "GR-2", "GR-3"
    val optionKey: String, // Unique key per subject teacher/section option, e.g. "RC|C1", "KS|GR-2"
    val isLab: Boolean = false,
    val isCustom: Boolean = false
)

@Entity(tableName = "subject_preferences")
data class SubjectPreferenceEntity(
    @PrimaryKey val subjectCode: String,
    val selectedOptionKey: String // Matches TimetableSlotEntity.optionKey, or "" if hidden
)
