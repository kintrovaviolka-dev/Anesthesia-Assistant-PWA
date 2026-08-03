import { NextResponse } from "next/server";

export async function POST(req: Request) {
  try {
    const { query, context, apiKey } = await req.json();

    // Fall back to server environment variable if no custom key is supplied
    const activeApiKey = apiKey || process.env.GEMINI_API_KEY;

    if (!activeApiKey) {
      return NextResponse.json(
        {
          text: `⚠️ **CHYBA: Chybí Gemini API klíč.**\n\nNebylo možné odeslat dotaz do Gemini API, protože v nastavení ani v proměnných prostředí (Vercel) nebyl nalezen platný API klíč. Zadejte jej prosím v záložce Nastavení.`
        },
        { status: 200 }
      );
    }

    const promptText = `Jsi anesteziologický asistent a simulátor (RAG model).
Máš k dispozici pouze následující ověřené úryvky z whitelistu nebo nahraných dokumentů:

---
${context}
---

Uživatel se ptá na: "${query}"

Vypracuj vysoce strukturovanou a přesnou klinickou syntézu na základě poskytnutých zdrojů.
Dodržuj tyto pokyny:
1. Odpověz v češtině.
2. Struktura výstupu MUSÍ obsahovat tyto sekce (pokud jsou relevantní):
   - **Klinické shrnutí / Kontext** (2-3 věty)
   - **Hlavní doporučení a postupy** (přehledný seznam odrážek s označením zdroje)
   - **Dávkování, limity a bezpečnostní upozornění** (všechny konkrétní číselné dávky, limity a kontraindikace)
   - **Rozpory v doporučeních** (pouze pokud nalezené zdroje obsahují protichůdné informace)
3. Drž se výhradně faktů uvedených ve zdrojích výše. Pokud tam odpověď není, napiš to.
4. Neuváděj žádná právní odmítnutí odpovědnosti ani disclaimery (jako "Tento výpočet nenahrazuje klinický úsudek").
5. Formátuj výstup v přehledném markdownu (přiměřené nadpisy, odrážky, tučné písmo).`;

    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${activeApiKey}`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          contents: [
            {
              role: "user",
              parts: [{ text: promptText }]
            }
          ],
          generationConfig: {
            temperature: 0.15,
            maxOutputTokens: 1024
          }
        })
      }
    );

    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}));
      console.error("Gemini API error status:", response.status, errorData);
      return NextResponse.json(
        { text: `⚠️ **Chyba API:** Gemini vrátil chybu (Status ${response.status}). Zkontrolujte prosím platnost API klíče v Nastavení.` },
        { status: 200 }
      );
    }

    const result = await response.json();
    const generatedText = result?.candidates?.[0]?.content?.parts?.[0]?.text || "Žádný výstup nebyl vygenerován.";

    return NextResponse.json({ text: generatedText });
  } catch (error: any) {
    console.error("Orchestrator API endpoint error:", error);
    return NextResponse.json(
      { text: `⚠️ **Interní chyba serveru:** ${error?.message || "Neznámá chyba"}` },
      { status: 500 }
    );
  }
}
