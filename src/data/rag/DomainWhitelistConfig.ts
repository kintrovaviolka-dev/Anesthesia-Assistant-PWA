const defaultTrustedDomains = [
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
];

class WhitelistConfig {
  private activeDomains: Set<string> = new Set();

  constructor() {
    this.initialize();
  }

  private initialize() {
    if (typeof window !== 'undefined') {
      const saved = localStorage.getItem('anesthesia_trusted_domains');
      if (saved) {
        try {
          const list = JSON.parse(saved);
          this.activeDomains = new Set(list);
          return;
        } catch (_) {}
      }
    }
    this.activeDomains = new Set(defaultTrustedDomains);
  }

  private save() {
    if (typeof window !== 'undefined') {
      localStorage.setItem('anesthesia_trusted_domains', JSON.stringify(Array.from(this.activeDomains)));
    }
  }

  getWhitelistedDomains(): Set<string> {
    return new Set(this.activeDomains);
  }

  isWhitelisted(urlOrDomain: string): boolean {
    if (!urlOrDomain) return false;
    const cleanInput = urlOrDomain
      .toLowerCase()
      .replace("https://", "")
      .replace("http://", "")
      .replace("www.", "")
      .trim()
      .split("/")[0];

    let matched = false;
    this.activeDomains.forEach((allowed) => {
      if (cleanInput === allowed || cleanInput.endsWith(`.${allowed}`)) {
        matched = true;
      }
    });
    return matched;
  }

  addDomain(domain: string): boolean {
    const clean = domain
      .toLowerCase()
      .trim()
      .replace("https://", "")
      .replace("http://", "")
      .replace("www.", "")
      .split("/")[0];

    if (clean && !this.activeDomains.has(clean)) {
      this.activeDomains.add(clean);
      this.save();
      return true;
    }
    return false;
  }

  removeDomain(domain: string): boolean {
    const clean = domain
      .toLowerCase()
      .trim()
      .replace("https://", "")
      .replace("http://", "")
      .replace("www.", "")
      .split("/")[0];

    if (this.activeDomains.has(clean)) {
      const removed = this.activeDomains.delete(clean);
      this.save();
      return removed;
    }
    return false;
  }

  resetToDefaults() {
    this.activeDomains = new Set(defaultTrustedDomains);
    this.save();
  }
}

export const DomainWhitelistConfig = new WhitelistConfig();
