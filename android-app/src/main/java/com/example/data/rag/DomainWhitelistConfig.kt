package com.example.data.rag

/**
 * Configurable list of trusted web domains for Anesthesia Assistant.
 * The RAG agent is strictly forbidden from using any web source outside this whitelist.
 */
object DomainWhitelistConfig {

    val defaultTrustedDomains: Set<String> = setOf(
        "esaic.org",
        "asahq.org",
        "wfsahq.org",
        "nice.org.uk",
        "csarim.cz",
        "sukl.cz",
        "ema.europa.eu",
        "dailymed.nlm.nih.gov",
        "fda.gov",
        "pubmed.ncbi.nlm.nih.gov",
        "cochranelibrary.com",
        "bjanaesthesia.org",
        "pubs.asahq.org",
        "who.int"
    )

    private val configurableDomains: MutableSet<String> = defaultTrustedDomains.toMutableSet()

    fun getWhitelistedDomains(): Set<String> = configurableDomains.toSet()

    fun isWhitelisted(urlOrDomain: String): Boolean {
        if (urlOrDomain.isBlank()) return false
        val cleanInput = urlOrDomain.lowercase()
            .replace("https://", "")
            .replace("http://", "")
            .replace("www.", "")
            .trim()
            .split("/")[0]

        return configurableDomains.any { allowed ->
            cleanInput == allowed || cleanInput.endsWith(".$allowed")
        }
    }

    fun addDomain(domain: String): Boolean {
        val clean = domain.lowercase().trim()
            .replace("https://", "")
            .replace("http://", "")
            .replace("www.", "")
            .split("/")[0]
        return if (clean.isNotBlank()) configurableDomains.add(clean) else false
    }

    fun removeDomain(domain: String): Boolean {
        val clean = domain.lowercase().trim()
            .replace("https://", "")
            .replace("http://", "")
            .replace("www.", "")
            .split("/")[0]
        return configurableDomains.remove(clean)
    }

    fun resetToDefaults() {
        configurableDomains.clear()
        configurableDomains.addAll(defaultTrustedDomains)
    }
}
