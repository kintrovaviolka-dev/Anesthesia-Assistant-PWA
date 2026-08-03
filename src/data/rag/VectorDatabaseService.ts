import { GuidelineItem, predefinedGuidelines } from "./VerifiedKnowledgeDatabase";
import { DomainWhitelistConfig } from "./DomainWhitelistConfig";

export interface VectorChunk {
  id: string;
  documentTitle: string;
  category: string;
  sourceName: string;
  sourceType: "PDF nahrané uživatelem" | "Web z whitelistu" | "Neověřený web (Ignorováno)";
  domainUrl: string;
  pageNumber: number | null;
  urlOrPage: string;
  publishDate: string;
  lastVerifiedDate: string;
  importDate: string;
  excerpt: string;
  fullContent: string;
  embeddingVector: number[];
  isPdfDocument: boolean;
}

export interface VectorSearchResult {
  chunkId: string;
  documentTitle: string;
  category: string;
  sourceName: string;
  sourceType: string;
  domainUrl: string;
  pageNumber: number | null;
  urlOrPage: string;
  publishDate: string;
  lastVerifiedDate: string;
  importDate: string;
  excerpt: string;
  fullContent: string;
  similarityPercent: number;
  cosineDistance: number;
  isPdfDocument: boolean;
}

const VECTOR_DIM = 128;

class VectorDatabase {
  private vectorCollection: VectorChunk[] = [];

  constructor() {
    this.initializeDefaults();
  }

  public clearCollection() {
    this.vectorCollection = [];
  }

  public initializeDefaults() {
    this.vectorCollection = [];
    predefinedGuidelines.forEach((item) => {
      this.indexGuideline(item);
    });
  }

