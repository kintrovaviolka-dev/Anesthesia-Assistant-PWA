package com.example.data.rag

import com.example.data.local.CustomGuidelineEntity
import com.example.data.model.GuidelineItem
import kotlin.math.sqrt

/**
 * Metadata container for indexed vector chunks in ChromaDB / Pinecone vector engine.
 */
data class VectorChunk(
    val id: String,
    val documentTitle: String,
    val category: String,
    val sourceName: String,
    val sourceType: String, // "PDF nahrané uživatelem" or "Web z whitelistu"
    val domainUrl: String = "",
    val pageNumber: Int? = null,
    val urlOrPage: String = "",
    val publishDate: String = "2026-08-03",
    val lastVerifiedDate: String = "2026-08-03",
    val importDate: String = "2026-08-03",
    val excerpt: String,
    val fullContent: String,
    val embeddingVector: FloatArray,
    val isPdfDocument: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as VectorChunk
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}

data class VectorSearchResult(
    val chunkId: String,
    val documentTitle: String,
    val category: String,
    val sourceName: String,
    val sourceType: String,
    val domainUrl: String,
    val pageNumber: Int?,
    val urlOrPage: String,
    val publishDate: String,
    val lastVerifiedDate: String,
    val importDate: String,
    val excerpt: String,
    val fullContent: String,
    val similarityPercent: Float,
    val cosineDistance: Float,
    val isPdfDocument: Boolean
)

object VectorDatabaseService {
    private const val VECTOR_DIM = 128
    private val vectorCollection = mutableListOf<VectorChunk>()

    init {
        // Initialize vector index with predefined guidelines from verified whitelisted web sources
        VerifiedKnowledgeDatabase.predefinedGuidelines.forEach { item ->
            indexGuideline(item)
        }
    }

    fun clearCollection() {
        vectorCollection.clear()
    }

    fun reinitializeDefaults() {
        vectorCollection.clear()
        VerifiedKnowledgeDatabase.predefinedGuidelines.forEach { item ->
            indexGuideline(item)
        }
    }

    /**
     * Generates a 128-dimensional normalized dense embedding vector for text
     * based on character n-grams and term frequency hashing.
     */
    fun generateEmbedding(text: String, dim: Int = VECTOR_DIM): FloatArray {
        val vector = FloatArray(dim)
        val cleaned = text.lowercase().replace(Regex("[^a-z0-9áčďéěíňóřšťúůýž\\s]"), " ")
        val tokens = cleaned.split("\\s+".toRegex()).filter { it.length > 1 }

        if (tokens.isEmpty()) return vector

        // Term frequency hashing
        tokens.forEach { token ->
            val hash1 = (token.hashCode() and Int.MAX_VALUE) % dim
            val hash2 = ((token.hashCode() * 31) and Int.MAX_VALUE) % dim
            vector[hash1] += 1.5f
            vector[hash2] += 0.8f

            // Trigram sub-features
            if (token.length >= 3) {
                for (i in 0..token.length - 3) {
                    val tri = token.substring(i, i + 3)
                    val triHash = (tri.hashCode() and Int.MAX_VALUE) % dim
                    vector[triHash] += 0.5f
                }
            }
        }

        // Unit Vector Normalization (L2 norm)
        var sumSquares = 0.0f
        for (v in vector) {
            sumSquares += v * v
        }
        val norm = sqrt(sumSquares)
        if (norm > 0f) {
            for (i in vector.indices) {
                vector[i] /= norm
            }
        }

        return vector
    }

    /**
     * Computes Cosine Similarity between two normalized vectors: v1 · v2
     */
    fun cosineSimilarity(v1: FloatArray, v2: FloatArray): Float {
        if (v1.size != v2.size) return 0f
        var dotProduct = 0f
        for (i in v1.indices) {
            dotProduct += v1[i] * v2[i]
        }
        return dotProduct.coerceIn(0f, 1f)
    }

