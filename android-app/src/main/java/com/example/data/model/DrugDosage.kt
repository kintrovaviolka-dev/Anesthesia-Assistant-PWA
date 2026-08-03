package com.example.data.model

data class DrugDosage(
    val drugName: String,
    val category: String, // e.g. Anestetikum, Suxamethonium, Analgetikum, Myorelaxans
    val indication: String, // e.g. Úvod do anestezie, Udržování, Reverze, Analgezie
    val weightBasis: String, // e.g. TBW (Celková hmotnost), IBW (Ideální), LBM (Nasycená)
    val dosePerKgText: String, // e.g. "1.5 – 2.5 mg/kg"
    val calculatedTotalDoseText: String, // e.g. "140 mg (7 ml 2% roztoku)"
    val unit: String, // e.g. mg, µg, mg/h, µg/kg/min
    val mathFormulaStepByStep: String, // Visible step-by-step formula
    val physiologicalLimitNotice: String? = null,
    val administrationRoute: String = "i.v. bolus",
    val onsetDurationNotice: String? = null,
    val referenceCitation: String // Citation with date
)

data class VentilatorParams(
    val tidalVolumeMl: Float = 500f,
    val respiratoryRateBpm: Float = 12f,
    val ieRatioNumerator: Float = 1f,
    val ieRatioDenominator: Float = 2f,
    val setPeepCmH2O: Float = 5f,
    val airwayResistanceR: Float = 15f, // cmH2O * s / L (norma 5-10, CHOPN 15-30)
    val lungComplianceC: Float = 50f // mL / cmH2O (norma 50-80, ARDS 20-30)
)

data class WavePoint(
    val timeSec: Float,
    val value: Float
)

data class AirTrappingResult(
    val ventilatorParams: VentilatorParams,
    val timeConstantTauSec: Float, // tau = R * C / 1000
    val totalBreathPeriodSec: Float, // 60 / RR
    val inspiratoryTimeTiSec: Float,
    val expiratoryTimeTeSec: Float,
    val trappedVolumeMl: Float, // V_trapped
    val intrinsicAutoPeepCmH2O: Float, // PEEP_i = V_trapped / C
    val totalPeepCmH2O: Float, // PEEP_set + AutoPEEP
    val peakAirwayPressureCmH2O: Float,
    val plateauPressureCmH2O: Float,
    val flowTimeWaveform: List<WavePoint>,
    val pressureTimeWaveform: List<WavePoint>,
    val volumeTimeWaveform: List<WavePoint>,
    val mathematicalDerivationSteps: List<String>,
    val clinicalRecommendations: List<String>,
    val isSevereAutoPeepWarning: Boolean
)
