export interface PatientProfileData {
  ageYears: number;
  isMale: boolean;
  heightCm: number;
  weightKg: number;
  creatinineClMlMin?: number;
  isLiverImpaired?: boolean;
  isEmergency?: boolean;
}

export class PatientProfile {
  public ageYears: number;
  public isMale: boolean;
  public heightCm: number;
  public weightKg: number;
  public creatinineClMlMin: number;
  public isLiverImpaired: boolean;
  public isEmergency: boolean;

  constructor(data: PatientProfileData = { ageYears: 45, isMale: true, heightCm: 175, weightKg: 80 }) {
    this.ageYears = data.ageYears;
    this.isMale = data.isMale;
    this.heightCm = data.heightCm;
    this.weightKg = data.weightKg;
    this.creatinineClMlMin = data.creatinineClMlMin ?? 90;
    this.isLiverImpaired = data.isLiverImpaired ?? false;
    this.isEmergency = data.isEmergency ?? false;
  }

  // Ideal Body Weight (IBW) - Devine Formula
  get idealBodyWeightKg(): number {
    const base = this.isMale ? 50.0 : 45.5;
    const inchesOver5Feet = Math.max(0, (this.heightCm / 2.54) - 60.0);
    return Math.max(30.0, base + (2.3 * inchesOver5Feet));
  }

  // Adjusted Body Weight (ABW) for morbid obesity
  get adjustedBodyWeightKg(): number {
    const ibw = this.idealBodyWeightKg;
    if (this.weightKg > ibw) {
      return ibw + 0.4 * (this.weightKg - ibw);
    } else {
      return this.weightKg;
    }
  }

  // BMI Calculation
  get bmi(): number {
    const heightM = this.heightCm / 100.0;
    return heightM > 0 ? this.weightKg / (heightM * heightM) : 0;
  }

  get isObese(): boolean {
    return this.bmi >= 30.0;
  }

  get isPediatric(): boolean {
    return this.ageYears < 18;
  }

  get isGeriatric(): boolean {
    return this.ageYears >= 65;
  }

  // Lean Body Mass (LBM) - James Formula
  get leanBodyMassKg(): number {
    const hCm = this.heightCm;
    const w = this.weightKg;
    if (hCm <= 0) return w;
    let lbm = 0;
    if (this.isMale) {
      lbm = (1.10 * w) - (128.0 * (w / hCm) * (w / hCm));
    } else {
      lbm = (1.07 * w) - (148.0 * (w / hCm) * (w / hCm));
    }
    // Coerce between 20.0 and weightKg
    return Math.max(20.0, Math.min(w, lbm));
  }
}
