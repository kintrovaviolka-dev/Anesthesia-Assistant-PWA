import { PatientProfile } from "../data/models/PatientProfile";
import { VentilatorParams, AirTrappingSimulationAgent, AirTrappingResult } from "./AirTrappingSimulationAgent";
import { TivaTargetParams, TivaTciAgent, TivaResult } from "./TivaTciAgent";
import { DosingCalculatorAgent, DrugDosage } from "./DosingCalculatorAgent";
import { VectorDatabaseService, VectorSearchResult } from "../data/rag/VectorDatabaseService";
import { DomainWhitelistConfig } from "../data/rag/DomainWhitelistConfig";
import { VerificationGuardrailAgent } from "./VerificationGuardrailAgent";

export enum AgentType {
  ORCHESTRATOR = "orchestrator",
  RAG_KNOWLEDGE = "rag",
  DOSING_CALCULATOR = "dosing",
  AIR_TRAPPING = "air_trapping",
  TIVA_TCI = "tiva_tci",
  GUARDRAIL = "guardrail"
}

export const AgentTypeLabels: Record<AgentType, { name: string; label: string }> = {
  [AgentType.ORCHESTRATOR]: { name: "Orchestrátor", label: "Analýza dotazu a klasifikace" },
  [AgentType.RAG_KNOWLEDGE]: { name: "RAG Znalostní agent", label: "Vektorové prohledávání guidelines" },
  [AgentType.DOSING_CALCULATOR]: { name: "Dosing Calculator agent", label: "Výpočet dávkování na míru" },
  [AgentType.AIR_TRAPPING]: { name: "Air Trapping agent", label: "Simulace ventilace a Auto-PEEPu" },
  [AgentType.TIVA_TCI]: { name: "TIVA / TCI agent", label: "Simulace PK/PD a infuzního rozpisu" },
  [AgentType.GUARDRAIL]: { name: "Guardrail & Verifikátor", label: "Bezpečnostní audit a kontrola jednotek" }
};

export interface AgentExecutionStep {
  agentType: AgentType;
  actionSummary: string;
  timestamp: number;
}

export interface OrchestratorResponse {
  queryText: string;
  primaryAgent: AgentType;
  stepsTrace: AgentExecutionStep[];
  markdownOutput: string;
  dosages?: DrugDosage[];
  airTrappingResult?: AirTrappingResult;
  tivaResult?: TivaResult;
  vectorSearchResults?: VectorSearchResult[];
  warningsCount: number;
}

