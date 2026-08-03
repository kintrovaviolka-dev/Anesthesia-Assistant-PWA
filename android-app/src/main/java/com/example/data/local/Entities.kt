package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userQuery: String,
    val primaryAgentUsed: String,
    val subAgentsInvolved: String,
    val responseMarkdown: String,
    val verifiedCitations: String,
    val warningsCount: Int
)

@Entity(tableName = "custom_guidelines")
data class CustomGuidelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val sourceName: String,
    val publishDate: String,
    val lastVerifiedDate: String,
    val content: String,
    val keywordsCsv: String
)

@Entity(tableName = "saved_presets")
data class SavedPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val presetName: String,
    val category: String,
    val patientAge: Int,
    val patientWeightKg: Float,
    val patientHeightCm: Float,
    val isMale: Boolean,
    val customNotes: String
)
