package com.ww.core;

import javax.annotation.Nullable;

import com.ww.core.enums.UtilityType;
import com.ww.scraping.IPucoScraper;

public record ElectricScrapeRequest(String city, String customerType, String reportDate,
		String monthlyUsage, @Nullable String demand, @Nullable String reactiveDemand) implements IScrapeRequest {

	@Override
	public void setValues(IPucoScraper scraper) {
		scraper.setDropdown("Utility Type", UtilityType.Electric.toString());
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

	@Override
	public String getIdentifierText() {
		return reportDate + " - " + customerType + " - " + city + ": MonthlyUsage of " + monthlyUsage
				+ ", Demand of " + demand + ", Reactive Demand of " + reactiveDemand;
	}
	
}
