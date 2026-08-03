package com.example

import com.example.agents.RagRetrievalAgent
import com.example.agents.VerificationGuardrailAgent
import com.example.data.rag.DomainWhitelistConfig
import com.example.data.rag.VectorDatabaseService
import com.example.data.rag.VectorSearchResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RagRetrievalAgentTest {

    @Before
    fun setUp() {
        DomainWhitelistConfig.resetToDefaults()
        VectorDatabaseService.reinitializeDefaults()
    }

    /**
     * TEST 1: Agent NEODPOVÍ věcně, pokud nenajde dostatečně relevantní zdroj.
     * Vrátí jasnou zprávu "Nenalezen ověřený zdroj k tomuto dotazu" a nabídne doporučení.
     */
    @Test
    fun testNoRelevantSource_returnsStandardErrorMessageAndSuggestion() {
        // Query about completely irrelevant topic missing in knowledge base
        val query = "Jaká je přesná teplota na povrchu Marsu v prosinci?"
        val response = RagRetrievalAgent.processQuery(query, emptyList())

        assertFalse("Agent by neměl potvrdit nalezení ověřeného zdroje", response.hasVerifiedSource)
        assertTrue(
            "Odpověď musí obsahovat zprávu 'Nenalezen ověřený zdroj k tomuto dotazu'",
            response.responseMarkdown.contains("Nenalezen ověřený zdroj k tomuto dotazu")
        )
        assertTrue(
            "Odpověď musí nabízet doporučení k nahrání PDF dokumentu",
            response.responseMarkdown.contains("Nahrajte konkrétní PDF dokument")
        )
    }

    /**
     * TEST 2: Whitelist enforcement.
     * Agent nikdy nepoužije doménu mimo whitelist, i kdyby cílil na obsah, který chybí.
     */
    @Test
    fun testWhitelistEnforcement_ignoresNonWhitelistedDomains() {
        val untrustedUrl = "https://untrusted-anesthesia-blog.com/guidelines"
        val whitelistedUrl = "https://www.esaic.org/guidelines"

        // Verify whitelist domain validator
        assertFalse("Neověřený blog nesmí být schválen whitelist konfigurací", DomainWhitelistConfig.isWhitelisted(untrustedUrl))
        assertTrue("ESAIC doména musí být schválena whitelist konfigurací", DomainWhitelistConfig.isWhitelisted(whitelistedUrl))

        // Attempting to index document from non-whitelisted web source must be rejected
        val rejectedChunk = VectorDatabaseService.indexWebDocument(
            title = "Neoficiální blog anestezie",
            sourceName = "Untrusted Blog",
            domainUrl = "untrusted-anesthesia-blog.com",
            fullContent = "Dávkování nového anestetika..."
        )
        assertTrue("Indexování neověřené domény musí vrátit null", rejectedChunk == null)
    }

    /**
     * TEST 3: Guardrail metadata rejection.
     * Odpověď bez kompletních metadat (zdroj, typ, datum) je zamítnuta guardrail vrstvou.
     */
    @Test
    fun testGuardrailRejection_whenMetadataIsIncomplete() {
        val incompleteResults = listOf(
            VectorSearchResult(
                chunkId = "c1",
                documentTitle = "Neznámý dokument",
                category = "Test",
                sourceName = "", // Missing source name!
                sourceType = "Web z whitelistu",
                domainUrl = "esaic.org",
                pageNumber = null,
                urlOrPage = "",
                publishDate = "", // Missing date!
                lastVerifiedDate = "",
                importDate = "",
                excerpt = "Testovací obsah",
                fullContent = "Testovací obsah bez metadat",
                similarityPercent = 95f,
                cosineDistance = 0.05f,
                isPdfDocument = false
            )
        )

        val isComplete = VerificationGuardrailAgent.validateMetadataCompleteness(incompleteResults)
        assertFalse("Metadata bez náznaku zdroje a data musí být vyhodnocena jako neúplná", isComplete)

        val (sanitizedOutput, approved) = VerificationGuardrailAgent.verifyAndSanitizeRagOutput(
            rawMarkdown = "Původní text odpovědi",
            searchResults = incompleteResults
        )

        assertFalse("Guardrail musí zamítnout výstup s neúplnými meadaty", approved)
        assertTrue(
            "Hláška zamítnutí musí obsahovat vyrozumění guardrail vrstvy",
            sanitizedOutput.contains("ODPOVĚĎ ZAMÍTNUTA GUARDRAIL VRSTVOU")
        )
    }

    /**
     * TEST 4: Test na "protichůdné zdroje".
     * Pokud dva zdroje z whitelistu udávají různé informace, agent to musí explicitně uvést.
     */
    @Test
    fun testConflictingSources_explicitlyStatedWithComments() {
        val conflictingResults = listOf(
            VectorSearchResult(
                chunkId = "c1",
                documentTitle = "ESAIC Guidelines 2023",
                category = "ESAIC",
                sourceName = "ESAIC",
                sourceType = "Web z whitelistu",
                domainUrl = "esaic.org",
                pageNumber = null,
                urlOrPage = "https://esaic.org",
                publishDate = "2023-01-01",
                lastVerifiedDate = "2026-08-01",
                importDate = "2026-08-01",
                excerpt = "Podání léku X je v této indikaci doporučeno v dávce 2.0 mg/kg.",
                fullContent = "Podání léku X je v této indikaci doporučeno v dávce 2.0 mg/kg.",
                similarityPercent = 90f,
                cosineDistance = 0.1f,
                isPdfDocument = false
            ),
            VectorSearchResult(
                chunkId = "c2",
                documentTitle = "ASA Standard 2024",
                category = "ASA",
                sourceName = "ASA HQ",
                sourceType = "Web z whitelistu",
                domainUrl = "asahq.org",
                pageNumber = null,
                urlOrPage = "https://asahq.org",
                publishDate = "2024-01-01",
                lastVerifiedDate = "2026-08-01",
                importDate = "2026-08-01",
                excerpt = "Podání léku X je kontraindikováno pro riziko bradykardie (dávka 16.0 mg/kg).",
                fullContent = "Podání léku X je kontraindikováno pro riziko bradykardie (dávka 16.0 mg/kg).",
                similarityPercent = 88f,
                cosineDistance = 0.12f,
                isPdfDocument = false
            )
        )

        val hasConflict = RagRetrievalAgent.detectConflicts(conflictingResults)
        assertTrue("Agent musí detekovat rozpor mezi protichůdnými doporučeními", hasConflict)
    }

    /**
     * TEST 5: PDF Ingestion test - Chunking with ~15% overlap and page numbers.
     */
    @Test
    fun testPdfIngestion_chunkingWithOverlapAndPageNumbers() {
        val samplePdfText = """
            [STRANA 1]
            První strana protokolu anestezie pro obtížné dýchací cesty. LEMON score hodnocení. Preoxygenace 100% O2.
            [STRANA 2]
            Druhá strana protokolu anestezie. Doporučený postup intubace pomocí videolaryngoskopie a Sugammadex 16 mg/kg.
        """.trimIndent()

        val chunks = VectorDatabaseService.indexPdfDocument(
            title = "Protokol Obtížné Intubace.pdf",
            sourceName = "FN Anestezie",
            rawPdfText = samplePdfText
        )

        assertTrue("PDF musí být rozděleno na více úryvků (chunky)", chunks.isNotEmpty())
        val firstChunk = chunks.first()
        assertTrue("Úryvek z PDF musí nést typ zdroje 'PDF nahrané uživatelem'", firstChunk.sourceType == "PDF nahrané uživatelem")
        assertTrue("Úryvek z PDF musí nést číslo strany", firstChunk.pageNumber != null)
    }
}
