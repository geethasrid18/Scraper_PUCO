package com.ww.scraping;

import com.ww.core.IScrapeRequest;

public interface IPucoScraper {
    void setTextbox(String fieldName, String value);
    void setDropdown(String filterName, String value);

    void scrape(IScrapeRequest scrapeRequest);
    void quitScraper();
}