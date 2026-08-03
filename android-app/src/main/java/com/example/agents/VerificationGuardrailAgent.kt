package com.example.agents

import com.example.data.model.DrugDosage
import com.example.data.model.PatientProfile
import com.example.data.rag.VectorSearchResult

object VerificationGuardrailAgent {

    /**
     * Validates that all search results include required metadata (Source Name, Source Type, Publish Date, Verification Date).
     * If any snippet lacks required metadata, the guardrail rejects the answer.
     */
    fun validateMetadataCompleteness(results: List<VectorSearchResult>): Boolean {
        if (results.isEmpty()) return false
        return results.all { item ->
            item.sourceName.isNotBlank() &&
            item.sourceType.isNotBlank() &&
            (item.publishDate.isNotBlank() || item.lastVerifiedDate.isNotBlank()) &&
            (item.urlOrPage.isNotBlank() || item.pageNumber != null)
        }
    }

    /**
     * Guardrail verification for RAG agent outputs. Rejects responses missing complete metadata.
     */
    fun verifyAndSanitizeRagOutput(
        rawMarkdown: String,
        searchResults: List<VectorSearchResult>
    ): Pair<String, Boolean> {
        if (!validateMetadataCompleteness(searchResults)) {
            val rejectionMsg = """
                ⛔ **ODPOVĚĎ ZAMÍTNUTA GUARDRAIL VRSTVOU**
                
                Důvod: Nalezené úryvky nemají kompletní povinná metadata (název zdroje, typ zdroje, datum vydání/revize nebo odkaz/strana).
                Z bezpečnostních důvodů nelze neúplně označené klinické informace prezentovat uživateli.
            """.trimIndent()
            return Pair(rejectionMsg, false)
        }

        return Pair(rawMarkdown, true)
    }

    fun verifyAndSanitize(
        rawMarkdown: String,
        dosages: List<DrugDosage>,
        patient: PatientProfile,
        hasCitations: Boolean
    ): Pair<String, Int> {
        var warningCount = 0
        val sb = StringBuilder()

        // 1. Check dosage safety limits
        dosages.forEach { dose ->
            if (dose.drugName.contains("Bupivacaine", ignoreCase = true) && patient.weightKg * 2.0f > 150f) {
                warningCount++
                sb.append("⚠️ **Guardrail Upozornění:** Dávka Bupivacainu dosáhla maximálního stropu 150 mg u hmotnosti ${patient.weightKg} kg.\n")
            }
            if (dose.drugName.contains("Propofol", ignoreCase = true) && patient.isGeriatric) {
                sb.append("ℹ️ **Guardrail Poznámka:** Úvodní dávka Propofolu byla automaticky redukována pro geriatrického pacienta (${patient.ageYears} let).\n")
            }
        }

        // 2. Clean unit characters and symbols
        var sanitizedMarkdown = rawMarkdown
            .replace("ug/kg/min", "µg/kg/min")
            .replace("mcg/kg/min", "µg/kg/min")
            .replace("ug/kg", "µg/kg")
            .replace("mcg/kg", "µg/kg")
            .replace("cmH2O", "cmH₂O")
            .replace("cmH2O.s/L", "cmH₂O·s/L")
            .replace("mL/cmH2O", "mL/cmH₂O")
            .replace("m2", "m²")
            .replace("min-1", "min⁻¹")

        // 3. Ensure no disclaimers are added (per user requirement for training/simulation)
        sanitizedMarkdown = sanitizedMarkdown.replace("Doporučení vyžaduje potvrzení kvalifikovaným lékařem", "")
        sanitizedMarkdown = sanitizedMarkdown.replace("Tento výpočet nenahrazuje klinický úsudek", "")

        val finalOutput = if (sb.isNotEmpty()) {
            sb.toString() + "\n" + sanitizedMarkdown
        } else {
            sanitizedMarkdown
        }

        return Pair(finalOutput, warningCount)
    }
}
