package com.example.data.database

import com.example.data.model.CalculationType
import com.example.data.model.ConcentrationOption
import com.example.data.model.DrugCategory
import com.example.data.model.DrugDefinition
import com.example.data.model.WeightBasis

/**
 * Structured Anesthesia Drug Database for Czech Clinical Practice.
 * Separated data registry containing SPC (SÚKL) and Guideline backed drug definitions.
 */
object DrugRegistry {

    val allDrugs: List<DrugDefinition> = listOf(

        // ==========================================
        // 1. IV ANESTHETICS
        // ==========================================
        DrugDefinition(
            id = "propofol",
            genericName = "Propofol",
            tradeNamesCz = listOf("Diprivan", "Propofol Fresenius", "Propofol Lipuro"),
            category = DrugCategory.IV_ANESTHETICS,
            indications = listOf("Úvod do celkové anestezie", "Udržování anestezie", "Sedace v intenzivní péči"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            obesityWeightBasisOverride = WeightBasis.LBM,
            standardDoseMinPerKg = 1.5f,
            standardDoseMaxPerKg = 2.5f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(10.0f, "1% (10 mg/ml)"),
                ConcentrationOption(20.0f, "2% (20 mg/ml)")
            ),
            geriatricDoseReductionPercent = 35f,
            pediatricAdjustmentNotice = "Děti > 8 let vyžadují vyšší dávku (2.5 - 3.5 mg/kg TBW) pro větší distribuční objem.",
            hepaticAdjustmentNotice = "Redukce rychlosti titrace u těžké cirhózy.",
            contraindications = listOf("Anamnéza těžké alergie na sóju nebo vaječný lecithin", "Děti < 16 let k sedaci na JIP (propofolový infuzní syndrom PRIS)"),
            mainInteractions = listOf("Synergismus s opioidy a benzodiazepiny (těžká hypotenze/apnoe)"),
            administrationRoute = "i.v. pomalý bolus / titračně (40 mg / 10 s)",
            onsetAndDuration = "Nástup: 30–45 s | Trvání: 5–10 min",
            spkSourceUrlOrName = "SPC Propofol 1% SÚKL (kod 0018168) & ESAIC Guidelines 2025"
        ),

        DrugDefinition(
            id = "thiopental",
            genericName = "Thiopental",
            tradeNamesCz = listOf("Thiopental Valeant"),
            category = DrugCategory.IV_ANESTHETICS,
            indications = listOf("Bleskový úvod do celkové anestezie (RSI)", "Neuroanestezie - redukce ICP"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            obesityWeightBasisOverride = WeightBasis.LBM,
            standardDoseMinPerKg = 3.0f,
            standardDoseMaxPerKg = 5.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(25.0f, "2.5% (25 mg/ml - 500 mg ve 20 ml)")
            ),
            geriatricDoseReductionPercent = 30f,
            contraindications = listOf("Porfyrie", "Těžký šok a závažné srdeční selhání"),
            mainInteractions = listOf("Precipitace při smíchání s kyselými roztoky (neuromuskulární blokátory)"),
            administrationRoute = "i.v. bolus",
            onsetAndDuration = "Nástup: 30 s | Trvání: 5–10 min",
            spkSourceUrlOrName = "SPC Thiopental Valeant SÚKL (kod 0000600)"
        ),

        DrugDefinition(
            id = "etomidat",
            genericName = "Etomidat",
            tradeNamesCz = listOf("Hypnomidate"),
            category = DrugCategory.IV_ANESTHETICS,
            indications = listOf("Úvod do anestezie u kardiovaskulárně nestabilních pacientů"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.2f,
            standardDoseMaxPerKg = 0.3f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(2.0f, "2 mg/ml (20 mg v 10 ml)")
            ),
            geriatricDoseReductionPercent = 20f,
            contraindications = listOf("Inhibice nadledvin (nevhodný k dlouhodobé infuzi)"),
            mainInteractions = listOf("Potencuje útlum dýchání opioidů"),
            administrationRoute = "i.v. pomalý bolus (přes 30-60 s)",
            onsetAndDuration = "Nástup: 30–45 s | Trvání: 4–8 min",
            spkSourceUrlOrName = "SPC Hypnomidate SÚKL (kod 0093630)"
        ),

        DrugDefinition(
            id = "ketamin",
            genericName = "Ketamin",
            tradeNamesCz = listOf("Calypsol", "Ketanest"),
            category = DrugCategory.IV_ANESTHETICS,
            indications = listOf("Disociativní anestezie u šoku", "Analgetická sedace u bronchospasmu", "Traumata v terénu"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 1.0f,
            standardDoseMaxPerKg = 2.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(10.0f, "1% (10 mg/ml)"),
                ConcentrationOption(50.0f, "5% (50 mg/ml)")
            ),
            geriatricDoseReductionPercent = 25f,
            contraindications = listOf("Nekompenzovaná hypertenze", "Eklampsie", "Závažná ICHS"),
            mainInteractions = listOf("Sympatomimetický účinek potencuje arytmie halogenovaných anestetik"),
            administrationRoute = "i.v. pomalý bolus / i.m. (4-8 mg/kg)",
            onsetAndDuration = "Nástup i.v.: 30 s | Trvání: 10–15 min",
            spkSourceUrlOrName = "SPC Calypsol SÚKL (kod 0002479)"
        ),

        // ==========================================
        // 2. INHALATION ANESTHETICS
        // ==========================================
        DrugDefinition(
            id = "sevofluran",
            genericName = "Sevofluran",
            tradeNamesCz = listOf("Sevorane"),
            category = DrugCategory.INHALATION_ANESTHETICS,
            indications = listOf("Inhalační úvod a udržování celkové anestezie"),
            calculationType = CalculationType.INHALATION_MAC_PERCENT,
            defaultWeightBasis = WeightBasis.FIXED,
            standardDoseMinPerKg = 1.8f,
            standardDoseMaxPerKg = 2.2f,
            unitLabel = "% vol / MAC",
            geriatricDoseReductionPercent = 25f,
            pediatricAdjustmentNotice = "1 MAC u kojenců/dětí = 2.5 - 2.8% vol.",
            contraindications = listOf("Anamnéza maligní hypertermie", "Známá genetická susceptibilita"),
            mainInteractions = listOf("Potencuje účinek nedepolarizujících svalových relaxancií"),
            administrationRoute = "Inhalačně z kalibrovaného odpařovače",
            onsetAndDuration = "Rychlý úvod a velmi rychlé zotavení",
            spkSourceUrlOrName = "SPC Sevorane SÚKL (kod 0015029)"
        ),

        DrugDefinition(
            id = "desfluran",
            genericName = "Desfluran",
            tradeNamesCz = listOf("Suprane"),
            category = DrugCategory.INHALATION_ANESTHETICS,
            indications = listOf("Udržování celkové anestezie u dospělých a obézních pacientů"),
            calculationType = CalculationType.INHALATION_MAC_PERCENT,
            defaultWeightBasis = WeightBasis.FIXED,
            standardDoseMinPerKg = 6.0f,
            standardDoseMaxPerKg = 7.3f,
            unitLabel = "% vol / MAC",
            geriatricDoseReductionPercent = 20f,
            contraindications = listOf("Maligní hypertermie", "Inhalační úvod u dětí (dráždivost dýchacích cest)"),
            mainInteractions = listOf("Sympatická stimulace při rychlém navýšení koncentrace"),
            administrationRoute = "Inhalačně ze speciálního vyhřívaného odpařovače (Tec 6)",
            onsetAndDuration = "Extrémně rychlé zotavení nezávislé na délce anestezie",
            spkSourceUrlOrName = "SPC Suprane SÚKL (kod 0015027)"
        ),

        DrugDefinition(
            id = "isofluran",
            genericName = "Isofluran",
            tradeNamesCz = listOf("Forane"),
            category = DrugCategory.INHALATION_ANESTHETICS,
            indications = listOf("Udržování celkové anestezie"),
            calculationType = CalculationType.INHALATION_MAC_PERCENT,
            defaultWeightBasis = WeightBasis.FIXED,
            standardDoseMinPerKg = 1.15f,
            standardDoseMaxPerKg = 1.50f,
            unitLabel = "% vol / MAC",
            geriatricDoseReductionPercent = 20f,
            contraindications = listOf("Maligní hypertermie"),
            mainInteractions = listOf("Potencuje účinek nedepolarizujících myorelaxancií"),
            administrationRoute = "Inhalačně z odpařovače",
            onsetAndDuration = "Středně rychlý úvod i zotavení",
            spkSourceUrlOrName = "SPC Forane SÚKL (kod 0015028)"
        ),

        // ==========================================
        // 3. OPIOIDS
        // ==========================================
        DrugDefinition(
            id = "fentanyl",
            genericName = "Fentanyl",
            tradeNamesCz = listOf("Fentanyl Torrex", "Fentanyl Kalceks"),
            category = DrugCategory.OPIOIDS,
            indications = listOf("Intraoperační analgezie", "Opioidní složka v celkové anestezii"),
            calculationType = CalculationType.BOLUS_MCG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            obesityWeightBasisOverride = WeightBasis.IBW,
            standardDoseMinPerKg = 1.0f,
            standardDoseMaxPerKg = 3.0f,
            unitLabel = "µg/kg",
            concentrations = listOf(
                ConcentrationOption(0.05f, "0.05 mg/ml (50 µg/ml)")
            ),
            geriatricDoseReductionPercent = 30f,
            contraindications = listOf("Těžká dechová nedostatečnost bez zajištěných dýchacích cest"),
            mainInteractions = listOf("Potencuje útlum dýchání s benzodiazepiny a anestetiky"),
            administrationRoute = "i.v. pomalý bolus (2–3 min před intubací)",
            onsetAndDuration = "Nástup: 2–3 min | Trvání: 30–60 min",
            spkSourceUrlOrName = "SPC Fentanyl Torrex SÚKL (kod 0084398)"
        ),

        DrugDefinition(
            id = "sufentanil",
            genericName = "Sufentanil",
            tradeNamesCz = listOf("Sufenta", "Sufentanil Torrex"),
            category = DrugCategory.OPIOIDS,
            indications = listOf("Silná analgezie pro kardioanestezii a rozsáhlé výkony"),
            calculationType = CalculationType.BOLUS_MCG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            obesityWeightBasisOverride = WeightBasis.IBW,
            standardDoseMinPerKg = 0.15f,
            standardDoseMaxPerKg = 0.5f,
            unitLabel = "µg/kg",
            concentrations = listOf(
                ConcentrationOption(0.005f, "5 µg/ml (0.005 mg/ml)"),
                ConcentrationOption(0.050f, "50 µg/ml (0.05 mg/ml Forte)")
            ),
            geriatricDoseReductionPercent = 30f,
            contraindications = listOf("Těžký útlum dýchacího centra"),
            mainInteractions = listOf("Tuhost hrudní stěny při rychlém bolusovém podání"),
            administrationRoute = "i.v. bolus",
            onsetAndDuration = "Nástup: 1–2 min | Trvání: 30–45 min",
            spkSourceUrlOrName = "SPC Sufenta SÚKL (kod 0092411)"
        ),

        DrugDefinition(
            id = "remifentanil",
            genericName = "Remifentanil",
            tradeNamesCz = listOf("Ultiva"),
            category = DrugCategory.OPIOIDS,
            indications = listOf("Analgezie u TIVA/TCI anestezie", "Intraoperační kontinuální analgezie"),
            calculationType = CalculationType.CONTINUOUS_MCG_KG_MIN,
            defaultWeightBasis = WeightBasis.IBW,
            standardDoseMinPerKg = 0.1f,
            standardDoseMaxPerKg = 0.5f,
            unitLabel = "µg/kg/min",
            concentrations = listOf(
                ConcentrationOption(0.02f, "20 µg/ml (1 mg do 50 ml)"),
                ConcentrationOption(0.05f, "50 µg/ml (2.5 mg do 50 ml)")
            ),
            geriatricDoseReductionPercent = 50f,
            contraindications = listOf("Epidurální a spinální podání (obsahuje glycine)"),
            mainInteractions = listOf("Rychlé odeznění – nutno podat dlouhodobé analgetikum před ukončením"),
            administrationRoute = "i.v. kontinuální infuze dávkovacím čerpadlem",
            onsetAndDuration = "Nástup: 1–2 min | Trvání: 3–5 min po zastavení infuze",
            spkSourceUrlOrName = "SPC Ultiva SÚKL (kod 0013622)"
        ),

        DrugDefinition(
            id = "alfentanil",
            genericName = "Alfentanil",
            tradeNamesCz = listOf("Rapifen"),
            category = DrugCategory.OPIOIDS,
            indications = listOf("Analgezie pro krátké výkony a intubaci"),
            calculationType = CalculationType.BOLUS_MCG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 10.0f,
            standardDoseMaxPerKg = 20.0f,
            unitLabel = "µg/kg",
            concentrations = listOf(
                ConcentrationOption(0.5f, "0.5 mg/ml (500 µg/ml)")
            ),
            geriatricDoseReductionPercent = 30f,
            spkSourceUrlOrName = "SPC Rapifen SÚKL (kod 0084397)"
        ),

        DrugDefinition(
            id = "morfin",
            genericName = "Morfin",
            tradeNamesCz = listOf("Morphin Biotika"),
            category = DrugCategory.OPIOIDS,
            indications = listOf("Pooperační analgezie"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.05f,
            standardDoseMaxPerKg = 0.1f,
            unitLabel = "mg/kg",
            maxAbsoluteDoseMg = 10f,
            concentrations = listOf(
                ConcentrationOption(10.0f, "10 mg/ml")
            ),
            geriatricDoseReductionPercent = 30f,
            renalAdjustmentNotice = "Akumulace aktivního metabolitu M6G u renálního selhání.",
            spkSourceUrlOrName = "SPC Morphin Biotika SÚKL (kod 0001165)"
        ),

        DrugDefinition(
            id = "piritramid",
            genericName = "Piritramid",
            tradeNamesCz = listOf("Dipidolor"),
            category = DrugCategory.OPIOIDS,
            indications = listOf("Středně těžká až těžká pooperační bolest"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.1f,
            standardDoseMaxPerKg = 0.2f,
            unitLabel = "mg/kg",
            maxAbsoluteDoseMg = 15f,
            concentrations = listOf(
                ConcentrationOption(7.5f, "7.5 mg/ml (15 mg ve 2 ml)")
            ),
            spkSourceUrlOrName = "SPC Dipidolor SÚKL (kod 0008400)"
        ),

        // ==========================================
        // 4. MUSCLE RELAXANTS
        // ==========================================
        DrugDefinition(
            id = "suxamethonium",
            genericName = "Sukcinylcholin / Suxamethonium",
            tradeNamesCz = listOf("Succinylcholin Biotika"),
            category = DrugCategory.MUSCLE_RELAXANTS,
            indications = listOf("Blesková sekvenční intubace (RSI)", "Řešení závažného laryngospasmu"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 1.0f,
            standardDoseMaxPerKg = 1.5f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(50.0f, "50 mg/ml (100 mg ve 2 ml)")
            ),
            contraindications = listOf("Hyperkalémie", "Popáleniny > 24h", "Denervační nervosvalová onemocnění", "Anamnéza maligní hypertermie"),
            mainInteractions = listOf("Snížená hladina pseudocholinesterázy prodlužuje blokádu"),
            administrationRoute = "i.v. rychlý bolus",
            onsetAndDuration = "Nástup: 30–60 s | Trvání: 5–10 min",
            spkSourceUrlOrName = "SPC Succinylcholin Biotika SÚKL (kod 0000160)"
        ),

        DrugDefinition(
            id = "rocuronium",
            genericName = "Rokuronium bromide",
            tradeNamesCz = listOf("Esmeron", "Rocuronium Kabi"),
            category = DrugCategory.MUSCLE_RELAXANTS,
            indications = listOf("Facilitace intubace", "Svalová relaxace v celkové anestezii"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            obesityWeightBasisOverride = WeightBasis.IBW,
            standardDoseMinPerKg = 0.6f,
            standardDoseMaxPerKg = 1.2f, // 0.6 standard, 1.2 RSI
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(10.0f, "10 mg/ml")
            ),
            geriatricDoseReductionPercent = 0f,
            hepaticAdjustmentNotice = "Mírně prodloužené trvání účinku u jaterní insuficience.",
            contraindications = listOf("Hypersenzitivita na rokuronium nebo bromidy"),
            mainInteractions = listOf("Inhalační anestetika potencují hloubku a trvání bloku"),
            administrationRoute = "i.v. bolus",
            onsetAndDuration = "Nástup: 60 s (90 s při 0.6 mg/kg) | Trvání: 30–45 min (RSI 60–90 min)",
            spkSourceUrlOrName = "ASA Practice Advisory NMB 2023 & SPC Esmeron SÚKL (kod 0015622)"
        ),

        DrugDefinition(
            id = "cisatracurium",
            genericName = "Cisatrakurium",
            tradeNamesCz = listOf("Nimbex"),
            category = DrugCategory.MUSCLE_RELAXANTS,
            indications = listOf("Svalová relaxace u renálního a jaterního selhání"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.IBW,
            standardDoseMinPerKg = 0.15f,
            standardDoseMaxPerKg = 0.2f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(2.0f, "2 mg/ml")
            ),
            renalAdjustmentNotice = "Uvolňování probíhá Hofmannovou eliminací, nezávisle na ledvinách a játrech.",
            spkSourceUrlOrName = "SPC Nimbex SÚKL (kod 0015620)"
        ),

        DrugDefinition(
            id = "atracurium",
            genericName = "Atrakurium",
            tradeNamesCz = listOf("Tracrium"),
            category = DrugCategory.MUSCLE_RELAXANTS,
            indications = listOf("Svalová relaxace v anestezii"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.IBW,
            standardDoseMinPerKg = 0.3f,
            standardDoseMaxPerKg = 0.6f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(10.0f, "10 mg/ml")
            ),
            spkSourceUrlOrName = "SPC Tracrium SÚKL (kod 0000210)"
        ),

        DrugDefinition(
            id = "vecuronium",
            genericName = "Vekuronium",
            tradeNamesCz = listOf("Norcuron"),
            category = DrugCategory.MUSCLE_RELAXANTS,
            indications = listOf("Svalová relaxace"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.IBW,
            standardDoseMinPerKg = 0.08f,
            standardDoseMaxPerKg = 0.10f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(4.0f, "4 mg/ml po rozpustení")
            ),
            spkSourceUrlOrName = "SPC Norcuron SÚKL (kod 0015621)"
        ),

        // ==========================================
        // 5. REVERSAL AGENTS
        // ==========================================
        DrugDefinition(
            id = "sugammadex",
            genericName = "Sugammadex",
            tradeNamesCz = listOf("Bridion"),
            category = DrugCategory.REVERSAL_AGENTS,
            indications = listOf("Okamžitá nebo rutinní reverze neuromuscularní blokády (Rokuronium / Vekuronium)"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 2.0f,
            standardDoseMaxPerKg = 16.0f, // 2.0 moderate, 4.0 deep, 16.0 emergency
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(100.0f, "100 mg/ml")
            ),
            renalAdjustmentNotice = "Nedoporučuje se u těžkého selhání ledvin (GFR < 30 ml/min).",
            contraindications = listOf("Hypersenzitivita na sugammadex"),
            mainInteractions = listOf("Inaktivuje hormonální antikoncepci (ekvivalent vynechání 1 dávky)"),
            administrationRoute = "i.v. rychlý bolus během 10 sekund",
            onsetAndDuration = "Obnovení TOF ratio > 0.9 do 1.5–3 minut",
            spkSourceUrlOrName = "SPC Bridion SÚKL (kod 0149200) & ASA Guidelines 2023"
        ),

        DrugDefinition(
            id = "neostigmin",
            genericName = "Neostigmin",
            tradeNamesCz = listOf("Syntostigmin"),
            category = DrugCategory.REVERSAL_AGENTS,
            indications = listOf("Reverze nedepolarizující blokády po odeznění na T2"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.03f,
            standardDoseMaxPerKg = 0.05f,
            maxAbsoluteDoseMg = 5.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(0.5f, "0.5 mg/ml")
            ),
            mainInteractions = listOf("Vždy podávat s Atropinem (0.5 - 1.0 mg) k prevenci závažné bradykardie"),
            spkSourceUrlOrName = "SPC Syntostigmin SÚKL (kod 0000610)"
        ),

        DrugDefinition(
            id = "atropin",
            genericName = "Atropin",
            tradeNamesCz = listOf("Atropin Biotika"),
            category = DrugCategory.REVERSAL_AGENTS,
            indications = listOf("Prevence muskarinových účinků neostigminu", "Symptomatická sinusová bradykardie"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.01f,
            standardDoseMaxPerKg = 0.02f,
            maxAbsoluteDoseMg = 2.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(0.5f, "0.5 mg/ml"),
                ConcentrationOption(1.0f, "1.0 mg/ml")
            ),
            spkSourceUrlOrName = "SPC Atropin Biotika SÚKL (kod 0000520)"
        ),

        DrugDefinition(
            id = "flumazenil",
            genericName = "Flumazenil",
            tradeNamesCz = listOf("Anexate"),
            category = DrugCategory.REVERSAL_AGENTS,
            indications = listOf("Reverze centrálních účinků benzodiazepinů"),
            calculationType = CalculationType.BOLUS_FIXED_MG,
            defaultWeightBasis = WeightBasis.FIXED,
            standardDoseMinPerKg = 0.2f,
            standardDoseMaxPerKg = 0.3f,
            fixedDoseMinMg = 0.2f,
            fixedDoseMaxMg = 0.5f,
            maxAbsoluteDoseMg = 2.0f,
            unitLabel = "mg",
            concentrations = listOf(
                ConcentrationOption(0.1f, "0.1 mg/ml (0.5 mg ve 5 ml)")
            ),
            spkSourceUrlOrName = "SPC Anexate SÚKL (kod 0092414)"
        ),

        DrugDefinition(
            id = "naloxon",
            genericName = "Naloxon",
            tradeNamesCz = listOf("Naloxone WZF"),
            category = DrugCategory.REVERSAL_AGENTS,
            indications = listOf("Kompletní nebo částečná reverze dechového útlumu způsobeného opioidy"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.001f,
            standardDoseMaxPerKg = 0.004f,
            maxAbsoluteDoseMg = 0.4f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(0.4f, "0.4 mg/ml")
            ),
            spkSourceUrlOrName = "SPC Naloxone SÚKL (kod 0000400)"
        ),

        // ==========================================
        // 6. SEDATIVES & BENZODIAZEPINES
        // ==========================================
        DrugDefinition(
            id = "midazolam",
            genericName = "Midazolam",
            tradeNamesCz = listOf("Dormicum", "Midazolam Accord"),
            category = DrugCategory.SEDATIVES_BENZOS,
            indications = listOf("Anxiolytická premedikace", "Procedurální sedace", "Anestetická sedace"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.02f,
            standardDoseMaxPerKg = 0.05f,
            maxAbsoluteDoseMg = 5.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(1.0f, "1 mg/ml (5 mg ve 5 ml)"),
                ConcentrationOption(5.0f, "5 mg/ml (15 mg ve 3 ml)")
            ),
            geriatricDoseReductionPercent = 50f,
            spkSourceUrlOrName = "SPC Dormicum SÚKL (kod 0015013)"
        ),

        DrugDefinition(
            id = "diazepam",
            genericName = "Diazepam",
            tradeNamesCz = listOf("Apaurin", "Diazepam Desitin"),
            category = DrugCategory.SEDATIVES_BENZOS,
            indications = listOf("Sedace", "Křečové stavy"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.1f,
            standardDoseMaxPerKg = 0.2f,
            maxAbsoluteDoseMg = 10.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(5.0f, "5 mg/ml (10 mg ve 2 ml)")
            ),
            spkSourceUrlOrName = "SPC Apaurin SÚKL (kod 0000080)"
        ),

        DrugDefinition(
            id = "dexmedetomidine",
            genericName = "Dexmedetomidin",
            tradeNamesCz = listOf("Dexdor"),
            category = DrugCategory.SEDATIVES_BENZOS,
            indications = listOf("Procedurální sedace", "Sedace na JIP se zachovanou ventilací"),
            calculationType = CalculationType.CONTINUOUS_MCG_KG_HR,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.2f,
            standardDoseMaxPerKg = 1.0f,
            unitLabel = "µg/kg/h",
            concentrations = listOf(
                ConcentrationOption(0.004f, "4 µg/ml po naředění")
            ),
            geriatricDoseReductionPercent = 30f,
            spkSourceUrlOrName = "SPC Dexdor SÚKL (kod 0186981)"
        ),

        // ==========================================
        // 7. LOCAL ANESTHETICS
        // ==========================================
        DrugDefinition(
            id = "bupivacaine",
            genericName = "Bupivakain",
            tradeNamesCz = listOf("Marcaine 0.5%", "Marcaine Spinal 0.5%"),
            category = DrugCategory.LOCAL_ANESTHETICS,
            indications = listOf("Epidurální blokáda", "Spinální anestezie", "Periferní nervové blokády"),
            calculationType = CalculationType.LOCAL_ANESTHETIC_CONCENTRATION,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 1.5f,
            standardDoseMaxPerKg = 2.0f,
            maxAbsoluteDoseMg = 150.0f, // Absolute safe limit without epinephrine
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(2.5f, "0.25% (2.5 mg/ml)"),
                ConcentrationOption(5.0f, "0.5% (5.0 mg/ml)")
            ),
            contraindications = listOf("I.V. podání (vysoká kardiotoxicita)", "Těžká porucha převodního systému srdečního"),
            mainInteractions = listOf("Riziko LAST (Local Anesthetic Systemic Toxicity) - mít připraven Intralipid 20%"),
            administrationRoute = "Perineurálně / Epidurálně / Subarachnoidálně",
            onsetAndDuration = "Nástup: 10–20 min | Trvání: 3–6 hodin",
            spkSourceUrlOrName = "ASRA & ESAIC Practice Advisory on LAST 2024 & SPC Marcaine (kod 0000300)"
        ),

        DrugDefinition(
            id = "lidocaine",
            genericName = "Lidokain",
            tradeNamesCz = listOf("Lidocain Biotika 1%", "Lidocain Biotika 2%"),
            category = DrugCategory.LOCAL_ANESTHETICS,
            indications = listOf("Infiltrační anestezie", "Periferní blokády", "Antiarytmikum (Kmitání komor)"),
            calculationType = CalculationType.LOCAL_ANESTHETIC_CONCENTRATION,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 3.0f,
            standardDoseMaxPerKg = 5.0f, // 5 mg/kg plain, 7 mg/kg with epi
            maxAbsoluteDoseMg = 300.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(10.0f, "1% (10 mg/ml)"),
                ConcentrationOption(20.0f, "2% (20 mg/ml)")
            ),
            spkSourceUrlOrName = "SPC Lidocain Biotika SÚKL (kod 0000200)"
        ),

        DrugDefinition(
            id = "ropivacaine",
            genericName = "Ropivakain",
            tradeNamesCz = listOf("Naropin"),
            category = DrugCategory.LOCAL_ANESTHETICS,
            indications = listOf("Epidurální analgezie", "Svodná anestezie a pooperační bloky"),
            calculationType = CalculationType.LOCAL_ANESTHETIC_CONCENTRATION,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 2.0f,
            standardDoseMaxPerKg = 3.0f,
            maxAbsoluteDoseMg = 225.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(2.0f, "0.2% (2 mg/ml)"),
                ConcentrationOption(5.0f, "0.5% (5 mg/ml)"),
                ConcentrationOption(7.5f, "0.75% (7.5 mg/ml)"),
                ConcentrationOption(10.0f, "1.0% (10 mg/ml)")
            ),
            spkSourceUrlOrName = "SPC Naropin SÚKL (kod 0015030)"
        ),

