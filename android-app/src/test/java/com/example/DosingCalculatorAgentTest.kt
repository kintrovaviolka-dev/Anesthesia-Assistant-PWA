package com.example

import com.example.agents.DosingCalculatorAgent
import com.example.data.database.DrugRegistry
import com.example.data.model.DrugCategory
import com.example.data.model.PatientProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for DosingCalculatorAgent covering:
 * - Reference calculations with KNOWN correct values for all 10 anesthesia categories.
 * - Input validation for invalid/out-of-range parameters (0 kg, negative age, >350 kg).
 * - Maximum safe dose limit warnings and capping (e.g., Bupivacaine 150 mg ceiling).
 * - Obesity weight basis override (IBW vs TBW).
 */
class DosingCalculatorAgentTest {

    private val standardAdult = PatientProfile(
        ageYears = 40,
        isMale = true,
        heightCm = 175f,
        weightKg = 70f
    )

    // =========================================================================
    // 1. KNOWN REFERENCE CALCULATIONS FOR ALL 10 DRUG CATEGORIES
    // =========================================================================

    @Test
    fun testCategory1_IvAnesthetics_Propofol() {
        val patient = standardAdult.copy(weightKg = 80f) // 80 kg
        val results = DosingCalculatorAgent.calculateDosage("propofol", patient)

        assertTrue(results.isNotEmpty())
        val propofol = results.first { it.drugName.lowercase().contains("propofol") }

        // Expected: 1.5 - 2.5 mg/kg * 80 kg = 120 mg - 200 mg
        assertEquals("Nitrožilní anestetika k úvodu", propofol.category)
        assertTrue(propofol.calculatedTotalDoseText.contains("120"))
        assertTrue(propofol.calculatedTotalDoseText.contains("200"))
        assertTrue(propofol.mathFormulaStepByStep.contains("80"))
    }

    @Test
    fun testCategory2_InhalationAnesthetics_Sevoflurane() {
        val results = DosingCalculatorAgent.calculateDosage("sevofluran", standardAdult)

        assertTrue(results.isNotEmpty())
        val sevo = results.first { it.drugName.lowercase().contains("sevofluran") }

        assertEquals("Inhalační anestetika", sevo.category)
        assertTrue(sevo.calculatedTotalDoseText.contains("1.0 MAC"))
        assertTrue(sevo.calculatedTotalDoseText.contains("1.8"))
    }

    @Test
    fun testCategory3_Opioids_Fentanyl() {
        val patient = standardAdult.copy(weightKg = 70f)
        val results = DosingCalculatorAgent.calculateDosage("fentanyl", patient)

        assertTrue(results.isNotEmpty())
        val fentanyl = results.first { it.drugName.lowercase().contains("fentanyl") }

        // Expected: 1 - 3 µg/kg * 70 kg = 70 µg - 210 µg
        assertEquals("Opioidy (Opioidní analgetika)", fentanyl.category)
        assertTrue(fentanyl.calculatedTotalDoseText.contains("70"))
        assertTrue(fentanyl.calculatedTotalDoseText.contains("210"))
    }

    @Test
    fun testCategory4_MuscleRelaxants_Rocuronium() {
        val patient = standardAdult.copy(weightKg = 70f)
        val results = DosingCalculatorAgent.calculateDosage("rocuronium", patient)

        assertTrue(results.isNotEmpty())
        val rocuronium = results.first { it.drugName.lowercase().contains("rokuronium") }

        // Expected: 0.6 - 1.2 mg/kg * 70 kg = 42 mg - 84 mg
        assertEquals("Svalová relaxancia", rocuronium.category)
        assertTrue(rocuronium.calculatedTotalDoseText.contains("42"))
        assertTrue(rocuronium.calculatedTotalDoseText.contains("84"))
    }

    @Test
    fun testCategory5_ReversalAgents_Sugammadex() {
        val patient = standardAdult.copy(weightKg = 80f)
        val results = DosingCalculatorAgent.calculateDosage("sugammadex", patient)

        assertTrue(results.isNotEmpty())
        val sugammadex = results.first { it.drugName.lowercase().contains("sugammadex") }

        // Expected: 2.0 - 16.0 mg/kg * 80 kg = 160 mg - 1280 mg
        assertEquals("Reverzní a antagonizující látky", sugammadex.category)
        assertTrue(sugammadex.calculatedTotalDoseText.contains("160"))
    }

    @Test
    fun testCategory6_SedativesBenzos_Midazolam() {
        val patient = standardAdult.copy(weightKg = 80f)
        val results = DosingCalculatorAgent.calculateDosage("midazolam", patient)

        assertTrue(results.isNotEmpty())
        val midazolam = results.first { it.drugName.lowercase().contains("midazolam") }

        // Expected: 0.02 - 0.05 mg/kg * 80 kg = 1.6 mg - 4.0 mg
        assertEquals("Sedativa a benzodiazepiny", midazolam.category)
        assertTrue(midazolam.calculatedTotalDoseText.contains("1.6"))
        assertTrue(midazolam.calculatedTotalDoseText.contains("4.0"))
    }

    @Test
    fun testCategory7_LocalAnesthetics_Bupivacaine() {
        val patient = standardAdult.copy(weightKg = 60f)
        val results = DosingCalculatorAgent.calculateDosage("bupivakain", patient)

        assertTrue(results.isNotEmpty())
        val bupivacaine = results.first { it.drugName.lowercase().contains("bupivakain") }

        // Expected: 2.0 mg/kg * 60 kg = 120 mg (Below absolute max 150 mg)
        assertEquals("Lokální anestetika", bupivacaine.category)
        assertTrue(bupivacaine.calculatedTotalDoseText.contains("120"))
    }

