package com.example.data.model

data class PatientProfile(
    val ageYears: Int = 45,
    val isMale: Boolean = true,
    val heightCm: Float = 175f,
    val weightKg: Float = 80f,
    val creatinineClMlMin: Float = 90f,
    val isLiverImpaired: Boolean = false,
    val isEmergency: Boolean = false
) {
    // Ideal Body Weight (IBW) - Devine Formula
    val idealBodyWeightKg: Float
        get() {
            val base = if (isMale) 50.0f else 45.5f
            val inchesOver5Feet = ((heightCm / 2.54f) - 60f).coerceAtLeast(0f)
            return (base + (2.3f * inchesOver5Feet)).coerceAtLeast(30f)
        }

    // Adjusted Body Weight (ABW) for morbid obesity
    val adjustedBodyWeightKg: Float
        get() {
            val ibw = idealBodyWeightKg
            return if (weightKg > ibw) {
                ibw + 0.4f * (weightKg - ibw)
            } else {
                weightKg
            }
        }

    // BMI Calculation
    val bmi: Float
        get() {
            val heightM = heightCm / 100f
            return if (heightM > 0) weightKg / (heightM * heightM) else 0f
        }

    val isObese: Boolean
        get() = bmi >= 30f

    val isPediatric: Boolean
        get() = ageYears < 18

    val isGeriatric: Boolean
        get() = ageYears >= 65

    // Lean Body Mass (LBM) - James Formula
    val leanBodyMassKg: Float
        get() {
            val hM = heightCm / 100f
            if (hM <= 0) return weightKg
            val w = weightKg
            return if (isMale) {
                (1.10f * w) - (128f * (w / (heightCm)) * (w / (heightCm)))
            } else {
                (1.07f * w) - (148f * (w / (heightCm)) * (w / (heightCm)))
            }.coerceIn(20f, weightKg)
        }
}
