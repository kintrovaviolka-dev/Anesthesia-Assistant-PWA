package com.example.agents

import com.example.data.database.DrugRegistry
import com.example.data.model.CalculationType
import com.example.data.model.DrugDefinition
import com.example.data.model.DrugDosage
import com.example.data.model.PatientProfile
import com.example.data.model.WeightBasis
import java.util.Locale

object DosingCalculatorAgent {

    /**
     * Validates patient input parameters.
     * Throws IllegalArgumentException if parameters are outside physiologically meaningful ranges.
     */
    fun validatePatientInputs(patient: PatientProfile) {
        require(patient.weightKg > 0f && patient.weightKg <= 350f) {
            "Hmotnost pacienta (${patient.weightKg} kg) je mimo fyziologický rozsah (1 až 350 kg)."
        }
        require(patient.ageYears in 0..120) {
            "Věk pacienta (${patient.ageYears} let) je mimo platný rozsah (0 až 120 let)."
        }
        require(patient.heightCm in 30f..250f) {
            "Výška pacienta (${patient.heightCm} cm) je mimo platný rozsah (30 až 250 cm)."
        }
    }

    /**
     * Calculates deterministic dosages for given drug query or returns full category drug list.
     */
    fun calculateDosage(
        drugNameQuery: String,
        patient: PatientProfile,
        indication: String = "Perioperační podání"
    ): List<DrugDosage> {
        // Input validation
        try {
            validatePatientInputs(patient)
        } catch (e: IllegalArgumentException) {
            return listOf(
                DrugDosage(
                    drugName = "ODMÍTNUTÍ VSTUPU",
                    category = "CHYBA VSTUPNÍCH DAT",
                    indication = "Nevolitelné parametrizování",
                    weightBasis = "Chyba",
                    dosePerKgText = "N/A",
                    calculatedTotalDoseText = "VÝPOČET ZAMÍTNUT",
                    unit = "-",
                    mathFormulaStepByStep = "Vstupní validace selhala: ${e.message}",
                    physiologicalLimitNotice = e.message,
                    referenceCitation = "Validation Guardrail System 2026"
                )
            )
        }

        val matchingDefinitions = DrugRegistry.findDrugsByQuery(drugNameQuery)
        val drugsToProcess = if (matchingDefinitions.isNotEmpty()) {
            matchingDefinitions
        } else {
            DrugRegistry.allDrugs
        }

        return drugsToProcess.map { drug ->
            computeSingleDrugDosage(drug, patient, indication)
        }
    }