    @Test
    fun testCategory8_Vasopressors_Noradrenaline() {
        val patient = standardAdult.copy(weightKg = 80f)
        val results = DosingCalculatorAgent.calculateDosage("noradrenalin", patient)

        assertTrue(results.isNotEmpty())
        val noradrenalin = results.first { it.drugName.lowercase().contains("noradrenalin") }

        assertEquals("Vazopresory a inotropika", noradrenalin.category)
        assertTrue(noradrenalin.calculatedTotalDoseText.contains("µg/kg/min"))
        assertTrue(noradrenalin.calculatedTotalDoseText.contains("ml/h"))
    }

    @Test
    fun testCategory9_Antiemetics_Ondansetron() {
        val results = DosingCalculatorAgent.calculateDosage("ondansetron", standardAdult)

        assertTrue(results.isNotEmpty())
        val ondansetron = results.first { it.drugName.lowercase().contains("ondansetron") }

        // Fixed adult dose = 4.0 mg - 8.0 mg
        assertEquals("Perioperační antiemetika", ondansetron.category)
        assertTrue(ondansetron.calculatedTotalDoseText.contains("4.0"))
    }

    @Test
    fun testCategory10_OtherPerioperative_TranexamicAcid() {
        val patient = standardAdult.copy(weightKg = 80f)
        val results = DosingCalculatorAgent.calculateDosage("tranexam", patient)

        assertTrue(results.isNotEmpty())
        val txa = results.first { it.drugName.lowercase().contains("tranexam") }

        // Expected: 10 - 15 mg/kg * 80 kg = 800 mg - 1000 mg (Max limit 1000 mg)
        assertEquals("Ostatní perioperační léky", txa.category)
        assertTrue(txa.calculatedTotalDoseText.contains("800"))
        assertTrue(txa.calculatedTotalDoseText.contains("1000"))
    }

    // =========================================================================
    // 2. INPUT VALIDATION TESTS (BORDERLINE / INVALID INPUTS)
    // =========================================================================

    @Test(expected = IllegalArgumentException::class)
    fun testInputValidation_ZeroWeight_ThrowsException() {
        val invalidPatient = standardAdult.copy(weightKg = 0f)
        DosingCalculatorAgent.validatePatientInputs(invalidPatient)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInputValidation_NegativeWeight_ThrowsException() {
        val invalidPatient = standardAdult.copy(weightKg = -15f)
        DosingCalculatorAgent.validatePatientInputs(invalidPatient)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInputValidation_ExcessiveWeight_ThrowsException() {
        val invalidPatient = standardAdult.copy(weightKg = 500f)
        DosingCalculatorAgent.validatePatientInputs(invalidPatient)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInputValidation_NegativeAge_ThrowsException() {
        val invalidPatient = standardAdult.copy(ageYears = -5)
        DosingCalculatorAgent.validatePatientInputs(invalidPatient)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInputValidation_ExcessiveAge_ThrowsException() {
        val invalidPatient = standardAdult.copy(ageYears = 150)
        DosingCalculatorAgent.validatePatientInputs(invalidPatient)
    }

    @Test
    fun testCalculateDosage_ZeroWeight_ReturnsValidationErrorItem() {
        val invalidPatient = standardAdult.copy(weightKg = 0f)
        val results = DosingCalculatorAgent.calculateDosage("propofol", invalidPatient)

        assertEquals(1, results.size)
        assertEquals("CHYBA VSTUPNÍCH DAT", results[0].category)
        assertTrue(results[0].mathFormulaStepByStep.contains("Vstupní validace selhala"))
    }

    // =========================================================================
    // 3. MAXIMUM SAFE DOSE WARNING & CAPPING TEST
    // =========================================================================

    @Test
    fun testMaximumDoseLimit_Bupivacaine_Over120kg_TriggersLoudWarningAndCapping() {
        val heavyPatient = standardAdult.copy(weightKg = 120f) // 120 kg * 2 mg/kg = 240 mg -> Exceeds 150 mg
        val results = DosingCalculatorAgent.calculateDosage("bupivakain", heavyPatient)

        val bupivacaine = results.first { it.drugName.lowercase().contains("bupivakain") }

        assertNotNull(bupivacaine.physiologicalLimitNotice)
        assertTrue(bupivacaine.physiologicalLimitNotice!!.contains("POZOR"))
        assertTrue(bupivacaine.physiologicalLimitNotice!!.contains("150 mg"))
        assertTrue(bupivacaine.calculatedTotalDoseText.contains("150"))
    }

    // =========================================================================
    // 4. OBESITY WEIGHT BASIS OVERRIDE TEST
    // =========================================================================

    @Test
    fun testObesityWeightBasisOverride_Rocuronium_UsesIBWForObesePatient() {
        val obesePatient = PatientProfile(
            ageYears = 45,
            isMale = true,
            heightCm = 175f,
            weightKg = 120f // BMI = 39.2 (Obese)
        )

        val results = DosingCalculatorAgent.calculateDosage("rocuronium", obesePatient)
        val rocuronium = results.first { it.drugName.lowercase().contains("rokuronium") }

        // Expected: Should use IBW (~70.6 kg) instead of 120 kg TBW
        assertTrue(rocuronium.weightBasis.contains("IBW"))
        assertTrue(rocuronium.mathFormulaStepByStep.contains("IBW"))
    }
}
