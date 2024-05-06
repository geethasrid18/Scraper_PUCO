package com.ww.core;

import javax.annotation.Nullable;

import com.ww.scraping.IPucoScraper;

public record ElectricScrapeRequest(String city, String customerType, String reportDate,
		String monthlyUsage, @Nullable String demand, @Nullable String reactiveDemand) implements IScrapeRequest {

	@Override
	public void setValues(IPucoScraper scraper) {
		scraper.setDropdown("City", city);
		scraper.setDropdown("Customer Type", customerType);
		scraper.setDropdown("Report Date", reportDate);
		scraper.setTextbox("Monthly Usage (kWh)", monthlyUsage);
		if (!demand.equals(null)) {			
			scraper.setTextbox("Demand (kW)", demand);
		}
		if (!reactiveDemand.equals(null)) {			
			scraper.setTextbox("Reactive Demand (kVAR)", reactiveDemand);
		}
	}
	
}