  // Generates 32-bit string hash equivalent to Java's String.hashCode()
  private getHashCode(str: string): number {
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
      const character = str.charCodeAt(i);
      hash = (hash << 5) - hash + character;
      hash = hash & hash; // Convert to 32bit integer
    }
    return hash;
  }

  /**
   * Generates a 128-dimensional normalized dense embedding vector for text
   * based on character n-grams and term frequency hashing.
   */
  public generateEmbedding(text: string, dim: number = VECTOR_DIM): number[] {
    const vector = new Array(dim).fill(0);
    // Remove non-alphanumeric, keep czech accents
    const cleaned = text
      .toLowerCase()
      .replace(/[^a-z0-9áčďéěíňóřšťúůýž\s]/g, " ");
    const tokens = cleaned.split(/\s+/).filter((t) => t.length > 1);

    if (tokens.length === 0) return vector;

    // Term frequency hashing
    tokens.forEach((token) => {
      const tHash = this.getHashCode(token);
      const hash1 = Math.abs(tHash) % dim;
      const hash2 = Math.abs(tHash * 31) % dim;
      vector[hash1] += 1.5;
      vector[hash2] += 0.8;

      // Trigram sub-features
      if (token.length >= 3) {
        for (let i = 0; i <= token.length - 3; i++) {
          const tri = token.substring(i, i + 3);
          const triHash = Math.abs(this.getHashCode(tri)) % dim;
          vector[triHash] += 0.5;
        }
      }
    });

    // Unit Vector Normalization (L2 norm)
    let sumSquares = 0;
    for (let i = 0; i < dim; i++) {
      sumSquares += vector[i] * vector[i];
    }
    const norm = Math.sqrt(sumSquares);
    if (norm > 0) {
      for (let i = 0; i < dim; i++) {
        vector[i] /= norm;
      }
    }

    return vector;
  }

  /**
   * Computes Cosine Similarity between two normalized vectors: v1 · v2
   */
  public cosineSimilarity(v1: number[], v2: number[]): number {
    if (v1.length !== v2.length) return 0;
    let dotProduct = 0;
    for (let i = 0; i < v1.length; i++) {
      dotProduct += v1[i] * v2[i];
    }
    return Math.max(0, Math.min(1, dotProduct));
  }

  /**
   * Indexes a standard GuidelineItem into the client-side vector store
   */
  public indexGuideline(item: GuidelineItem) {
    const domain = this.extractDomainFromUrlOrName(item.urlOrDoi, item.sourceName);
    const isWhitelistedWeb =
      DomainWhitelistConfig.isWhitelisted(domain) ||
      DomainWhitelistConfig.isWhitelisted(item.sourceName);

    const sourceType = item.isCustomUploaded
      ? "PDF nahrané uživatelem"
      : isWhitelistedWeb
      ? "Web z whitelistu"
      : "Neověřený web (Ignorováno)";

    // Ignore non-whitelisted web items
    if (!item.isCustomUploaded && !isWhitelistedWeb) {
      return;
    }

    const textToEmbed = `${item.title} ${item.category} ${item.targetKeywords.join(" ")} ${item.fullText}`;
    const embedding = this.generateEmbedding(textToEmbed);

    const chunk: VectorChunk = {
      id: item.id,
      documentTitle: item.title,
      category: item.category,
      sourceName: item.sourceName,
      sourceType: sourceType as any,
      domainUrl: domain,
      pageNumber: null,
      urlOrPage: item.urlOrDoi || `Odkaz z whitelistu (${domain})`,
      publishDate: item.publishDate,
      lastVerifiedDate: item.lastVerifiedDate,
      importDate: "2026-08-03",
      excerpt: item.excerpt,
      fullContent: item.fullText,
      embeddingVector: embedding,
      isPdfDocument: !!item.isCustomUploaded
    };

    this.vectorCollection = this.vectorCollection.filter((c) => c.id !== chunk.id);
    this.vectorCollection.push(chunk);
  }

  /**
   * Splits PDF text into ~500–800 character chunks with ~15% overlap (~90 chars)
   */
  public indexPdfDocument(
    title: string,
    sourceName: string,
    rawPdfText: string,
    publishDate: string = "2026-08-03",
    lastVerifiedDate: string = "2026-08-03",
    importDate: string = "2026-08-03",
    chunkSize: number = 650,
    overlap: number = 95
  ): VectorChunk[] {
    const createdChunks: VectorChunk[] = [];
    if (!rawPdfText || rawPdfText.trim() === "") return createdChunks;

    const pageSegments = this.parsePagesOrParagraphs(rawPdfText);
    let globalChunkIdx = 0;

    pageSegments.forEach(([pageNumber, pageContent]) => {
      const chunksWithOverlap = this.chunkTextWithOverlap(pageContent, chunkSize, overlap);
      chunksWithOverlap.forEach((chunkText) => {
        globalChunkIdx++;
        const chunkId = `pdf_${this.getHashCode(title)}_page${pageNumber}_chunk_${globalChunkIdx}`;
        const textToEmbed = `${title} ${sourceName} ${chunkText}`;
        const embedding = this.generateEmbedding(textToEmbed);
        const excerptText =
          chunkText.length > 180 ? chunkText.substring(0, 180) + "..." : chunkText;

        const chunk: VectorChunk = {
          id: chunkId,
          documentTitle: title,
          category: "PDF Ingestovaný dokument",
          sourceName: sourceName || "Uživatelské PDF",
          sourceType: "PDF nahrané uživatelem",
          domainUrl: "",
          pageNumber: pageNumber,
          urlOrPage: `Strana ${pageNumber}`,
          publishDate: publishDate,
          lastVerifiedDate: lastVerifiedDate,
          importDate: importDate,
          excerpt: excerptText,
          fullContent: chunkText,
          embeddingVector: embedding,
          isPdfDocument: true
        };

        this.vectorCollection = this.vectorCollection.filter((c) => c.id !== chunk.id);
        this.vectorCollection.push(chunk);
        createdChunks.push(chunk);
      });
    });

    return createdChunks;
  }

  /**
   * Ingests a web document, explicitly checking Domain Whitelist.
   * Rejects non-whitelisted web sources.
   */
  public indexWebDocument(
    title: string,
    sourceName: string,
    domainUrl: string,
    fullContent: string,
    publishDate: string = "2026-08-03",
    lastVerifiedDate: string = "2026-08-03"
  ): VectorChunk | null {
    if (!DomainWhitelistConfig.isWhitelisted(domainUrl)) {
      return null;
    }

    const chunkId = `web_${this.getHashCode(domainUrl)}_${this.getHashCode(title)}`;
    const textToEmbed = `${title} ${sourceName} ${domainUrl} ${fullContent}`;
    const embedding = this.generateEmbedding(textToEmbed);
    const excerptText =
      fullContent.length > 180 ? fullContent.substring(0, 180) + "..." : fullContent;

    const chunk: VectorChunk = {
      id: chunkId,
      documentTitle: title,
      category: "Odborný Web",
      sourceName: sourceName,
      sourceType: "Web z whitelistu",
      domainUrl: domainUrl,
      pageNumber: null,
      urlOrPage: domainUrl,
      publishDate: publishDate,
      lastVerifiedDate: lastVerifiedDate,
      importDate: "2026-08-03",
      excerpt: excerptText,
      fullContent: fullContent,
      embeddingVector: embedding,
      isPdfDocument: false
    };

    this.vectorCollection = this.vectorCollection.filter((c) => c.id !== chunk.id);
    this.vectorCollection.push(chunk);
    return chunk;
  }

  private chunkTextWithOverlap(text: string, chunkSize: number, overlap: number): string[] {
    const result: string[] = [];
    if (text.length <= chunkSize) {
      result.push(text);
      return result;
    }

    let start = 0;
    const step = chunkSize - overlap;
    while (start < text.length) {
      const end = Math.min(start + chunkSize, text.length);
      const chunkStr = text.substring(start, end).trim();
      if (chunkStr.length > 0) {
        result.push(chunkStr);
      }
      if (end === text.length) break;
      start += step;
    }
    return result;
  }

  private parsePagesOrParagraphs(rawPdfText: string): [number, string][] {
    const pages: [number, string][] = [];
    const pageMarkerRegex = /\[?(?:strana|page|str\.)\s*(\d+)\]?/gi;
    const matches = Array.from(rawPdfText.matchAll(pageMarkerRegex));

    if (matches.length > 0) {
      let lastIndex = 0;
      let currentPage = 1;
      matches.forEach((match) => {
        const matchIndex = match.index ?? 0;
        const contentBefore = rawPdfText.substring(lastIndex, matchIndex).trim();
        if (contentBefore.length > 0) {
          pages.push([currentPage, contentBefore]);
        }
        currentPage = parseInt(match[1], 10) || (currentPage + 1);
        lastIndex = matchIndex + match[0].length;
      });
      const remaining = rawPdfText.substring(lastIndex).trim();
      if (remaining.length > 0) {
        pages.push([currentPage, remaining]);
      }
    } else {
      // Virtual page splitting (~1000 characters per page)
      const pageSize = 1000;
      for (let i = 0; i < rawPdfText.length; i += pageSize) {
        const pageText = rawPdfText.substring(i, i + pageSize);
        pages.push([Math.floor(i / pageSize) + 1, pageText]);
      }
    }

    return pages;
  }

  public syncCustomGuidelines(customEntities: {
    id: number | string;
    title: string;
    category: string;
    sourceName: string;
    publishDate: string;
    lastVerifiedDate: string;
    content: string;
    keywordsCsv: string;
  }[]) {
    customEntities.forEach((entity) => {
      const item: GuidelineItem = {
        id: `custom_${entity.id}`,
        title: entity.title,
        category: entity.category || "Uživatelský PDF/Dokument",
        sourceName: entity.sourceName || "Vlastní výpis",
        publishDate: entity.publishDate,
        lastVerifiedDate: entity.lastVerifiedDate,
        excerpt:
          entity.content.length > 150
            ? entity.content.substring(0, 150) + "..."
            : entity.content,
        fullText: entity.content,
        targetKeywords: entity.keywordsCsv.split(",").map((k) => k.trim()),
        urlOrDoi: `ChromaDB Local Entity #${entity.id}`,
        isCustomUploaded: true
      };
      this.indexGuideline(item);
    });
  }

  public performVectorSearch(query: string, topK: number = 5): VectorSearchResult[] {
    const validChunks = this.vectorCollection.filter((chunk) => {
      if (chunk.sourceType === "Web z whitelistu" || chunk.domainUrl) {
        return (
          DomainWhitelistConfig.isWhitelisted(chunk.domainUrl) ||
          DomainWhitelistConfig.isWhitelisted(chunk.sourceName)
        );
      }
      return true; // user PDF
    });

    if (!query || query.trim() === "") {
      return validChunks.slice(0, topK).map((chunk) => ({
        chunkId: chunk.id,
        documentTitle: chunk.documentTitle,
        category: chunk.category,
        sourceName: chunk.sourceName,
        sourceType: chunk.sourceType,
        domainUrl: chunk.domainUrl,
        pageNumber: chunk.pageNumber,
        urlOrPage: chunk.urlOrPage,
        publishDate: chunk.publishDate,
        lastVerifiedDate: chunk.lastVerifiedDate,
        importDate: chunk.importDate,
        excerpt: chunk.excerpt,
        fullContent: chunk.fullContent,
        similarityPercent: 100,
        cosineDistance: 0,
        isPdfDocument: chunk.isPdfDocument
      }));
    }

    const queryEmbedding = this.generateEmbedding(query);
    const results = validChunks.map((chunk) => {
      const sim = this.cosineSimilarity(queryEmbedding, chunk.embeddingVector);
      const textLower = `${chunk.documentTitle} ${chunk.fullContent}`.toLowerCase();
      const queryTokens = query.toLowerCase().split(/\s+/).filter((t) => t.length > 2);
      const exactTokenMatches = queryTokens.filter((token) => textLower.includes(token)).length;
      
      let boostedSim = sim;
      if (exactTokenMatches > 0) {
        boostedSim = Math.min(0.99, sim + exactTokenMatches * 0.12);
      } else {
        boostedSim = sim * 0.2; // heavy penalty for zero token matches
      }

      return {
        chunkId: chunk.id,
        documentTitle: chunk.documentTitle,
        category: chunk.category,
        sourceName: chunk.sourceName,
        sourceType: chunk.sourceType,
        domainUrl: chunk.domainUrl,
        pageNumber: chunk.pageNumber,
        urlOrPage: chunk.urlOrPage,
        publishDate: chunk.publishDate,
        lastVerifiedDate: chunk.lastVerifiedDate,
        importDate: chunk.importDate,
        excerpt: chunk.excerpt,
        fullContent: chunk.fullContent,
        similarityPercent: Math.max(0, Math.min(99.9, boostedSim * 100)),
        cosineDistance: Math.max(0, 1.0 - boostedSim),
        isPdfDocument: chunk.isPdfDocument
      };
    });

    return results.sort((a, b) => b.similarityPercent - a.similarityPercent).slice(0, topK);
  }

  private extractDomainFromUrlOrName(url: string, name: string): string {
    const input = (url || name).toLowerCase();
    if (input.includes("esaic")) return "esaic.org";
    if (input.includes("asa")) return "asahq.org";
    if (input.includes("wfsa")) return "wfsahq.org";
    if (input.includes("nice")) return "nice.org.uk";
    if (input.includes("csarim")) return "csarim.cz";
    if (input.includes("sukl")) return "sukl.cz";
    if (input.includes("ema")) return "ema.europa.eu";
    if (input.includes("dailymed")) return "dailymed.nlm.nih.gov";
    if (input.includes("fda")) return "fda.gov";
    if (input.includes("pubmed")) return "pubmed.ncbi.nlm.nih.gov";
    if (input.includes("cochrane")) return "cochranelibrary.com";
    if (input.includes("bja") || input.includes("bjanaesthesia")) return "bjanaesthesia.org";
    if (input.includes("who")) return "who.int";
    
    return input
      .replace("https://", "")
      .replace("http://", "")
      .split("/")[0];
  }

  public getTotalIndexedChunksCount(): number {
    return this.vectorCollection.length;
  }
}

export const VectorDatabaseService = new VectorDatabase();
