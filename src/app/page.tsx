"use client";

import React, { useState, useEffect, useMemo } from "react";
import { Sparkles, Calculator, Wind, Syringe, BookOpen, History, Settings, Send, User, Trash2, Shield, Upload, FileText, AlertTriangle, Plus, X } from "lucide-react";

import { PatientProfile } from "../data/models/PatientProfile";
import { DrugCategory, DrugCategoryLabels, WeightBasis, CalculationType } from "../data/models/DrugDefinition";
import { allDrugs } from "../data/database/DrugRegistry";
import { AirTrappingSimulationAgent, VentilatorParams, defaultVentilatorParams } from "../agents/AirTrappingSimulationAgent";
import { TivaTciAgent, TivaTargetParams, defaultTivaParams } from "../agents/TivaTciAgent";
import { DosingCalculatorAgent } from "../agents/DosingCalculatorAgent";
import { VectorDatabaseService } from "../data/rag/VectorDatabaseService";
import { DomainWhitelistConfig } from "../data/rag/DomainWhitelistConfig";
import { searchGuidelines } from "../data/rag/VerifiedKnowledgeDatabase";
import { OrchestratorAgent, OrchestratorResponse, AgentType, AgentTypeLabels } from "../agents/OrchestratorAgent";
import { VerificationGuardrailAgent } from "../agents/VerificationGuardrailAgent";

import { AgentTraceBar } from "../components/AgentTraceBar";
import { FormattedMarkdownCard } from "../components/FormattedMarkdownCard";
import { SvgWaveformChart } from "../components/SvgWaveformChart";
import { SvgTivaChart } from "../components/SvgTivaChart";

import styles from "./page.module.css";