        // ==========================================
        // 8. VASOPRESSORS & INOTROPES
        // ==========================================
        DrugDefinition(
            id = "noradrenaline",
            genericName = "Noradrenalin",
            tradeNamesCz = listOf("Noradrenalin Léčiva"),
            category = DrugCategory.VASOPRESSORS_INOTROPES,
            indications = listOf("Vazoplegický šok", "Hypotenze v celkové/svodné anestezii"),
            calculationType = CalculationType.CONTINUOUS_MCG_KG_MIN,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.01f,
            standardDoseMaxPerKg = 0.25f,
            unitLabel = "µg/kg/min",
            concentrations = listOf(
                ConcentrationOption(0.02f, "20 µg/ml (1 mg do 50 ml)"),
                ConcentrationOption(0.04f, "40 µg/ml (2 mg do 50 ml)")
            ),
            spkSourceUrlOrName = "SPC Noradrenalin Léčiva SÚKL (kod 0000500)"
        ),

        DrugDefinition(
            id = "adrenaline",
            genericName = "Adrenalin",
            tradeNamesCz = listOf("Adrenalin Léčiva"),
            category = DrugCategory.VASOPRESSORS_INOTROPES,
            indications = listOf("Anafylaktický šok", "Kardiogenní šok", "Kardiopulmonální resuscitace"),
            calculationType = CalculationType.CONTINUOUS_MCG_KG_MIN,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.01f,
            standardDoseMaxPerKg = 0.1f,
            unitLabel = "µg/kg/min",
            concentrations = listOf(
                ConcentrationOption(0.02f, "20 µg/ml (1 mg do 50 ml)"),
                ConcentrationOption(1.0f, "1 mg/ml (1:1000 neředěný)")
            ),
            spkSourceUrlOrName = "SPC Adrenalin Léčiva SÚKL (kod 0000100)"
        ),

