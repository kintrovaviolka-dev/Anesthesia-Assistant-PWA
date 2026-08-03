package com.example.agents

import com.example.data.AnesthesiaRepository
import com.example.data.local.CustomGuidelineEntity
import com.example.data.model.AgentExecutionStep
import com.example.data.model.AgentType
import com.example.data.model.AirTrappingResult
import com.example.data.model.DrugDosage
import com.example.data.model.PatientProfile
import com.example.data.model.TivaResult
import com.example.data.model.TivaTargetParams
import com.example.data.model.VentilatorParams
import com.example.data.rag.VectorSearchResult
import java.util.Locale

data class OrchestratorResponse(
    val queryText: String,
    val primaryAgent: AgentType,
    val stepsTrace: List<AgentExecutionStep>,
    val markdownOutput: String,
    val dosages: List<DrugDosage> = emptyList(),
    val airTrappingResult: AirTrappingResult? = null,
    val tivaResult: TivaResult? = null,
    val vectorSearchResults: List<VectorSearchResult> = emptyList(),
    val warningsCount: Int = 0
)

object OrchestratorAgent {

    suspend fun processQuery(
        userQuery: String,
        patient: PatientProfile,
        ventilator: VentilatorParams,
        tivaParams: TivaTargetParams,
        customGuidelines: List<CustomGuidelineEntity>,
        repository: AnesthesiaRepository
    ): OrchestratorResponse {
        val q = userQuery.lowercase().trim()
        val steps = mutableListOf<AgentExecutionStep>()

        steps.add(AgentExecutionStep(AgentType.ORCHESTRATOR, "Analýza dotazu a klasifikace záměru uživatele pro výběr doporučeného subagenta."))

        val isAirTrapping = q.contains("air trapping") || q.contains("autopeep") || q.contains("auto-peep") || q.contains("hyperinflac") || q.contains("ventilator") || q.contains("chopn") || q.contains("peep") || q.contains("dechov")
        val isTiva = q.contains("tiva") || q.contains("tci") || q.contains("marsh") || q.contains("schnider") || q.contains("minto") || q.contains("propofol tci") || q.contains("remifentanil tci") || q.contains("cílová ce") || q.contains("cilova ce") || q.contains("cílová cp") || q.contains("cilova cp")
        val isDosing = (q.contains("dávkování") || q.contains("davkovani") || q.contains("kolik") || q.contains("mg/kg") || q.contains("dávka") || q.contains("davka") || q.contains("rocuronium") || q.contains("sugammadex") || q.contains("bupivacain") || q.contains("ketamin") || q.contains("ondansetron") || q.contains("fentanyl") || q.contains("reverze")) && !isTiva

        val primaryType = when {
            isAirTrapping -> AgentType.AIR_TRAPPING
            isTiva -> AgentType.TIVA_TCI
            isDosing -> AgentType.DOSING_CALCULATOR
            else -> AgentType.RAG_KNOWLEDGE
        }

        var dosages = emptyList<DrugDosage>()
        var airTrappingRes: AirTrappingResult? = null
        var tivaRes: TivaResult? = null
        var vectorSearchResults = emptyList<VectorSearchResult>()
        var hasCitations = false

        val markdownBuilder = StringBuilder()

        when (primaryType) {
            AgentType.AIR_TRAPPING -> {
                steps.add(AgentExecutionStep(AgentType.AIR_TRAPPING, "Simulace fyziologického modelu ventilace, časové konstanty tau a Auto-PEEPu."))
                airTrappingRes = AirTrappingSimulationAgent.simulateAirTrapping(ventilator)

                markdownBuilder.append("## 🫁 Výstup Simulátoru Air Trappingu & Auto-PEEPu\n\n")
                markdownBuilder.append("### 📊 Zadané ventilační parametry:\n")
                markdownBuilder.append("• **Dechový objem (VT):** ${ventilator.tidalVolumeMl.toInt()} mL | **Frekvence (RR):** ${ventilator.respiratoryRateBpm.toInt()} dechů/min | **Poměr I:E:** 1:${ventilator.ieRatioDenominator.toInt()}\n")
                markdownBuilder.append("• **Odpor dýchacích cest (R):** ${ventilator.airwayResistanceR} cmH₂O·s/L | **Poddatnost (C):** ${ventilator.lungComplianceC} mL/cmH₂O | **Set PEEP:** ${ventilator.setPeepCmH2O} cmH₂O\n\n")

                markdownBuilder.append("### 📐 Krok za krokem odvození a výpočty:\n")
                airTrappingRes.mathematicalDerivationSteps.forEach { step ->
                    markdownBuilder.append("• $step\n")
                }
                markdownBuilder.append("\n### 💡 Klinická doporučení pro úpravu ventilátoru:\n")
                airTrappingRes.clinicalRecommendations.forEach { rec ->
                    markdownBuilder.append("$rec\n")
                }
            }

            AgentType.TIVA_TCI -> {
                steps.add(AgentExecutionStep(AgentType.TIVA_TCI, "Výpočet TIVA / TCI farmakokinetického modelu (${tivaParams.pkModelName})."))
                tivaRes = TivaTciAgent.calculateTivaTci(tivaParams)

                markdownBuilder.append("## 💉 Výstup TIVA / TCI Farmakokinetického Agenta\n\n")
                if (tivaRes.isOutsideValidation && tivaRes.validationWarning != null) {
                    markdownBuilder.append("⚠️ **${tivaRes.validationWarning}**\n\n")
                }

                markdownBuilder.append("### 🎯 Parametry cílové infuze:\n")
                markdownBuilder.append("• **Lék:** ${tivaParams.drugName} | **Model:** ${tivaParams.pkModelName} | **Cílová Ce:** ${tivaParams.targetConcentration} µg/ml\n")
                markdownBuilder.append("• **Pacient:** ${patient.ageYears} let, ${patient.weightKg} kg (${patient.heightCm} cm), Lean Body Mass (LBM) = ${String.format(Locale.US, "%.1f", patient.leanBodyMassKg)} kg\n\n")

                markdownBuilder.append("### 🧮 Odvození dávkování a rozpis infuze:\n")
                tivaRes.mathematicalSteps.forEach { step ->
                    markdownBuilder.append("$step\n")
                }

                markdownBuilder.append("\n#### ⏱️ Dávkovací rozpis pro udržování anestezie:\n")
                tivaRes.maintenanceSchedule.forEach { step ->
                    markdownBuilder.append("• **${step.timeMinutesLabel}:** ${String.format(Locale.US, "%.1f", step.rateMgKgHr)} mg/kg/h (${String.format(Locale.US, "%.1f", step.rateMcgKgMin)} µg/kg/min) → **${String.format(Locale.US, "%.1f", step.rateMlHr)} ml/h**\n")
                }
                markdownBuilder.append("\n• **Citace:** ${tivaRes.modelValidationRef}\n")
            }

            AgentType.DOSING_CALCULATOR -> {
                steps.add(AgentExecutionStep(AgentType.DOSING_CALCULATOR, "Deterministické výpočty dávkování léků na základě hmotnosti a fyziologických limitů."))
                dosages = DosingCalculatorAgent.calculateDosage(userQuery, patient)

                markdownBuilder.append("## 💊 Výstup Agenta Kalkulátoru Dávkování\n\n")
                markdownBuilder.append("### 👤 Profil pacienta:\n")
                markdownBuilder.append("• **Věk:** ${patient.ageYears} let | **Celková hmotnost (TBW):** ${patient.weightKg} kg | **Výška:** ${patient.heightCm} cm\n")
                markdownBuilder.append("• **Ideální hmotnost (IBW):** ${String.format(Locale.US, "%.1f", patient.idealBodyWeightKg)} kg | **Adjustovaná hmotnost (ABW):** ${String.format(Locale.US, "%.1f", patient.adjustedBodyWeightKg)} kg | **BMI:** ${String.format(Locale.US, "%.1f", patient.bmi)} kg/m²\n\n")

                dosages.forEach { dose ->
                    markdownBuilder.append("### 💉 ${dose.drugName} (${dose.category})\n")
                    markdownBuilder.append("• **Indikace:** ${dose.indication}\n")
                    markdownBuilder.append("• **Dávková báze:** ${dose.weightBasis} | **Dávka/kg:** ${dose.dosePerKgText}\n")
                    markdownBuilder.append("• **Vypočtená celková dávka:** **${dose.calculatedTotalDoseText}**\n")
                    markdownBuilder.append("• **Cesta a způsob podání:** ${dose.administrationRoute}\n")
                    if (dose.onsetDurationNotice != null) {
                        markdownBuilder.append("• **Nástup a trvání:** ${dose.onsetDurationNotice}\n")
                    }
                    if (dose.physiologicalLimitNotice != null) {
                        markdownBuilder.append("• ⚠️ **Upozornění k limitu:** ${dose.physiologicalLimitNotice}\n")
                    }
                    markdownBuilder.append("\n**📐 Krok za krokem výpočet:**\n```\n${dose.mathFormulaStepByStep}\n```\n\n")
                }
            }

            else -> {
                steps.add(AgentExecutionStep(AgentType.RAG_KNOWLEDGE, "Prohledávání databáze verified guidelines (ESAIC, ASA, SPC) a uživatelských dokumentů v ChromaDB."))
                val ragResult = RagRetrievalAgent.processQuery(userQuery, customGuidelines)
                vectorSearchResults = ragResult.searchResults
                hasCitations = ragResult.hasVerifiedSource
                markdownBuilder.append(ragResult.responseMarkdown)
            }
        }

        steps.add(AgentExecutionStep(AgentType.GUARDRAIL, "Kontrola výstupů proti bezpečným rozsahům, formátování jednotek a ověření citací."))

        val (sanitizedOutput, warningsCount) = VerificationGuardrailAgent.verifyAndSanitize(
            markdownBuilder.toString(),
            dosages,
            patient,
            hasCitations
        )

        // Save Audit Log to Database
        repository.saveAuditLog(
            query = userQuery,
            primaryAgent = primaryType.displayName,
            subAgents = steps.joinToString(", ") { it.agentType.codeName },
            markdownResult = sanitizedOutput,
            citations = vectorSearchResults.firstOrNull()?.documentTitle ?: "Standardní doporučení",
            warningsCount = warningsCount
        )

        return OrchestratorResponse(
            queryText = userQuery,
            primaryAgent = primaryType,
            stepsTrace = steps,
            markdownOutput = sanitizedOutput,
            dosages = dosages,
            airTrappingResult = airTrappingRes,
            tivaResult = tivaRes,
            vectorSearchResults = vectorSearchResults,
            warningsCount = warningsCount
        )
    }
}

