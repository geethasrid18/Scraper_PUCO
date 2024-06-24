package com.ww.scraping;

import com.ww.core.IScrapeRequest;

public interface IPucoScraper {
	void setTextbox(String fieldName, String value);
	void setDropdown(String filterName, String value);
	public void scrape(IScrapeRequest scrapeRequest);
	public void quitScraper();
}
