export enum DrugCategory {
  IV_ANESTHETICS = "iv_anesthetics",
  INHALATION_ANESTHETICS = "inhalation_anesthetics",
  OPIOIDS = "opioids",
  MUSCLE_RELAXANTS = "muscle_relaxants",
  REVERSAL_AGENTS = "reversal_agents",
  SEDATIVES_BENZOS = "sedatives_benzos",
  LOCAL_ANESTHETICS = "local_anesthetics",
  VASOPRESSORS_INOTROPES = "vasopressors_inotropes",
  ANTIEMETICS = "antiemetics",
  OTHER_PERIOPERATIVE = "other_perioperative"
}

export const DrugCategoryLabels: Record<DrugCategory, string> = {
  [DrugCategory.IV_ANESTHETICS]: "Nitrožilní anestetika k úvodu",
  [DrugCategory.INHALATION_ANESTHETICS]: "Inhalační anestetika",
  [DrugCategory.OPIOIDS]: "Opioidy (Opioidní analgetika)",
  [DrugCategory.MUSCLE_RELAXANTS]: "Svalová relaxancia",
  [DrugCategory.REVERSAL_AGENTS]: "Reverzní a antagonizující látky",
  [DrugCategory.SEDATIVES_BENZOS]: "Sedativa a benzodiazepiny",
  [DrugCategory.LOCAL_ANESTHETICS]: "Lokální anestetika",
  [DrugCategory.VASOPRESSORS_INOTROPES]: "Vazopresory a inotropika",
  [DrugCategory.ANTIEMETICS]: "Perioperační antiemetika",
  [DrugCategory.OTHER_PERIOPERATIVE]: "Ostatní perioperační léky"
};

export enum WeightBasis {
  TBW = "TBW",
  IBW = "IBW",
  ABW = "ABW",
  LBM = "LBM",
  FIXED = "FIXED"
}

export const WeightBasisLabels: Record<WeightBasis, string> = {
  [WeightBasis.TBW]: "TBW (Celková hmotnost)",
  [WeightBasis.IBW]: "IBW (Ideální hmotnost)",
  [WeightBasis.ABW]: "ABW (Adjustovaná hmotnost)",
  [WeightBasis.LBM]: "LBM (Beztuková hmota)",
  [WeightBasis.FIXED]: "Pevná dávka"
};

export enum CalculationType {
  BOLUS_MG_KG = "BOLUS_MG_KG",
  BOLUS_MCG_KG = "BOLUS_MCG_KG",
  BOLUS_FIXED_MG = "BOLUS_FIXED_MG",
  BOLUS_FIXED_MCG = "BOLUS_FIXED_MCG",
  CONTINUOUS_MCG_KG_MIN = "CONTINUOUS_MCG_KG_MIN",
  CONTINUOUS_MG_KG_HR = "CONTINUOUS_MG_KG_HR",
  CONTINUOUS_MCG_KG_HR = "CONTINUOUS_MCG_KG_HR",
  INHALATION_MAC_PERCENT = "INHALATION_MAC_PERCENT",
  LOCAL_ANESTHETIC_CONCENTRATION = "LOCAL_ANESTHETIC_CONCENTRATION"
}

export interface ConcentrationOption {
  concentrationMgMl: number;
  label: string;
}

export interface DrugDefinition {
  id: string;
  genericName: string;
  tradeNamesCz: string[];
  category: DrugCategory;
  indications: string[];
  calculationType: CalculationType;
  defaultWeightBasis: WeightBasis;
  standardDoseMinPerKg: number;
  standardDoseMaxPerKg: number;
  fixedDoseMinMg?: number;
  fixedDoseMaxMg?: number;
  unitLabel: string;
  maxAbsoluteDoseMg?: number;
  maxDosePerKgMg?: number;
  concentrations: ConcentrationOption[];
  pediatricAdjustmentNotice?: string;
  geriatricDoseReductionPercent: number; // 0 to 100
  renalAdjustmentNotice?: string;
  hepaticAdjustmentNotice?: string;
  obesityWeightBasisOverride?: WeightBasis;
  contraindications: string[];
  mainInteractions: string[];
  administrationRoute: string;
  onsetAndDuration: string;
  spkSourceUrlOrName: string;
  lastVerificationDate: string;
}
