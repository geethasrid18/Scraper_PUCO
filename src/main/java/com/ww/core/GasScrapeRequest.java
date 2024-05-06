package com.ww.core;

import com.ww.scraping.IPucoScraper;

public record GasScrapeRequest(String city, String customerType, String reportDate,
		String monthlyUsage, String usageUnits) implements IScrapeRequest {

	@Override
	public void setValues(IPucoScraper scraper) {
		scraper.setDropdown("City", city);
		scraper.setDropdown("Customer Type", customerType);
		scraper.setDropdown("Report Date", reportDate);
		scraper.setDropdown("Mcf or Ccf", usageUnits);
		scraper.setTextbox("Monthly Usage (Mcf or Ccf)", monthlyUsage);
	}
	
}
