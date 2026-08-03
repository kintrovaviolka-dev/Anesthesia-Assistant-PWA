import { PatientProfile } from "../data/models/PatientProfile";
import { DrugDefinition, WeightBasis, CalculationType } from "../data/models/DrugDefinition";
import { findDrugsByQuery, allDrugs } from "../data/database/DrugRegistry";

export interface DrugDosage {
  drugName: string;
  category: string;
  indication: string;
  weightBasis: string;
  dosePerKgText: string;
  calculatedTotalDoseText: string;
  unit: string;
  mathFormulaStepByStep: string;
  physiologicalLimitNotice: string | null;
  administrationRoute: string;
  onsetDurationNotice: string | null;
  referenceCitation: string;
}

export class DosingCalculatorAgent {
  public static validatePatientInputs(patient: PatientProfile) {
    if (patient.weightKg <= 0 || patient.weightKg > 350) {
      throw new Error(`Hmotnost pacienta (${patient.weightKg} kg) je mimo fyziologický rozsah (1 až 350 kg).`);
    }
    if (patient.ageYears < 0 || patient.ageYears > 120) {
      throw new Error(`Věk pacienta (${patient.ageYears} let) je mimo platný rozsah (0 až 120 let).`);
    }
    if (patient.heightCm < 30 || patient.heightCm > 250) {
      throw new Error(`Výška pacienta (${patient.heightCm} cm) je mimo platný rozsah (30 až 250 cm).`);
    }
  }

  public static calculateDosage(
    drugNameQuery: string,
    patient: PatientProfile,
    indication: string = "Perioperační podání"
  ): DrugDosage[] {
    try {
      this.validatePatientInputs(patient);
    } catch (e: any) {
      return [
        {
          drugName: "ODMÍTNUTÍ VSTUPU",
          category: "CHYBA VSTUPNÍCH DAT",
          indication: "Nevolitelné parametrizování",
          weightBasis: "Chyba",
          dosePerKgText: "N/A",
          calculatedTotalDoseText: "VÝPOČET ZAMÍTNUT",
          unit: "-",
          mathFormulaStepByStep: `Vstupní validace selhala: ${e.message}`,
          physiologicalLimitNotice: e.message,
          administrationRoute: "Chyba",
          onsetDurationNotice: null,
          referenceCitation: "Validation Guardrail System 2026"
        }
      ];
    }

    const matchingDefinitions = findDrugsByQuery(drugNameQuery);
    const drugsToProcess = matchingDefinitions.length > 0 ? matchingDefinitions : allDrugs;

    return drugsToProcess.map((drug) => this.computeSingleDrugDosage(drug, patient, indication));
  }

