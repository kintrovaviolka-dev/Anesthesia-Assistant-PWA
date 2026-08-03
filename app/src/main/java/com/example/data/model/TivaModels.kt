package com.example.data.model

data class TivaTargetParams(
    val drugName: String = "Propofol", // Propofol, Remifentanil, Sufentanil
    val pkModelName: String = "Schnider", // Marsh, Schnider, Minto
    val targetType: String = "Efektové místo (Ce)", // Plazma (Cp) nebo Efektové místo (Ce)
    val targetConcentration: Float = 3.5f, // µg/ml for Propofol, ng/ml for Remifentanil
    val patientProfile: PatientProfile = PatientProfile()
)

data class TivaStep(
    val timeMinutesLabel: String,
    val rateMgKgHr: Float,
    val rateMcgKgMin: Float,
    val rateMlHr: Float,
    val concentrationUgMl: Float
)

data class TivaResult(
    val params: TivaTargetParams,
    val inductionBolusMg: Float,
    val inductionBolusText: String,
    val maintenanceSchedule: List<TivaStep>,
    val timeToAwakenMinutes: Float,
    val cshtCurvePoints: List<WavePoint>, // Context-sensitive half time or Cp/Ce curve
    val plasmaConcPoints: List<WavePoint>,
    val effectSiteConcPoints: List<WavePoint>,
    val modelValidationRef: String,
    val mathematicalSteps: List<String>,
    val validationWarning: String? = null,
    val isOutsideValidation: Boolean = false,
    val pkParametersSummary: String = ""
)

data class GuidelineItem(
    val id: String,
    val title: String,
    val category: String, // e.g. ESAIC, ASA, UpToDate, SPC, PubMed
    val sourceName: String,
    val publishDate: String,
    val lastVerifiedDate: String,
    val excerpt: String,
    val fullText: String,
    val targetKeywords: List<String>,
    val urlOrDoi: String,
    val isCustomUploaded: Boolean = false
)

enum class AgentType(val displayName: String, val codeName: String) {
    ORCHESTRATOR("Orchestrátor", "orchestrator"),
    RAG_KNOWLEDGE("RAG Znalostní agent", "rag"),
    DOSING_CALCULATOR("Dosing Calculator agent", "dosing"),
    AIR_TRAPPING("Air Trapping agent", "air_trapping"),
    TIVA_TCI("TIVA / TCI agent", "tiva_tci"),
    GUARDRAIL("Guardrail & Verifikátor", "guardrail")
}

data class AgentExecutionStep(
    val agentType: AgentType,
    val actionSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class FormattedMathFormula(
    val title: String,
    val rawFormula: String,
    val substitutedFormula: String,
    val finalValueWithUnit: String
)

data class AuditLogEntry(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userQuery: String,
    val primaryAgentUsed: String,
    val subAgentsInvolved: String,
    val responseSummary: String,
    val verifiedCitation: String,
    val warningsCount: Int
)
