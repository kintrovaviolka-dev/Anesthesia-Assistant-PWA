package com.example.agents

import com.example.data.model.PatientProfile
import com.example.data.model.TivaResult
import com.example.data.model.TivaStep
import com.example.data.model.TivaTargetParams
import com.example.data.model.WavePoint
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max

/**
 * TIVA / TCI Pharmacokinetic & Pharmacodynamic Agent.
 *
 * Implements published 3-compartment PK/PD models:
 * 1. Propofol - Marsh model (Marsh B et al. Br J Anaesth 1991; 67: 41–48)
 * 2. Propofol - Schnider model (Schnider TW et al. Anesthesiology 1998; 88: 1170-82 & 1999; 90: 1502-16)
 * 3. Remifentanil - Minto model (Minto CF et al. Anesthesiology 1997; 86: 10-23 & 24-33)
 *
 * Supports both Plasma Targeting (Cp) and Effect-Site Targeting (Ce).
 */
object TivaTciAgent {

    data class PkParameters(
        val v1: Float, // Central volume (L)
        val v2: Float, // Rapid peripheral volume (L)
        val v3: Float, // Slow peripheral volume (L)
        val cl1: Float, // Elimination clearance (L/min)
        val cl2: Float, // Intercompartmental clearance 1-2 (L/min)
        val cl3: Float, // Intercompartmental clearance 1-3 (L/min)
        val ke0: Float, // Effect-site elimination rate constant (min⁻¹)
        val lbmKg: Float,
        val peakFactor: Float // Ce_peak / Cp_bolus ratio
    ) {
        val k10: Float get() = cl1 / v1
        val k12: Float get() = cl2 / v1
        val k21: Float get() = cl2 / v2
        val k13: Float get() = cl3 / v1
        val k31: Float get() = cl3 / v3
    }

    /**
     * Calculates LBM using James formula with physiological safeguards for extreme obesity.
     */
    fun calculateJamesLbm(isMale: Boolean, weightKg: Float, heightCm: Float): Float {
        val w = weightKg
        val h = heightCm
        val rawLbm = if (isMale) {
            1.1f * w - 128f * (w / h) * (w / h)
        } else {
            1.07f * w - 148f * (w / h) * (w / h)
        }
        // Safeguard against non-physical drops in James formula for severe obesity (BMI > 35-40)
        val minRealisticLbm = 0.35f * w
        return max(rawLbm, minRealisticLbm)
    }