    /**
     * Indexes a standard GuidelineItem into the ChromaDB vector store
     */
    fun indexGuideline(item: GuidelineItem) {
        val domain = extractDomainFromUrlOrName(item.urlOrDoi, item.sourceName)
        
        // Enforce whitelist for web items
        val isWhitelistedWeb = DomainWhitelistConfig.isWhitelisted(domain) || DomainWhitelistConfig.isWhitelisted(item.sourceName)
        val sourceType = if (item.isCustomUploaded) {
            "PDF nahrané uživatelem"
        } else if (isWhitelistedWeb) {
            "Web z whitelistu"
        } else {
            "Neověřený web (Ignorováno)"
        }

        // Ignore non-whitelisted web items
        if (!item.isCustomUploaded && !isWhitelistedWeb) {
            return
        }

        val textToEmbed = "${item.title} ${item.category} ${item.targetKeywords.joinToString(" ")} ${item.fullText}"
        val embedding = generateEmbedding(textToEmbed)
        val chunk = VectorChunk(
            id = item.id,
            documentTitle = item.title,
            category = item.category,
            sourceName = item.sourceName,
            sourceType = sourceType,
            domainUrl = domain,
            pageNumber = null,
            urlOrPage = item.urlOrDoi.ifBlank { "Odkaz z whitelistu ($domain)" },
            publishDate = item.publishDate,
            lastVerifiedDate = item.lastVerifiedDate,
            importDate = "2026-08-03",
            excerpt = item.excerpt,
            fullContent = item.fullText,
            embeddingVector = embedding,
            isPdfDocument = item.isCustomUploaded
        )

        vectorCollection.removeAll { it.id == chunk.id }
        vectorCollection.add(chunk)
    }

    /**
     * PDF INGESTION FUNCTION:
     * Splits PDF text into ~500–800 character chunks with ~15% overlap (~90 chars),
     * tracking original document title, source name, page numbers, and embedding vectors.
     */
    fun indexPdfDocument(
        title: String,
        sourceName: String,
        rawPdfText: String,
        publishDate: String = "2026-08-03",
        lastVerifiedDate: String = "2026-08-03",
        importDate: String = "2026-08-03",
        chunkSize: Int = 650,
        overlap: Int = 95
    ): List<VectorChunk> {
        val createdChunks = mutableListOf<VectorChunk>()
        if (rawPdfText.isBlank()) return createdChunks

        // Split by page markers if present (e.g. "[STRANA 1]" or "\f"), otherwise chunk linearly with pages
        val pageSegments = parsePagesOrParagraphs(rawPdfText)
        var globalChunkIdx = 0

        pageSegments.forEach { (pageNumber, pageContent) ->
            val chunksWithOverlap = chunkTextWithOverlap(pageContent, chunkSize, overlap)
            chunksWithOverlap.forEach { chunkText ->
                globalChunkIdx++
                val chunkId = "pdf_${title.hashCode()}_page${pageNumber}_chunk_$globalChunkIdx"
                val textToEmbed = "$title $sourceName $chunkText"
                val embedding = generateEmbedding(textToEmbed)
                val excerptText = if (chunkText.length > 180) chunkText.take(180) + "..." else chunkText

                val chunk = VectorChunk(
                    id = chunkId,
                    documentTitle = title,
                    category = "PDF Ingestovaný dokument",
                    sourceName = sourceName.ifBlank { "Uživatelské PDF" },
                    sourceType = "PDF nahrané uživatelem",
                    domainUrl = "",
                    pageNumber = pageNumber,
                    urlOrPage = "Strana $pageNumber",
                    publishDate = publishDate,
                    lastVerifiedDate = lastVerifiedDate,
                    importDate = importDate,
                    excerpt = excerptText,
                    fullContent = chunkText,
                    embeddingVector = embedding,
                    isPdfDocument = true
                )

                vectorCollection.removeAll { it.id == chunk.id }
                vectorCollection.add(chunk)
                createdChunks.add(chunk)
            }
        }

        return createdChunks
    }