export class OrchestratorAgent {
  public static async processQuery(
    userQuery: string,
    patient: PatientProfile,
    ventilator: VentilatorParams,
    tivaParams: TivaTargetParams,
    customGuidelines: any[],
    callGeminiApi: (query: string, context: string) => Promise<string>
  ): Promise<OrchestratorResponse> {
    const q = userQuery.toLowerCase().trim();
    const stepsTrace: AgentExecutionStep[] = [];

    stepsTrace.push({
      agentType: AgentType.ORCHESTRATOR,
      actionSummary: "Analýza dotazu a klasifikace záměru uživatele pro výběr doporučeného subagenta.",
      timestamp: Date.now()
    });

    const isAirTrapping =
      q.includes("air trapping") ||
      q.includes("autopeep") ||
      q.includes("auto-peep") ||
      q.includes("hyperinflac") ||
      q.includes("ventilator") ||
      q.includes("chopn") ||
      q.includes("peep") ||
      q.includes("dechov");

    const isTiva =
      q.includes("tiva") ||
      q.includes("tci") ||
      q.includes("marsh") ||
      q.includes("schnider") ||
      q.includes("minto") ||
      q.includes("propofol tci") ||
      q.includes("remifentanil tci") ||
      q.includes("cílová ce") ||
      q.includes("cilova ce") ||
      q.includes("cílová cp") ||
      q.includes("cilova cp");

    const isDosing =
      (q.includes("dávkování") ||
        q.includes("davkovani") ||
        q.includes("kolik") ||
        q.includes("mg/kg") ||
        q.includes("dávka") ||
        q.includes("davka") ||
        q.includes("rocuronium") ||
        q.includes("sugammadex") ||
        q.includes("bupivacain") ||
        q.includes("ketamin") ||
        q.includes("ondansetron") ||
        q.includes("fentanyl") ||
        q.includes("reverze")) &&
      !isTiva;

    let primaryAgent = AgentType.RAG_KNOWLEDGE;
    if (isAirTrapping) {
      primaryAgent = AgentType.AIR_TRAPPING;
    } else if (isTiva) {
      primaryAgent = AgentType.TIVA_TCI;
    } else if (isDosing) {
      primaryAgent = AgentType.DOSING_CALCULATOR;
    }

    let dosages: DrugDosage[] = [];
    let airTrappingResult: AirTrappingResult | undefined;
    let tivaResult: TivaResult | undefined;
    let vectorSearchResults: VectorSearchResult[] = [];
    let hasCitations = false;

    let markdownOutput = "";

    switch (primaryAgent) {
      case AgentType.AIR_TRAPPING: {
        stepsTrace.push({
          agentType: AgentType.AIR_TRAPPING,
          actionSummary: "Simulace fyziologického modelu ventilace, časové konstanty tau a Auto-PEEPu.",
          timestamp: Date.now()
        });

        airTrappingResult = AirTrappingSimulationAgent.simulateAirTrapping(ventilator);

        let md = `## 🫁 Výstup Simulátoru Air Trappingu & Auto-PEEPu\n\n`;
        md += `### 📊 Zadané ventilační parametry:\n`;
        md += `• **Dechový objem (VT):** ${ventilator.tidalVolumeMl.toFixed(0)} mL | **Frekvence (RR):** ${ventilator.respiratoryRateBpm.toFixed(0)} dechů/min | **Poměr I:E:** 1:${ventilator.ieRatioDenominator.toFixed(1)}\n`;
        md += `• **Odpor dýchacích cest (R):** ${ventilator.airwayResistanceR} cmH₂O·s/L | **Poddatnost (C):** ${ventilator.lungComplianceC} mL/cmH₂O | **Set PEEP:** ${ventilator.setPeepCmH2O} cmH₂O\n\n`;

        md += `### 📐 Krok za krokem odvození a výpočty:\n`;
        airTrappingResult.mathematicalDerivationSteps.forEach((step) => {
          md += `• ${step}\n`;
        });
        md += `\n### 💡 Klinická doporučení pro úpravu ventilátoru:\n`;
        airTrappingResult.clinicalRecommendations.forEach((rec) => {
          md += `${rec}\n`;
        });

        markdownOutput = md;
        break;
      }

      case AgentType.TIVA_TCI: {
        stepsTrace.push({
          agentType: AgentType.TIVA_TCI,
          actionSummary: `Výpočet TIVA / TCI farmakokinetického modelu (${tivaParams.pkModelName}).`,
          timestamp: Date.now()
        });

        tivaResult = TivaTciAgent.calculateTivaTci(tivaParams);

        let md = `## 💉 Výstup TIVA / TCI Farmakokinetického Agenta\n\n`;
        if (tivaResult.isOutsideValidation && tivaResult.validationWarning) {
          md += `${tivaResult.validationWarning}\n\n`;
        }

        md += `### 🎯 Parametry cílové infuze:\n`;
        md += `• **Lék:** ${tivaParams.drugName} | **Model:** ${tivaParams.pkModelName} | **Cílová Ce:** ${tivaParams.targetConcentration} ${isPropofol(tivaParams.drugName) ? "µg/ml" : "ng/ml"}\n`;
        md += `• **Pacient:** ${patient.ageYears} let, ${patient.weightKg} kg (${patient.heightCm} cm), Lean Body Mass (LBM) = ${pkLbm(patient, tivaParams.drugName)} kg\n\n`;

        md += `### 🧮 Odvození dávkování a rozpis infuze:\n`;
        tivaResult.mathematicalSteps.forEach((step) => {
          md += `${step}\n`;
        });

        md += `\n#### ⏱️ Dávkovací rozpis pro udržování anestezie:\n`;
        tivaResult.maintenanceSchedule.forEach((step) => {
          md += `• **${step.timeMinutesLabel}:** ${step.rateMgKgHr.toFixed(1)} mg/kg/h (${step.rateMcgKgMin.toFixed(1)} µg/kg/min) → **${step.rateMlHr.toFixed(1)} ml/h**\n`;
        });
        md += `\n• **Citace:** ${tivaResult.modelValidationRef}\n`;

        markdownOutput = md;
        break;
      }

      case AgentType.DOSING_CALCULATOR: {
        stepsTrace.push({
          agentType: AgentType.DOSING_CALCULATOR,
          actionSummary: "Deterministické výpočty dávkování léků na základě hmotnosti a fyziologických limitů.",
          timestamp: Date.now()
        });

        dosages = DosingCalculatorAgent.calculateDosage(userQuery, patient);

        let md = `## 💊 Výstup Agenta Kalkulátoru Dávkování\n\n`;
        md += `### 👤 Profil pacienta:\n`;
        md += `• **Věk:** ${patient.ageYears} let | **Celková hmotnost (TBW):** ${patient.weightKg} kg | **Výška:** ${patient.heightCm} cm\n`;
        md += `• **Ideální hmotnost (IBW):** ${patient.idealBodyWeightKg.toFixed(1)} kg | **Adjustovaná hmotnost (ABW):** ${patient.adjustedBodyWeightKg.toFixed(1)} kg | **BMI:** ${patient.bmi.toFixed(1)} kg/m²\n\n`;

        dosages.forEach((dose) => {
          md += `### 💉 ${dose.drugName} (${dose.category})\n`;
          md += `• **Indikace:** ${dose.indication}\n`;
          md += `• **Dávková báze:** ${dose.weightBasis} | **Dávka/kg:** ${dose.dosePerKgText}\n`;
          md += `• **Vypočtená celková dávka:** **${dose.calculatedTotalDoseText}**\n`;
          md += `• **Cesta a způsob podání:** ${dose.administrationRoute}\n`;
          if (dose.onsetDurationNotice) {
            md += `• **Nástup a trvání:** ${dose.onsetDurationNotice}\n`;
          }
          if (dose.physiologicalLimitNotice) {
            md += `• ⚠️ **Upozornění k limitu:** ${dose.physiologicalLimitNotice}\n`;
          }
          md += `\n**📐 Krok za krokem výpočet:**\n\`\`\`\n${dose.mathFormulaStepByStep}\n\`\`\`\n\n`;
        });

        markdownOutput = md;
        break;
      }

      case AgentType.RAG_KNOWLEDGE:
      default: {
        stepsTrace.push({
          agentType: AgentType.RAG_KNOWLEDGE,
          actionSummary: "Prohledávání databáze verified guidelines (ESAIC, ASA, SPC) a uživatelských dokumentů v ChromaDB.",
          timestamp: Date.now()
        });

        VectorDatabaseService.syncCustomGuidelines(customGuidelines);
        vectorSearchResults = VectorDatabaseService.performVectorSearch(userQuery, 5);

        // Filter valid whitelisted results for safety checks
        const whitelistedResults = vectorSearchResults.filter((res) => {
          if (res.sourceType === "Web z whitelistu" || res.domainUrl) {
            return (
              DomainWhitelistConfig.isWhitelisted(res.domainUrl) ||
              DomainWhitelistConfig.isWhitelisted(res.sourceName)
            );
          }
          return true; // PDF user
        });

        const topScore = whitelistedResults[0]?.similarityPercent ?? 0;
        const minSimilarityThreshold = 28.0;

        if (whitelistedResults.length === 0 || topScore < minSimilarityThreshold) {
          markdownOutput = `❌ **Nenalezen ověřený zdroj k tomuto dotazu.**\n\nVektorová databáze nenašla žádné dostatečně relevantní dokumenty z povolených oficiálních zdrojů pro dotaz: *"${userQuery}"*.\n\n💡 **Doporučení pro uživatele:**\n• Nahrajte konkrétní PDF dokument (např. SPC ze SÚKL, doporučené postupy ČSARIM/ESAIC/ASA).\n• Zpřesněte vyhledávací dotaz použitím odborných klíčových slov (např. *Sugammadex*, *Propofol*, *Apfel score*).`;
          break;
        }

        hasCitations = true;

        // Perform conflicting source detection
        const conflictDetected = this.detectConflicts(whitelistedResults);

        // Synthesis prompt context construction
        const contextString = whitelistedResults
          .map(
            (res, idx) =>
              `ZDROJ #${idx + 1}: [Dokument: ${res.documentTitle}, Zdroj: ${res.sourceName}, Typ: ${res.sourceType}, Datum: ${res.publishDate}, Citace: ${res.urlOrPage}]\nÚryvek: "${res.excerpt}"\nPlný Obsah: "${res.fullContent}"`
          )
          .join("\n\n");

        let generatedSynthesis = "";
        try {
          generatedSynthesis = await callGeminiApi(userQuery, contextString);
        } catch (_) {
          // Fallback static synthesis if Gemini call fails
          generatedSynthesis = `⚠️ **Offline režim / Chyba spojení:**\nNebylo možné se připojit k Gemini API pro celkovou klinickou syntézu. Níže je zobrazeno nejrelevantnější doporučení nalezené v lokální databázi:\n\n` +
            `📌 **Klíčové klinické doporučení:**\n*${whitelistedResults[0].excerpt}*`;
        }

        let sb = `🤖 **RAG Agent (ChromaDB Vector Engine & Gemini API):**\n\n`;

        if (conflictDetected) {
          sb += `⚠️ **DETEKOVÁN ROZPOR V OVĚŘENÝCH ZDROJÍCH:**\n`;
          sb += `Nalezené oficiální zdroje z whitelistu uvádějí k tomuto tématu odlišné nebo protichůdné informace. Níže jsou uvedeny obě varianty bez svévolného výběru jedné z nich:\n\n`;
        }

        sb += generatedSynthesis + `\n\n`;

        sb += `🔍 **Použité zdroje a povinná metadata:**\n`;
        whitelistedResults.forEach((res, idx) => {
          sb += `${idx + 1}. **Dokument / Název:** ${res.documentTitle}\n`;
          sb += `   • **Zdroj / Instituce:** ${res.sourceName}\n`;
          sb += `   • **Typ zdroje:** \`${res.sourceType}\`\n`;
          sb += `   • **Datum vydání/revize:** 📅 \`${res.publishDate}\`\n`;
          sb += `   • **Datum ověření v systému:** 📅 \`${res.lastVerifiedDate}\`\n`;
          sb += `   • **Odkaz / Strana:** \`${res.urlOrPage}\`\n`;
          sb += `   • **Úryvek:** *"${res.excerpt}"*\n\n`;
        });

        const [sanitizedRag, metadataValid] = VerificationGuardrailAgent.verifyAndSanitizeRagOutput(
          sb,
          whitelistedResults
        );
        markdownOutput = sanitizedRag;
        break;
      }
    }

    // 4. Apply safety critic and verification guardrail
    stepsTrace.push({
      agentType: AgentType.GUARDRAIL,
      actionSummary: "Kontrola výstupů proti bezpečným rozsahům, formátování jednotek a ověření citací.",
      timestamp: Date.now()
    });

    const [sanitizedOutput, warningsCount] = VerificationGuardrailAgent.verifyAndSanitize(
      markdownOutput,
      dosages,
      patient,
      hasCitations
    );

    return {
      queryText: userQuery,
      primaryAgent,
      stepsTrace,
      markdownOutput: sanitizedOutput,
      dosages,
      airTrappingResult,
      tivaResult,
      vectorSearchResults,
      warningsCount
    };
  }