  private static computeSingleDrugDosage(
    drug: DrugDefinition,
    patient: PatientProfile,
    indicationOverride: string
  ): DrugDosage {
    // 1. Determine Weight Basis & Value
    const weightBasisToUse =
      patient.isObese && drug.obesityWeightBasisOverride
        ? drug.obesityWeightBasisOverride
        : drug.defaultWeightBasis;

    let weightKgUsed = 1.0;
    switch (weightBasisToUse) {
      case WeightBasis.TBW:
        weightKgUsed = patient.weightKg;
        break;
      case WeightBasis.IBW:
        weightKgUsed = patient.idealBodyWeightKg;
        break;
      case WeightBasis.ABW:
        weightKgUsed = patient.adjustedBodyWeightKg;
        break;
      case WeightBasis.LBM:
        weightKgUsed = patient.leanBodyMassKg;
        break;
      case WeightBasis.FIXED:
        weightKgUsed = 1.0;
        break;
    }

    // 2. Adjust Min / Max rates for Geriatric patients
    const geriatricFactor =
      patient.isGeriatric && drug.geriatricDoseReductionPercent > 0
        ? (100.0 - drug.geriatricDoseReductionPercent) / 100.0
        : 1.0;

    const minRate = drug.standardDoseMinPerKg * geriatricFactor;
    const maxRate = drug.standardDoseMaxPerKg * geriatricFactor;

    // 3. Compute Total Doses & Volumes according to CalculationType
    let totalMinDose = 0;
    let totalMaxDose = 0;
    let isExceedingMaxLimit = false;
    let warningText: string | null = null;
    const formulaLines: string[] = [];

    formulaLines.push(
      `• Pacient: Věk = ${patient.ageYears} let | TBW = ${Math.round(
        patient.weightKg
      )} kg | IBW = ${patient.idealBodyWeightKg.toFixed(1)} kg | BMI = ${patient.bmi.toFixed(
        1
      )} kg/m²`
    );
    formulaLines.push(
      `• Váhová báze: ${weightBasisToUse} = ${weightKgUsed.toFixed(1)} kg`
    );

    if (patient.isGeriatric && drug.geriatricDoseReductionPercent > 0) {
      formulaLines.push(
        `• Geriatrická úprava (≥65 let): Redukce dávky o ${Math.round(
          drug.geriatricDoseReductionPercent
        )}% (Faktor = ${geriatricFactor.toFixed(2)})`
      );
    }

    const primaryConcentration = drug.concentrations[0]?.concentrationMgMl ?? 1.0;
    const primaryConcLabel = drug.concentrations[0]?.label ?? "Standardní koncentrace";

    let calculatedTotalText = "";

    switch (drug.calculationType) {
      case CalculationType.BOLUS_MG_KG: {
        totalMinDose = weightKgUsed * minRate;
        totalMaxDose = weightKgUsed * maxRate;
        const mlMin = totalMinDose / primaryConcentration;
        const mlMax = totalMaxDose / primaryConcentration;

        formulaLines.push(
          `• Vzorec bolus: Dávka (mg) = Hmota (${weightKgUsed.toFixed(
            1
          )} kg) × Rychlost (${minRate.toFixed(2)}–${maxRate.toFixed(2)} mg/kg)`
        );
        formulaLines.push(
          `• Výpočet min: ${weightKgUsed.toFixed(1)} kg × ${minRate.toFixed(
            2
          )} mg/kg = ${totalMinDose.toFixed(1)} mg (${mlMin.toFixed(1)} ml ${primaryConcLabel})`
        );
        formulaLines.push(
          `• Výpočet max: ${weightKgUsed.toFixed(1)} kg × ${maxRate.toFixed(
            2
          )} mg/kg = ${totalMaxDose.toFixed(1)} mg (${mlMax.toFixed(1)} ml ${primaryConcLabel})`
        );

        calculatedTotalText = `${totalMinDose.toFixed(0)} – ${totalMaxDose.toFixed(
          0
        )} mg (${mlMin.toFixed(1)}–${mlMax.toFixed(1)} ml ${primaryConcLabel})`;
        break;
      }

      case CalculationType.BOLUS_MCG_KG: {
        totalMinDose = weightKgUsed * minRate;
        totalMaxDose = weightKgUsed * maxRate;
        const mlMin = totalMinDose / 1000.0 / primaryConcentration;
        const mlMax = totalMaxDose / 1000.0 / primaryConcentration;

        formulaLines.push(
          `• Vzorec bolus (µg): Dávka (µg) = Hmota (${weightKgUsed.toFixed(
            1
          )} kg) × (${minRate.toFixed(1)}–${maxRate.toFixed(1)} µg/kg)`
        );
        formulaLines.push(
          `• Výpočet min: ${weightKgUsed.toFixed(1)} kg × ${minRate.toFixed(
            1
          )} µg/kg = ${totalMinDose.toFixed(0)} µg (${mlMin.toFixed(1)} ml ${primaryConcLabel})`
        );
        formulaLines.push(
          `• Výpočet max: ${weightKgUsed.toFixed(1)} kg × ${maxRate.toFixed(
            1
          )} µg/kg = ${totalMaxDose.toFixed(0)} µg (${mlMax.toFixed(1)} ml ${primaryConcLabel})`
        );

        calculatedTotalText = `${totalMinDose.toFixed(0)} – ${totalMaxDose.toFixed(
          0
        )} µg (${mlMin.toFixed(1)}–${mlMax.toFixed(1)} ml ${primaryConcLabel})`;
        break;
      }

      case CalculationType.BOLUS_FIXED_MG: {
        let minFix = drug.fixedDoseMinMg ?? 4.0;
        let maxFix = drug.fixedDoseMaxMg ?? 8.0;

        // Cefazolin obese rule adjustment
        if (drug.id === "cefazolin" && patient.weightKg > 120.0) {
          minFix = 3000.0;
          maxFix = 3000.0;
          formulaLines.push("• Úprava dávky u obezity (>120 kg): Zvýšení profylaktické dávky Cefazolinu na 3000 mg i.v.");
        }

        totalMinDose = minFix;
        totalMaxDose = maxFix;
        const mlMin = minFix / primaryConcentration;
        const mlMax = maxFix / primaryConcentration;

        formulaLines.push(
          `• Pevná dávka: ${minFix.toFixed(1)}–${maxFix.toFixed(1)} mg (Nezávislá na hmotnosti)`
        );
        formulaLines.push(
          `• Objem roztoku (${primaryConcLabel}): ${mlMin.toFixed(1)}–${mlMax.toFixed(1)} ml`
        );

        if (minFix === maxFix) {
          calculatedTotalText = `${minFix.toFixed(0)} mg (${mlMin.toFixed(
            1
          )} ml ${primaryConcLabel})`;
        } else {
          calculatedTotalText = `${minFix.toFixed(1)} – ${maxFix.toFixed(
            1
          )} mg (${mlMin.toFixed(1)}–${mlMax.toFixed(1)} ml)`;
        }
        break;
      }

      case CalculationType.BOLUS_FIXED_MCG: {
        const minFix = drug.fixedDoseMinMg ?? 50.0;
        const maxFix = drug.fixedDoseMaxMg ?? 100.0;
        totalMinDose = minFix;
        totalMaxDose = maxFix;
        const concMcgMl = primaryConcentration * 1000.0;
        const mlMin = minFix / concMcgMl;
        const mlMax = maxFix / concMcgMl;

        formulaLines.push(`• Pevná dávka (µg): ${minFix.toFixed(0)}–${maxFix.toFixed(0)} µg`);
        formulaLines.push(
          `• Objem roztoku (${primaryConcLabel}): ${mlMin.toFixed(1)}–${mlMax.toFixed(1)} ml`
        );

        calculatedTotalText = `${minFix.toFixed(0)} – ${maxFix.toFixed(
          0
        )} µg (${mlMin.toFixed(1)}–${mlMax.toFixed(1)} ml)`;
        break;
      }

      case CalculationType.CONTINUOUS_MCG_KG_MIN: {
        const mcgPerMinMin = weightKgUsed * minRate;
        const mcgPerMinMax = weightKgUsed * maxRate;
        const mcgPerHrMin = mcgPerMinMin * 60.0;
        const mcgPerHrMax = mcgPerMinMax * 60.0;

        const concMcgMl = primaryConcentration * 1000.0;
        const mlHrMin = mcgPerHrMin / concMcgMl;
        const mlHrMax = mcgPerHrMax / concMcgMl;

        formulaLines.push(
          `• Vzorec infuze: Rychlost (µg/min) = Hmota (${weightKgUsed.toFixed(
            1
          )} kg) × Rychlost (${minRate.toFixed(2)}–${maxRate.toFixed(2)} µg/kg/min)`
        );
        formulaLines.push(
          `• Rychlost podávání: ${mcgPerMinMin.toFixed(1)}–${mcgPerMinMax.toFixed(
            1
          )} µg/min (${mcgPerHrMin.toFixed(0)}–${mcgPerHrMax.toFixed(0)} µg/h)`
        );
        formulaLines.push(
          `• Přepočet na rychlost dávkovače (${primaryConcLabel}): ${mlHrMin.toFixed(
            1
          )}–${mlHrMax.toFixed(1)} ml/h`
        );

        calculatedTotalText = `${minRate.toFixed(2)}–${maxRate.toFixed(
          2
        )} µg/kg/min ➔ ${mlHrMin.toFixed(1)} – ${mlHrMax.toFixed(1)} ml/h`;
        totalMaxDose = mcgPerHrMax / 1000.0;
        break;
      }

      case CalculationType.CONTINUOUS_MCG_KG_HR: {
        const mcgPerHrMin = weightKgUsed * minRate;
        const mcgPerHrMax = weightKgUsed * maxRate;
        const concMcgMl = primaryConcentration * 1000.0;
        const mlHrMin = mcgPerHrMin / concMcgMl;
        const mlHrMax = mcgPerHrMax / concMcgMl;

        formulaLines.push(
          `• Vzorec infuze: Rychlost (µg/h) = Hmota (${weightKgUsed.toFixed(
            1
          )} kg) × Rychlost (${minRate.toFixed(2)}–${maxRate.toFixed(2)} µg/kg/h)`
        );
        formulaLines.push(
          `• Přepočet na rychlost dávkovače (${primaryConcLabel}): ${mlHrMin.toFixed(
            1
          )}–${mlHrMax.toFixed(1)} ml/h`
        );

        calculatedTotalText = `${minRate.toFixed(1)}–${maxRate.toFixed(
          1
        )} µg/kg/h ➔ ${mlHrMin.toFixed(1)} – ${mlHrMax.toFixed(1)} ml/h`;
        break;
      }

      case CalculationType.CONTINUOUS_MG_KG_HR: {
        const mgPerHrMin = weightKgUsed * minRate;
        const mgPerHrMax = weightKgUsed * maxRate;
        const mlHrMin = mgPerHrMin / primaryConcentration;
        const mlHrMax = mgPerHrMax / primaryConcentration;

        formulaLines.push(
          `• Vzorec infuze: Rychlost (mg/h) = Hmota (${weightKgUsed.toFixed(
            1
          )} kg) × Rychlost (${minRate.toFixed(2)}–${maxRate.toFixed(2)} mg/kg/h)`
        );
        formulaLines.push(
          `• Rychlost infuze (${primaryConcLabel}): ${mlHrMin.toFixed(1)}–${mlHrMax.toFixed(1)} ml/h`
        );

        calculatedTotalText = `${minRate.toFixed(1)}–${maxRate.toFixed(
          1
        )} mg/kg/h ➔ ${mlHrMin.toFixed(1)} – ${mlHrMax.toFixed(1)} ml/h`;
        break;
      }

      case CalculationType.INHALATION_MAC_PERCENT: {
        const macPercent = minRate;
        formulaLines.push(
          `• Inhalační úroveň: 1.0 MAC u dospělých ≈ ${macPercent.toFixed(2)}% objemových`
        );
        if (patient.isGeriatric) {
          formulaLines.push(
            `• Věkový přepočet MAC: Snížení potřeby anestetika u geriatrie o cca 20–25%. Věkově korigovaný MAC ≈ ${(
              macPercent * 0.8
            ).toFixed(2)}% vol.`
          );
        }
        calculatedTotalText = `1.0 MAC = ${macPercent.toFixed(1)}% vol. (Dávkování z odpařovače)`;
        break;
      }

      case CalculationType.LOCAL_ANESTHETIC_CONCENTRATION: {
        const uncappedMgMin = weightKgUsed * minRate;
        const uncappedMgMax = weightKgUsed * maxRate;
        const absoluteMax = drug.maxAbsoluteDoseMg ?? 150.0;

        totalMinDose = Math.min(uncappedMgMin, absoluteMax);
        totalMaxDose = Math.min(uncappedMgMax, absoluteMax);

        formulaLines.push(
          `• Výpočet podle hmotnosti (${weightKgUsed.toFixed(1)} kg × ${minRate.toFixed(
            1
          )}–${maxRate.toFixed(1)} mg/kg) = ${uncappedMgMin.toFixed(0)}–${uncappedMgMax.toFixed(
            0
          )} mg`
        );
        formulaLines.push(`• Maximální absolutní strop ze zdroje: ${absoluteMax.toFixed(0)} mg`);

        const concOptions = drug.concentrations
          .map((conc) => {
            const mlMax = totalMaxDose / conc.concentrationMgMl;
            return `${conc.label}: max ${mlMax.toFixed(1)} ml`;
          })
          .join(" | ");
        formulaLines.push(`• Přepočet na objem dle koncentrace roztoku: ${concOptions}`);

        if (uncappedMgMax > absoluteMax) {
          isExceedingMaxLimit = true;
          warningText = `⚠️ POZOR: Vypočtená teoretická dávka (${uncappedMgMax.toFixed(
            0
          )} mg) přesahuje maximální bezpečnou hranici (${absoluteMax.toFixed(
            0
          )} mg)! Dávka byla z bezpečnostních důvodů zastropována na ${absoluteMax.toFixed(0)} mg.`;
        }

        calculatedTotalText = `MAX DÁVKA: ${totalMaxDose.toFixed(0)} mg (Přepočet: ${concOptions})`;
        break;
      }
    }

    // 4. Max Absolute Limit Checking for other drugs
    if (
      drug.calculationType !== CalculationType.LOCAL_ANESTHETIC_CONCENTRATION &&
      drug.maxAbsoluteDoseMg != null
    ) {
      const maxLimit = drug.maxAbsoluteDoseMg;
      if (totalMaxDose > maxLimit) {
        isExceedingMaxLimit = true;
        warningText = `⚠️ POZOR: Vypočtená dávka (${totalMaxDose.toFixed(
          1
        )} mg) přesahuje maximální bezpečnou dávku dle SPC (${maxLimit.toFixed(
          1
        )} mg)! Dávka byla zastropována.`;
        totalMaxDose = maxLimit;
        calculatedTotalText += ` [ZASTROPOVÁNO NA MAX ${maxLimit.toFixed(0)} mg]`;
      }
    }

    // 5. Append notices
    const notices: string[] = [];
    if (warningText) notices.push(warningText);
    if (drug.pediatricAdjustmentNotice && patient.isPediatric) {
      notices.push(`Pediatrie: ${drug.pediatricAdjustmentNotice}`);
    }
    if (drug.renalAdjustmentNotice) {
      notices.push(`Renální funkce: ${drug.renalAdjustmentNotice}`);
    }
    if (drug.hepaticAdjustmentNotice && patient.isLiverImpaired) {
      notices.push(`Jaterní funkce: ${drug.hepaticAdjustmentNotice}`);
    }
    if (drug.contraindications && drug.contraindications.length > 0) {
      notices.push(`Kontraindikace: ${drug.contraindications.join(", ")}`);
    }

    const combinedNotice = notices.length > 0 ? notices.join("\n") : null;
    const fullTradeNames =
      drug.tradeNamesCz.length > 0 ? ` (${drug.tradeNamesCz.join(", ")})` : "";

    return {
      drugName: `${drug.genericName}${fullTradeNames}`,
      category: drug.category,
      indication: indicationOverride || drug.indications[0] || "Perioperačně",
      weightBasis: weightBasisToUse,
      dosePerKgText: `${minRate.toFixed(2)}–${maxRate.toFixed(2)} ${drug.unitLabel}`,
      calculatedTotalDoseText: calculatedTotalText,
      unit: drug.unitLabel,
      mathFormulaStepByStep: formulaLines.join("\n"),
      physiologicalLimitNotice: combinedNotice,
      administrationRoute: drug.administrationRoute,
      onsetDurationNotice: drug.onsetAndDuration,
      referenceCitation: `${drug.spkSourceUrlOrName} (Ověřeno: ${drug.lastVerificationDate})`
    };
  }
}
