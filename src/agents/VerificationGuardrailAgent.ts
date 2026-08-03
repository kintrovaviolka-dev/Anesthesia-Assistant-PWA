import { VectorSearchResult } from "../data/rag/VectorDatabaseService";
import { DrugDosage } from "./DosingCalculatorAgent";
import { PatientProfile } from "../data/models/PatientProfile";

export class VerificationGuardrailAgent {
  /**
   * Validates that all search results include required metadata.
   * If any snippet lacks required metadata, the guardrail rejects the answer.
   */
  public static validateMetadataCompleteness(results: VectorSearchResult[]): boolean {
    if (results.length === 0) return false;
    return results.every(
      (item) =>
        item.sourceName &&
        item.sourceName.trim() !== "" &&
        item.sourceType &&
        item.sourceType.trim() !== "" &&
        (item.publishDate || item.lastVerifiedDate) &&
        (item.urlOrPage || item.pageNumber !== null)
    );
  }

  /**
   * Guardrail verification for RAG agent outputs. Rejects responses missing complete metadata.
   */
  public static verifyAndSanitizeRagOutput(
    rawMarkdown: string,
    searchResults: VectorSearchResult[]
  ): [string, boolean] {
    if (!this.validateMetadataCompleteness(searchResults)) {
      const rejectionMsg = `⛔ **ODPOVĚĎ ZAMÍTNUTA GUARDRAIL VRSTVOU**

Důvod: Nalezené úryvky nemají kompletní povinná metadata (název zdroje, typ zdroje, datum vydání/revize nebo odkaz/strana).
Z bezpečnostních důvodů nelze neúplně označené klinické informace prezentovat uživateli.`;
      return [rejectionMsg, false];
    }

    return [rawMarkdown, true];
  }

  public static verifyAndSanitize(
    rawMarkdown: string,
    dosages: DrugDosage[],
    patient: PatientProfile,
    hasCitations: boolean
  ): [string, number] {
    let warningCount = 0;
    const warningsList: string[] = [];

    // 1. Check dosage safety limits
    dosages.forEach((dose) => {
      if (dose.drugName.toLowerCase().includes("bupivakain") && patient.weightKg * 2.0 > 150.0) {
        warningCount++;
        warningsList.push(
          `⚠️ **Guardrail Upozornění:** Dávka Bupivacainu dosáhla maximálního stropu 150 mg u hmotnosti ${patient.weightKg} kg.`
        );
      }
      if (dose.drugName.toLowerCase().includes("propofol") && patient.isGeriatric) {
        warningsList.push(
          `ℹ️ **Guardrail Poznámka:** Úvodní dávka Propofolu byla automaticky redukována pro geriatrického pacienta (${patient.ageYears} let).`
        );
      }
    });

    // 2. Clean unit characters and symbols
    let sanitizedMarkdown = rawMarkdown
      .replace(/ug\/kg\/min/g, "µg/kg/min")
      .replace(/mcg\/kg\/min/g, "µg/kg/min")
      .replace(/ug\/kg/g, "µg/kg")
      .replace(/mcg\/kg/g, "µg/kg")
      .replace(/cmH2O/g, "cmH₂O")
      .replace(/cmH2O\.s\/L/g, "cmH₂O·s/L")
      .replace(/mL\/cmH2O/g, "mL/cmH₂O")
      .replace(/m2/g, "m²")
      .replace(/min-1/g, "min⁻¹");

    // 3. Ensure no disclaimers are added (per user requirement for training/simulation)
    sanitizedMarkdown = sanitizedMarkdown.replace("Doporučení vyžaduje potvrzení kvalifikovaným lékařem", "");
    sanitizedMarkdown = sanitizedMarkdown.replace("Tento výpočet nenahrazuje klinický úsudek", "");

    const finalOutput =
      warningsList.length > 0
        ? warningsList.join("\n") + "\n\n" + sanitizedMarkdown
        : sanitizedMarkdown;

    return [finalOutput, warningCount];
  }
}
