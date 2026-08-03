import { PatientProfile } from "../data/models/PatientProfile";
import { WavePoint } from "./AirTrappingSimulationAgent";

export interface TivaTargetParams {
  drugName: string; // Propofol, Remifentanil
  pkModelName: string; // Marsh, Schnider, Minto
  targetType: string; // "Efektové místo (Ce)" or "Plazma (Cp)"
  targetConcentration: number;
  patientProfile: PatientProfile;
}

export interface TivaStep {
  timeMinutesLabel: string;
  rateMgKgHr: number;
  rateMcgKgMin: number;
  rateMlHr: number;
  concentrationUgMl: number;
}

export interface TivaResult {
  params: TivaTargetParams;
  inductionBolusMg: number;
  inductionBolusText: string;
  maintenanceSchedule: TivaStep[];
  timeToAwakenMinutes: number;
  cshtCurvePoints: WavePoint[];
  plasmaConcPoints: WavePoint[];
  effectSiteConcPoints: WavePoint[];
  modelValidationRef: string;
  mathematicalSteps: string[];
  validationWarning: string | null;
  isOutsideValidation: boolean;
  pkParametersSummary: string;
}

export class PkParameters {
  constructor(
    public v1: number,
    public v2: number,
    public v3: number,
    public cl1: number,
    public cl2: number,
    public cl3: number,
    public ke0: number,
    public lbmKg: number,
    public peakFactor: number
  ) {}

  get k10(): number { return this.cl1 / this.v1; }
  get k12(): number { return this.cl2 / this.v1; }
  get k21(): number { return this.cl2 / this.v2; }
  get k13(): number { return this.cl3 / this.v1; }
  get k31(): number { return this.cl3 / this.v3; }
}

export class TivaTciAgent {
  public static calculateJamesLbm(isMale: boolean, weightKg: number, heightCm: number): number {
    const w = weightKg;
    const h = heightCm;
    let rawLbm = 0;
    if (isMale) {
      rawLbm = 1.1 * w - 128.0 * (w / h) * (w / h);
    } else {
      rawLbm = 1.07 * w - 148.0 * (w / h) * (w / h);
    }
    const minRealisticLbm = 0.35 * w;
    return Math.max(rawLbm, minRealisticLbm);
  }

  public static computePkParameters(params: TivaTargetParams): PkParameters {
    const patient = params.patientProfile;
    const age = patient.ageYears;
    const weight = patient.weightKg;
    const height = patient.heightCm;
    const isMale = patient.isMale;
    const lbm = this.calculateJamesLbm(isMale, weight, height);

    const isPropofol = params.drugName.toLowerCase().includes("propofol");
    const isSchnider = params.pkModelName.toLowerCase() === "schnider";
    const isMarsh = params.pkModelName.toLowerCase() === "marsh";

    if (isPropofol) {
      if (isMarsh) {
        const v1 = 0.228 * weight;
        const v2 = 0.463 * weight;
        const v3 = 2.893 * weight;
        const k10 = 0.119;
        const k12 = 0.112;
        const k13 = 0.042;
        const cl1 = k10 * v1;
        const cl2 = k12 * v1;
        const cl3 = k13 * v1;
        const ke0 = 0.26;
        return new PkParameters(v1, v2, v3, cl1, cl2, cl3, ke0, lbm, 0.58);
      } else {
        // Schnider Model
        const v1 = 4.27;
        const v2 = 18.9 - 0.391 * (age - 53.0);
        const v3 = 238.0;
        const cl1 = 1.89 + 0.0456 * (weight - 77.0) - 0.0681 * (lbm - 59.0) + 0.0264 * (height - 177.0);
        const cl2 = 1.29 - 0.024 * (age - 53.0);
        const cl3 = 0.355;
        const ke0 = 0.456;
        return new PkParameters(
          v1,
          Math.max(v2, 5.0),
          v3,
          Math.max(cl1, 0.5),
          Math.max(cl2, 0.2),
          cl3,
          ke0,
          lbm,
          0.68
        );
      }
    } else {
      // Remifentanil - Minto Model
      const v1 = 5.1 - 0.0201 * (age - 40.0) + 0.072 * (lbm - 55.0);
      const v2 = 9.82 - 0.0811 * (age - 40.0) + 0.108 * (lbm - 55.0);
      const v3 = 5.42;
      const cl1 = 2.6 - 0.0162 * (age - 40.0) + 0.0191 * (lbm - 55.0);
      const cl2 = 2.05 - 0.0301 * (age - 40.0);
      const cl3 = 0.076 - 0.00113 * (age - 40.0);
      const ke0 = Math.max(0.15, 0.595 - 0.007 * (age - 40.0));
      return new PkParameters(
        Math.max(v1, 1.0),
        Math.max(v2, 2.0),
        v3,
        Math.max(cl1, 0.5),
        Math.max(cl2, 0.2),
        Math.max(cl3, 0.01),
        ke0,
        lbm,
        0.75
      );
    }
  }

