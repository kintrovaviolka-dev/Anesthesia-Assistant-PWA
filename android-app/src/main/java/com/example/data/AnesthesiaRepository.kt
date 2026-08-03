package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.AuditLogEntity
import com.example.data.local.CustomGuidelineEntity
import com.example.data.local.SavedPresetEntity
import com.example.data.model.GuidelineItem
import com.example.data.rag.VerifiedKnowledgeDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AnesthesiaRepository(private val database: AppDatabase) {

    val allAuditLogs: Flow<List<AuditLogEntity>> = database.auditLogDao().getAllLogs()
    val allPresets: Flow<List<SavedPresetEntity>> = database.savedPresetDao().getAllPresets()
    val allCustomGuidelines: Flow<List<CustomGuidelineEntity>> = database.customGuidelineDao().getAllCustomGuidelines()

    suspend fun saveAuditLog(
        query: String,
        primaryAgent: String,
        subAgents: String,
        markdownResult: String,
        citations: String,
        warningsCount: Int
    ): Long {
        return database.auditLogDao().insertLog(
            AuditLogEntity(
                userQuery = query,
                primaryAgentUsed = primaryAgent,
                subAgentsInvolved = subAgents,
                responseMarkdown = markdownResult,
                verifiedCitations = citations,
                warningsCount = warningsCount
            )
        )
    }

    suspend fun clearLogs() {
        database.auditLogDao().clearAllLogs()
    }

    suspend fun saveCustomGuideline(
        title: String,
        category: String,
        sourceName: String,
        content: String,
        keywords: String
    ): Long {
        val today = "2026-08-03"
        return database.customGuidelineDao().insertGuideline(
            CustomGuidelineEntity(
                title = title,
                category = category,
                sourceName = sourceName,
                publishDate = today,
                lastVerifiedDate = today,
                content = content,
                keywordsCsv = keywords
            )
        )
    }

    suspend fun deleteCustomGuideline(id: Long) {
        database.customGuidelineDao().deleteGuidelineById(id)
    }

    suspend fun savePreset(
        name: String,
        category: String,
        age: Int,
        weight: Float,
        height: Float,
        isMale: Boolean,
        notes: String
    ): Long {
        return database.savedPresetDao().insertPreset(
            SavedPresetEntity(
                presetName = name,
                category = category,
                patientAge = age,
                patientWeightKg = weight,
                patientHeightCm = height,
                isMale = isMale,
                customNotes = notes
            )
        )
    }

    fun searchAllSources(query: String, customList: List<CustomGuidelineEntity>): List<GuidelineItem> {
        val predefinedMatches = VerifiedKnowledgeDatabase.searchGuidelines(query)
        val customMatches = customList.map { entity ->
            GuidelineItem(
                id = "custom_${entity.id}",
                title = entity.title,
                category = entity.category.ifBlank { "Uživatelský zdroj" },
                sourceName = entity.sourceName.ifBlank { "Nahrané PDF / Poznámka" },
                publishDate = entity.publishDate,
                lastVerifiedDate = entity.lastVerifiedDate,
                excerpt = entity.content.take(150) + "...",
                fullText = entity.content,
                targetKeywords = entity.keywordsCsv.split(",").map { it.trim() },
                urlOrDoi = "Uživatelský nahraný dokument",
                isCustomUploaded = true
            )
        }.filter { item ->
            if (query.isBlank()) true
            else item.title.contains(query, ignoreCase = true) ||
                 item.fullText.contains(query, ignoreCase = true) ||
                 item.targetKeywords.any { it.contains(query, ignoreCase = true) }
        }

        return (predefinedMatches + customMatches).distinctBy { it.id }
    }
}
