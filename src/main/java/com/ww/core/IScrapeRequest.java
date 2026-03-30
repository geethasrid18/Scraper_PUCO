package com.ww.core;

import com.ww.scraping.IPucoScraper;

public interface IScrapeRequest {
    void setValues(IPucoScraper scraper);
    String getIdentifierText();
}