package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLogEntity): Long

    @Query("DELETE FROM audit_logs")
    suspend fun clearAllLogs()
}

@Dao
interface CustomGuidelineDao {
    @Query("SELECT * FROM custom_guidelines ORDER BY id DESC")
    fun getAllCustomGuidelines(): Flow<List<CustomGuidelineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuideline(guideline: CustomGuidelineEntity): Long

    @Query("DELETE FROM custom_guidelines WHERE id = :id")
    suspend fun deleteGuidelineById(id: Long)
}

@Dao
interface SavedPresetDao {
    @Query("SELECT * FROM saved_presets ORDER BY id DESC")
    fun getAllPresets(): Flow<List<SavedPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: SavedPresetEntity): Long
}