        DrugDefinition(
            id = "ephedrine",
            genericName = "Efedrin",
            tradeNamesCz = listOf("Ephedrin Biotika"),
            category = DrugCategory.VASOPRESSORS_INOTROPES,
            indications = listOf("Arteriální hypotenze s bradykardií po indukci"),
            calculationType = CalculationType.BOLUS_FIXED_MG,
            defaultWeightBasis = WeightBasis.FIXED,
            fixedDoseMinMg = 5.0f,
            fixedDoseMaxMg = 10.0f,
            standardDoseMinPerKg = 0.07f,
            standardDoseMaxPerKg = 0.15f,
            maxAbsoluteDoseMg = 50.0f,
            unitLabel = "mg",
            concentrations = listOf(
                ConcentrationOption(5.0f, "5 mg/ml (50 mg do 10 ml)")
            ),
            spkSourceUrlOrName = "SPC Ephedrin Biotika SÚKL (kod 0000180)"
        ),

        DrugDefinition(
            id = "phenylephrine",
            genericName = "Fenylefrin",
            tradeNamesCz = listOf("Phenylephrine Kalceks"),
            category = DrugCategory.VASOPRESSORS_INOTROPES,
            indications = listOf("Vazoplegická hypotenze při normální/zvýšené TF"),
            calculationType = CalculationType.BOLUS_FIXED_MCG,
            defaultWeightBasis = WeightBasis.FIXED,
            fixedDoseMinMg = 50.0f, // 50 µg
            fixedDoseMaxMg = 100.0f, // 100 µg
            standardDoseMinPerKg = 0.5f,
            standardDoseMaxPerKg = 1.5f,
            unitLabel = "µg",
            concentrations = listOf(
                ConcentrationOption(0.1f, "100 µg/ml (0.1 mg/ml po ředění)")
            ),
            spkSourceUrlOrName = "SPC Phenylephrine SÚKL (kod 0233010)"
        ),