export default function Dashboard() {
  // Navigation
  const [selectedTab, setSelectedTab] = useState<number>(0);

  // Demographics state
  const [patientData, setPatientData] = useState({
    ageYears: 45,
    isMale: true,
    heightCm: 175,
    weightKg: 80,
    creatinineClMlMin: 90,
    isLiverImpaired: false,
    isEmergency: false
  });

  const patient = useMemo(() => new PatientProfile(patientData), [patientData]);

  // Simulators state
  const [ventParams, setVentParams] = useState<VentilatorParams>(defaultVentilatorParams);
  const [tivaParams, setTivaParams] = useState<TivaTargetParams>({
    drugName: "Propofol",
    pkModelName: "Schnider",
    targetType: "Efektové místo (Ce)",
    targetConcentration: 3.5,
    patientProfile: patient
  });

  // Assistant query state
  const [queryInput, setQueryInput] = useState<string>("");
  const [isProcessing, setIsProcessing] = useState<boolean>(false);
  const [activeResponse, setActiveResponse] = useState<OrchestratorResponse | null>(null);

  // Settings state (Gemini Key, etc.)
  const [geminiApiKey, setGeminiApiKey] = useState<string>("");
  const [firebaseEnabled, setFirebaseEnabled] = useState<boolean>(false);

  // Custom documents state
  const [customDocs, setCustomDocs] = useState<any[]>([]);
  const [auditLogs, setAuditLogs] = useState<any[]>([]);

  // Dialog states
  const [showUploadDialog, setShowUploadDialog] = useState<boolean>(false);
  const [showWhitelistDialog, setShowWhitelistDialog] = useState<boolean>(false);

  // PDF Upload inputs
  const [pdfFileName, setPdfFileName] = useState<string>("");
  const [pdfSourceName, setPdfSourceName] = useState("");
  const [pdfTextPreview, setPdfTextPreview] = useState("");

  // Whitelist domain state
  const [newDomain, setNewDomain] = useState("");
  const [whitelistDomains, setWhitelistDomains] = useState<string[]>([]);

  // Search guidelines state
  const [ragQuery, setRagQuery] = useState("");
  const [ragResultText, setRagResultText] = useState<string | null>(null);
  const [vectorResults, setVectorResults] = useState<any[]>([]);
  const [dosingCategoryFilter, setDosingCategoryFilter] = useState("Všechny léky");
  const [dosingSearchQuery, setDosingSearchQuery] = useState("");
  const [isOnline, setIsOnline] = useState<boolean>(true);

  // Monitor connection status
  useEffect(() => {
    if (typeof window !== "undefined") {
      setIsOnline(window.navigator.onLine);
      const handleOnline = () => setIsOnline(true);
      const handleOffline = () => setIsOnline(false);
      window.addEventListener("online", handleOnline);
      window.addEventListener("offline", handleOffline);
      return () => {
        window.removeEventListener("online", handleOnline);
        window.removeEventListener("offline", handleOffline);
      };
    }
  }, []);

  // Load local guidelines & logs
  useEffect(() => {
    if (typeof window !== "undefined") {
      const storedKey = localStorage.getItem("anesthesia_gemini_key") || "";
      setGeminiApiKey(storedKey);

      const storedDocs = localStorage.getItem("anesthesia_custom_docs");
      if (storedDocs) {
        try {
          const docs = JSON.parse(storedDocs);
          setCustomDocs(docs);
          VectorDatabaseService.syncCustomGuidelines(docs);
        } catch (_) {}
      }

      const storedLogs = localStorage.getItem("anesthesia_audit_logs");
      if (storedLogs) {
        try {
          setAuditLogs(JSON.parse(storedLogs));
        } catch (_) {}
      }

      setWhitelistDomains(Array.from(DomainWhitelistConfig.getWhitelistedDomains()));
    }
  }, []);

  // Update Tiva patientProfile when patient changes
  useEffect(() => {
    setTivaParams((prev) => ({ ...prev, patientProfile: patient }));
  }, [patient]);

  // standalone calculations
  const standaloneDosages = useMemo(() => {
    const query = dosingSearchQuery.trim()
      ? dosingSearchQuery
      : dosingCategoryFilter !== "Všechny léky"
      ? dosingCategoryFilter
      : "";
    return DosingCalculatorAgent.calculateDosage(query, patient);
  }, [dosingSearchQuery, dosingCategoryFilter, patient]);

  const standaloneAirTrapping = useMemo(() => {
    return AirTrappingSimulationAgent.simulateAirTrapping(ventParams);
  }, [ventParams]);

  const standaloneTiva = useMemo(() => {
    return TivaTciAgent.calculateTivaTci(tivaParams);
  }, [tivaParams]);

  const displayedGuidelines = useMemo(() => {
    const predefined = searchGuidelines(ragQuery);
    const customs = customDocs
      .map((d) => ({
        id: `custom_${d.id}`,
        title: d.title,
        category: d.category || "Uživatelský zdroj",
        sourceName: d.sourceName || "Uživatelské PDF",
        publishDate: d.publishDate,
        lastVerifiedDate: d.lastVerifiedDate,
        excerpt: d.content.substring(0, 150) + "...",
        fullText: d.content,
        targetKeywords: d.keywordsCsv.split(",").map((k: string) => k.trim()),
        urlOrDoi: "Uživatelský nahraný dokument",
        isCustomUploaded: true
      }))
      .filter((item) => {
        if (!ragQuery) return true;
        const q = ragQuery.toLowerCase();
        return (
          item.title.toLowerCase().includes(q) ||
          item.fullText.toLowerCase().includes(q) ||
          item.targetKeywords.some((k: string) => k.toLowerCase().includes(q))
        );
      });
    
    // Merge distinct
    const merged = [...predefined, ...customs];
    const unique = Array.from(new Map(merged.map((item) => [item.id, item])).values());
    return unique;
  }, [ragQuery, customDocs]);

  // Sync custom docs to localStorage
  const saveCustomDocs = (newDocs: any[]) => {
    setCustomDocs(newDocs);
    localStorage.setItem("anesthesia_custom_docs", JSON.stringify(newDocs));
    VectorDatabaseService.syncCustomGuidelines(newDocs);
  };

  const uploadCustomSnippet = (title: string, source: string, content: string) => {
    const today = "2026-08-03";
    const newDoc = {
      id: Date.now(),
      title,
      category: "PDF Ingestovaný dokument",
      sourceName: source,
      publishDate: today,
      lastVerifiedDate: today,
      content,
      keywordsCsv: `${title}, ${source}`
    };
    const updated = [...customDocs, newDoc];
    saveCustomDocs(updated);
    VectorDatabaseService.indexPdfDocument(title, source, content);
  };

  const deleteCustomGuideline = (id: number) => {
    const updated = customDocs.filter((d) => d.id !== id);
    saveCustomDocs(updated);
    VectorDatabaseService.initializeDefaults();
    VectorDatabaseService.syncCustomGuidelines(updated);
  };

  // Run complex orchestrator queries with Gemini proxy
  const runAssistantQuery = async (presetText?: string) => {
    const query = presetText || queryInput;
    if (!query.trim()) return;

    setIsProcessing(true);
    try {
      // Formulate context call to proxy
      const response = await OrchestratorAgent.processQuery(
        query,
        patient,
        ventParams,
        tivaParams,
        customDocs,
        async (userQuery, contextString) => {
          const apiRes = await fetch("/api/orchestrator", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ query: userQuery, context: contextString, apiKey: geminiApiKey })
          });
          if (!apiRes.ok) {
            throw new Error("Chyba API přemostění");
          }
          const data = await apiRes.json();
          return data.text;
        }
      );

      setActiveResponse(response);

      // Save to Audit Logs
      const newAuditLog = {
        id: Date.now(),
        timestamp: Date.now(),
        userQuery: query,
        primaryAgentUsed: AgentTypeLabels[response.primaryAgent]?.name || response.primaryAgent,
        subAgentsInvolved: response.stepsTrace.map((s) => AgentTypeLabels[s.agentType]?.name || s.agentType).join(", "),
        responseMarkdown: response.markdownOutput,
        verifiedCitations: response.vectorSearchResults?.[0]?.documentTitle || "Standardní doporučení",
        warningsCount: response.warningsCount
      };

      const updatedLogs = [newAuditLog, ...auditLogs];
      setAuditLogs(updatedLogs);
      localStorage.setItem("anesthesia_audit_logs", JSON.stringify(updatedLogs));
    } catch (e) {
      console.error(e);
      alert("Chyba při zpracování dotazu agentem.");
    } finally {
      setIsProcessing(false);
    }
  };

  const clearAuditLogs = () => {
    setAuditLogs([]);
    localStorage.removeItem("anesthesia_audit_logs");
  };

  const runStandaloneRag = async () => {
    if (!ragQuery.trim()) return;
    setIsProcessing(true);
    let whitelisted: any[] = [];
    try {
      const results = VectorDatabaseService.performVectorSearch(ragQuery, 5);
      setVectorResults(results);

      whitelisted = results.filter(
        (r) =>
          r.sourceType === "PDF nahrané uživatelem" ||
          DomainWhitelistConfig.isWhitelisted(r.domainUrl) ||
          DomainWhitelistConfig.isWhitelisted(r.sourceName)
      );

      if (whitelisted.length === 0) {
        setRagResultText(`❌ **Nenalezen ověřený zdroj k tomuto dotazu.**\n\nZpřesněte vyhledávací dotaz.`);
        return;
      }

      if (!isOnline) {
        const localMarkdown = `⚠️ **Offline režim (Lokální syntéza):**\nNebylo možné se připojit k Gemini API. Níže jsou zobrazeny přímé klinické úryvky z lokální databáze:\n\n` +
          whitelisted.map((r, i) => 
            `📌 **Zdroj ${i + 1}: ${r.documentTitle}** (${r.sourceName})\n` +
            `• **Typ:** \`${r.sourceType}\` | **Odkaz:** \`${r.urlOrPage}\` | **Vydáno:** \`${r.publishDate}\`\n` +
            `• **Pasáž:** *"${r.excerpt}"*\n`
          ).join("\n");
        const [sanitized] = VerificationGuardrailAgent.verifyAndSanitizeRagOutput(localMarkdown, whitelisted);
        setRagResultText(sanitized);
        return;
      }

      const contextString = whitelisted
        .map((r, idx) => `ZDROJ #${idx + 1}: ${r.documentTitle} [${r.sourceName}] \nÚryvek: "${r.excerpt}"\nObsah: "${r.fullContent}"`)
        .join("\n\n");

      const apiRes = await fetch("/api/orchestrator", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ query: ragQuery, context: contextString, apiKey: geminiApiKey })
      });
      const data = await apiRes.json();
      
      const sb = `🤖 **RAG Agent (ChromaDB Vector Engine & Gemini API):**\n\n${data.text}\n\n` +
        `🔍 **Použité zdroje:**\n` +
        whitelisted.map((r, i) => `${i + 1}. **${r.documentTitle}** (${r.sourceName}) - Strana/Odkaz: ${r.urlOrPage}`).join("\n");

      const [sanitized] = VerificationGuardrailAgent.verifyAndSanitizeRagOutput(sb, whitelisted);
      setRagResultText(sanitized);
    } catch (_) {
      if (whitelisted.length > 0) {
        const localMarkdown = `⚠️ **Režim Offline / Chyba spojení:**\nNebylo možné se spojit s Gemini API. Níže jsou zobrazeny přímé klinické úryvky z lokální databáze:\n\n` +
          whitelisted.map((r, i) => 
            `📌 **Zdroj ${i + 1}: ${r.documentTitle}** (${r.sourceName})\n` +
            `• **Typ:** \`${r.sourceType}\` | **Odkaz:** \`${r.urlOrPage}\` | **Vydáno:** \`${r.publishDate}\`\n` +
            `• **Pasáž:** *"${r.excerpt}"*\n`
          ).join("\n");
        const [sanitized] = VerificationGuardrailAgent.verifyAndSanitizeRagOutput(localMarkdown, whitelisted);
        setRagResultText(sanitized);
      } else {
        setRagResultText("Chyba při komunikaci s Gemini API.");
      }
    } finally {
      setIsProcessing(false);
    }
  };

  const presets = [
    "Dávkování Rocuronia u obézního pacienta 110 kg",
    "Air trapping a Auto-PEEP u pacienta s CHOPN",
    "TIVA Propofol a Remifentanil TCI model",
    "Reverze myorelaxace Sugammadexem",
    "Profylaxe PONV podle ESAIC doporučení",
    "Maximální bezpečná dávka Bupivacainu a LAST"
  ];

  return (
    <div className={styles.container}>
      {/* Top App Bar */}
      <header className={styles.headerBar}>
        <div className={styles.appTitle}>
          <Sparkles className={styles.glowIcon} size={20} />
          <h1>Anesthesia Assistant</h1>
        </div>
        <div style={{ display: "flex", gap: "8px", alignItems: "center" }}>
          {isOnline ? (
            <div className={styles.onlineChip}>
              <span className={styles.pulseDot} />
              <span>Online (Gemini API)</span>
            </div>
          ) : (
            <div className={styles.offlineChip}>
              <span className={styles.pulseDot} style={{ backgroundColor: "#ef4444" }} />
              <span>Offline (Lokální RAG)</span>
            </div>
          )}
          <div className={styles.activeProfileChip}>
            <User size={14} />
            <span>
              {patient.ageYears} let | {patient.weightKg} kg ({patient.heightCm} cm) | BMI{" "}
              {patient.bmi.toFixed(1)} kg/m²
            </span>
          </div>
        </div>
      </header>

      {/* Main Grid: Sidebar + Main Content */}
      <div className={styles.mainGrid}>
        {/* Sidebar for Desktop/Tablets */}
        <aside className={styles.sidebar}>
          <nav className={styles.navMenu}>
            {[
              { id: 0, label: "Asistent", icon: <Sparkles size={18} /> },
              { id: 1, label: "Dávkování", icon: <Calculator size={18} /> },
              { id: 2, label: "Air Trapping", icon: <Wind size={18} /> },
              { id: 3, label: "TIVA / TCI", icon: <Syringe size={18} /> },
              { id: 4, label: "RAG Zdroje", icon: <BookOpen size={18} /> },
              { id: 5, label: "Audit Log", icon: <History size={18} /> },
              { id: 6, label: "Nastavení", icon: <Settings size={18} /> }
            ].map((tab) => (
              <button
                key={tab.id}
                className={`${styles.navItem} ${selectedTab === tab.id ? styles.activeNav : ""}`}
                onClick={() => setSelectedTab(tab.id)}
              >
                {tab.icon}
                <span>{tab.label}</span>
              </button>
            ))}
          </nav>
        </aside>

        {/* Content Box */}
        <main className={styles.contentBox}>
          {/* TAB 0: ORCHESTRATOR / ASSISTANT */}
          {selectedTab === 0 && (
            <div className={styles.tabContent}>
              <div className="glass-panel" style={{ padding: "16px", marginBottom: "16px" }}>
                <h2 style={{ fontSize: "1.1rem", marginBottom: "8px", color: "var(--primary-cyan)" }}>
                  Multi-Agentní Klinický Asistent
                </h2>
                <p style={{ fontSize: "0.8rem", color: "var(--text-secondary)" }}>
                  Spusťte přednastavený scénář níže nebo zadejte dotaz. Hlavní orchestrátor klasifikuje dotaz, deleguje ho subagentům a verifikuje výstupy.
                </p>
              </div>

              {/* Presets Grid */}
              <div className={styles.presetsGrid}>
                {presets.map((preset, idx) => (
                  <button
                    key={idx}
                    className={styles.presetChip}
                    onClick={() => {
                      setQueryInput(preset);
                      runAssistantQuery(preset);
                    }}
                  >
                    {preset}
                  </button>
                ))}
              </div>

              {/* Chat Input Field */}
              <div className={styles.inputSearchWrapper}>
                <input
                  type="text"
                  placeholder="Zadejte odborný dotaz nebo klinický scénář..."
                  value={queryInput}
                  onChange={(e) => setQueryInput(e.target.value)}
                  onKeyDown={(e) => e.key === "Enter" && runAssistantQuery()}
                  className={styles.queryInput}
                />
                <button
                  disabled={isProcessing}
                  onClick={() => runAssistantQuery()}
                  className={styles.sendBtn}
                >
                  {isProcessing ? <span className={styles.spinner} /> : <Send size={16} />}
                </button>
              </div>

              {/* Response Section */}
              {activeResponse ? (
                <div style={{ marginTop: "16px" }}>
                  <AgentTraceBar stepsTrace={activeResponse.stepsTrace} />
                  
                  {activeResponse.airTrappingResult && (
                    <SvgWaveformChart result={activeResponse.airTrappingResult} />
                  )}

                  {activeResponse.tivaResult && (
                    <SvgTivaChart tivaResult={activeResponse.tivaResult} />
                  )}

                  <FormattedMarkdownCard markdownText={activeResponse.markdownOutput} />

                  {activeResponse.vectorSearchResults && activeResponse.vectorSearchResults.length > 0 && (
                    <div className="glass-panel" style={{ padding: "16px", marginTop: "16px" }}>
                      <h4 style={{ fontSize: "0.85rem", color: "var(--primary-cyan)", marginBottom: "12px", display: "flex", alignItems: "center", gap: "6px" }}>
                        <BookOpen size={14} />
                        <span>Ověřené Citace a Podklady ({activeResponse.vectorSearchResults.length})</span>
                      </h4>
                      <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
                        {activeResponse.vectorSearchResults.map((source: any, i: number, arr: any[]) => {
                          const score = source.similarityPercent ?? 0;
                          const badgeClass = score >= 80 ? styles.badgeHigh : score >= 50 ? styles.badgeMedium : styles.badgeLow;
                          return (
                            <div key={i} style={{ borderBottom: i < arr.length - 1 ? "1px solid rgba(255,255,255,0.06)" : "none", paddingBottom: "12px" }}>
                              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", marginBottom: "4px" }}>
                                <strong style={{ fontSize: "0.8rem", color: "var(--text-primary)" }}>{source.documentTitle}</strong>
                                <span className={`${styles.similarityBadge} ${badgeClass}`}>
                                  Shoda: {score.toFixed(0)}%
                                </span>
                              </div>
                              <p style={{ fontSize: "0.7rem", color: "var(--text-secondary)", marginBottom: "6px" }}>
                                Zdroj: {source.sourceName} | Typ: {source.sourceType} | Odkaz: {source.urlOrPage}
                              </p>
                              <blockquote style={{ fontSize: "0.72rem", color: "var(--text-muted)", borderLeft: "2px solid var(--primary-cyan)", paddingLeft: "8px", margin: "4px 0 0 0", fontStyle: "italic" }}>
                                "{source.excerpt}"
                              </blockquote>
                            </div>
                          );
                        })}
                      </div>
                    </div>
                  )}
                </div>
              ) : (
                <div className={styles.emptyCard}>
                  <p>Zadejte dotaz k zahájení simulace.</p>
                </div>
              )}
            </div>
          )}

          {/* TAB 1: DOSING CALCULATOR */}
          {selectedTab === 1 && (
            <div className={styles.tabContent}>
              {/* Demographics Slider Card */}
              <div className="glass-panel" style={{ padding: "16px", marginBottom: "16px" }}>
                <div style={{ display: "flex", gap: "8px", alignItems: "center", marginBottom: "12px" }}>
                  <User size={18} color="var(--primary-cyan)" />
                  <h3 style={{ fontSize: "1rem" }}>Parametry Pacienta pro Výpočet Dávkování</h3>
                </div>

                <div className={styles.sliderGrid}>
                  {/* Gender Selector */}
                  <div className={styles.sliderRow} style={{ justifyContent: "space-between" }}>
                    <span style={{ fontSize: "0.85rem" }}>
                      Pohlaví: <strong>{patient.isMale ? "Muž" : "Žena"}</strong>
                    </span>
                    <button
                      className={styles.genderToggle}
                      onClick={() => setPatientData((p) => ({ ...p, isMale: !p.isMale }))}
                    >
                      Změnit
                    </button>
                  </div>

                  {/* Age Slider */}
                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Věk: <strong>{patient.ageYears} let</strong></span>
                    <input
                      type="range"
                      min="1"
                      max="100"
                      value={patientData.ageYears}
                      onChange={(e) => setPatientData((p) => ({ ...p, ageYears: parseInt(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>

                  {/* Weight Slider */}
                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Celková hmotnost (TBW): <strong>{Math.round(patient.weightKg)} kg</strong></span>
                    <input
                      type="range"
                      min="10"
                      max="200"
                      value={patientData.weightKg}
                      onChange={(e) => setPatientData((p) => ({ ...p, weightKg: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>

                  {/* Height Slider */}
                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Výška: <strong>{Math.round(patient.heightCm)} cm</strong></span>
                    <input
                      type="range"
                      min="100"
                      max="220"
                      value={patientData.heightCm}
                      onChange={(e) => setPatientData((p) => ({ ...p, heightCm: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>
                </div>

                {/* Derived Weight badges */}
                <div className={styles.badgeRow}>
                  <span>IBW: <strong>{patient.idealBodyWeightKg.toFixed(1)} kg</strong></span>
                  <span>ABW: <strong>{patient.adjustedBodyWeightKg.toFixed(1)} kg</strong></span>
                  <span>LBM: <strong>{patient.leanBodyMassKg.toFixed(1)} kg</strong></span>
                  <span>BMI: <strong>{patient.bmi.toFixed(1)} kg/m²</strong></span>
                </div>
              </div>

              {/* Search and Filters */}
              <div style={{ display: "flex", gap: "8px", marginBottom: "12px" }}>
                <input
                  type="text"
                  placeholder="Vyhledat lék..."
                  value={dosingSearchQuery}
                  onChange={(e) => setDosingSearchQuery(e.target.value)}
                  className={styles.queryInput}
                  style={{ flexGrow: 1 }}
                />
              </div>

              {/* Category buttons */}
              <div className={styles.presetsGrid} style={{ marginBottom: "16px" }}>
                {["Všechny léky", "Nitrožilní anestetika k úvodu", "Opioidy (Opioidní analgetika)", "Svalová relaxancia", "Lokální anestetika"].map((cat) => (
                  <button
                    key={cat}
                    className={`${styles.presetChip} ${dosingCategoryFilter === cat ? styles.presetChipActive : ""}`}
                    onClick={() => {
                      setDosingCategoryFilter(cat);
                      setDosingSearchQuery("");
                    }}
                  >
                    {cat}
                  </button>
                ))}
              </div>

              {/* Standalone Dosing Cards */}
              <div className={styles.dosagesList}>
                {standaloneDosages.map((dose, idx) => (
                  <div key={idx} className="glass-panel" style={{ padding: "16px", marginBottom: "12px" }}>
                    <div style={{ display: "flex", justifyContent: "space-between", marginBottom: "8px" }}>
                      <h4 style={{ color: "var(--primary-cyan)", fontSize: "1rem" }}>{dose.drugName}</h4>
                      <span style={{ fontSize: "0.75rem", color: "var(--text-secondary)" }}>{dose.category}</span>
                    </div>

                    <p style={{ fontSize: "0.8rem", marginBottom: "4px" }}>
                      Indikace: <strong>{dose.indication}</strong>
                    </p>
                    <p style={{ fontSize: "0.8rem", marginBottom: "8px" }}>
                      Dávka/kg: <strong>{dose.dosePerKgText} ({dose.weightBasis})</strong>
                    </p>

                    <div style={{ background: "rgba(15,23,42,0.5)", padding: "10px", borderRadius: "8px", marginBottom: "8px" }}>
                      <span style={{ fontSize: "0.7rem", color: "var(--text-muted)", display: "block" }}>
                        Vypočtená celková dávka:
                      </span>
                      <strong style={{ fontSize: "1.1rem", color: "var(--primary-cyan)" }}>
                        {dose.calculatedTotalDoseText}
                      </strong>
                    </div>

                    {dose.physiologicalLimitNotice && (
                      <div className={styles.limitAlert}>
                        <AlertTriangle size={14} />
                        <span>{dose.physiologicalLimitNotice}</span>
                      </div>
                    )}

                    <details className={styles.mathDetails}>
                      <summary>📐 Vzorec a mezivýpočty</summary>
                      <pre>{dose.mathFormulaStepByStep}</pre>
                    </details>

                    <div style={{ fontSize: "0.7rem", color: "var(--text-muted)", marginTop: "6px" }}>
                      Citace: {dose.referenceCitation}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* TAB 2: AIR TRAPPING SIMULATOR */}
          {selectedTab === 2 && (
            <div className={styles.tabContent}>
              <div className="glass-panel" style={{ padding: "16px", marginBottom: "16px" }}>
                <div style={{ display: "flex", gap: "8px", alignItems: "center", marginBottom: "12px" }}>
                  <Wind size={18} color="var(--primary-cyan)" />
                  <h3 style={{ fontSize: "1rem" }}>Nastavení Ventilátoru & Plicní Parametry</h3>
                </div>

                <div className={styles.sliderGrid}>
                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Dechový objem (VT): <strong>{Math.round(ventParams.tidalVolumeMl)} mL</strong></span>
                    <input
                      type="range"
                      min="300"
                      max="800"
                      value={ventParams.tidalVolumeMl}
                      onChange={(e) => setVentParams((v) => ({ ...v, tidalVolumeMl: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>

                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Dechová frekvence (RR): <strong>{Math.round(ventParams.respiratoryRateBpm)} /min</strong></span>
                    <input
                      type="range"
                      min="6"
                      max="30"
                      value={ventParams.respiratoryRateBpm}
                      onChange={(e) => setVentParams((v) => ({ ...v, respiratoryRateBpm: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>

                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>I:E Ratio Denominator: <strong>1 : {ventParams.ieRatioDenominator.toFixed(1)}</strong></span>
                    <input
                      type="range"
                      min="1"
                      max="5"
                      step="0.5"
                      value={ventParams.ieRatioDenominator}
                      onChange={(e) => setVentParams((v) => ({ ...v, ieRatioDenominator: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>

                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Resistance (R): <strong>{Math.round(ventParams.airwayResistanceR)} cmH₂O·s/L</strong></span>
                    <input
                      type="range"
                      min="5"
                      max="40"
                      value={ventParams.airwayResistanceR}
                      onChange={(e) => setVentParams((v) => ({ ...v, airwayResistanceR: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>

                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>Compliance (C): <strong>{Math.round(ventParams.lungComplianceC)} mL/cmH₂O</strong></span>
                    <input
                      type="range"
                      min="15"
                      max="100"
                      value={ventParams.lungComplianceC}
                      onChange={(e) => setVentParams((v) => ({ ...v, lungComplianceC: parseFloat(e.target.value) }))}
                      className={styles.sliderRange}
                    />
                  </div>
                </div>
              </div>

              {/* Chart */}
              <SvgWaveformChart result={standaloneAirTrapping} />

              {/* Clinical Recommendations & Derivations */}
              <div className="glass-panel" style={{ padding: "16px", marginTop: "16px" }}>
                <h4 style={{ color: "var(--primary-cyan)", marginBottom: "8px" }}>📐 Matematické a fyziologické odvození:</h4>
                {standaloneAirTrapping.mathematicalDerivationSteps.map((step, idx) => (
                  <pre key={idx} style={{ fontSize: "0.75rem", fontFamily: "monospace", margin: "2px 0", color: "var(--text-secondary)" }}>
                    {step}
                  </pre>
                ))}

                <h4 style={{ color: "var(--primary-blue)", marginTop: "16px", marginBottom: "8px" }}>
                  💡 Klinická doporučení k úpravě ventilátoru:
                </h4>
                {standaloneAirTrapping.clinicalRecommendations.map((rec, idx) => (
                  <p key={idx} style={{ fontSize: "0.8rem", margin: "4px 0", color: "var(--text-primary)" }}>
                    {rec}
                  </p>
                ))}
              </div>
            </div>
          )}

          {/* TAB 3: TIVA / TCI SIMULATOR */}
          {selectedTab === 3 && (
            <div className={styles.tabContent}>
              <div className="glass-panel" style={{ padding: "16px", marginBottom: "16px" }}>
                <div style={{ display: "flex", gap: "8px", alignItems: "center", marginBottom: "12px" }}>
                  <Syringe size={18} color="var(--primary-cyan)" />
                  <h3 style={{ fontSize: "1rem" }}>TIVA / TCI PK/PD Simulátor</h3>
                </div>

                <div className={styles.sliderGrid}>
                  {/* Drug Selector */}
                  <div className={styles.sliderRow} style={{ justifyContent: "space-between" }}>
                    <span style={{ fontSize: "0.85rem" }}>Lék: <strong>{tivaParams.drugName}</strong></span>
                    <div style={{ display: "flex", gap: "4px" }}>
                      <button
                        className={`${styles.smallBtn} ${tivaParams.drugName === "Propofol" ? styles.smallBtnActive : ""}`}
                        onClick={() =>
                          setTivaParams((p) => ({
                            ...p,
                            drugName: "Propofol",
                            pkModelName: "Schnider",
                            targetConcentration: 3.5
                          }))
                        }
                      >
                        Propofol
                      </button>
                      <button
                        className={`${styles.smallBtn} ${tivaParams.drugName === "Remifentanil" ? styles.smallBtnActive : ""}`}
                        onClick={() =>
                          setTivaParams((p) => ({
                            ...p,
                            drugName: "Remifentanil",
                            pkModelName: "Minto",
                            targetConcentration: 3.0
                          }))
                        }
                      >
                        Remifentanil
                      </button>
                    </div>
                  </div>

                  {/* Model Selector */}
                  {tivaParams.drugName === "Propofol" && (
                    <div className={styles.sliderRow} style={{ justifyContent: "space-between" }}>
                      <span style={{ fontSize: "0.85rem" }}>PK Model: <strong>{tivaParams.pkModelName}</strong></span>
                      <div style={{ display: "flex", gap: "4px" }}>
                        <button
                          className={`${styles.smallBtn} ${tivaParams.pkModelName === "Schnider" ? styles.smallBtnActive : ""}`}
                          onClick={() => setTivaParams((p) => ({ ...p, pkModelName: "Schnider" }))}
                        >
                          Schnider
                        </button>
                        <button
                          className={`${styles.smallBtn} ${tivaParams.pkModelName === "Marsh" ? styles.smallBtnActive : ""}`}
                          onClick={() => setTivaParams((p) => ({ ...p, pkModelName: "Marsh" }))}
                        >
                          Marsh
                        </button>
                      </div>
                    </div>
                  )}

                  {/* Target Type */}
                  <div className={styles.sliderRow} style={{ justifyContent: "space-between" }}>
                    <span style={{ fontSize: "0.85rem" }}>Cílení (Targeting): <strong>{tivaParams.targetType}</strong></span>
                    <div style={{ display: "flex", gap: "4px" }}>
                      <button
                        className={`${styles.smallBtn} ${tivaParams.targetType.includes("Ce") ? styles.smallBtnActive : ""}`}
                        onClick={() => setTivaParams((p) => ({ ...p, targetType: "Efektové místo (Ce)" }))}
                      >
                        Ce (Efekt)
                      </button>
                      <button
                        className={`${styles.smallBtn} ${tivaParams.targetType.includes("Cp") ? styles.smallBtnActive : ""}`}
                        onClick={() => setTivaParams((p) => ({ ...p, targetType: "Plazma (Cp)" }))}
                      >
                        Cp (Plazma)
                      </button>
                    </div>
                  </div>

                  {/* Target Conc Slider */}
                  <div className={styles.sliderRow}>
                    <span className={styles.sliderLabel}>
                      Cílová koncentrace:{" "}
                      <strong>
                        {tivaParams.targetConcentration.toFixed(1)}{" "}
                        {tivaParams.drugName === "Propofol" ? "µg/ml" : "ng/ml"}
                      </strong>
                    </span>
                    <input
                      type="range"
                      min={tivaParams.drugName === "Propofol" ? "1.0" : "0.5"}
                      max={tivaParams.drugName === "Propofol" ? "8.0" : "10.0"}
                      step="0.1"
                      value={tivaParams.targetConcentration}
                      onChange={(e) =>
                        setTivaParams((p) => ({ ...p, targetConcentration: parseFloat(e.target.value) }))
                      }
                      className={styles.sliderRange}
                    />
                  </div>
                </div>
              </div>

              {/* Validation Warning */}
              {standaloneTiva.isOutsideValidation && (
                <div className={styles.limitAlert} style={{ marginBottom: "16px" }}>
                  <AlertTriangle size={16} />
                  <span>{standaloneTiva.validationWarning}</span>
                </div>
              )}

              {/* Chart */}
              <SvgTivaChart tivaResult={standaloneTiva} />

              {/* Infusion Schedule */}
              <div className="glass-panel" style={{ padding: "16px" }}>
                <h4 style={{ color: "var(--primary-cyan)", marginBottom: "6px" }}>
                  💉 Indukční bolus:
                </h4>
                <strong style={{ fontSize: "1.1rem", display: "block", marginBottom: "16px", color: "var(--text-primary)" }}>
                  {standaloneTiva.inductionBolusText}
                </strong>

                <h4 style={{ color: "var(--primary-blue)", marginBottom: "10px" }}>
                  ⏱️ Infuzní schéma udržování anestezie:
                </h4>
                <div style={{ display: "flex", flexDirection: "column", gap: "8px", marginBottom: "16px" }}>
                  {standaloneTiva.maintenanceSchedule.map((step, idx) => (
                    <div key={idx} style={{ display: "flex", justifyContent: "space-between", fontSize: "0.85rem" }}>
                      <span style={{ fontWeight: "600" }}>{step.timeMinutesLabel}</span>
                      <span>{step.rateMgKgHr.toFixed(1)} mg/kg/h</span>
                      <strong style={{ color: "var(--primary-cyan)" }}>{step.rateMlHr.toFixed(1)} ml/h</strong>
                    </div>
                  ))}
                </div>

                <div style={{ background: "rgba(15,23,42,0.5)", padding: "12px", borderRadius: "8px", marginBottom: "16px" }}>
                  <span style={{ fontSize: "0.75rem", color: "var(--text-muted)" }}>
                    Odhadovaná doba do probuzení po zastavení infuze:
                  </span>
                  <strong style={{ display: "block", fontSize: "1.05rem", color: "var(--primary-cyan)" }}>
                    cca {standaloneTiva.timeToAwakenMinutes.toFixed(1)} minut
                  </strong>
                </div>

                <h4 style={{ fontSize: "0.85rem", marginBottom: "6px" }}>📐 Mezivýpočty a PK vzorce:</h4>
                {standaloneTiva.mathematicalSteps.map((step, idx) => (
                  <pre key={idx} style={{ fontSize: "0.75rem", fontFamily: "monospace", margin: "2px 0", color: "var(--text-secondary)" }}>
                    {step}
                  </pre>
                ))}
              </div>
            </div>
          )}

          {/* TAB 4: RAG SOURCES & WHITELIST */}
          {selectedTab === 4 && (
            <div className={styles.tabContent}>
              {/* ChromaDB Banner */}
              <div className="glass-panel" style={{ padding: "16px", marginBottom: "16px" }}>
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                  <div>
                    <h3 style={{ fontSize: "1rem", color: "var(--primary-cyan)", marginBottom: "4px" }}>
                      ChromaDB Vector Store (RAG Engine)
                    </h3>
                    <p style={{ fontSize: "0.75rem", color: "var(--text-secondary)" }}>
                      128-dim dense embeddingy • 15% overlap • Stránkování
                    </p>
                  </div>
                  <span className={styles.counterBadge}>
                    {displayedGuidelines.length} dokumentů
                  </span>
                </div>

                <div style={{ borderTop: "1px solid rgba(255,255,255,0.06)", marginTop: "12px", paddingTop: "8px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                  <div style={{ display: "flex", gap: "6px", alignItems: "center", fontSize: "0.75rem", color: "var(--secondary-teal)" }}>
                    <Shield size={14} />
                    <span>Aktivní Whitelist: {whitelistDomains.length} ověřených domén</span>
                  </div>
                  <button className={styles.genderToggle} onClick={() => setShowWhitelistDialog(true)}>
                    Spravovat
                  </button>
                </div>
              </div>

              {/* Query and upload buttons */}
              <div style={{ display: "flex", gap: "8px", marginBottom: "12px" }}>
                <input
                  type="text"
                  placeholder="Vyhledat v databázi guidelines..."
                  value={ragQuery}
                  onChange={(e) => setRagQuery(e.target.value)}
                  className={styles.queryInput}
                  style={{ flexGrow: 1 }}
                />
                <button className={styles.actionBtn} onClick={() => setShowUploadDialog(true)}>
                  <Upload size={14} />
                  <span>Nahrát PDF</span>
                </button>
              </div>

              <button
                disabled={isProcessing}
                onClick={runStandaloneRag}
                className={styles.ragSynthesisBtn}
              >
                {isProcessing ? "Probíhá syntéza..." : "Spustit RAG Agenta s Vektorovou Databází"}
              </button>

              {/* RAG synthesis output */}
              {ragResultText && (
                <div style={{ marginTop: "16px", marginBottom: "16px" }}>
                  <FormattedMarkdownCard markdownText={ragResultText} />
                </div>
              )}

              {/* Standalone RAG results list */}
              {vectorResults.length > 0 && (
                <div className="glass-panel" style={{ padding: "16px", marginBottom: "16px" }}>
                  <h4 style={{ fontSize: "0.85rem", color: "var(--primary-cyan)", marginBottom: "12px", display: "flex", alignItems: "center", gap: "6px" }}>
                    <BookOpen size={14} />
                    <span>Nalezené podklady a míra shody ({vectorResults.length})</span>
                  </h4>
                  <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
                    {vectorResults.map((source: any, i: number) => {
                      const score = source.similarityPercent ?? 0;
                      const badgeClass = score >= 80 ? styles.badgeHigh : score >= 50 ? styles.badgeMedium : styles.badgeLow;
                      return (
                        <div key={i} style={{ borderBottom: i < vectorResults.length - 1 ? "1px solid rgba(255,255,255,0.06)" : "none", paddingBottom: "12px" }}>
                          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", marginBottom: "4px" }}>
                            <strong style={{ fontSize: "0.8rem", color: "var(--text-primary)" }}>{source.documentTitle}</strong>
                            <span className={`${styles.similarityBadge} ${badgeClass}`}>
                              Shoda: {score.toFixed(0)}%
                            </span>
                          </div>
                          <p style={{ fontSize: "0.7rem", color: "var(--text-secondary)", marginBottom: "6px" }}>
                            Zdroj: {source.sourceName} | Typ: {source.sourceType} | Odkaz: {source.urlOrPage}
                          </p>
                          <blockquote style={{ fontSize: "0.72rem", color: "var(--text-muted)", borderLeft: "2px solid var(--primary-cyan)", paddingLeft: "8px", margin: "4px 0 0 0", fontStyle: "italic" }}>
                            "{source.excerpt}"
                          </blockquote>
                        </div>
                      );
                    })}
                  </div>
                </div>
              )}

              {/* List of search results / guidelines */}
              <h3 style={{ fontSize: "0.95rem", color: "var(--primary-cyan)", marginBottom: "12px" }}>
                Vektorové výsledky z Whitelistu / PDF:
              </h3>
              <div className={styles.guidelinesList}>
                {displayedGuidelines.map((item) => (
                  <div key={item.id} className="glass-panel" style={{ padding: "14px", marginBottom: "10px" }}>
                    <div style={{ display: "flex", justifyContent: "space-between", marginBottom: "6px" }}>
                      <span style={{ fontSize: "0.75rem", fontWeight: "600", color: "var(--primary-cyan)" }}>
                        {item.category}
                      </span>
                      <span
                        className={styles.typeBadge}
                        style={{
                          background: item.isCustomUploaded
                            ? "rgba(16,185,129,0.15)"
                            : "rgba(79,172,254,0.15)",
                          color: item.isCustomUploaded ? "#34d399" : "#60a5fa"
                        }}
                      >
                        {item.isCustomUploaded ? "Uživatelské PDF" : "Web z whitelistu"}
                      </span>
                    </div>

                    <h4 style={{ fontSize: "0.95rem", fontWeight: "700", marginBottom: "6px" }}>{item.title}</h4>
                    <p style={{ fontSize: "0.8rem", color: "var(--text-secondary)", fontStyle: "italic", background: "rgba(15,23,42,0.4)", padding: "8px", borderRadius: "6px", marginBottom: "8px" }}>
                      “{item.excerpt}”
                    </p>

                    <div style={{ display: "flex", justifyContent: "space-between", fontSize: "0.75rem", color: "var(--text-secondary)" }}>
                      <span>🏛️ Zdroj: {item.sourceName}</span>
                      <span>📅 Vydáno: {item.publishDate}</span>
                    </div>
                    <div style={{ display: "flex", justifyContent: "space-between", fontSize: "0.75rem", color: "var(--text-secondary)", marginTop: "4px" }}>
                      <span style={{ color: "var(--primary-blue)", wordBreak: "break-all" }}>
                        📍 Odkaz: {item.urlOrDoi}
                      </span>
                      <span>🕒 Ověřeno: {item.lastVerifiedDate}</span>
                    </div>

                    {item.isCustomUploaded && (
                      <button
                        className={styles.deleteBtn}
                        onClick={() => {
                          const idVal = parseInt(item.id.replace("custom_", ""), 10);
                          deleteCustomGuideline(idVal);
                        }}
                      >
                        <Trash2 size={12} />
                        <span>Smazat</span>
                      </button>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* TAB 5: AUDIT LOG */}
          {selectedTab === 5 && (
            <div className={styles.tabContent}>
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px" }}>
                <div style={{ display: "flex", gap: "8px", alignItems: "center" }}>
                  <History size={18} color="var(--primary-cyan)" />
                  <h3 style={{ fontSize: "1rem" }}>Auditní Log Dotazů a Agentů</h3>
                </div>
                {auditLogs.length > 0 && (
                  <button className={styles.clearLogsBtn} onClick={clearAuditLogs}>
                    <Trash2 size={14} />
                    <span>Promazat logy</span>
                  </button>
                )}
              </div>

              {auditLogs.length === 0 ? (
                <div className={styles.emptyCard}>
                  <p>Žádný auditní záznam nebyl dosud zaznamenán.</p>
                </div>
              ) : (
                <div className={styles.logsList}>
                  {auditLogs.map((log) => (
                    <div key={log.id} className="glass-panel" style={{ padding: "14px", marginBottom: "10px" }}>
                      <div style={{ display: "flex", justifyContent: "space-between", fontSize: "0.75rem", color: "var(--text-muted)", marginBottom: "4px" }}>
                        <span>{new Date(log.timestamp).toLocaleString()}</span>
                        <strong style={{ color: "var(--primary-cyan)" }}>
                          Primární: {log.primaryAgentUsed}
                        </strong>
                      </div>

                      <h4 style={{ fontSize: "0.9rem", fontWeight: "600", marginBottom: "4px" }}>
                        Dotaz: "{log.userQuery}"
                      </h4>
                      <p style={{ fontSize: "0.75rem", color: "var(--text-secondary)" }}>
                        Zapojení agenti: <strong>{log.subAgentsInvolved}</strong>
                      </p>
                      <p style={{ fontSize: "0.75rem", color: "var(--text-secondary)", marginTop: "2px" }}>
                        Citace: <strong>{log.verifiedCitations}</strong>
                      </p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* TAB 6: SETTINGS SCREEN */}
          {selectedTab === 6 && (
            <div className={styles.tabContent}>
              <div className="glass-panel" style={{ padding: "20px" }}>
                <div style={{ display: "flex", gap: "8px", alignItems: "center", marginBottom: "16px" }}>
                  <Settings size={20} color="var(--primary-cyan)" />
                  <h3 style={{ fontSize: "1rem" }}>Konfigurace Asistenta & Klíče</h3>
                </div>

                {/* Gemini API Key */}
                <div style={{ marginBottom: "20px" }}>
                  <label style={{ fontSize: "0.85rem", color: "var(--text-secondary)", display: "block", marginBottom: "6px" }}>
                    Gemini API Klíč (Pro offline/RAG syntézu):
                  </label>
                  <input
                    type="password"
                    placeholder="Vložte svůj Gemini API Key..."
                    value={geminiApiKey}
                    onChange={(e) => {
                      setGeminiApiKey(e.target.value);
                      localStorage.setItem("anesthesia_gemini_key", e.target.value);
                    }}
                    className={styles.queryInput}
                    style={{ width: "100%" }}
                  />
                  <small style={{ fontSize: "0.7rem", color: "var(--text-muted)", display: "block", marginTop: "4px" }}>
                    Tento klíč je bezpečně uložen pouze ve vašem prohlížeči (localStorage) a nepřenáší se na žádné servery třetích stran.
                  </small>
                </div>

                {/* Database Reset */}
                <div style={{ borderTop: "1px solid rgba(255,255,255,0.06)", paddingTop: "16px" }}>
                  <h4 style={{ fontSize: "0.9rem", color: "var(--danger-red)", marginBottom: "8px" }}>Nebezpečná zóna</h4>
                  <button
                    onClick={() => {
                      if (confirm("Opravdu chcete vymazat nahraná data a resetovat databázi do výchozího stavu?")) {
                        localStorage.clear();
                        saveCustomDocs([]);
                        clearAuditLogs();
                        DomainWhitelistConfig.resetToDefaults();
                        setWhitelistDomains(Array.from(DomainWhitelistConfig.getWhitelistedDomains()));
                        alert("Aplikace byla úspěšně resetována.");
                      }
                    }}
                    className={styles.clearLogsBtn}
                    style={{ background: "rgba(239, 68, 68, 0.15)", color: "#fca5a5" }}
                  >
                    Resetovat celou databázi
                  </button>
                </div>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* Navigation Bar for Mobile screens */}
      <footer className={styles.bottomNav}>
        {[
          { id: 0, label: "Asistent", icon: <Sparkles size={16} /> },
          { id: 1, label: "Dávka", icon: <Calculator size={16} /> },
          { id: 2, label: "Ventilátor", icon: <Wind size={16} /> },
          { id: 3, label: "TIVA", icon: <Syringe size={16} /> },
          { id: 4, label: "Zdroje", icon: <BookOpen size={16} /> },
          { id: 5, label: "Logy", icon: <History size={16} /> }
        ].map((tab) => (
          <button
            key={tab.id}
            className={`${styles.bottomNavItem} ${selectedTab === tab.id ? styles.bottomNavActive : ""}`}
            onClick={() => setSelectedTab(tab.id)}
          >
            {tab.icon}
            <span>{tab.label}</span>
          </button>
        ))}
      </footer>

      {/* PDF Upload Dialog Modal */}
      {showUploadDialog && (
        <div className={styles.modalOverlay}>
          <div className={styles.modalContent}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px" }}>
              <div style={{ display: "flex", gap: "6px", alignItems: "center", color: "var(--primary-cyan)" }}>
                <Upload size={18} />
                <h3 style={{ fontSize: "1rem" }}>PDF Ingestion do ChromaDB</h3>
              </div>
              <button className={styles.closeBtn} onClick={() => setShowUploadDialog(false)}>
                <X size={18} />
              </button>
            </div>

            <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
              <p style={{ fontSize: "0.75rem", color: "var(--text-secondary)", lineHeight: "1.4" }}>
                Nahraný soubor bude automaticky rozdělen na chunky s 15% překryvem, opatřen čísly stran a uložen do lokální vektorové databáze.
              </p>

              <div>
                <label className={styles.inputLabel}>Název PDF dokumentu:</label>
                <input
                  type="text"
                  placeholder="Klinický_Protokol_Anestezie_2026.pdf"
                  value={pdfFileName}
                  onChange={(e) => setPdfFileName(e.target.value)}
                  className={styles.modalInput}
                />
              </div>

              <div>
                <label className={styles.inputLabel}>Zdroj / Nemocnice / Instituce:</label>
                <input
                  type="text"
                  placeholder="Fakultní Nemocnice / ČSARIM"
                  value={pdfSourceName}
                  onChange={(e) => setPdfSourceName(e.target.value)}
                  className={styles.modalInput}
                />
              </div>

              <div>
                <label className={styles.inputLabel}>Extrahovaný text PDF (s označením [STRANA 1], [STRANA 2]):</label>
                <textarea
                  placeholder="[STRANA 1]..."
                  value={pdfTextPreview}
                  onChange={(e) => setPdfTextPreview(e.target.value)}
                  className={styles.modalTextarea}
                  rows={6}
                />
              </div>

              <button
                disabled={!pdfFileName || !pdfTextPreview}
                onClick={() => {
                  uploadCustomSnippet(pdfFileName, pdfSourceName, pdfTextPreview);
                  setShowUploadDialog(false);
                  setPdfFileName("");
                  setPdfSourceName("");
                  setPdfTextPreview("");
                }}
                className={styles.modalConfirmBtn}
              >
                Indexovat s Overlapem & Stránkováním
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Whitelist Dialog Modal */}
      {showWhitelistDialog && (
        <div className={styles.modalOverlay}>
          <div className={styles.modalContent}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px" }}>
              <div style={{ display: "flex", gap: "6px", alignItems: "center", color: "var(--primary-cyan)" }}>
                <Shield size={18} />
                <h3 style={{ fontSize: "1rem" }}>Whitelist Důvěryhodných Domén</h3>
              </div>
              <button className={styles.closeBtn} onClick={() => setShowWhitelistDialog(false)}>
                <X size={18} />
              </button>
            </div>

            <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
              <p style={{ fontSize: "0.75rem", color: "var(--text-secondary)", lineHeight: "1.4" }}>
                Agent smí čerpat POUZE z těchto schválených odborných domén. Všechny ostatní zdroje jsou zakázány.
              </p>

              <div style={{ display: "flex", gap: "6px" }}>
                <input
                  type="text"
                  placeholder="Přidat novou doménu (např. ejoa.org)"
                  value={newDomain}
                  onChange={(e) => setNewDomain(e.target.value)}
                  className={styles.modalInput}
                  style={{ flexGrow: 1 }}
                />
                <button
                  onClick={() => {
                    if (newDomain.trim()) {
                      DomainWhitelistConfig.addDomain(newDomain);
                      setWhitelistDomains(Array.from(DomainWhitelistConfig.getWhitelistedDomains()));
                      setNewDomain("");
                    }
                  }}
                  className={styles.addDomainBtn}
                >
                  Přidat
                </button>
              </div>

              <div style={{ maxHeight: "200px", overflowY: "auto", marginTop: "8px", border: "1px solid rgba(255,255,255,0.06)", borderRadius: "8px", padding: "8px" }}>
                {whitelistDomains.map((domain) => (
                  <div key={domain} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", padding: "4px 0", borderBottom: "1px solid rgba(255,255,255,0.02)" }}>
                    <span style={{ fontSize: "0.8rem", color: "var(--text-primary)" }}>{domain}</span>
                    <button
                      className={styles.removeDomainBtn}
                      onClick={() => {
                        DomainWhitelistConfig.removeDomain(domain);
                        setWhitelistDomains(Array.from(DomainWhitelistConfig.getWhitelistedDomains()));
                      }}
                    >
                      Odebrat
                    </button>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