  /**
   * Detects conflicting recommendations or dosage statements between retrieved whitelisted sources
   */
  private static detectConflicts(results: VectorSearchResult[]): boolean {
    if (results.length < 2) return false;
    const texts = results.map((it) => it.fullContent.toLowerCase());

    const hasContra = texts.some(
      (t) => t.includes("kontraindikováno") || t.includes("nedoporučuje") || t.includes("zakázáno")
    );
    const hasIndicated = texts.some(
      (t) => t.includes("doporučeno") || t.includes("indikováno") || t.includes("první volba")
    );

    if (hasContra && hasIndicated) return true;

    // Detect different dosage numbers
    const dosageRegex = /(\d+(?:\.\d+)?)\s*(mg\/kg|µg\/kg|g)/g;
    const dosagesFound = results.map((res) => {
      const match = dosageRegex.exec(res.fullContent);
      return match ? parseFloat(match[1]) : null;
    });

    const validDoses = dosagesFound.filter((d) => d !== null) as number[];
    if (validDoses.length >= 2) {
      if (Math.abs(validDoses[0] - validDoses[1]) > 1.5) {
        return true;
      }
    }

    return false;
  }
}

// Helpers
function isPropofol(drugName: string): boolean {
  return drugName.toLowerCase().includes("propofol");
}

function pkLbm(patient: PatientProfile, drugName: string): string {
  const lbm = TivaTciAgent.calculateJamesLbm(patient.isMale, patient.weightKg, patient.heightCm);
  return lbm.toFixed(1);
}
