package com.example

import com.example.agents.TivaTciAgent
import com.example.data.model.PatientProfile
import com.example.data.model.TivaTargetParams
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for TivaTciAgent covering:
 * - Reference PK parameter calculations against published papers (Marsh 1991, Schnider 1998/1999, Minto 1997).
 * - Detection of patient parameters outside validated model scope (children < 16y, severe obesity BMI ≥ 35).
 * - Cp (Plasma) vs Ce (Effect-site) targeting mode switching and bolus ratio adjustments.
 * - Edge case inputs (extreme weights, extreme age).
 */
class TivaTciAgentTest {

    private val standardAdult = PatientProfile(
        ageYears = 40,
        isMale = true,
        heightCm = 175f,
        weightKg = 70f
    )

    // =========================================================================
    // 1. REFERENCE PK CALCULATIONS AGAINST PUBLISHED PAPERS
    // =========================================================================

    @Test
    fun testMarsh1991_Propofol_ReferenceParameters() {
        val params = TivaTargetParams(
            drugName = "Propofol",
            pkModelName = "Marsh",
            targetType = "Efektové místo (Ce)",
            targetConcentration = 3.0f,
            patientProfile = standardAdult.copy(weightKg = 70f)
        )

        val pk = TivaTciAgent.computePkParameters(params)

        // Marsh (1991) Published equations for 70 kg:
        // V1 = 0.228 * 70 = 15.96 L
        // V2 = 0.463 * 70 = 32.41 L
        // V3 = 2.893 * 70 = 202.51 L
        // k10 = 0.119 min⁻¹
        // ke0 = 0.26 min⁻¹
        assertEquals(15.96f, pk.v1, 0.05f)
        assertEquals(32.41f, pk.v2, 0.05f)
        assertEquals(202.51f, pk.v3, 0.1f)
        assertEquals(0.119f, pk.k10, 0.01f)
        assertEquals(0.26f, pk.ke0, 0.01f)
    }

    @Test
    fun testSchnider1998_Propofol_ReferenceParameters() {
        val params = TivaTargetParams(
            drugName = "Propofol",
            pkModelName = "Schnider",
            targetType = "Efektové místo (Ce)",
            targetConcentration = 3.5f,
            patientProfile = standardAdult.copy(ageYears = 40)
        )

        val pk = TivaTciAgent.computePkParameters(params)

        // Schnider (1998/1999) Published constants:
        // V1 = 4.27 L fixed
        // V2 = 18.9 - 0.391 * (40 - 53) = 18.9 + 5.083 = 23.983 L
        // V3 = 238 L fixed
        // ke0 = 0.456 min⁻¹ fixed
        assertEquals(4.27f, pk.v1, 0.01f)
        assertEquals(23.983f, pk.v2, 0.1f)
        assertEquals(238.0f, pk.v3, 0.1f)
        assertEquals(0.456f, pk.ke0, 0.01f)
    }

    @Test
    fun testMinto1997_Remifentanil_ReferenceParameters() {
        val params = TivaTargetParams(
            drugName = "Remifentanil",
            pkModelName = "Minto",
            targetType = "Efektové místo (Ce)",
            targetConcentration = 3.0f,
            patientProfile = standardAdult.copy(ageYears = 40)
        )

        val pk = TivaTciAgent.computePkParameters(params)

        // Minto (1997) Published constants at age 40:
        // V3 = 5.42 L fixed
        // ke0 at age 40 = 0.595 - 0.007 * (40 - 40) = 0.595 min⁻¹
        assertEquals(5.42f, pk.v3, 0.01f)
        assertEquals(0.595f, pk.ke0, 0.01f)
    }

    // =========================================================================
    // 2. VALIDATION OF PATIENT SCOPE & WARNING DETECTION
    // =========================================================================

    @Test
    fun testValidation_PediatricPatient_TriggersOutsideValidationWarning() {
        val childPatient = standardAdult.copy(ageYears = 8, weightKg = 25f, heightCm = 125f)
        val params = TivaTargetParams(
            drugName = "Propofol",
            pkModelName = "Schnider",
            targetConcentration = 3.0f,
            patientProfile = childPatient
        )

        val result = TivaTciAgent.calculateTivaTci(params)

        assertTrue(result.isOutsideValidation)
        assertNotNull(result.validationWarning)
        assertTrue(result.validationWarning!!.contains("16 let") || result.validationWarning!!.contains("dětskou"))
    }

    @Test
    fun testValidation_SevereObesity_TriggersOutsideValidationWarning() {
        val obesePatient = standardAdult.copy(heightCm = 170f, weightKg = 125f) // BMI = 43.2 kg/m²
        val params = TivaTargetParams(
            drugName = "Propofol",
            pkModelName = "Marsh",
            targetConcentration = 3.5f,
            patientProfile = obesePatient
        )

        val result = TivaTciAgent.calculateTivaTci(params)

        assertTrue(result.isOutsideValidation)
        assertNotNull(result.validationWarning)
        assertTrue(result.validationWarning!!.contains("BMI") || result.validationWarning!!.contains("obézní"))
    }

    @Test
    fun testValidation_NormalAdult_NoWarning() {
        val params = TivaTargetParams(
            drugName = "Propofol",
            pkModelName = "Schnider",
            targetConcentration = 3.5f,
            patientProfile = standardAdult
        )

        val result = TivaTciAgent.calculateTivaTci(params)

        assertTrue(!result.isOutsideValidation)
    }

    // =========================================================================
    // 3. TARGETING MODE SWITCHING (Cp vs Ce)
    // =========================================================================

    @Test
    fun testTargetingMode_CeRequiresHigherInductionBolusThanCp() {
        val cpParams = TivaTargetParams(
            drugName = "Propofol",
            pkModelName = "Schnider",
            targetType = "Plazma (Cp)",
            targetConcentration = 3.5f,
            patientProfile = standardAdult
        )

        val ceParams = cpParams.copy(targetType = "Efektové místo (Ce)")

        val cpResult = TivaTciAgent.calculateTivaTci(cpParams)
        val ceResult = TivaTciAgent.calculateTivaTci(ceParams)

        // Ce targeting requires higher loading bolus due to effect-site equilibrium lag
        assertTrue(ceResult.inductionBolusMg > cpResult.inductionBolusMg)
    }

    // =========================================================================
    // 4. EDGE CASE INPUTS
    // =========================================================================

    @Test
    fun testEdgeInputs_ExtremeElderly_ComputesWithoutCrashing() {
        val elderlyPatient = standardAdult.copy(ageYears = 95, weightKg = 50f)
        val params = TivaTargetParams(
            drugName = "Remifentanil",
            pkModelName = "Minto",
            targetConcentration = 2.0f,
            patientProfile = elderlyPatient
        )

        val result = TivaTciAgent.calculateTivaTci(params)

        assertTrue(result.isOutsideValidation)
        assertTrue(result.inductionBolusMg > 0f)
        assertTrue(result.maintenanceSchedule.isNotEmpty())
    }
}