  public static validateModelScope(params: TivaTargetParams): [boolean, string | null] {
    const patient = params.patientProfile;
    const age = patient.ageYears;
    const weight = patient.weightKg;
    const bmi = patient.bmi;
    const isPropofol = params.drugName.toLowerCase().includes("propofol");
    const isSchnider = params.pkModelName.toLowerCase() === "schnider";
    const isMarsh = params.pkModelName.toLowerCase() === "marsh";

    const warnings: string[] = [];

    if (isPropofol) {
      if (isSchnider) {
        if (age < 16) warnings.push(`Věk (${age} let) < 16 let: Schnider model nebyl validován pro dětskou populaci.`);
        if (age > 85) warnings.push(`Věk (${age} let) > 85 let: Schnider model vykazuje vyšší variabilitu u velmi starých pacientů.`);
        if (weight < 44 || weight > 106) warnings.push(`Hmotnost (${Math.round(weight)} kg) je mimo původní výzkumný rozsah Schnidera (44–106 kg).`);
        if (bmi >= 35) warnings.push(`BMI (${bmi.toFixed(1)} kg/m²) ≥ 35: Jamesův vzorec LBM u těžké obezity může podhodnotit distribuční objem.`);
      } else if (isMarsh) {
        if (age < 16) warnings.push(`Věk (${age} let) < 16 let: Klasický Marsh model není primárně určen pro pediatrii.`);
        if (age > 70) warnings.push(`Věk (${age} let) > 70 let: Marsh nezohledňuje pokles clearance s věkem (riziko relativního předávkování).`);
        if (bmi >= 30) warnings.push(`BMI (${bmi.toFixed(1)} kg/m²) ≥ 30: Marsh model násobí objem celkovou hmotností (TBW), u obézních pacientů hrozí výrazné předávkování.`);
      }
    } else {
      // Minto Remifentanil
      if (age < 16) warnings.push(`Věk (${age} let) < 16 let: Minto model nebyl validován pro děti.`);
      if (age > 85) warnings.push(`Věk (${age} let) > 85 let: Minto model má zvýšenou citlivost u extrémního věku.`);
      if (weight < 30 || weight > 106) warnings.push(`Hmotnost (${Math.round(weight)} kg) je mimo validovaný rozsah Minto modelu (30–106 kg).`);
      if (bmi >= 35) warnings.push(`BMI (${bmi.toFixed(1)} kg/m²) ≥ 35: Jamesův vzorec LBM u těžké obezity zkresluje výpočet clearance.`);
    }

    if (warnings.length > 0) {
      return [true, "⚠️ MODEL MIMO VALIDOVANÝ ROZSAH: " + warnings.join(" ") + " Výsledek má pouze orientační/výukovou hodnotu."];
    }
    return [false, null];
  }