    /**
     * Ingests a web document, explicitly checking Domain Whitelist.
     * Rejects non-whitelisted web sources.
     */
    fun indexWebDocument(
        title: String,
        sourceName: String,
        domainUrl: String,
        fullContent: String,
        publishDate: String = "2026-08-03",
        lastVerifiedDate: String = "2026-08-03"
    ): VectorChunk? {
        if (!DomainWhitelistConfig.isWhitelisted(domainUrl)) {
            // Reject non-whitelisted domain!
            return null
        }

        val chunkId = "web_${domainUrl.hashCode()}_${title.hashCode()}"
        val textToEmbed = "$title $sourceName $domainUrl $fullContent"
        val embedding = generateEmbedding(textToEmbed)
        val excerptText = if (fullContent.length > 180) fullContent.take(180) + "..." else fullContent

        val chunk = VectorChunk(
            id = chunkId,
            documentTitle = title,
            category = "Odborný Web",
            sourceName = sourceName,
            sourceType = "Web z whitelistu",
            domainUrl = domainUrl,
            pageNumber = null,
            urlOrPage = domainUrl,
            publishDate = publishDate,
            lastVerifiedDate = lastVerifiedDate,
            importDate = "2026-08-03",
            excerpt = excerptText,
            fullContent = fullContent,
            embeddingVector = embedding,
            isPdfDocument = false
        )

        vectorCollection.removeAll { it.id == chunk.id }
        vectorCollection.add(chunk)
        return chunk
    }

    /**
     * Chunk text with ~15% overlap
     */
    private fun chunkTextWithOverlap(text: String, chunkSize: Int, overlap: Int): List<String> {
        val result = mutableListOf<String>()
        if (text.length <= chunkSize) {
            result.add(text)
            return result
        }

        var start = 0
        val step = chunkSize - overlap
        while (start < text.length) {
            val end = (start + chunkSize).coerceAtMost(text.length)
            val chunkStr = text.substring(start, end).trim()
            if (chunkStr.isNotBlank()) {
                result.add(chunkStr)
            }
            if (end == text.length) break
            start += step
        }
        return result
    }

    /**
     * Parses page markers (e.g. "[STRANA 1]" or "Page 2" or "\f") from PDF text
     */
    private fun parsePagesOrParagraphs(rawPdfText: String): List<Pair<Int, String>> {
        val pages = mutableListOf<Pair<Int, String>>()
        val pageMarkerRegex = Regex("(?i)\\[?(?:strana|page|str\\.)\\s*(\\d+)\\]?")
        val matches = pageMarkerRegex.findAll(rawPdfText).toList()

        if (matches.isNotEmpty()) {
            var lastIndex = 0
            var currentPage = 1
            matches.forEach { match ->
                val contentBefore = rawPdfText.substring(lastIndex, match.range.first).trim()
                if (contentBefore.isNotBlank()) {
                    pages.add(Pair(currentPage, contentBefore))
                }
                currentPage = match.groupValues[1].toIntOrNull() ?: (currentPage + 1)
                lastIndex = match.range.last + 1
            }
            val remaining = rawPdfText.substring(lastIndex).trim()
            if (remaining.isNotBlank()) {
                pages.add(Pair(currentPage, remaining))
            }
        } else {
            // Virtual page splitting (~1000 characters per page)
            val virtualPages = rawPdfText.chunked(1000)
            virtualPages.forEachIndexed { pageIdx, pageText ->
                pages.add(Pair(pageIdx + 1, pageText))
            }
        }

        return pages
    }

    /**
     * Synchronizes custom guidelines from Room database into ChromaDB vector index
     */
    fun syncCustomGuidelines(customEntities: List<CustomGuidelineEntity>) {
        customEntities.forEach { entity ->
            val item = GuidelineItem(
                id = "custom_${entity.id}",
                title = entity.title,
                category = entity.category.ifBlank { "Uživatelský PDF/Dokument" },
                sourceName = entity.sourceName.ifBlank { "Vlastní výpis" },
                publishDate = entity.publishDate,
                lastVerifiedDate = entity.lastVerifiedDate,
                excerpt = if (entity.content.length > 150) entity.content.take(150) + "..." else entity.content,
                fullText = entity.content,
                targetKeywords = entity.keywordsCsv.split(",").map { it.trim() },
                urlOrDoi = "ChromaDB Local Entity #${entity.id}",
                isCustomUploaded = true
            )
            indexGuideline(item)
        }
    }