        DrugDefinition(
            id = "dobutamine",
            genericName = "Dobutamin",
            tradeNamesCz = listOf("Dobutamin Admeda"),
            category = DrugCategory.VASOPRESSORS_INOTROPES,
            indications = listOf("Kardiogenní šok", "Low-output syndrom"),
            calculationType = CalculationType.CONTINUOUS_MCG_KG_MIN,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 2.5f,
            standardDoseMaxPerKg = 10.0f,
            unitLabel = "µg/kg/min",
            concentrations = listOf(
                ConcentrationOption(5.0f, "5000 µg/ml (250 mg do 50 ml)")
            ),
            spkSourceUrlOrName = "SPC Dobutamin Admeda SÚKL (kod 0000150)"
        ),

        DrugDefinition(
            id = "vasopressin",
            genericName = "Vazopresin",
            tradeNamesCz = listOf("Empressin"),
            category = DrugCategory.VASOPRESSORS_INOTROPES,
            indications = listOf("Refrakterní septický nebo vasoplegický šok"),
            calculationType = CalculationType.CONTINUOUS_MCG_KG_MIN,
            defaultWeightBasis = WeightBasis.FIXED,
            standardDoseMinPerKg = 0.01f,
            standardDoseMaxPerKg = 0.04f,
            unitLabel = "IU/min",
            concentrations = listOf(
                ConcentrationOption(0.4f, "0.4 IU/ml (20 IU do 50 ml)")
            ),
            spkSourceUrlOrName = "SPC Empressin SÚKL (kod 0210190)"
        ),