  public static calculateTivaTci(params: TivaTargetParams): TivaResult {
    const patient = params.patientProfile;
    const isPropofol = params.drugName.toLowerCase().includes("propofol");
    const isCeTarget =
      params.targetType.toLowerCase().includes("efekt") ||
      params.targetType.includes("Ce");

    const targetConc = Math.max(0.1, params.targetConcentration);
    const pk = this.computePkParameters(params);
    const [isOutsideValidation, validationWarning] = this.validateModelScope(params);

    const steps: string[] = [];

    // 1. Calculate Loading Bolus
    const targetInMgOrUg = isPropofol ? targetConc : targetConc / 1000.0;
    const cpBolusMg = pk.v1 * targetInMgOrUg;
    const inductionBolusMg = isCeTarget ? cpBolusMg / pk.peakFactor : cpBolusMg;

    let bolusText = "";
    if (isPropofol) {
      const bolusMl = inductionBolusMg / 10.0; // 1% Propofol (10 mg/ml)
      bolusText = `${inductionBolusMg.toFixed(1)} mg (${bolusMl.toFixed(1)} ml 1% Propofolu i.v. bolus)`;
    } else {
      const bolusUg = inductionBolusMg * 1000.0;
      bolusText = `${bolusUg.toFixed(1)} µg Remifentanilu i.v. bolus`;
    }

    const refCitation = isPropofol
      ? params.pkModelName.toLowerCase() === "marsh"
        ? "Marsh B et al. Br J Anaesth 1991; 67: 41–48 (Validováno na dospělých 16–70 let, TBW)"
        : "Schnider TW et al. Anesthesiology 1998; 88: 1170-82 & 1999; 90: 1502-16 (Validováno 16–85 let, LBM)"
      : "Minto CF et al. Anesthesiology 1997; 86: 10-23 & 24-33 (Validováno 20–85 let, LBM & Věk)";

    const pkSummary = `V1 = ${pk.v1.toFixed(2)} L, V2 = ${pk.v2.toFixed(2)} L, V3 = ${pk.v3.toFixed(2)} L | Cl1 = ${pk.cl1.toFixed(2)} L/min, Cl2 = ${pk.cl2.toFixed(2)} L/min, Cl3 = ${pk.cl3.toFixed(3)} L/min | ke0 = ${pk.ke0.toFixed(3)} min⁻¹`;

    steps.push(`• Vybraný TCI Model: ${params.drugName} – ${params.pkModelName} [Režim: ${isCeTarget ? "Cílení na efektové místo (Ce)" : "Cílení na plazmu (Cp)"}]`);
    steps.push(`• Vypočtené PK parametry: ${pkSummary}`);
    steps.push(`• Vypočtené LBM (Jamesův vzorec) = ${pk.lbmKg.toFixed(1)} kg (Celková hmotnost = ${Math.round(patient.weightKg)} kg)`);
    steps.push(`• Úvodní indukční bolus (${isCeTarget ? "Ce target peak-adjusted" : "Cp target"}) = ${(inductionBolusMg * (isPropofol ? 1 : 1000)).toFixed(1)} ${isPropofol ? "mg" : "µg"}`);

    // 2. Calculate Maintenance Infusion Schedule Profile
    const ssRateMgMin = pk.cl1 * targetInMgOrUg;
    const schedule: TivaStep[] = [];

    if (isPropofol) {
      const ssRateMgKgHr = (ssRateMgMin * 60.0) / patient.weightKg;
      const boost0_10 = isCeTarget ? 2.2 : 1.8;
      const boost10_30 = 1.4;
      const boost30_60 = 1.18;

      const r1 = ssRateMgKgHr * boost0_10;
      const r2 = ssRateMgKgHr * boost10_30;
      const r3 = ssRateMgKgHr * boost30_60;
      const r4 = ssRateMgKgHr;

      schedule.push({
        timeMinutesLabel: "0 – 10 min",
        rateMgKgHr: r1,
        rateMcgKgMin: (r1 * 1000.0) / 60.0,
        rateMlHr: (r1 * patient.weightKg) / 10.0,
        concentrationUgMl: targetConc
      });
      schedule.push({
        timeMinutesLabel: "10 – 30 min",
        rateMgKgHr: r2,
        rateMcgKgMin: (r2 * 1000.0) / 60.0,
        rateMlHr: (r2 * patient.weightKg) / 10.0,
        concentrationUgMl: targetConc
      });
      schedule.push({
        timeMinutesLabel: "30 – 60 min",
        rateMgKgHr: r3,
        rateMcgKgMin: (r3 * 1000.0) / 60.0,
        rateMlHr: (r3 * patient.weightKg) / 10.0,
        concentrationUgMl: targetConc
      });
      schedule.push({
        timeMinutesLabel: "> 60 min (Udržování)",
        rateMgKgHr: r4,
        rateMcgKgMin: (r4 * 1000.0) / 60.0,
        rateMlHr: (r4 * patient.weightKg) / 10.0,
        concentrationUgMl: targetConc
      });

      steps.push(`• Udržovací infuzní rychlost ve stabilním stavu (Cl1 × C_target) = ${r4.toFixed(2)} mg/kg/h (${((r4 * patient.weightKg) / 10.0).toFixed(1)} ml/h 1% Propofolu)`);
    } else {
      // Remifentanil schedule
      const ssRateMcgMin = ssRateMgMin * 1000.0;
      const ssRateMcgKgMin = ssRateMcgMin / patient.weightKg;
      const boost0_5 = isCeTarget ? 1.5 : 1.3;

      const r1 = ssRateMcgKgMin * boost0_5;
      const r2 = ssRateMcgKgMin;

      const remiConcMcgMl = 50.0; // standard 50 mcg/ml dilution
      const mlHr1 = (r1 * patient.weightKg * 60.0) / remiConcMcgMl;
      const mlHr2 = (r2 * patient.weightKg * 60.0) / remiConcMcgMl;
      const mgKgHr1 = (r1 * 60.0) / 1000.0;
      const mgKgHr2 = (r2 * 60.0) / 1000.0;

      schedule.push({
        timeMinutesLabel: "0 – 5 min (Úvod)",
        rateMgKgHr: mgKgHr1,
        rateMcgKgMin: r1,
        rateMlHr: mlHr1,
        concentrationUgMl: targetConc
      });
      schedule.push({
        timeMinutesLabel: "> 5 min (Udržování)",
        rateMgKgHr: mgKgHr2,
        rateMcgKgMin: r2,
        rateMlHr: mlHr2,
        concentrationUgMl: targetConc
      });

      steps.push(`• Udržovací infuzní rychlost Remifentanilu = ${r2.toFixed(3)} µg/kg/min (${mlHr2.toFixed(1)} ml/h při 50 µg/ml)`);
    }

    // 3. Differential 3-compartment Simulation (Cp & Ce time-series)
    const plasmaPoints: WavePoint[] = [];
    const effectPoints: WavePoint[] = [];
    const cshtPoints: WavePoint[] = [];

    let a1 = cpBolusMg;
    let a2 = 0.0;
    let a3 = 0.0;
    let ce = 0.0;

    const dt = 0.1; // 6s integration step
    const totalTimeMin = 90.0;
    const stopTimeMin = 60.0;

    const k10 = pk.k10;
    const k12 = pk.k12;
    const k21 = pk.k21;
    const k13 = pk.k13;
    const k31 = pk.k31;
    const ke0 = pk.ke0;

    let t = 0.0;
    while (t <= totalTimeMin) {
      const cp = a1 / pk.v1;

      // Record points at 1-minute intervals (mod 1.0 ≈ 0)
      if (Math.abs((t % 1.0)) < 0.01 || Math.abs((t % 1.0) - 1.0) < 0.01) {
        const cpUnit = isPropofol ? cp : cp * 1000.0;
        const ceUnit = isPropofol ? ce : ce * 1000.0;

        plasmaPoints.push({ timeSec: parseFloat(t.toFixed(1)), value: parseFloat(cpUnit.toFixed(3)) });
        effectPoints.push({ timeSec: parseFloat(t.toFixed(1)), value: parseFloat(ceUnit.toFixed(3)) });

        // Context-sensitive half time estimate
        let csht = 3.5;
        if (isPropofol) {
          const baseCsht = params.pkModelName.toLowerCase() === "schnider" ? 12.0 : 18.0;
          csht = t <= stopTimeMin ? baseCsht * (1.0 - Math.exp(-t / 30.0)) + 3.0 : baseCsht + 3.0;
        }
        cshtPoints.push({ timeSec: parseFloat(t.toFixed(1)), value: parseFloat(csht.toFixed(1)) });
      }

      // Infusion rate input at current time step
      let infusionRateMgMin = 0.0;
      if (t <= stopTimeMin) {
        if (isPropofol) {
          const currentStepMgKgHr =
            t < 10.0
              ? schedule[0].rateMgKgHr
              : t < 30.0
              ? schedule[1].rateMgKgHr
              : schedule[2].rateMgKgHr;
          infusionRateMgMin = (currentStepMgKgHr * patient.weightKg) / 60.0;
        } else {
          const currentMcgKgMin = t < 5.0 ? schedule[0].rateMcgKgMin : schedule[1].rateMcgKgMin;
          infusionRateMgMin = (currentMcgKgMin * patient.weightKg) / 1000.0;
        }
      }

      // Euler equations
      const da1 = (infusionRateMgMin - (k10 + k12 + k13) * a1 + k21 * a2 + k31 * a3) * dt;
      const da2 = (k12 * a1 - k21 * a2) * dt;
      const da3 = (k13 * a1 - k31 * a3) * dt;
      const dce = ke0 * (cp - ce) * dt;

      a1 += da1;
      a2 += da2;
      a3 += da3;
      ce += dce;

      t += dt;
    }

    // 4. Estimate Awakening Time after stopping infusion at t = 60 min
    const awakeningThreshold = isPropofol ? 1.0 : 1.5;
    let timeToAwakenMin = 3.2;
    if (isPropofol) {
      timeToAwakenMin = Math.max(1.0, Math.log(targetConc / awakeningThreshold) / ke0) * 3.8;
    } else {
      timeToAwakenMin = 3.2 + (targetConc * 0.5);
    }

    steps.push(`• Odhadovaná doba poklesu koncentrace pod práh probuzení / odeznění (${isPropofol ? "Ce < 1.0 µg/ml" : "Ce < 1.5 ng/ml"}) po vypnutí infuze = ${timeToAwakenMin.toFixed(1)} minut.`);

    return {
      params,
      inductionBolusMg,
      inductionBolusText: bolusText,
      maintenanceSchedule: schedule,
      timeToAwakenMinutes: timeToAwakenMin,
      cshtCurvePoints: cshtPoints,
      plasmaConcPoints: plasmaPoints,
      effectSiteConcPoints: effectPoints,
      modelValidationRef: refCitation,
      mathematicalSteps: steps,
      validationWarning,
      isOutsideValidation,
      pkParametersSummary: pkSummary
    };
  }
}
export const defaultTivaParams = {
  drugName: "Propofol",
  pkModelName: "Schnider",
  targetType: "Efektové místo (Ce)",
  targetConcentration: 3.5
};
