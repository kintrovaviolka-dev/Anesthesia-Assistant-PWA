package com.example.data.model

enum class DrugCategory(val code: String, val displayName: String) {
    IV_ANESTHETICS("iv_anesthetics", "Nitrožilní anestetika k úvodu"),
    INHALATION_ANESTHETICS("inhalation_anesthetics", "Inhalační anestetika"),
    OPIOIDS("opioids", "Opioidy (Opioidní analgetika)"),
    MUSCLE_RELAXANTS("muscle_relaxants", "Svalová relaxancia"),
    REVERSAL_AGENTS("reversal_agents", "Reverzní a antagonizující látky"),
    SEDATIVES_BENZOS("sedatives_benzos", "Sedativa a benzodiazepiny"),
    LOCAL_ANESTHETICS("local_anesthetics", "Lokální anestetika"),
    VASOPRESSORS_INOTROPES("vasopressors_inotropes", "Vazopresory a inotropika"),
    ANTIEMETICS("antiemetics", "Perioperační antiemetika"),
    OTHER_PERIOPERATIVE("other_perioperative", "Ostatní perioperační léky")
}

enum class WeightBasis(val label: String, val description: String) {
    TBW("TBW (Celková hmotnost)", "Total Body Weight"),
    IBW("IBW (Ideální hmotnost)", "Ideal Body Weight - Devine formula"),
    ABW("ABW (Adjustovaná hmotnost)", "Adjusted Body Weight for obesity"),
    LBM("LBM (Beztuková hmota)", "Lean Body Mass - James formula"),
    FIXED("Pevná dávka", "Fixed dose independent of weight")
}

enum class CalculationType {
    BOLUS_MG_KG,
    BOLUS_MCG_KG,
    BOLUS_FIXED_MG,
    BOLUS_FIXED_MCG,
    CONTINUOUS_MCG_KG_MIN,
    CONTINUOUS_MG_KG_HR,
    CONTINUOUS_MCG_KG_HR,
    INHALATION_MAC_PERCENT,
    LOCAL_ANESTHETIC_CONCENTRATION
}

data class ConcentrationOption(
    val concentrationMgMl: Float,
    val label: String
)

data class DrugDefinition(
    val id: String,
    val genericName: String,
    val tradeNamesCz: List<String>,
    val category: DrugCategory,
    val indications: List<String>,
    val calculationType: CalculationType,
    val defaultWeightBasis: WeightBasis,
    val standardDoseMinPerKg: Float,
    val standardDoseMaxPerKg: Float,
    val fixedDoseMinMg: Float? = null,
    val fixedDoseMaxMg: Float? = null,
    val unitLabel: String,
    val maxAbsoluteDoseMg: Float? = null,
    val maxDosePerKgMg: Float? = null,
    val concentrations: List<ConcentrationOption> = emptyList(),
    val pediatricAdjustmentNotice: String? = null,
    val geriatricDoseReductionPercent: Float = 0f,
    val renalAdjustmentNotice: String? = null,
    val hepaticAdjustmentNotice: String? = null,
    val obesityWeightBasisOverride: WeightBasis? = null,
    val contraindications: List<String> = emptyList(),
    val mainInteractions: List<String> = emptyList(),
    val administrationRoute: String = "i.v. bolus",
    val onsetAndDuration: String = "",
    val spkSourceUrlOrName: String,
    val lastVerificationDate: String = "2026-08-01"
)