        // ==========================================
        // 9. ANTIEMETICS
        // ==========================================
        DrugDefinition(
            id = "ondansetron",
            genericName = "Ondansetron",
            tradeNamesCz = listOf("Zofran", "Ondansetron Accord"),
            category = DrugCategory.ANTIEMETICS,
            indications = listOf("Prevence a léčba pooperační nauzey a zvracení (PONV)"),
            calculationType = CalculationType.BOLUS_FIXED_MG,
            defaultWeightBasis = WeightBasis.FIXED,
            fixedDoseMinMg = 4.0f,
            fixedDoseMaxMg = 8.0f,
            standardDoseMinPerKg = 0.1f,
            standardDoseMaxPerKg = 0.15f,
            maxAbsoluteDoseMg = 8.0f,
            unitLabel = "mg",
            concentrations = listOf(
                ConcentrationOption(2.0f, "2 mg/ml (4 mg ve 2 ml)")
            ),
            pediatricAdjustmentNotice = "Děti: 0.1 mg/kg i.v. (max 4.0 mg)",
            spkSourceUrlOrName = "SPC Ondansetron SÚKL (kod 0015010) & SAMBA PONV Guidelines 2023"
        ),

        DrugDefinition(
            id = "dexamethasone",
            genericName = "Dexamethason",
            tradeNamesCz = listOf("Dexamethasone Kalceks"),
            category = DrugCategory.ANTIEMETICS,
            indications = listOf("Profylaxe PONV při indukci", "Analgetický ko-medikace"),
            calculationType = CalculationType.BOLUS_FIXED_MG,
            defaultWeightBasis = WeightBasis.FIXED,
            fixedDoseMinMg = 4.0f,
            fixedDoseMaxMg = 8.0f,
            standardDoseMinPerKg = 0.1f,
            standardDoseMaxPerKg = 0.15f,
            maxAbsoluteDoseMg = 10.0f,
            unitLabel = "mg",
            concentrations = listOf(
                ConcentrationOption(4.0f, "4 mg/ml (8 mg ve 2 ml)")
            ),
            spkSourceUrlOrName = "SPC Dexamethasone Kalceks SÚKL (kod 0233020)"
        ),

