import { DrugDefinition, DrugCategory, WeightBasis, CalculationType } from "../models/DrugDefinition";

export const allDrugs: DrugDefinition[] = [
  // ==========================================
  // 1. IV ANESTHETICS
  // ==========================================
  {
    id: "propofol",
    genericName: "Propofol",
    tradeNamesCz: ["Diprivan", "Propofol Fresenius", "Propofol Lipuro"],
    category: DrugCategory.IV_ANESTHETICS,
    indications: ["Úvod do celkové anestezie", "Udržování anestezie", "Sedace v intenzivní péči"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    obesityWeightBasisOverride: WeightBasis.LBM,
    standardDoseMinPerKg: 1.5,
    standardDoseMaxPerKg: 2.5,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 10.0, label: "1% (10 mg/ml)" },
      { concentrationMgMl: 20.0, label: "2% (20 mg/ml)" }
    ],
    geriatricDoseReductionPercent: 35,
    pediatricAdjustmentNotice: "Děti > 8 let vyžadují vyšší dávku (2.5 - 3.5 mg/kg TBW) pro větší distribuční objem.",
    hepaticAdjustmentNotice: "Redukce rychlosti titrace u těžké cirhózy.",
    contraindications: ["Anamnéza těžké alergie na sóju nebo vaječný lecithin", "Děti < 16 let k sedaci na JIP (propofolový infuzní syndrom PRIS)"],
    mainInteractions: ["Synergismus s opioidy a benzodiazepiny (těžká hypotenze/apnoe)"],
    administrationRoute: "i.v. pomalý bolus / titračně (40 mg / 10 s)",
    onsetAndDuration: "Nástup: 30–45 s | Trvání: 5–10 min",
    spkSourceUrlOrName: "SPC Propofol 1% SÚKL (kod 0018168) & ESAIC Guidelines 2025",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "thiopental",
    genericName: "Thiopental",
    tradeNamesCz: ["Thiopental Valeant"],
    category: DrugCategory.IV_ANESTHETICS,
    indications: ["Bleskový úvod do celkové anestezie (RSI)", "Neuroanestezie - redukce ICP"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    obesityWeightBasisOverride: WeightBasis.LBM,
    standardDoseMinPerKg: 3.0,
    standardDoseMaxPerKg: 5.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 25.0, label: "2.5% (25 mg/ml - 500 mg ve 20 ml)" }
    ],
    geriatricDoseReductionPercent: 30,
    contraindications: ["Porfyrie", "Těžký šok a závažné srdeční selhání"],
    mainInteractions: ["Precipitace při smíchání s kyselými roztoky (neuromuskulární blokátory)"],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 30 s | Trvání: 5–10 min",
    spkSourceUrlOrName: "SPC Thiopental Valeant SÚKL (kod 0000600)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "etomidat",
    genericName: "Etomidat",
    tradeNamesCz: ["Hypnomidate"],
    category: DrugCategory.IV_ANESTHETICS,
    indications: ["Úvod do anestezie u kardiovaskulárně nestabilních pacientů"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.2,
    standardDoseMaxPerKg: 0.3,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 2.0, label: "2 mg/ml (20 mg v 10 ml)" }
    ],
    geriatricDoseReductionPercent: 20,
    contraindications: ["Inhibice nadledvin (nevhodný k dlouhodobé infuzi)"],
    mainInteractions: ["Potencuje útlum dýchání opioidů"],
    administrationRoute: "i.v. pomalý bolus (přes 30-60 s)",
    onsetAndDuration: "Nástup: 30–45 s | Trvání: 4–8 min",
    spkSourceUrlOrName: "SPC Hypnomidate SÚKL (kod 0093630)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "ketamin",
    genericName: "Ketamin",
    tradeNamesCz: ["Calypsol", "Ketanest"],
    category: DrugCategory.IV_ANESTHETICS,
    indications: ["Disociativní anestezie u šoku", "Analgetická sedace u bronchospasmu", "Traumata v terénu"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 1.0,
    standardDoseMaxPerKg: 2.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 10.0, label: "1% (10 mg/ml)" },
      { concentrationMgMl: 50.0, label: "5% (50 mg/ml)" }
    ],
    geriatricDoseReductionPercent: 25,
    contraindications: ["Nekompenzovaná hypertenze", "Eklampsie", "Závažná ICHS"],
    mainInteractions: ["Sympatomimetický účinek potencuje arytmie halogenovaných anestetik"],
    administrationRoute: "i.v. pomalý bolus / i.m. (4-8 mg/kg)",
    onsetAndDuration: "Nástup i.v.: 30 s | Trvání: 10–15 min",
    spkSourceUrlOrName: "SPC Calypsol SÚKL (kod 0002479)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 2. INHALATION ANESTHETICS
  // ==========================================
  {
    id: "sevofluran",
    genericName: "Sevofluran",
    tradeNamesCz: ["Sevorane"],
    category: DrugCategory.INHALATION_ANESTHETICS,
    indications: ["Inhalační úvod a udržování celkové anestezie"],
    calculationType: CalculationType.INHALATION_MAC_PERCENT,
    defaultWeightBasis: WeightBasis.FIXED,
    standardDoseMinPerKg: 1.8,
    standardDoseMaxPerKg: 2.2,
    unitLabel: "% vol / MAC",
    concentrations: [],
    geriatricDoseReductionPercent: 25,
    pediatricAdjustmentNotice: "1 MAC u kojenců/dětí = 2.5 - 2.8% vol.",
    contraindications: ["Anamnéza maligní hypertermie", "Známá genetická susceptibilita"],
    mainInteractions: ["Potencuje účinek nedepolarizujících svalových relaxancií"],
    administrationRoute: "Inhalačně z kalibrovaného odpařovače",
    onsetAndDuration: "Rychlý úvod a velmi rychlé zotavení",
    spkSourceUrlOrName: "SPC Sevorane SÚKL (kod 0015029)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "desfluran",
    genericName: "Desfluran",
    tradeNamesCz: ["Suprane"],
    category: DrugCategory.INHALATION_ANESTHETICS,
    indications: ["Udržování celkové anestezie u dospělých a obézních pacientů"],
    calculationType: CalculationType.INHALATION_MAC_PERCENT,
    defaultWeightBasis: WeightBasis.FIXED,
    standardDoseMinPerKg: 6.0,
    standardDoseMaxPerKg: 7.3,
    unitLabel: "% vol / MAC",
    concentrations: [],
    geriatricDoseReductionPercent: 20,
    contraindications: ["Maligní hypertermie", "Inhalační úvod u dětí (dráždivost dýchacích cest)"],
    mainInteractions: ["Sympatická stimulace při rychlém navýšení koncentrace"],
    administrationRoute: "Inhalačně ze speciálního vyhřívaného odpařovače (Tec 6)",
    onsetAndDuration: "Extrémně rychlé zotavení nezávislé na délce anestezie",
    spkSourceUrlOrName: "SPC Suprane SÚKL (kod 0015027)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "isofluran",
    genericName: "Isofluran",
    tradeNamesCz: ["Forane"],
    category: DrugCategory.INHALATION_ANESTHETICS,
    indications: ["Udržování celkové anestezie"],
    calculationType: CalculationType.INHALATION_MAC_PERCENT,
    defaultWeightBasis: WeightBasis.FIXED,
    standardDoseMinPerKg: 1.15,
    standardDoseMaxPerKg: 1.50,
    unitLabel: "% vol / MAC",
    concentrations: [],
    geriatricDoseReductionPercent: 20,
    contraindications: ["Maligní hypertermie"],
    mainInteractions: ["Potencuje účinek nedepolarizujících myorelaxancií"],
    administrationRoute: "Inhalačně z odpařovače",
    onsetAndDuration: "Středně rychlý úvod i zotavení",
    spkSourceUrlOrName: "SPC Forane SÚKL (kod 0015028)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 3. OPIOIDS
  // ==========================================
  {
    id: "fentanyl",
    genericName: "Fentanyl",
    tradeNamesCz: ["Fentanyl Torrex", "Fentanyl Kalceks"],
    category: DrugCategory.OPIOIDS,
    indications: ["Intraoperační analgezie", "Opioidní složka v celkové anestezii"],
    calculationType: CalculationType.BOLUS_MCG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    obesityWeightBasisOverride: WeightBasis.IBW,
    standardDoseMinPerKg: 1.0,
    standardDoseMaxPerKg: 3.0,
    unitLabel: "µg/kg",
    concentrations: [
      { concentrationMgMl: 0.05, label: "0.05 mg/ml (50 µg/ml)" }
    ],
    geriatricDoseReductionPercent: 30,
    contraindications: ["Těžká dechová nedostatečnost bez zajištěných dýchacích cest"],
    mainInteractions: ["Potencuje útlum dýchání s benzodiazepiny a anestetiky"],
    administrationRoute: "i.v. pomalý bolus (2–3 min před intubací)",
    onsetAndDuration: "Nástup: 2–3 min | Trvání: 30–60 min",
    spkSourceUrlOrName: "SPC Fentanyl Torrex SÚKL (kod 0084398)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "sufentanil",
    genericName: "Sufentanil",
    tradeNamesCz: ["Sufenta", "Sufentanil Torrex"],
    category: DrugCategory.OPIOIDS,
    indications: ["Silná analgezie pro kardioanestezii a rozsáhlé výkony"],
    calculationType: CalculationType.BOLUS_MCG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    obesityWeightBasisOverride: WeightBasis.IBW,
    standardDoseMinPerKg: 0.15,
    standardDoseMaxPerKg: 0.5,
    unitLabel: "µg/kg",
    concentrations: [
      { concentrationMgMl: 0.005, label: "5 µg/ml (0.005 mg/ml)" },
      { concentrationMgMl: 0.050, label: "50 µg/ml (0.05 mg/ml Forte)" }
    ],
    geriatricDoseReductionPercent: 30,
    contraindications: ["Těžký útlum dýchacího centra"],
    mainInteractions: ["Tuhost hrudní stěny při rychlém bolusovém podání"],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1–2 min | Trvání: 30–45 min",
    spkSourceUrlOrName: "SPC Sufenta SÚKL (kod 0092411)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "remifentanil",
    genericName: "Remifentanil",
    tradeNamesCz: ["Ultiva"],
    category: DrugCategory.OPIOIDS,
    indications: ["Analgezie u TIVA/TCI anestezie", "Intraoperační kontinuální analgezie"],
    calculationType: CalculationType.CONTINUOUS_MCG_KG_MIN,
    defaultWeightBasis: WeightBasis.IBW,
    standardDoseMinPerKg: 0.1,
    standardDoseMaxPerKg: 0.5,
    unitLabel: "µg/kg/min",
    concentrations: [
      { concentrationMgMl: 0.02, label: "20 µg/ml (1 mg do 50 ml)" },
      { concentrationMgMl: 0.05, label: "50 µg/ml (2.5 mg do 50 ml)" }
    ],
    geriatricDoseReductionPercent: 50,
    contraindications: ["Epidurální a spinální podání (obsahuje glycine)"],
    mainInteractions: ["Rychlé odeznění – nutno podat dlouhodobé analgetikum před ukončením"],
    administrationRoute: "i.v. kontinuální infuze dávkovacím čerpadlem",
    onsetAndDuration: "Nástup: 1–2 min | Trvání: 3–5 min po zastavení infuze",
    spkSourceUrlOrName: "SPC Ultiva SÚKL (kod 0013622)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "alfentanil",
    genericName: "Alfentanil",
    tradeNamesCz: ["Rapifen"],
    category: DrugCategory.OPIOIDS,
    indications: ["Analgezie pro krátké výkony a intubaci"],
    calculationType: CalculationType.BOLUS_MCG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 10.0,
    standardDoseMaxPerKg: 20.0,
    unitLabel: "µg/kg",
    concentrations: [
      { concentrationMgMl: 0.5, label: "0.5 mg/ml (500 µg/ml)" }
    ],
    geriatricDoseReductionPercent: 30,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1 min | Trvání: 10-15 min",
    spkSourceUrlOrName: "SPC Rapifen SÚKL (kod 0084397)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "morfin",
    genericName: "Morfin",
    tradeNamesCz: ["Morphin Biotika"],
    category: DrugCategory.OPIOIDS,
    indications: ["Pooperační analgezie"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.05,
    standardDoseMaxPerKg: 0.1,
    unitLabel: "mg/kg",
    maxAbsoluteDoseMg: 10,
    concentrations: [
      { concentrationMgMl: 10.0, label: "10 mg/ml" }
    ],
    geriatricDoseReductionPercent: 30,
    renalAdjustmentNotice: "Akumulace aktivního metabolitu M6G u renálního selhání.",
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. pomalý bolus",
    onsetAndDuration: "Nástup: 10-15 min | Trvání: 3-4 h",
    spkSourceUrlOrName: "SPC Morphin Biotika SÚKL (kod 0001165)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "piritramid",
    genericName: "Piritramid",
    tradeNamesCz: ["Dipidolor"],
    category: DrugCategory.OPIOIDS,
    indications: ["Středně těžká až těžká pooperační bolest"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.1,
    standardDoseMaxPerKg: 0.2,
    unitLabel: "mg/kg",
    maxAbsoluteDoseMg: 15,
    concentrations: [
      { concentrationMgMl: 7.5, label: "7.5 mg/ml (15 mg ve 2 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 5–8 min | Trvání: 4–6 h",
    spkSourceUrlOrName: "SPC Dipidolor SÚKL (kod 0008400)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 4. MUSCLE RELAXANTS
  // ==========================================
  {
    id: "suxamethonium",
    genericName: "Sukcinylcholin / Suxamethonium",
    tradeNamesCz: ["Succinylcholin Biotika"],
    category: DrugCategory.MUSCLE_RELAXANTS,
    indications: ["Blesková sekvenční intubace (RSI)", "Řešení závažného laryngospasmu"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 1.0,
    standardDoseMaxPerKg: 1.5,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 50.0, label: "50 mg/ml (100 mg ve 2 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: ["Hyperkalémie", "Popáleniny > 24h", "Denervační nervosvalová onemocnění", "Anamnéza maligní hypertermie"],
    mainInteractions: ["Snížená hladina pseudocholinesterázy prodlužuje blokádu"],
    administrationRoute: "i.v. rychlý bolus",
    onsetAndDuration: "Nástup: 30–60 s | Trvání: 5–10 min",
    spkSourceUrlOrName: "SPC Succinylcholin Biotika SÚKL (kod 0000160)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "rocuronium",
    genericName: "Rokuronium bromide",
    tradeNamesCz: ["Esmeron", "Rocuronium Kabi"],
    category: DrugCategory.MUSCLE_RELAXANTS,
    indications: ["Facilitace intubace", "Svalová relaxace v celkové anestezii"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    obesityWeightBasisOverride: WeightBasis.IBW,
    standardDoseMinPerKg: 0.6,
    standardDoseMaxPerKg: 1.2, // 0.6 standard, 1.2 RSI
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 10.0, label: "10 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    hepaticAdjustmentNotice: "Mírně prodloužené trvání účinku u jaterní insuficience.",
    contraindications: ["Hypersenzitivita na rokuronium nebo bromidy"],
    mainInteractions: ["Inhalační anestetika potencují hloubku a trvání bloku"],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 60 s (90 s při 0.6 mg/kg) | Trvání: 30–45 min (RSI 60–90 min)",
    spkSourceUrlOrName: "ASA Practice Advisory NMB 2023 & SPC Esmeron SÚKL (kod 0015622)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "cisatracurium",
    genericName: "Cisatrakurium",
    tradeNamesCz: ["Nimbex"],
    category: DrugCategory.MUSCLE_RELAXANTS,
    indications: ["Svalová relaxace u renálního a jaterního selhání"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.IBW,
    standardDoseMinPerKg: 0.15,
    standardDoseMaxPerKg: 0.2,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 2.0, label: "2 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    renalAdjustmentNotice: "Uvolňování probíhá Hofmannovou eliminací, nezávisle na ledvinách a játrech.",
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 2-3 min | Trvání: 40-55 min",
    spkSourceUrlOrName: "SPC Nimbex SÚKL (kod 0015620)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "atracurium",
    genericName: "Atrakurium",
    tradeNamesCz: ["Tracrium"],
    category: DrugCategory.MUSCLE_RELAXANTS,
    indications: ["Svalová relaxace v anestezii"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.IBW,
    standardDoseMinPerKg: 0.3,
    standardDoseMaxPerKg: 0.6,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 10.0, label: "10 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 2 min | Trvání: 30-40 min",
    spkSourceUrlOrName: "SPC Tracrium SÚKL (kod 0000210)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "vecuronium",
    genericName: "Vekuronium",
    tradeNamesCz: ["Norcuron"],
    category: DrugCategory.MUSCLE_RELAXANTS,
    indications: ["Svalová relaxace"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.IBW,
    standardDoseMinPerKg: 0.08,
    standardDoseMaxPerKg: 0.10,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 4.0, label: "4 mg/ml po rozpustení" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 2-3 min | Trvání: 30-40 min",
    spkSourceUrlOrName: "SPC Norcuron SÚKL (kod 0015621)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 5. REVERSAL AGENTS
  // ==========================================
  {
    id: "sugammadex",
    genericName: "Sugammadex",
    tradeNamesCz: ["Bridion"],
    category: DrugCategory.REVERSAL_AGENTS,
    indications: ["Okamžitá nebo rutinní reverze neuromuscularní blokády (Rokuronium / Vekuronium)"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 2.0,
    standardDoseMaxPerKg: 16.0, // 2.0 moderate, 4.0 deep, 16.0 emergency
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 100.0, label: "100 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    renalAdjustmentNotice: "Nedoporučuje se u těžkého selhání ledvin (GFR < 30 ml/min).",
    contraindications: ["Hypersenzitivita na sugammadex"],
    mainInteractions: ["Inaktivuje hormonální antikoncepci (ekvivalent vynechání 1 dávky)"],
    administrationRoute: "i.v. rychlý bolus během 10 sekund",
    onsetAndDuration: "Obnovení TOF ratio > 0.9 do 1.5–3 minut",
    spkSourceUrlOrName: "SPC Bridion SÚKL (kod 0149200) & ASA Guidelines 2023",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "neostigmin",
    genericName: "Neostigmin",
    tradeNamesCz: ["Syntostigmin"],
    category: DrugCategory.REVERSAL_AGENTS,
    indications: ["Reverze nedepolarizující blokády po odeznění na T2"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.03,
    standardDoseMaxPerKg: 0.05,
    maxAbsoluteDoseMg: 5.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 0.5, label: "0.5 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: ["Vždy podávat s Atropinem (0.5 - 1.0 mg) k prevenci závažné bradykardie"],
    administrationRoute: "i.v. pomalý bolus",
    onsetAndDuration: "Nástup: 10-15 min | Trvání: 2-3 h",
    spkSourceUrlOrName: "SPC Syntostigmin SÚKL (kod 0000610)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "atropin",
    genericName: "Atropin",
    tradeNamesCz: ["Atropin Biotika"],
    category: DrugCategory.REVERSAL_AGENTS,
    indications: ["Prevence muskarinových účinků neostigminu", "Symptomatická sinusová bradykardie"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.01,
    standardDoseMaxPerKg: 0.02,
    maxAbsoluteDoseMg: 2.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 0.5, label: "0.5 mg/ml" },
      { concentrationMgMl: 1.0, label: "1.0 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1-2 min | Trvání: 2-4 h",
    spkSourceUrlOrName: "SPC Atropin Biotika SÚKL (kod 0000520)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "flumazenil",
    genericName: "Flumazenil",
    tradeNamesCz: ["Anexate"],
    category: DrugCategory.REVERSAL_AGENTS,
    indications: ["Reverze centrálních účinků benzodiazepinů"],
    calculationType: CalculationType.BOLUS_FIXED_MG,
    defaultWeightBasis: WeightBasis.FIXED,
    standardDoseMinPerKg: 0.2,
    standardDoseMaxPerKg: 0.3,
    fixedDoseMinMg: 0.2,
    fixedDoseMaxMg: 0.5,
    maxAbsoluteDoseMg: 2.0,
    unitLabel: "mg",
    concentrations: [
      { concentrationMgMl: 0.1, label: "0.1 mg/ml (0.5 mg ve 5 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus over 15 s",
    onsetAndDuration: "Nástup: 1-2 min | Trvání: 1-2 h",
    spkSourceUrlOrName: "SPC Anexate SÚKL (kod 0092414)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "naloxon",
    genericName: "Naloxon",
    tradeNamesCz: ["Naloxone WZF"],
    category: DrugCategory.REVERSAL_AGENTS,
    indications: ["Kompletní nebo částečná reverze dechového útlumu způsobeného opioidy"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.001,
    standardDoseMaxPerKg: 0.004,
    maxAbsoluteDoseMg: 0.4,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 0.4, label: "0.4 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1-2 min | Trvání: 30-45 min",
    spkSourceUrlOrName: "SPC Naloxone SÚKL (kod 0000400)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 6. SEDATIVES & BENZODIAZEPINES
  // ==========================================
  {
    id: "midazolam",
    genericName: "Midazolam",
    tradeNamesCz: ["Dormicum", "Midazolam Accord"],
    category: DrugCategory.SEDATIVES_BENZOS,
    indications: ["Anxiolytická premedikace", "Procedurální sedace", "Anestetická sedace"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.02,
    standardDoseMaxPerKg: 0.05,
    maxAbsoluteDoseMg: 5.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 1.0, label: "1 mg/ml (5 mg ve 5 ml)" },
      { concentrationMgMl: 5.0, label: "5 mg/ml (15 mg ve 3 ml)" }
    ],
    geriatricDoseReductionPercent: 50,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 2-3 min | Trvání: 45-60 min",
    spkSourceUrlOrName: "SPC Dormicum SÚKL (kod 0015013)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "diazepam",
    genericName: "Diazepam",
    tradeNamesCz: ["Apaurin", "Diazepam Desitin"],
    category: DrugCategory.SEDATIVES_BENZOS,
    indications: ["Sedace", "Křečové stavy"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.1,
    standardDoseMaxPerKg: 0.2,
    maxAbsoluteDoseMg: 10.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 5.0, label: "5 mg/ml (10 mg ve 2 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 3-5 min | Trvání: 2-4 h",
    spkSourceUrlOrName: "SPC Apaurin SÚKL (kod 0000080)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "dexmedetomidine",
    genericName: "Dexmedetomidin",
    tradeNamesCz: ["Dexdor"],
    category: DrugCategory.SEDATIVES_BENZOS,
    indications: ["Procedurální sedace", "Sedace na JIP se zachovanou ventilací"],
    calculationType: CalculationType.CONTINUOUS_MCG_KG_HR,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.2,
    standardDoseMaxPerKg: 1.0,
    unitLabel: "µg/kg/h",
    concentrations: [
      { concentrationMgMl: 0.004, label: "4 µg/ml po naředění" }
    ],
    geriatricDoseReductionPercent: 30,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. kontinuální infuze",
    onsetAndDuration: "Nástup: 10-15 min | Trvání: 1-2 h po vypnutí",
    spkSourceUrlOrName: "SPC Dexdor SÚKL (kod 0186981)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 7. LOCAL ANESTHETICS
  // ==========================================
  {
    id: "bupivacaine",
    genericName: "Bupivakain",
    tradeNamesCz: ["Marcaine 0.5%", "Marcaine Spinal 0.5%"],
    category: DrugCategory.LOCAL_ANESTHETICS,
    indications: ["Epidurální blokáda", "Spinální anestezie", "Periferní nervové blokády"],
    calculationType: CalculationType.LOCAL_ANESTHETIC_CONCENTRATION,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 1.5,
    standardDoseMaxPerKg: 2.0,
    maxAbsoluteDoseMg: 150.0, // Absolute safe limit without epinephrine
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 2.5, label: "0.25% (2.5 mg/ml)" },
      { concentrationMgMl: 5.0, label: "0.5% (5.0 mg/ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: ["I.V. podání (vysoká kardiotoxicita)", "Těžká porucha převodního systému srdečního"],
    mainInteractions: ["Riziko LAST (Local Anesthetic Systemic Toxicity) - mít připraven Intralipid 20%"],
    administrationRoute: "Perineurálně / Epidurálně / Subarachnoidálně",
    onsetAndDuration: "Nástup: 10–20 min | Trvání: 3–6 hodin",
    spkSourceUrlOrName: "ASRA & ESAIC Practice Advisory on LAST 2024 & SPC Marcaine (kod 0000300)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "lidocaine",
    genericName: "Lidokain",
    tradeNamesCz: ["Lidocain Biotika 1%", "Lidocain Biotika 2%"],
    category: DrugCategory.LOCAL_ANESTHETICS,
    indications: ["Infiltrační anestezie", "Periferní blokády", "Antiarytmikum (Kmitání komor)"],
    calculationType: CalculationType.LOCAL_ANESTHETIC_CONCENTRATION,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 3.0,
    standardDoseMaxPerKg: 5.0,
    maxAbsoluteDoseMg: 300.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 10.0, label: "1% (10 mg/ml)" },
      { concentrationMgMl: 20.0, label: "2% (20 mg/ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "Infiltračně / Perineurálně / i.v.",
    onsetAndDuration: "Nástup: 2-5 min | Trvání: 1-2 h",
    spkSourceUrlOrName: "SPC Lidocain Biotika SÚKL (kod 0000200)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "ropivacaine",
    genericName: "Ropivakain",
    tradeNamesCz: ["Naropin"],
    category: DrugCategory.LOCAL_ANESTHETICS,
    indications: ["Epidurální analgezie", "Svodná anestezie a pooperační bloky"],
    calculationType: CalculationType.LOCAL_ANESTHETIC_CONCENTRATION,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 2.0,
    standardDoseMaxPerKg: 3.0,
    maxAbsoluteDoseMg: 225.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 2.0, label: "0.2% (2 mg/ml)" },
      { concentrationMgMl: 5.0, label: "0.5% (5 mg/ml)" },
      { concentrationMgMl: 7.5, label: "0.75% (7.5 mg/ml)" },
      { concentrationMgMl: 10.0, label: "1.0% (10 mg/ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "Epidurálně / Perineurálně",
    onsetAndDuration: "Nástup: 10-15 min | Trvání: 4-8 h",
    spkSourceUrlOrName: "SPC Naropin SÚKL (kod 0015030)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 8. VASOPRESSORS & INOTROPES
  // ==========================================
  {
    id: "noradrenaline",
    genericName: "Noradrenalin",
    tradeNamesCz: ["Noradrenalin Léčiva"],
    category: DrugCategory.VASOPRESSORS_INOTROPES,
    indications: ["Vazoplegický šok", "Hypotenze v celkové/svodné anestezii"],
    calculationType: CalculationType.CONTINUOUS_MCG_KG_MIN,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.01,
    standardDoseMaxPerKg: 0.25,
    unitLabel: "µg/kg/min",
    concentrations: [
      { concentrationMgMl: 0.02, label: "20 µg/ml (1 mg do 50 ml)" },
      { concentrationMgMl: 0.04, label: "40 µg/ml (2 mg do 50 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. kontinuální infuze (centrální katetr)",
    onsetAndDuration: "Nástup: 30 s | Trvání: 1-2 min po zastavení",
    spkSourceUrlOrName: "SPC Noradrenalin Léčiva SÚKL (kod 0000500)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "adrenaline",
    genericName: "Adrenalin",
    tradeNamesCz: ["Adrenalin Léčiva"],
    category: DrugCategory.VASOPRESSORS_INOTROPES,
    indications: ["Anafylaktický šok", "Kardiogenní šok", "Kardiopulmonální resuscitace"],
    calculationType: CalculationType.CONTINUOUS_MCG_KG_MIN,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.01,
    standardDoseMaxPerKg: 0.1,
    unitLabel: "µg/kg/min",
    concentrations: [
      { concentrationMgMl: 0.02, label: "20 µg/ml (1 mg do 50 ml)" },
      { concentrationMgMl: 1.0, label: "1 mg/ml (1:1000 neředěný)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus / kontinuální infuze",
    onsetAndDuration: "Okamžitý nástup | Krátké trvání",
    spkSourceUrlOrName: "SPC Adrenalin Léčiva SÚKL (kod 0000100)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "ephedrine",
    genericName: "Efedrin",
    tradeNamesCz: ["Ephedrin Biotika"],
    category: DrugCategory.VASOPRESSORS_INOTROPES,
    indications: ["Arteriální hypotenze s bradykardií po indukci"],
    calculationType: CalculationType.BOLUS_FIXED_MG,
    defaultWeightBasis: WeightBasis.FIXED,
    fixedDoseMinMg: 5.0,
    fixedDoseMaxMg: 10.0,
    standardDoseMinPerKg: 0.07,
    standardDoseMaxPerKg: 0.15,
    maxAbsoluteDoseMg: 50.0,
    unitLabel: "mg",
    concentrations: [
      { concentrationMgMl: 5.0, label: "5 mg/ml (50 mg do 10 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1-2 min | Trvání: 10-15 min",
    spkSourceUrlOrName: "SPC Ephedrin Biotika SÚKL (kod 0000180)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "phenylephrine",
    genericName: "Fenylefrin",
    tradeNamesCz: ["Phenylephrine Kalceks"],
    category: DrugCategory.VASOPRESSORS_INOTROPES,
    indications: ["Vazoplegická hypotenze při normální/zvýšené TF"],
    calculationType: CalculationType.BOLUS_FIXED_MCG,
    defaultWeightBasis: WeightBasis.FIXED,
    fixedDoseMinMg: 50.0, // 50 µg
    fixedDoseMaxMg: 100.0, // 100 µg
    standardDoseMinPerKg: 0.5,
    standardDoseMaxPerKg: 1.5,
    unitLabel: "µg",
    concentrations: [
      { concentrationMgMl: 0.1, label: "100 µg/ml (0.1 mg/ml po ředění)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1 min | Trvání: 5 min",
    spkSourceUrlOrName: "SPC Phenylephrine SÚKL (kod 0233010)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "dobutamine",
    genericName: "Dobutamin",
    tradeNamesCz: ["Dobutamin Admeda"],
    category: DrugCategory.VASOPRESSORS_INOTROPES,
    indications: ["Kardiogenní šok", "Low-output syndrom"],
    calculationType: CalculationType.CONTINUOUS_MCG_KG_MIN,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 2.5,
    standardDoseMaxPerKg: 10.0,
    unitLabel: "µg/kg/min",
    concentrations: [
      { concentrationMgMl: 5.0, label: "5000 µg/ml (250 mg do 50 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. kontinuální infuze",
    onsetAndDuration: "Nástup: 1-2 min | Trvání: 5-10 min po zastavení",
    spkSourceUrlOrName: "SPC Dobutamin Admeda SÚKL (kod 0000150)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "vasopressin",
    genericName: "Vazopresin",
    tradeNamesCz: ["Empressin"],
    category: DrugCategory.VASOPRESSORS_INOTROPES,
    indications: ["Refrakterní septický nebo vasoplegický šok"],
    calculationType: CalculationType.CONTINUOUS_MCG_KG_MIN,
    defaultWeightBasis: WeightBasis.FIXED,
    standardDoseMinPerKg: 0.01,
    standardDoseMaxPerKg: 0.04,
    unitLabel: "IU/min",
    concentrations: [
      { concentrationMgMl: 0.4, label: "0.4 IU/ml (20 IU do 50 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. kontinuální infuze",
    onsetAndDuration: "Okamžitý nástup",
    spkSourceUrlOrName: "SPC Empressin SÚKL (kod 0210190)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 9. ANTIEMETICS
  // ==========================================
  {
    id: "ondansetron",
    genericName: "Ondansetron",
    tradeNamesCz: ["Zofran", "Ondansetron Accord"],
    category: DrugCategory.ANTIEMETICS,
    indications: ["Prevence a léčba pooperační nauzey a zvracení (PONV)"],
    calculationType: CalculationType.BOLUS_FIXED_MG,
    defaultWeightBasis: WeightBasis.FIXED,
    fixedDoseMinMg: 4.0,
    fixedDoseMaxMg: 8.0,
    standardDoseMinPerKg: 0.1,
    standardDoseMaxPerKg: 0.15,
    maxAbsoluteDoseMg: 8.0,
    unitLabel: "mg",
    concentrations: [
      { concentrationMgMl: 2.0, label: "2 mg/ml (4 mg ve 2 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    pediatricAdjustmentNotice: "Děti: 0.1 mg/kg i.v. (max 4.0 mg)",
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. pomalý bolus (konec operace)",
    onsetAndDuration: "Trvání: 4–8 h",
    spkSourceUrlOrName: "SPC Ondansetron SÚKL (kod 0015010) & SAMBA PONV Guidelines 2023",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "dexamethasone",
    genericName: "Dexamethason",
    tradeNamesCz: ["Dexamethasone Kalceks"],
    category: DrugCategory.ANTIEMETICS,
    indications: ["Profylaxe PONV při indukci", "Analgetický ko-medikace"],
    calculationType: CalculationType.BOLUS_FIXED_MG,
    defaultWeightBasis: WeightBasis.FIXED,
    fixedDoseMinMg: 4.0,
    fixedDoseMaxMg: 8.0,
    standardDoseMinPerKg: 0.1,
    standardDoseMaxPerKg: 0.15,
    maxAbsoluteDoseMg: 10.0,
    unitLabel: "mg",
    concentrations: [
      { concentrationMgMl: 4.0, label: "4 mg/ml (8 mg ve 2 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus (při indukci)",
    onsetAndDuration: "Dlouhé trvání (>24 h)",
    spkSourceUrlOrName: "SPC Dexamethasone Kalceks SÚKL (kod 0233020)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "droperidol",
    genericName: "Droperidol",
    tradeNamesCz: ["Droperidol Kalceks"],
    category: DrugCategory.ANTIEMETICS,
    indications: ["Profylaxe a terapie PONV drug-resistant"],
    calculationType: CalculationType.BOLUS_FIXED_MG,
    defaultWeightBasis: WeightBasis.FIXED,
    fixedDoseMinMg: 0.625,
    fixedDoseMaxMg: 1.25,
    standardDoseMinPerKg: 0.015,
    standardDoseMaxPerKg: 0.025,
    maxAbsoluteDoseMg: 2.5,
    unitLabel: "mg",
    concentrations: [
      { concentrationMgMl: 2.5, label: "2.5 mg/ml (1.25 mg v 0.5 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: ["Prodloužený QT interval", "Parkinsonova choroba"],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 2-5 min | Trvání: 2-4 h",
    spkSourceUrlOrName: "SPC Droperidol SÚKL (kod 0233030)",
    lastVerificationDate: "2026-08-01"
  },

  // ==========================================
  // 10. OTHER PERIOPERATIVE DRUGS
  // ==========================================
  {
    id: "glycopyrronium",
    genericName: "Glykopyrolát",
    tradeNamesCz: ["Glycopyrronium bromide"],
    category: DrugCategory.OTHER_PERIOPERATIVE,
    indications: ["Snížení sekrece v dýchacích cestách", "Prevence bradykardie"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 0.004,
    standardDoseMaxPerKg: 0.01,
    maxAbsoluteDoseMg: 0.4,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 0.2, label: "0.2 mg/ml" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. bolus",
    onsetAndDuration: "Nástup: 1 min | Trvání: 4-6 h",
    spkSourceUrlOrName: "SPC Glycopyrronium SÚKL (kod 0233040)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "tranexamic_acid",
    genericName: "Kyselina tranexamová",
    tradeNamesCz: ["Exacyl"],
    category: DrugCategory.OTHER_PERIOPERATIVE,
    indications: ["Prevence a léčba krvácení v perioperativě (Kardiologie/Trauma/Ortopedie)"],
    calculationType: CalculationType.BOLUS_MG_KG,
    defaultWeightBasis: WeightBasis.TBW,
    standardDoseMinPerKg: 10.0,
    standardDoseMaxPerKg: 15.0,
    maxAbsoluteDoseMg: 1000.0,
    unitLabel: "mg/kg",
    concentrations: [
      { concentrationMgMl: 100.0, label: "100 mg/ml (500 mg v 5 ml)" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: [],
    mainInteractions: [],
    administrationRoute: "i.v. pomalý bolus over 10-15 min",
    onsetAndDuration: "Trvání: 3-4 h",
    spkSourceUrlOrName: "SPC Exacyl SÚKL (kod 0000320)",
    lastVerificationDate: "2026-08-01"
  },
  {
    id: "cefazolin",
    genericName: "Cefazolin",
    tradeNamesCz: ["Cefazolin Sandoz"],
    category: DrugCategory.OTHER_PERIOPERATIVE,
    indications: ["Antibiotická profylaxe v chirurgii"],
    calculationType: CalculationType.BOLUS_FIXED_MG,
    defaultWeightBasis: WeightBasis.FIXED,
    fixedDoseMinMg: 1000.0,
    fixedDoseMaxMg: 2000.0, // 3000 mg if weight > 120 kg
    standardDoseMinPerKg: 15.0,
    standardDoseMaxPerKg: 30.0,
    unitLabel: "mg",
    concentrations: [
      { concentrationMgMl: 100.0, label: "100 mg/ml po rozpustení" }
    ],
    geriatricDoseReductionPercent: 0,
    contraindications: ["Alergie na beta-laktamy"],
    mainInteractions: [],
    administrationRoute: "i.v. bolus (30 min před řezem)",
    onsetAndDuration: "Trvání: 4–6 h",
    spkSourceUrlOrName: "SPC Cefazolin Sandoz SÚKL & ČSARIM Guidelines",
    lastVerificationDate: "2026-08-01"
  }
];

export function findDrugsByQuery(query: string): DrugDefinition[] {
  const q = query.toLowerCase().trim();
  if (!q || q === "všechny léky" || q === "vse") return allDrugs;

  return allDrugs.filter(
    (drug) =>
      drug.genericName.toLowerCase().includes(q) ||
      drug.tradeNamesCz.some((trade) => trade.toLowerCase().includes(q)) ||
      drug.id.toLowerCase().includes(q)
  );
}

export function getDrugsByCategory(category: DrugCategory): DrugDefinition[] {
  return allDrugs.filter((d) => d.category === category);
}