    private fun computeSingleDrugDosage(
        drug: DrugDefinition,
        patient: PatientProfile,
        indicationOverride: String
    ): DrugDosage {
        // 1. Determine Weight Basis & Value
        val weightBasisToUse = if (patient.isObese && drug.obesityWeightBasisOverride != null) {
            drug.obesityWeightBasisOverride
        } else {
            drug.defaultWeightBasis
        }

        val weightKgUsed = when (weightBasisToUse) {
            WeightBasis.TBW -> patient.weightKg
            WeightBasis.IBW -> patient.idealBodyWeightKg
            WeightBasis.ABW -> patient.adjustedBodyWeightKg
            WeightBasis.LBM -> patient.leanBodyMassKg
            WeightBasis.FIXED -> 1.0f
        }

        // 2. Adjust Min / Max rates for Geriatric patients
        val geriatricFactor = if (patient.isGeriatric && drug.geriatricDoseReductionPercent > 0f) {
            (100f - drug.geriatricDoseReductionPercent) / 100f
        } else {
            1.0f
        }

        val minRate = drug.standardDoseMinPerKg * geriatricFactor
        val maxRate = drug.standardDoseMaxPerKg * geriatricFactor

        // 3. Compute Total Doses & Volumes according to CalculationType
        var totalMinDose = 0f
        var totalMaxDose = 0f
        var isExceedingMaxLimit = false
        var warningText: String? = null
        val formulaLines = mutableListOf<String>()

        formulaLines.add("• Pacient: Věk = ${patient.ageYears} let | TBW = ${patient.weightKg.toInt()} kg | IBW = ${String.format(Locale.US, "%.1f", patient.idealBodyWeightKg)} kg | BMI = ${String.format(Locale.US, "%.1f", patient.bmi)} kg/m²")
        formulaLines.add("• Váhová báze: ${weightBasisToUse.label} = ${String.format(Locale.US, "%.1f", weightKgUsed)} kg")

        if (patient.isGeriatric && drug.geriatricDoseReductionPercent > 0f) {
            formulaLines.add("• Geriatrická úprava (≥65 let): Redukce dávky o ${drug.geriatricDoseReductionPercent.toInt()}% (Faktor = ${String.format(Locale.US, "%.2f", geriatricFactor)})")
        }

        val primaryConcentration = drug.concentrations.firstOrNull()?.concentrationMgMl ?: 1.0f
        val primaryConcLabel = drug.concentrations.firstOrNull()?.label ?: "Standardní koncentrace"

        var calculatedTotalText = ""

        when (drug.calculationType) {
            CalculationType.BOLUS_MG_KG -> {
                totalMinDose = weightKgUsed * minRate
                totalMaxDose = weightKgUsed * maxRate
                val mlMin = totalMinDose / primaryConcentration
                val mlMax = totalMaxDose / primaryConcentration

                formulaLines.add("• Vzorec bolus: Dávka (mg) = Hmota (${String.format(Locale.US, "%.1f", weightKgUsed)} kg) × Rychlost (${String.format(Locale.US, "%.2f", minRate)}–${String.format(Locale.US, "%.2f", maxRate)} mg/kg)")
                formulaLines.add("• Výpočet min: ${String.format(Locale.US, "%.1f", weightKgUsed)} kg × ${String.format(Locale.US, "%.2f", minRate)} mg/kg = ${String.format(Locale.US, "%.1f", totalMinDose)} mg (${String.format(Locale.US, "%.1f", mlMin)} ml $primaryConcLabel)")
                formulaLines.add("• Výpočet max: ${String.format(Locale.US, "%.1f", weightKgUsed)} kg × ${String.format(Locale.US, "%.2f", maxRate)} mg/kg = ${String.format(Locale.US, "%.1f", totalMaxDose)} mg (${String.format(Locale.US, "%.1f", mlMax)} ml $primaryConcLabel)")

                calculatedTotalText = "${String.format(Locale.US, "%.0f", totalMinDose)} – ${String.format(Locale.US, "%.0f", totalMaxDose)} mg (${String.format(Locale.US, "%.1f", mlMin)}–${String.format(Locale.US, "%.1f", mlMax)} ml $primaryConcLabel)"
            }

            CalculationType.BOLUS_MCG_KG -> {
                totalMinDose = weightKgUsed * minRate
                totalMaxDose = weightKgUsed * maxRate
                val mlMin = (totalMinDose / 1000f) / primaryConcentration
                val mlMax = (totalMaxDose / 1000f) / primaryConcentration

                formulaLines.add("• Vzorec bolus (µg): Dávka (µg) = Hmota (${String.format(Locale.US, "%.1f", weightKgUsed)} kg) × (${String.format(Locale.US, "%.1f", minRate)}–${String.format(Locale.US, "%.1f", maxRate)} µg/kg)")
                formulaLines.add("• Výpočet min: ${String.format(Locale.US, "%.1f", weightKgUsed)} kg × ${String.format(Locale.US, "%.1f", minRate)} µg/kg = ${String.format(Locale.US, "%.0f", totalMinDose)} µg (${String.format(Locale.US, "%.1f", mlMin)} ml $primaryConcLabel)")
                formulaLines.add("• Výpočet max: ${String.format(Locale.US, "%.1f", weightKgUsed)} kg × ${String.format(Locale.US, "%.1f", maxRate)} µg/kg = ${String.format(Locale.US, "%.0f", totalMaxDose)} µg (${String.format(Locale.US, "%.1f", mlMax)} ml $primaryConcLabel)")

                calculatedTotalText = "${String.format(Locale.US, "%.0f", totalMinDose)} – ${String.format(Locale.US, "%.0f", totalMaxDose)} µg (${String.format(Locale.US, "%.1f", mlMin)}–${String.format(Locale.US, "%.1f", mlMax)} ml $primaryConcLabel)"
            }

            CalculationType.BOLUS_FIXED_MG -> {
                var minFix = drug.fixedDoseMinMg ?: 4.0f
                var maxFix = drug.fixedDoseMaxMg ?: 8.0f

                // Cefazolin obese rule adjustment
                if (drug.id == "cefazolin" && patient.weightKg > 120f) {
                    minFix = 3000.0f
                    maxFix = 3000.0f
                    formulaLines.add("• Úprava dávky u obezity (>120 kg): Zvýšení profylaktické dávky Cefazolinu na 3000 mg i.v.")
                }

                totalMinDose = minFix
                totalMaxDose = maxFix
                val mlMin = minFix / primaryConcentration
                val mlMax = maxFix / primaryConcentration

                formulaLines.add("• Pevná dávka: ${String.format(Locale.US, "%.1f", minFix)}–${String.format(Locale.US, "%.1f", maxFix)} mg (Nezávislá na hmotnosti)")
                formulaLines.add("• Objem roztoku ($primaryConcLabel): ${String.format(Locale.US, "%.1f", mlMin)}–${String.format(Locale.US, "%.1f", mlMax)} ml")

                calculatedTotalText = if (minFix == maxFix) {
                    "${String.format(Locale.US, "%.0f", minFix)} mg (${String.format(Locale.US, "%.1f", mlMin)} ml $primaryConcLabel)"
                } else {
                    "${String.format(Locale.US, "%.1f", minFix)} – ${String.format(Locale.US, "%.1f", maxFix)} mg (${String.format(Locale.US, "%.1f", mlMin)}–${String.format(Locale.US, "%.1f", mlMax)} ml)"
                }
            }

            CalculationType.BOLUS_FIXED_MCG -> {
                val minFix = drug.fixedDoseMinMg ?: 50.0f
                val maxFix = drug.fixedDoseMaxMg ?: 100.0f
                totalMinDose = minFix
                totalMaxDose = maxFix
                val concMcgMl = primaryConcentration * 1000f
                val mlMin = minFix / concMcgMl
                val mlMax = maxFix / concMcgMl

                formulaLines.add("• Pevná dávka (µg): ${String.format(Locale.US, "%.0f", minFix)}–${String.format(Locale.US, "%.0f", maxFix)} µg")
                formulaLines.add("• Objem roztoku ($primaryConcLabel): ${String.format(Locale.US, "%.1f", mlMin)}–${String.format(Locale.US, "%.1f", mlMax)} ml")

                calculatedTotalText = "${String.format(Locale.US, "%.0f", minFix)} – ${String.format(Locale.US, "%.0f", maxFix)} µg (${String.format(Locale.US, "%.1f", mlMin)}–${String.format(Locale.US, "%.1f", mlMax)} ml)"
            }

            CalculationType.CONTINUOUS_MCG_KG_MIN -> {
                // Rate in µg/kg/min -> calculate µg/h and ml/h
                val mcgPerMinMin = weightKgUsed * minRate
                val mcgPerMinMax = weightKgUsed * maxRate
                val mcgPerHrMin = mcgPerMinMin * 60f
                val mcgPerHrMax = mcgPerMinMax * 60f

                // conc in mg/ml -> conc in µg/ml = conc * 1000
                val concMcgMl = primaryConcentration * 1000f
                val mlHrMin = mcgPerHrMin / concMcgMl
                val mlHrMax = mcgPerHrMax / concMcgMl

                formulaLines.add("• Vzorec infuze: Rychlost (µg/min) = Hmota (${String.format(Locale.US, "%.1f", weightKgUsed)} kg) × Rychlost (${String.format(Locale.US, "%.2f", minRate)}–${String.format(Locale.US, "%.2f", maxRate)} µg/kg/min)")
                formulaLines.add("• Rychlost podávání: ${String.format(Locale.US, "%.1f", mcgPerMinMin)}–${String.format(Locale.US, "%.1f", mcgPerMinMax)} µg/min (${String.format(Locale.US, "%.0f", mcgPerHrMin)}–${String.format(Locale.US, "%.0f", mcgPerHrMax)} µg/h)")
                formulaLines.add("• Přepočet na rychlost dávkovače ($primaryConcLabel): ${String.format(Locale.US, "%.1f", mlHrMin)}–${String.format(Locale.US, "%.1f", mlHrMax)} ml/h")

                calculatedTotalText = "${String.format(Locale.US, "%.2f", minRate)}–${String.format(Locale.US, "%.2f", maxRate)} µg/kg/min ➔ ${String.format(Locale.US, "%.1f", mlHrMin)} – ${String.format(Locale.US, "%.1f", mlHrMax)} ml/h"
                totalMaxDose = mcgPerHrMax / 1000f // convert to mg/h for ceiling comparison if needed
            }

            CalculationType.CONTINUOUS_MCG_KG_HR -> {
                val mcgPerHrMin = weightKgUsed * minRate
                val mcgPerHrMax = weightKgUsed * maxRate
                val concMcgMl = primaryConcentration * 1000f
                val mlHrMin = mcgPerHrMin / concMcgMl
                val mlHrMax = mcgPerHrMax / concMcgMl

                formulaLines.add("• Vzorec infuze: Rychlost (µg/h) = Hmota (${String.format(Locale.US, "%.1f", weightKgUsed)} kg) × Rychlost (${String.format(Locale.US, "%.2f", minRate)}–${String.format(Locale.US, "%.2f", maxRate)} µg/kg/h)")
                formulaLines.add("• Přepočet na rychlost dávkovače ($primaryConcLabel): ${String.format(Locale.US, "%.1f", mlHrMin)}–${String.format(Locale.US, "%.1f", mlHrMax)} ml/h")

                calculatedTotalText = "${String.format(Locale.US, "%.1f", minRate)}–${String.format(Locale.US, "%.1f", maxRate)} µg/kg/h ➔ ${String.format(Locale.US, "%.1f", mlHrMin)} – ${String.format(Locale.US, "%.1f", mlHrMax)} ml/h"
            }

            CalculationType.CONTINUOUS_MG_KG_HR -> {
                val mgPerHrMin = weightKgUsed * minRate
                val mgPerHrMax = weightKgUsed * maxRate
                val mlHrMin = mgPerHrMin / primaryConcentration
                val mlHrMax = mgPerHrMax / primaryConcentration

                formulaLines.add("• Vzorec infuze: Rychlost (mg/h) = Hmota (${String.format(Locale.US, "%.1f", weightKgUsed)} kg) × Rychlost (${String.format(Locale.US, "%.2f", minRate)}–${String.format(Locale.US, "%.2f", maxRate)} mg/kg/h)")
                formulaLines.add("• Rychlost infuze ($primaryConcLabel): ${String.format(Locale.US, "%.1f", mlHrMin)}–${String.format(Locale.US, "%.1f", mlHrMax)} ml/h")

                calculatedTotalText = "${String.format(Locale.US, "%.1f", minRate)}–${String.format(Locale.US, "%.1f", maxRate)} mg/kg/h ➔ ${String.format(Locale.US, "%.1f", mlHrMin)} – ${String.format(Locale.US, "%.1f", mlHrMax)} ml/h"
            }

            CalculationType.INHALATION_MAC_PERCENT -> {
                val macPercent = minRate
                formulaLines.add("• Inhalační úroveň: 1.0 MAC u dospělých ≈ ${String.format(Locale.US, "%.2f", macPercent)}% objemových")
                if (patient.isGeriatric) {
                    formulaLines.add("• Věkový přepočet MAC: Snížení potřeby anestetika u geriatrie o cca 20–25%. Věkově korigovaný MAC ≈ ${String.format(Locale.US, "%.2f", macPercent * 0.8f)}% vol.")
                }
                calculatedTotalText = "1.0 MAC = ${String.format(Locale.US, "%.1f", macPercent)}% vol. (Dávkování z odpařovače)"
            }

            CalculationType.LOCAL_ANESTHETIC_CONCENTRATION -> {
                val uncappedMgMin = weightKgUsed * minRate
                val uncappedMgMax = weightKgUsed * maxRate
                val absoluteMax = drug.maxAbsoluteDoseMg ?: 150f

                totalMinDose = uncappedMgMin.coerceAtMost(absoluteMax)
                totalMaxDose = uncappedMgMax.coerceAtMost(absoluteMax)

                formulaLines.add("• Výpočet podle hmotnosti (${String.format(Locale.US, "%.1f", weightKgUsed)} kg × ${String.format(Locale.US, "%.1f", minRate)}–${String.format(Locale.US, "%.1f", maxRate)} mg/kg) = ${String.format(Locale.US, "%.0f", uncappedMgMin)}–${String.format(Locale.US, "%.0f", uncappedMgMax)} mg")
                formulaLines.add("• Maximální absolutní strop ze zdroje: ${String.format(Locale.US, "%.0f", absoluteMax)} mg")

                val concOptions = drug.concentrations.joinToString(" | ") { conc ->
                    val mlMax = totalMaxDose / conc.concentrationMgMl
                    "${conc.label}: max ${String.format(Locale.US, "%.1f", mlMax)} ml"
                }
                formulaLines.add("• Přepočet na objem dle koncentrace roztoku: $concOptions")

                if (uncappedMgMax > absoluteMax) {
                    isExceedingMaxLimit = true
                    warningText = "⚠️ POZOR: Vypočtená teoretická dávka (${String.format(Locale.US, "%.0f", uncappedMgMax)} mg) přesahuje maximální bezpečnou hranici (${String.format(Locale.US, "%.0f", absoluteMax)} mg)! Dávka byla z bezpečnostních důvodů zastropována na ${String.format(Locale.US, "%.0f", absoluteMax)} mg."
                }

                calculatedTotalText = "MAX DÁVKA: ${String.format(Locale.US, "%.0f", totalMaxDose)} mg (Přepočet: $concOptions)"
            }
        }

        // 4. Max Absolute Limit Checking for other drugs
        if (drug.calculationType != CalculationType.LOCAL_ANESTHETIC_CONCENTRATION && drug.maxAbsoluteDoseMg != null) {
            val maxLimit = drug.maxAbsoluteDoseMg
            if (totalMaxDose > maxLimit) {
                isExceedingMaxLimit = true
                warningText = "⚠️ POZOR: Vypočtená dávka (${String.format(Locale.US, "%.1f", totalMaxDose)} mg) přesahuje maximální bezpečnou dávku dle SPC (${String.format(Locale.US, "%.1f", maxLimit)} mg)! Dávka byla zastropována."
                totalMaxDose = maxLimit
                calculatedTotalText += " [ZASTROPOVÁNO NA MAX ${String.format(Locale.US, "%.0f", maxLimit)} mg]"
            }
        }

        // 5. Append notices
        val notices = mutableListOf<String>()
        warningText?.let { notices.add(it) }
        drug.pediatricAdjustmentNotice?.let { if (patient.isPediatric) notices.add("Pediatrie: $it") }
        drug.renalAdjustmentNotice?.let { notices.add("Renální funkce: $it") }
        drug.hepaticAdjustmentNotice?.let { if (patient.isLiverImpaired) notices.add("Jaterní funkce: $it") }

        if (drug.contraindications.isNotEmpty()) {
            notices.add("Kontraindikace: ${drug.contraindications.joinToString(", ")}")
        }

        val combinedNotice = if (notices.isNotEmpty()) notices.joinToString("\n") else null

        val fullTradeNames = if (drug.tradeNamesCz.isNotEmpty()) " (${drug.tradeNamesCz.joinToString(", ")})" else ""

        return DrugDosage(
            drugName = "${drug.genericName}$fullTradeNames",
            category = drug.category.displayName,
            indication = indicationOverride.ifBlank { drug.indications.firstOrNull() ?: "Perioperačně" },
            weightBasis = weightBasisToUse.label,
            dosePerKgText = "${String.format(Locale.US, "%.2f", minRate)}–${String.format(Locale.US, "%.2f", maxRate)} ${drug.unitLabel}",
            calculatedTotalDoseText = calculatedTotalText,
            unit = drug.unitLabel,
            mathFormulaStepByStep = formulaLines.joinToString("\n"),
            physiologicalLimitNotice = combinedNotice,
            administrationRoute = drug.administrationRoute,
            onsetDurationNotice = drug.onsetAndDuration,
            referenceCitation = "${drug.spkSourceUrlOrName} (Ověřeno: ${drug.lastVerificationDate})"
        )
    }
}