        DrugDefinition(
            id = "droperidol",
            genericName = "Droperidol",
            tradeNamesCz = listOf("Droperidol Kalceks"),
            category = DrugCategory.ANTIEMETICS,
            indications = listOf("Profylaxe a terapie PONV drug-resistant"),
            calculationType = CalculationType.BOLUS_FIXED_MG,
            defaultWeightBasis = WeightBasis.FIXED,
            fixedDoseMinMg = 0.625f,
            fixedDoseMaxMg = 1.25f,
            standardDoseMinPerKg = 0.015f,
            standardDoseMaxPerKg = 0.025f,
            maxAbsoluteDoseMg = 2.5f,
            unitLabel = "mg",
            concentrations = listOf(
                ConcentrationOption(2.5f, "2.5 mg/ml (1.25 mg v 0.5 ml)")
            ),
            spkSourceUrlOrName = "SPC Droperidol SÚKL (kod 0233030)"
        ),

        // ==========================================
        // 10. OTHER PERIOPERATIVE DRUGS
        // ==========================================
        DrugDefinition(
            id = "glycopyrronium",
            genericName = "Glykopyrolát",
            tradeNamesCz = listOf("Glycopyrronium bromide"),
            category = DrugCategory.OTHER_PERIOPERATIVE,
            indications = listOf("Snížení sekrece v dýchacích cestách", "Prevence bradykardie"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 0.004f,
            standardDoseMaxPerKg = 0.01f,
            maxAbsoluteDoseMg = 0.4f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(0.2f, "0.2 mg/ml")
            ),
            spkSourceUrlOrName = "SPC Glycopyrronium SÚKL (kod 0233040)"
        ),