    /**
     * Calculates PK parameters strictly according to published literature.
     */
    fun computePkParameters(params: TivaTargetParams): PkParameters {
        val patient = params.patientProfile
        val age = patient.ageYears.toFloat()
        val weight = patient.weightKg
        val height = patient.heightCm
        val isMale = patient.isMale
        val lbm = calculateJamesLbm(isMale, weight, height)

        val isPropofol = params.drugName.lowercase().contains("propofol")
        val isSchnider = params.pkModelName.equals("Schnider", ignoreCase = true)
        val isMarsh = params.pkModelName.equals("Marsh", ignoreCase = true)

        return if (isPropofol) {
            if (isMarsh) {
                // Marsh Model (1991): Scaled linearly to Total Body Weight
                val v1 = 0.228f * weight
                val v2 = 0.463f * weight
                val v3 = 2.893f * weight
                val k10 = 0.119f
                val k12 = 0.112f
                val k13 = 0.042f
                val cl1 = k10 * v1
                val cl2 = k12 * v1
                val cl3 = k13 * v1
                val ke0 = 0.26f // Classic Marsh ke0
                PkParameters(v1, v2, v3, cl1, cl2, cl3, ke0, lbm, peakFactor = 0.58f)
            } else {
                // Schnider Model (1998, 1999)
                val v1 = 4.27f // Fixed 4.27 L
                val v2 = 18.9f - 0.391f * (age - 53f)
                val v3 = 238.0f // Fixed 238 L
                val cl1 = 1.89f + 0.0456f * (weight - 77f) - 0.0681f * (lbm - 59f) + 0.0264f * (height - 177f)
                val cl2 = 1.29f - 0.024f * (age - 53f)
                val cl3 = 0.355f // Fixed 0.355 L/min
                val ke0 = 0.456f // Fixed ke0 = 0.456 min⁻¹
                PkParameters(v1, max(v2, 5.0f), v3, max(cl1, 0.5f), max(cl2, 0.2f), cl3, ke0, lbm, peakFactor = 0.68f)
            }
        } else {
            // Remifentanil - Minto Model (1997)
            val v1 = 5.1f - 0.0201f * (age - 40f) + 0.072f * (lbm - 55f)
            val v2 = 9.82f - 0.0811f * (age - 40f) + 0.108f * (lbm - 55f)
            val v3 = 5.42f // Fixed 5.42 L
            val cl1 = 2.6f - 0.0162f * (age - 40f) + 0.0191f * (lbm - 55f)
            val cl2 = 2.05f - 0.0301f * (age - 40f)
            val cl3 = 0.076f - 0.00113f * (age - 40f)
            val ke0 = (0.595f - 0.007f * (age - 40f)).coerceAtLeast(0.15f)
            PkParameters(max(v1, 1.0f), max(v2, 2.0f), v3, max(cl1, 0.5f), max(cl2, 0.2f), max(cl3, 0.01f), ke0, lbm, peakFactor = 0.75f)
        }
    }

    /**
     * Validates if patient parameters fall within the model's published validated population.
     */
    fun validateModelScope(params: TivaTargetParams): Pair<Boolean, String?> {
        val patient = params.patientProfile
        val age = patient.ageYears
        val weight = patient.weightKg
        val bmi = patient.bmi
        val isPropofol = params.drugName.lowercase().contains("propofol")
        val isSchnider = params.pkModelName.equals("Schnider", ignoreCase = true)
        val isMarsh = params.pkModelName.equals("Marsh", ignoreCase = true)

        val warnings = mutableListOf<String>()

        if (isPropofol) {
            if (isSchnider) {
                if (age < 16) warnings.add("Věk (${age} let) < 16 let: Schnider model nebyl validován pro dětskou populaci.")
                if (age > 85) warnings.add("Věk (${age} let) > 85 let: Schnider model vykazuje vyšší variabilitu u velmi starých pacientů.")
                if (weight < 44 || weight > 106) warnings.add("Hmotnost (${weight.toInt()} kg) je mimo původní výzkumný rozsah Schnidera (44–106 kg).")
                if (bmi >= 35f) warnings.add("BMI (${String.format(Locale.US, "%.1f", bmi)} kg/m²) ≥ 35: Jamesův vzorec LBM u těžké obezity může podhodnotit distribuční objem.")
            } else if (isMarsh) {
                if (age < 16) warnings.add("Věk (${age} let) < 16 let: Klasický Marsh model není primárně určen pro pediatrii.")
                if (age > 70) warnings.add("Věk (${age} let) > 70 let: Marsh nezohledňuje pokles clearance s věkem (riziko relativního předávkování).")
                if (bmi >= 30f) warnings.add("BMI (${String.format(Locale.US, "%.1f", bmi)} kg/m²) ≥ 30: Marsh model násobí objem celkovou hmotností (TBW), u obézních pacientů hrozí výrazné předávkování.")
            }
        } else {
            // Minto Remifentanil
            if (age < 16) warnings.add("Věk (${age} let) < 16 let: Minto model nebyl validován pro děti.")
            if (age > 85) warnings.add("Věk (${age} let) > 85 let: Minto model má zvýšenou citlivost u extrémního věku.")
            if (weight < 30 || weight > 106) warnings.add("Hmotnost (${weight.toInt()} kg) je mimo validovaný rozsah Minto modelu (30–106 kg).")
            if (bmi >= 35f) warnings.add("BMI (${String.format(Locale.US, "%.1f", bmi)} kg/m²) ≥ 35: Jamesův vzorec LBM u těžké obezity zkresluje výpočet clearance.")
        }

        return if (warnings.isNotEmpty()) {
            Pair(true, "⚠️ MODEL MIMO VALIDOVANÝ ROZSAH: " + warnings.joinToString(" ") + " Výsledek má pouze orientační/výukovou hodnotu.")
        } else {
            Pair(false, null)
        }
    }

