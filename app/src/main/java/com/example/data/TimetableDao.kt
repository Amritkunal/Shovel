package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TimetableDao {
    @Query("SELECT * FROM timetable_slots ORDER BY dayOfWeek ASC, startMinutes ASC, id ASC")
    fun getAllSlots(): Flow<List<TimetableSlotEntity>>

    @Query("SELECT * FROM subject_preferences")
    fun getAllPreferences(): Flow<List<SubjectPreferenceEntity>>

    @Query("SELECT COUNT(*) FROM timetable_slots")
    suspend fun countSlots(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<TimetableSlotEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlot(slot: TimetableSlotEntity): Long

    @Query("DELETE FROM timetable_slots WHERE id = :id")
    suspend fun deleteSlotById(id: Long)

    @Query("DELETE FROM timetable_slots")
    suspend fun clearAllSlots()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(preference: SubjectPreferenceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(preferences: List<SubjectPreferenceEntity>)

    @Query("DELETE FROM subject_preferences")
    suspend fun clearAllPreferences()

    @Transaction
    suspend fun seedIfEmpty(
        slots: List<TimetableSlotEntity>,
        preferences: List<SubjectPreferenceEntity>
    ) {
        if (countSlots() == 0) {
            insertSlots(slots)
            upsertPreferences(preferences)
        }
    }

    @Transaction
    suspend fun resetAll(
        slots: List<TimetableSlotEntity>,
        preferences: List<SubjectPreferenceEntity>
    ) {
        clearAllSlots()
        clearAllPreferences()
        insertSlots(slots)
        upsertPreferences(preferences)
    }

    @Transaction
    suspend fun swapSlotPreference(
        replacedSubjectCode: String?,
        newSubjectCode: String,
        newOptionKey: String
    ) {
        if (replacedSubjectCode != null && replacedSubjectCode != newSubjectCode) {
            upsertPreference(SubjectPreferenceEntity(replacedSubjectCode, ""))
        }
        upsertPreference(SubjectPreferenceEntity(newSubjectCode, newOptionKey))
    }
}