        DrugDefinition(
            id = "tranexamic_acid",
            genericName = "Kyselina tranexamová",
            tradeNamesCz = listOf("Exacyl"),
            category = DrugCategory.OTHER_PERIOPERATIVE,
            indications = listOf("Prevence a léčba krvácení v perioperativě (Kardiologie/Trauma/Ortopedie)"),
            calculationType = CalculationType.BOLUS_MG_KG,
            defaultWeightBasis = WeightBasis.TBW,
            standardDoseMinPerKg = 10.0f,
            standardDoseMaxPerKg = 15.0f,
            maxAbsoluteDoseMg = 1000.0f,
            unitLabel = "mg/kg",
            concentrations = listOf(
                ConcentrationOption(100.0f, "100 mg/ml (500 mg v 5 ml)")
            ),
            spkSourceUrlOrName = "SPC Exacyl SÚKL (kod 0000320)"
        ),

        DrugDefinition(
            id = "cefazolin",
            genericName = "Cefazolin",
            tradeNamesCz = listOf("Cefazolin Sandoz"),
            category = DrugCategory.OTHER_PERIOPERATIVE,
            indications = listOf("Antibiotická profylaxe v chirurgii"),
            calculationType = CalculationType.BOLUS_FIXED_MG,
            defaultWeightBasis = WeightBasis.FIXED,
            fixedDoseMinMg = 1000.0f,
            fixedDoseMaxMg = 2000.0f, // 3000 mg if weight > 120 kg
            standardDoseMinPerKg = 15.0f,
            standardDoseMaxPerKg = 30.0f,
            unitLabel = "mg",
            concentrations = listOf(
                ConcentrationOption(100.0f, "100 mg/ml po rozpustení")
            ),
            spkSourceUrlOrName = "SPC Cefazolin Sandoz SÚKL & ČSARIM Guidelines"
        )
    )

    fun findDrugsByQuery(query: String): List<DrugDefinition> {
        val q = query.lowercase().trim()
        if (q.isBlank() || q == "všechny léky" || q == "vse") return allDrugs

        return allDrugs.filter { drug ->
            drug.genericName.lowercase().contains(q) ||
            drug.tradeNamesCz.any { it.lowercase().contains(q) } ||
            drug.category.displayName.lowercase().contains(q) ||
            drug.id.lowercase().contains(q)
        }
    }

    fun getDrugsByCategory(category: DrugCategory): List<DrugDefinition> {
        return allDrugs.filter { it.category == category }
    }
}