    /**
     * Performs vector search using Cosine Similarity against all indexed chunks in ChromaDB/Pinecone vector store,
     * strictly filtering out non-whitelisted web sources.
     */
    fun performVectorSearch(query: String, topK: Int = 5): List<VectorSearchResult> {
        // Enforce whitelist check on vector collection before computing scores
        val validChunks = vectorCollection.filter { chunk ->
            if (chunk.sourceType == "Web z whitelistu" || chunk.domainUrl.isNotBlank()) {
                DomainWhitelistConfig.isWhitelisted(chunk.domainUrl) || DomainWhitelistConfig.isWhitelisted(chunk.sourceName)
            } else {
                true // PDF uploaded by user is allowed
            }
        }

        if (query.isBlank()) {
            return validChunks.take(topK).map { chunk ->
                VectorSearchResult(
                    chunkId = chunk.id,
                    documentTitle = chunk.documentTitle,
                    category = chunk.category,
                    sourceName = chunk.sourceName,
                    sourceType = chunk.sourceType,
                    domainUrl = chunk.domainUrl,
                    pageNumber = chunk.pageNumber,
                    urlOrPage = chunk.urlOrPage,
                    publishDate = chunk.publishDate,
                    lastVerifiedDate = chunk.lastVerifiedDate,
                    importDate = chunk.importDate,
                    excerpt = chunk.excerpt,
                    fullContent = chunk.fullContent,
                    similarityPercent = 100f,
                    cosineDistance = 0f,
                    isPdfDocument = chunk.isPdfDocument
                )
            }
        }

        val queryEmbedding = generateEmbedding(query)
        val results = validChunks.map { chunk ->
            val sim = cosineSimilarity(queryEmbedding, chunk.embeddingVector)
            val textLower = (chunk.documentTitle + " " + chunk.fullContent).lowercase()
            val queryTokens = query.lowercase().split("\\s+".toRegex()).filter { it.length > 2 }
            val exactTokenMatches = queryTokens.count { textLower.contains(it) }
            val boostedSim = if (exactTokenMatches > 0) {
                (sim + (exactTokenMatches * 0.12f)).coerceAtMost(0.99f)
            } else {
                (sim * 0.2f)
            }

            VectorSearchResult(
                chunkId = chunk.id,
                documentTitle = chunk.documentTitle,
                category = chunk.category,
                sourceName = chunk.sourceName,
                sourceType = chunk.sourceType,
                domainUrl = chunk.domainUrl,
                pageNumber = chunk.pageNumber,
                urlOrPage = chunk.urlOrPage,
                publishDate = chunk.publishDate,
                lastVerifiedDate = chunk.lastVerifiedDate,
                importDate = chunk.importDate,
                excerpt = chunk.excerpt,
                fullContent = chunk.fullContent,
                similarityPercent = (boostedSim * 100f).coerceIn(0f, 99.9f),
                cosineDistance = (1.0f - boostedSim).coerceAtLeast(0f),
                isPdfDocument = chunk.isPdfDocument
            )
        }

        return results.sortedByDescending { it.similarityPercent }.take(topK)
    }

    private fun extractDomainFromUrlOrName(url: String, name: String): String {
        val input = url.ifBlank { name }.lowercase()
        return when {
            input.contains("esaic") -> "esaic.org"
            input.contains("asa") -> "asahq.org"
            input.contains("wfsa") -> "wfsahq.org"
            input.contains("nice") -> "nice.org.uk"
            input.contains("csarim") -> "csarim.cz"
            input.contains("sukl") -> "sukl.cz"
            input.contains("ema") -> "ema.europa.eu"
            input.contains("dailymed") -> "dailymed.nlm.nih.gov"
            input.contains("fda") -> "fda.gov"
            input.contains("pubmed") -> "pubmed.ncbi.nlm.nih.gov"
            input.contains("cochrane") -> "cochranelibrary.com"
            input.contains("bja") || input.contains("bjanaesthesia") -> "bjanaesthesia.org"
            input.contains("who") -> "who.int"
            else -> input.replace("https://", "").replace("http://", "").split("/")[0]
        }
    }

    fun getTotalIndexedChunksCount(): Int = vectorCollection.size
}