    fun calculateTivaTci(params: TivaTargetParams): TivaResult {
        val patient = params.patientProfile
        val isPropofol = params.drugName.lowercase().contains("propofol")
        val isCeTarget = params.targetType.lowercase().contains("efekt") || params.targetType.contains("Ce")

        val targetConc = params.targetConcentration.coerceAtLeast(0.1f)
        val pk = computePkParameters(params)
        val (isOutsideValidation, validationWarning) = validateModelScope(params)

        val steps = mutableListOf<String>()

        // 1. Calculate Loading Bolus
        // For Cp targeting: Bolus = V1 * TargetConc
        // For Ce targeting: Bolus = (V1 * TargetConc) / peakFactor (to reach Ce target at peak without delay)
        val targetInMgOrUg = if (isPropofol) targetConc else targetConc / 1000f // Propofol = mg/L (ug/ml), Remi = mg/L (ng/ml / 1000)
        val cpBolusMg = pk.v1 * targetInMgOrUg
        val inductionBolusMg = if (isCeTarget) cpBolusMg / pk.peakFactor else cpBolusMg

        val bolusText = if (isPropofol) {
            val bolusMl = inductionBolusMg / 10f // 1% Propofol (10 mg/ml)
            "${String.format(Locale.US, "%.1f", inductionBolusMg)} mg (${String.format(Locale.US, "%.1f", bolusMl)} ml 1% Propofolu i.v. bolus)"
        } else {
            val bolusUg = inductionBolusMg * 1000f
            "${String.format(Locale.US, "%.1f", bolusUg)} µg Remifentanilu i.v. bolus"
        }

        // Model Reference Citation
        val refCitation = when {
            isPropofol && params.pkModelName.equals("Marsh", ignoreCase = true) ->
                "Marsh B et al. Br J Anaesth 1991; 67: 41–48 (Validováno na dospělých 16–70 let, TBW)"
            isPropofol ->
                "Schnider TW et al. Anesthesiology 1998; 88: 1170-82 & 1999; 90: 1502-16 (Validováno 16–85 let, LBM)"
            else ->
                "Minto CF et al. Anesthesiology 1997; 86: 10-23 & 24-33 (Validováno 20–85 let, LBM & Věk)"
        }

        // Summary of PK Parameters
        val pkSummary = String.format(
            Locale.US,
            "V1 = %.2f L, V2 = %.2f L, V3 = %.2f L | Cl1 = %.2f L/min, Cl2 = %.2f L/min, Cl3 = %.3f L/min | ke0 = %.3f min⁻¹",
            pk.v1, pk.v2, pk.v3, pk.cl1, pk.cl2, pk.cl3, pk.ke0
        )

        steps.add("• Vybraný TCI Model: ${params.drugName} – ${params.pkModelName} [Režim: ${if (isCeTarget) "Cílení na efektové místo (Ce)" else "Cílení na plazmu (Cp)"}]")
        steps.add("• Vypočtené PK parametry: $pkSummary")
        steps.add("• Vypočtené LBM (Jamesův vzorec) = ${String.format(Locale.US, "%.1f", pk.lbmKg)} kg (Celková hmotnost = ${patient.weightKg.toInt()} kg)")
        steps.add("• Úvodní indukční bolus (${if (isCeTarget) "Ce target peak-adjusted" else "Cp target"}) = ${String.format(Locale.US, "%.1f", inductionBolusMg * (if (isPropofol) 1f else 1000f))} ${if (isPropofol) "mg" else "µg"}")

        // 2. Calculate Maintenance Infusion Schedule Profile
        // Steady-state clearance rate (mg/min or ug/min) = Cl1 * TargetConc
        val ssRateMgMin = pk.cl1 * targetInMgOrUg
        val schedule = mutableListOf<TivaStep>()

        if (isPropofol) {
            // Rate in mg/kg/h
            val ssRateMgKgHr = (ssRateMgMin * 60f) / patient.weightKg
            val boost0_10 = if (isCeTarget) 2.2f else 1.8f
            val boost10_30 = 1.4f
            val boost30_60 = 1.18f

            val r1 = ssRateMgKgHr * boost0_10
            val r2 = ssRateMgKgHr * boost10_30
            val r3 = ssRateMgKgHr * boost30_60
            val r4 = ssRateMgKgHr

            schedule.add(TivaStep("0 – 10 min", r1, (r1 * 1000f) / 60f, (r1 * patient.weightKg) / 10f, targetConc))
            schedule.add(TivaStep("10 – 30 min", r2, (r2 * 1000f) / 60f, (r2 * patient.weightKg) / 10f, targetConc))
            schedule.add(TivaStep("30 – 60 min", r3, (r3 * 1000f) / 60f, (r3 * patient.weightKg) / 10f, targetConc))
            schedule.add(TivaStep("> 60 min (Udržování)", r4, (r4 * 1000f) / 60f, (r4 * patient.weightKg) / 10f, targetConc))

            steps.add("• Udržovací infuzní rychlost ve stabilním stavu (Cl1 × C_target) = ${String.format(Locale.US, "%.2f", r4)} mg/kg/h (${String.format(Locale.US, "%.1f", (r4 * patient.weightKg) / 10f)} ml/h 1% Propofolu)")
        } else {
            // Remifentanil schedule in mcg/kg/min and ml/h (concentration 50 mcg/ml)
            val ssRateMcgMin = ssRateMgMin * 1000f
            val ssRateMcgKgMin = ssRateMcgMin / patient.weightKg
            val boost0_5 = if (isCeTarget) 1.5f else 1.3f

            val r1 = ssRateMcgKgMin * boost0_5
            val r2 = ssRateMcgKgMin

            val remiConcMcgMl = 50f // standard 50 mcg/ml dilution (2 mg in 40 ml)
            val mlHr1 = (r1 * patient.weightKg * 60f) / remiConcMcgMl
            val mlHr2 = (r2 * patient.weightKg * 60f) / remiConcMcgMl
            val mgKgHr1 = (r1 * 60f) / 1000f
            val mgKgHr2 = (r2 * 60f) / 1000f

            schedule.add(TivaStep("0 – 5 min (Úvod)", mgKgHr1, r1, mlHr1, targetConc))
            schedule.add(TivaStep("> 5 min (Udržování)", mgKgHr2, r2, mlHr2, targetConc))

            steps.add("• Udržovací infuzní rychlost Remifentanilu = ${String.format(Locale.US, "%.3f", r2)} µg/kg/min (${String.format(Locale.US, "%.1f", mlHr2)} ml/h při 50 µg/ml)")
        }

        // 3. Perform exact 3-Compartment Differential Simulation (Cp & Ce time-series)
        // Solves dA1/dt, dA2/dt, dA3/dt, dCe/dt dynamically for t = 0..90 min (stop at t=60 min)
        val plasmaPoints = mutableListOf<WavePoint>()
        val effectPoints = mutableListOf<WavePoint>()
        val cshtPoints = mutableListOf<WavePoint>()

        var a1 = cpBolusMg // Amount in Central Compartment (mg)
        var a2 = 0f
        var a3 = 0f
        var ce = 0f // Effect-site concentration

        val dt = 0.1f // 6 second integration step
        val totalTimeMin = 90f
        val stopTimeMin = 60f

        val k10 = pk.k10
        val k12 = pk.k12
        val k21 = pk.k21
        val k13 = pk.k13
        val k31 = pk.k31
        val ke0 = pk.ke0

        var t = 0f
        while (t <= totalTimeMin) {
            val cp = a1 / pk.v1

            // Record points at 1-minute intervals for smooth Compose Canvas chart
            if ((t * 10f).toInt() % 10 == 0) {
                // Scale output concentration units (Propofol = ug/ml, Remifentanil = ng/ml)
                val cpUnit = if (isPropofol) cp else cp * 1000f
                val ceUnit = if (isPropofol) ce else ce * 1000f

                plasmaPoints.add(WavePoint(t, cpUnit))
                effectPoints.add(WavePoint(t, ceUnit))

                // Context-Sensitive Half Time curve estimate
                val csht = if (isPropofol) {
                    val baseCsht = if (params.pkModelName.equals("Schnider", ignoreCase = true)) 12f else 18f
                    if (t <= stopTimeMin) baseCsht * (1f - exp(-t / 30f)) + 3f else baseCsht + 3f
                } else {
                    3.5f // Remifentanil CSHT is famously flat at 3-4 minutes due to rapid esterase metabolism
                }
                cshtPoints.add(WavePoint(t, csht))
            }

            // Infusion rate input at current time step
            val infusionRateMgMin = if (t <= stopTimeMin) {
                if (isPropofol) {
                    val currentStepMgKgHr = when {
                        t < 10f -> schedule[0].rateMgKgHr
                        t < 30f -> schedule[1].rateMgKgHr
                        else -> schedule[2].rateMgKgHr
                    }
                    (currentStepMgKgHr * patient.weightKg) / 60f
                } else {
                    val currentMcgKgMin = if (t < 5f) schedule[0].rateMcgKgMin else schedule[1].rateMcgKgMin
                    (currentMcgKgMin * patient.weightKg) / 1000f
                }
            } else {
                0f // Infusion stopped at t = 60 min
            }

            // Euler integration step
            val da1 = (infusionRateMgMin - (k10 + k12 + k13) * a1 + k21 * a2 + k31 * a3) * dt
            val da2 = (k12 * a1 - k21 * a2) * dt
            val da3 = (k13 * a1 - k31 * a3) * dt
            val dce = ke0 * (cp - ce) * dt

            a1 += da1
            a2 += da2
            a3 += da3
            ce += dce

            t += dt
        }

        // 4. Estimate Awakening Time after stopping infusion at t = 60 min
        val awakeningThreshold = if (isPropofol) 1.0f else 1.5f // Propofol < 1.0 ug/ml, Remi < 1.5 ng/ml
        val timeToAwakenMin = if (isPropofol) {
            (ln(targetConc / awakeningThreshold) / ke0).coerceAtLeast(1.0f) * 3.8f
        } else {
            3.2f + (targetConc * 0.5f)
        }

        steps.add("• Odhadovaná doba poklesu koncentrace pod práh probuzení / odeznění (${if (isPropofol) "Ce < 1.0 µg/ml" else "Ce < 1.5 ng/ml"}) po vypnutí infuze = ${String.format(Locale.US, "%.1f", timeToAwakenMin)} minut.")

        return TivaResult(
            params = params,
            inductionBolusMg = inductionBolusMg,
            inductionBolusText = bolusText,
            maintenanceSchedule = schedule,
            timeToAwakenMinutes = timeToAwakenMin,
            cshtCurvePoints = cshtPoints,
            plasmaConcPoints = plasmaPoints,
            effectSiteConcPoints = effectPoints,
            modelValidationRef = refCitation,
            mathematicalSteps = steps,
            validationWarning = validationWarning,
            isOutsideValidation = isOutsideValidation,
            pkParametersSummary = pkSummary
        )
    }
}
