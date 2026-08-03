package com.example.agents

import com.example.data.AnesthesiaRepository
import com.example.data.local.CustomGuidelineEntity
import com.example.data.rag.DomainWhitelistConfig
import com.example.data.rag.VectorDatabaseService
import com.example.data.rag.VectorSearchResult

data class RagAgentResponse(
    val hasVerifiedSource: Boolean,
    val isMetadataComplete: Boolean,
    val responseMarkdown: String,
    val searchResults: List<VectorSearchResult>,
    val conflictDetected: Boolean = false
)

object RagRetrievalAgent {

    private const val MIN_SIMILARITY_THRESHOLD = 28.0f

    fun performVectorRetrieval(query: String, customList: List<CustomGuidelineEntity>): List<VectorSearchResult> {
        VectorDatabaseService.syncCustomGuidelines(customList)
        return VectorDatabaseService.performVectorSearch(query, topK = 5)
    }

    /**
     * Synthesizes a full RAG agent response based on vector search results,
     * enforcing whitelist domains, complete metadata, relevance checks, and conflicting source detection.
     */
    fun processQuery(query: String, customList: List<CustomGuidelineEntity>): RagAgentResponse {
        val rawResults = performVectorRetrieval(query, customList)

        // Filter out non-whitelisted web results strictly
        val whitelistedResults = rawResults.filter { res ->
            if (res.sourceType == "Web z whitelistu" || res.domainUrl.isNotBlank()) {
                DomainWhitelistConfig.isWhitelisted(res.domainUrl) || DomainWhitelistConfig.isWhitelisted(res.sourceName)
            } else {
                true // User-uploaded PDF
            }
        }

        val topScore = whitelistedResults.firstOrNull()?.similarityPercent ?: 0f

        // 1. RELEVANCE CHECK: If no whitelisted source found or similarity score < MIN_SIMILARITY_THRESHOLD
        if (whitelistedResults.isEmpty() || topScore < MIN_SIMILARITY_THRESHOLD) {
            val fallbackMsg = """
                ❌ **Nenalezen ověřený zdroj k tomuto dotazu.**
                
                Vektorová databáze nenašla žádné dostatečně relevantní dokumenty z povolených oficiálních zdrojů pro dotaz: *"$query"*.
                
                💡 **Doporučení pro uživatele:**
                • Nahrajte konkrétní PDF dokument (např. SPC ze SÚKL, doporučené postupy ČSARIM/ESAIC/ASA).
                • Zpřesněte vyhledávací dotaz použitím odborných klíčových slov (např. *Sugammadex*, *Propofol*, *Apfel score*).
            """.trimIndent()

            return RagAgentResponse(
                hasVerifiedSource = false,
                isMetadataComplete = true,
                responseMarkdown = fallbackMsg,
                searchResults = emptyList()
            )
        }

        // Check metadata completeness for guardrail safety
        val metadataComplete = whitelistedResults.all { res ->
            res.sourceName.isNotBlank() &&
            res.sourceType.isNotBlank() &&
            (res.publishDate.isNotBlank() || res.lastVerifiedDate.isNotBlank())
        }

        if (!metadataComplete) {
            return RagAgentResponse(
                hasVerifiedSource = true,
                isMetadataComplete = false,
                responseMarkdown = "⚠️ **Zamítnuto guardrail vrstvou:** Odpověď bez kompletních metadat (zdroj, typ, datum) nemůže být zobrazena.",
                searchResults = whitelistedResults
            )
        }

        // 2. CONFLICTING SOURCES CHECK (Detekce protichůdných zdrojů)
        val conflictDetected = detectConflicts(whitelistedResults)

        val sb = StringBuilder()
        sb.append("🤖 **RAG Agent (ChromaDB Vector Engine):**\n\n")

        if (conflictDetected) {
            sb.append("⚠️ **DETEKOVÁN ROZPOR V OVĚŘENÝCH ZDROJÍCH:**\n")
            sb.append("Nalezené oficiální zdroje z whitelistu uvádějí k tomuto tématu odlišné nebo protichůdné informace. Níže jsou uvedeny obě varianty bez svévolného výběru jedné z nich:\n\n")
        } else {
            sb.append("Na základě vektorového vyhledávání v **${whitelistedResults.size}** ověřených zdrojích z whitelistu byla vygenerována následující syntéza:\n\n")
        }

        val topResult = whitelistedResults.first()
        sb.append("📌 **Klíčové klinické doporučení (Shoda: ${String.format("%.1f", topResult.similarityPercent)}%):**\n")
        sb.append("${topResult.excerpt}\n\n")

        sb.append("🔍 **Použité zdroje a povinná metadata:**\n")
        whitelistedResults.forEachIndexed { idx, res ->
            sb.append("${idx + 1}. **Dokument / Název:** ${res.documentTitle}\n")
            sb.append("   • **Zdroj / Instituce:** ${res.sourceName}\n")
            sb.append("   • **Typ zdroje:** `${res.sourceType}`\n")
            sb.append("   • **Datum vydání/revize:** 📅 `${res.publishDate}`\n")
            sb.append("   • **Datum ověření v systému:** 📅 `${res.lastVerifiedDate}`\n")
            sb.append("   • **Odkaz / Strana:** `${res.urlOrPage}`\n")
            sb.append("   • **Úryvek:** *\"${res.excerpt}\"*\n\n")
        }

        val sanitizedPair = VerificationGuardrailAgent.verifyAndSanitizeRagOutput(sb.toString(), whitelistedResults)

        return RagAgentResponse(
            hasVerifiedSource = true,
            isMetadataComplete = metadataComplete,
            responseMarkdown = sanitizedPair.first,
            searchResults = whitelistedResults,
            conflictDetected = conflictDetected
        )
    }

    /**
     * Detects conflicting recommendations or dosage statements between retrieved whitelisted sources
     */
    fun detectConflicts(results: List<VectorSearchResult>): Boolean {
        if (results.size < 2) return false
        val texts = results.map { it.fullContent.lowercase() }

        // Conflict pattern 1: One says "kontraindikováno" / "nedoporučuje" and another says "doporučeno" / "indikováno"
        val hasContra = texts.any { it.contains("kontraindikováno") || it.contains("nedoporučuje") || it.contains("zakázáno") }
        val hasIndicated = texts.any { it.contains("doporučeno") || it.contains("indikováno") || it.contains("první volba") }
        if (hasContra && hasIndicated) return true

        // Conflict pattern 2: Different dosage numbers for the same drug in top 2 results
        val dosageRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*(mg/kg|µg/kg|g)")
        val dosagesFound = results.mapNotNull { res ->
            dosageRegex.find(res.fullContent)?.groupValues?.get(1)?.toFloatOrNull()
        }
        if (dosagesFound.size >= 2) {
            val first = dosagesFound[0]
            val second = dosagesFound[1]
            if (kotlin.math.abs(first - second) > 1.5f) {
                return true
            }
        }

        return false
    }

    fun generateRagResponseMarkdown(query: String, searchResults: List<VectorSearchResult>): String {
        val dummyList = emptyList<CustomGuidelineEntity>()
        return processQuery(query, dummyList).responseMarkdown
    }
}
