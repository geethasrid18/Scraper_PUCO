package com.ww.core;

import javax.annotation.Nullable;

import com.ww.core.enums.UtilityType;
import com.ww.core.helpers.PucoFieldNames;
import com.ww.scraping.IPucoScraper;

public record ElectricScrapeRequest(String city, String customerType, String reportDate,
		String monthlyUsage, @Nullable String demand, @Nullable String reactiveDemand) implements IScrapeRequest {

	@Override
	public void setValues(IPucoScraper scraper) {
		scraper.setDropdown(PucoFieldNames.UTILITY_TYPE, UtilityType.Electric.toString());
		scraper.setDropdown(PucoFieldNames.CITY, city);
		scraper.setDropdown(PucoFieldNames.CUSTOMER_TYPE, customerType);
		scraper.setDropdown(PucoFieldNames.REPORT_DATE, reportDate);
		scraper.setTextbox(PucoFieldNames.MONTHLY_USAGE_KWH, monthlyUsage);
		if (!demand.equals(null)) {			
			scraper.setTextbox(PucoFieldNames.DEMAND_KW, demand);
		}
		if (!reactiveDemand.equals(null)) {			
			scraper.setTextbox(PucoFieldNames.REACTIVE_DEMAND_KVAR, reactiveDemand);
		}
	}

	@Override
	public String getIdentifierText() {
		return reportDate + " - " + customerType + " - " + city + ": MonthlyUsage of " + monthlyUsage
				+ ", Demand of " + demand + ", Reactive Demand of " + reactiveDemand;
	}
	
}
