package com.example.data.rag

import com.example.data.model.GuidelineItem

object VerifiedKnowledgeDatabase {
    val predefinedGuidelines: List<GuidelineItem> = listOf(
        GuidelineItem(
            id = "esaic_ponv_2023",
            title = "ESAIC Guidelines for Postoperative Nausea and Vomiting (PONV)",
            category = "ESAIC Guidelines",
            sourceName = "European Journal of Anaesthesiology (EJA)",
            publishDate = "2023-04-15",
            lastVerifiedDate = "2026-06-01",
            excerpt = "Kombinovaná proﬁlaxe PONV u rizikových pacientů: Ondansetron 4 mg + Dexamethason 4-8 mg + TIVA Propofol.",
            fullText = """
                ESAIC PONV Guidelines (2023 Update):
                1. Posouzení rizika (Apfel score): Ženské pohlaví, nekuřák, anamnéza kinetózy/PONV, pooperační opioidy.
                2. Nízké riziko (0-1): Bez proﬁlaxe nebo 1 antiemetikum (Dexamethason 4-8 mg i.v. při úvodu).
                3. Střední až vysoké riziko (2-4): Multimodální přístup.
                   - Zvolit TIVA (Propofol) místo volatilních anestetik a N2O.
                   - Kombinovat 2 až 3 antiemetika s různým mechanizmem účinku:
                     * Ondansetron 4 mg i.v. (na konci operace).
                     * Dexamethason 4-8 mg i.v. (při úvodu).
                     * Droperidol 0.625-1.25 mg i.v. nebo Haloperidol.
                     * Antagonisty neurokininu-1 (Aprepitant).
                4. Hydratace: Krystaloidy 10-20 ml/kg snižují výskyt pooperační nauzey.
            """.trimIndent(),
            targetKeywords = listOf("ponv", "nauzea", "zvraceni", "ondansetron", "dexamethason", "apfel", "propofol", "esaic"),
            urlOrDoi = "https://doi.org/10.1097/EJA.0000000000001810"
        ),
        GuidelineItem(
            id = "asa_airway_2022",
            title = "ASA Practice Guidelines for Management of the Difficult Airway",
            category = "ASA Standards",
            sourceName = "Anesthesiology Vol. 136",
            publishDate = "2022-01-01",
            lastVerifiedDate = "2026-05-20",
            excerpt = "Algoritmus obtížného zajištění dýchacích cest: Videolaryngoskopie jako první volba, supraglotické pomůcky (SGA) a Brichet/Krikothyrotomie.",
            fullText = """
                ASA Difficult Airway Algorithm (2022):
                1. Preoxygenace: 100% O2 po dobu 3-5 minut nebo 8 hlubokých dechů do ETO2 > 90%.
                2. Předvídání obtížnosti: LEMON score (Look, Evaluate 3-3-2, Mallampati, Obstruction, Neck mobility).
                3. Předcházení hypoxii: Neustálá nazální oxygenace během intubace (HFNO nebo kyslíkové brýle 15 L/min).
                4. První intubační pokus: Videolaryngoskopie je doporučena jako primární přístup u plánovaně i neplánovaně obtížné intubace.
                5. Selhání intubace (max 3 pokusy):
                   - Zavedení Supraglotické pomůcky (SAD / Laryngeal mask 2. nebo 3. generace).
                   - Ventilace obličejovou maskou se dvěma osobami + ústní/nosní vzduchovod.
                6. "Cannot Ventilate, Cannot Intubate" (CVCI):
                   - Okamžitá earse/krikothyrotomie (Surgical Cricothyroidotomy - scalpel, bougie, tube 6.0 mm).
            """.trimIndent(),
            targetKeywords = listOf("airway", "dychaci cesty", "intubace", "difficult airway", "videolaryngoskop", "lemons", "krikothyrotomie", "asa"),
            urlOrDoi = "https://doi.org/10.1097/ALN.0000000000004002"
        ),
        GuidelineItem(
            id = "asa_nmb_reversal_2023",
            title = "ASA Guidelines for Neuromuscular Blockade Monitoring and Reversal",
            category = "ASA Standards",
            sourceName = "Anesthesiology",
            publishDate = "2023-01-01",
            lastVerifiedDate = "2026-07-01",
            excerpt = "Kvantitativní TOF monitoring (TOF ratio >= 0.9) povinný před extubací. Sugammadex pro aminosteroidy (Rocuronium, Veconium).",
            fullText = """
                ASA Neuromuscular Blockade Guidelines (2023):
                1. Kvantitativní monitoring: Použití elektromyografie (EMG) nebo akceleromyografie (AMG) na m. adductor pollicis k potvrzení TOF ratio >= 0.9 (90%).
                2. Reverze Rocuronia / Veconia pomocí Sugammadexu:
                   - Hluboká blokáda (1-2 PTC, 0 TOF dechů): Sugammadex 4.0 mg/kg TBW.
                   - Středně hluboká blokáda (reappearence T2): Sugammadex 2.0 mg/kg TBW.
                   - Okamžitá reverze (3 min po 1.2 mg/kg Rocuronia): Sugammadex 16.0 mg/kg TBW.
                3. Reverze Neostigminem:
                   - Pouze při TOF count >= 4 (střední až lehký blok).
                   - Dávka Neostigminu: 30-50 µg/kg + Atropin 10-20 µg/kg (nebo Glykopyrrolát) k prevenci bradykardie.
                   - Doba nástupu Neostigminu: 10-15 minut.
            """.trimIndent(),
            targetKeywords = listOf("sugammadex", "rocuronium", "tof", "reverze", "myorelaxancia", "neostigmin", "asa", "blokada"),
            urlOrDoi = "https://doi.org/10.1097/ALN.0000000000004386"
        ),
        GuidelineItem(
            id = "spc_propofol_2025",
            title = "SPC Propofol 1% / 2% (Diprivan / Fresenius)",
            category = "SPC Léků",
            sourceName = "SÚKL / EMA Souhrn údajů o přípravku",
            publishDate = "2025-02-10",
            lastVerifiedDate = "2026-07-15",
            excerpt = "Indukce: 1.5-2.5 mg/kg TBW. TIVA udržování: 4-12 mg/kg/h. Kontraindikováno u dětí < 16 let pro dlouhodobou sedaci na JIP (PRIS).",
            fullText = """
                Propofol SPC přehled:
                - Úvod do celkové anestezie:
                  * Dospělí < 55 let: 1.5 až 2.5 mg/kg i.v. titračně (cca 40 mg každých 10 s podle reakce).
                  * Starší pacienti (> 65 let) a ASA III/IV: 1.0 až 1.5 mg/kg i.v. (pomalé podání).
                  * Děti > 8 let: 2.5 mg/kg i.v.
                - Udržování anestezie (TIVA):
                  * Dospělí: 4 až 12 mg/kg/h (60-200 µg/kg/min).
                  * Starší pacienti: 3 až 6 mg/kg/h.
                - Farmakokinetika / TCI modely:
                  * Marsh model: V1 = 0.228 L/kg. Založeno na TBW.
                  * Schnider model: Založeno na LBM (Lean Body Mass), věku a výšce. V1 fixní (4.27 L).
                - Bezpečnostní rizika:
                  * Hypotenze (pokles SVR a inotropie), apnoe, bolest v místě vpichu (možno přimíchat Lidokain 10-20 mg).
                  * PRIS (Propofol Infusion Syndrome): Při dávkách > 4-5 mg/kg/h po dobu > 48 hodin.
            """.trimIndent(),
            targetKeywords = listOf("propofol", "diprivan", "tiva", "tci", "marsh", "schnider", "pris", "spc"),
            urlOrDoi = "https://www.sukl.cz/propofol-spc"
        ),
        GuidelineItem(
            id = "spc_remifentanil_2025",
            title = "SPC Remifentanil (Ultiva)",
            category = "SPC Léků",
            sourceName = "SÚKL / EMA Souhrn údajů o přípravku",
            publishDate = "2025-03-01",
            lastVerifiedDate = "2026-07-10",
            excerpt = "Ultrakrátký opioid štěpený nespeciﬁckými esterázami. Bolus 0.5-1.0 µg/kg, kontinualně 0.1-0.5 µg/kg/min. Minto TCI model.",
            fullText = """
                Remifentanil (Ultiva) SPC přehled:
                - Charakteristika: Ultrakrátce působící µ-opioidní agonista. Metabolizován plazmatickými a tkáňovými esterázami. Poločas eliminace t1/2 = 3-10 minut bez ohledu na délku infuze.
                - Dávkování pro celkovou anestezii:
                  * Bolus při úvodu (při endotracheální intubaci): 0.5 až 1.0 µg/kg i.v. během 30-60 sekund.
                  * Kontinuální infuze: 0.1 až 0.5 µg/kg/min (typicky 0.25 µg/kg/min).
                  * Při spontánním dýchání (sedace): 0.025 až 0.1 µg/kg/min.
                - TCI Minto model:
                  * Vypočítává se na základě IBW / LBM, věku a pohlaví.
                  * Cílová koncentrace v efektovém místě (Ce): 1.5 - 6.0 ng/ml.
                - Varování:
                  * Svalová rigidita (při rychlém bolusu), těžká bradykardie (léčit Atropinem 0.5-1.0 mg), apnoe.
                  * Po ukončení infuze analgezie odezní během 5-10 minut - nutno zajistit pooperační analgetikum!
            """.trimIndent(),
            targetKeywords = listOf("remifentanil", "ultiva", "minto", "tci", "opioid", "esterazy", "spc"),
            urlOrDoi = "https://www.sukl.cz/remifentanil-spc"
        ),
        GuidelineItem(
            id = "air_trapping_copd_vent_2024",
            title = "Ventilation Management in COPD & Asthma: Dynamic Hyperinflation & Auto-PEEP",
            category = "UpToDate & Intensive Care Guidelines",
            sourceName = "Anesthesia & Analgesia / Critical Care Medicine",
            publishDate = "2024-11-10",
            lastVerifiedDate = "2026-06-25",
            excerpt = "Strategie protektivní ventilace u obstrukce: Nízká dechová frekvence (8-10/min), prodloužený expirační čas (I:E 1:3 až 1:5), PEEP = 75-80% Auto-PEEP.",
            fullText = """
                Air Trapping & Auto-PEEP Management:
                1. Patofyziologie:
                   - Dlouhá časová konstanta plic tau = R * C (kde R je odpor dýchacích cest, C je poddatnost).
                   - Pokud je expirační čas (Te) kratší než 3 až 5 násobek tau (Te < 3-5 * tau), plíce se nestačí vyprázdnit do atmosferického tlaku před dalším vdechem.
                   - Vniká kumulace objemu (trapped volume) a vnitřní pozitivní tlak na konci výdechu (Auto-PEEP / PEEPi).
                2. Diagnostika:
                   - Křivka průtoku (Flow-Time) se před započetím dalšího vdechu nevrací k nule!
                   - Exspirační pauza (End-expiratory occlusion test) na ventilátoru měří hodnotu PEEPi.
                3. Nastavení ventilátoru:
                   - Dechový objem VT: 6-8 ml/kg IBW.
                   - Dechová frekvence (RR): 8 až 12 dechů/min.
                   - I:E poměr: 1:3, 1:4 nebo 1:5 (zkrácení Ti, prodloužení Te).
                   - Nastavení externího PEEP: Nastavit na cca 75-80% naměřeného Auto-PEEPu k usnadnění spouštění dechu pacientem (vyrovnání otvíracího přetlaku).
                   - Akutní dekompenzace / hypotenze při Auto-PEEP: Odpojit pacienta od okruhu na 10-30 sekund!
            """.trimIndent(),
            targetKeywords = listOf("air trapping", "auto-peep", "hyperinflace", "chopn", "asthma", "tau", "expiracni cas", "ie ratio", "uptodate"),
            urlOrDoi = "https://doi.org/10.1213/ANE.0000000000006120"
        ),
        GuidelineItem(
            id = "spc_bupivacaine_toxicity_2025",
            title = "Local Anesthetic Systemic Toxicity (LAST) & Bupivacaine Dosages",
            category = "ESAIC / ASRA Guidelines",
            sourceName = "Regional Anesthesia and Pain Medicine",
            publishDate = "2025-01-20",
            lastVerifiedDate = "2026-07-05",
            excerpt = "Max dávka Bupivacainu: 2.0-2.5 mg/kg (max 150 mg). Léčba LAST: Intralipid 20% bolus 1.5 ml/kg + infuze 0.25 ml/kg/min.",
            fullText = """
                Bupivacain & LAST (Loci-Anesthetic Systemic Toxicity) Guidelines:
                1. Maximální bezpečné dávky svodné anestezie:
                   - Bupivacain bez adrenalinu: 2.0 mg/kg (max. 150 mg).
                   - Bupivacain s adrenalinem: 2.5 mg/kg.
                   - Ropivacain: 3.0 mg/kg (max. 225-300 mg).
                   - Lidokain s adrenalinem: 7.0 mg/kg (max. 500 mg).
                2. Příznaky LAST:
                   - CNS: Kovová pachuť v ústech, numbness jazyka, tinnitus, neklid, křeče, koma.
                   - Kardiální: Arytmie, bradykardie, rozšíření QRS, kardiovaskulární kolaps.
                3. Protokol léčby LAST:
                   - Stop podávání lokálního anestetika! Zazásobit 100% O2, zajistit dýchací cesty.
                   - Podání 20% Lipidové emulze (Intralipid 20%):
                     * I.V. Bolus: 1.5 ml/kg během 1 minuty (cca 100 ml u 70kg pacienta).
                     * Kontinuální infuze: 0.25 ml/kg/min.
                     * Při přetrvávající nestabilitě opakovat bolus 1.5 ml/kg a zvýšit infuzi na 0.5 ml/kg/min.
            """.trimIndent(),
            targetKeywords = listOf("bupivacain", "last", "intralipid", "lokalni anestetikum", "toxicita", "ropivacain", "lidokain", "asra"),
            urlOrDoi = "https://doi.org/10.1136/rapm-2024-105120"
        )
    )

    fun searchGuidelines(query: String): List<GuidelineItem> {
        val q = query.lowercase().trim()
        if (q.isBlank()) return predefinedGuidelines
        val tokens = q.split(" ", ",", "-", "/").filter { it.length > 2 }
        
        return predefinedGuidelines.sortedByDescending { item ->
            var score = 0
            if (item.title.lowercase().contains(q)) score += 10
            if (item.category.lowercase().contains(q)) score += 5
            tokens.forEach { token ->
                if (item.targetKeywords.any { it.contains(token) }) score += 4
                if (item.excerpt.lowercase().contains(token)) score += 2
                if (item.fullText.lowercase().contains(token)) score += 1
            }
            score
        }.filter { item ->
            item.title.lowercase().contains(q) ||
            item.targetKeywords.any { kw -> tokens.any { kw.contains(it) || it.contains(kw) } } ||
            item.fullText.lowercase().contains(q) ||
            tokens.any { item.fullText.lowercase().contains(it) }
        }
    }
}
