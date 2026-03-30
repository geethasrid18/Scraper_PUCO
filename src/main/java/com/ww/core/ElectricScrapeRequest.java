package com.ww.core;

import javax.annotation.Nullable;

import com.ww.core.enums.UtilityType;
import com.ww.core.helpers.PucoFieldNames;
import com.ww.scraping.IPucoScraper;

public record ElectricScrapeRequest(
        String city,
        String customerType,   // UI term; maps to Electric Schedule Type on website
        String reportDate,     // UI term; maps to Date of Report on website
        String monthlyUsage,
        @Nullable String demand,
        @Nullable String reactiveDemand,
        @Nullable String netServicePeakLoad,
        @Nullable String choiceRatePerKwhOverride
) implements IScrapeRequest {

    @Override
    public void setValues(IPucoScraper scraper) {
        scraper.setDropdown(PucoFieldNames.UTILITY_TYPE, UtilityType.Electric.toString());
        scraper.setDropdown(PucoFieldNames.CITY, city);

        // IMPORTANT: Website field is "Electric Schedule Type"
        scraper.setDropdown(PucoFieldNames.ELECTRIC_SCHEDULE_TYPE, customerType);

        // IMPORTANT: remove "(IF AVAILABLE)" so it matches Tableau dropdown item text
        String cleanedReportDate = reportDate.replace(" (IF AVAILABLE)", "").trim();
        scraper.setDropdown(PucoFieldNames.REPORT_DATE, cleanedReportDate);

        scraper.setTextbox(PucoFieldNames.MONTHLY_USAGE_KWH, monthlyUsage);

        if (demand != null && !demand.isBlank()) {
            scraper.setTextbox(PucoFieldNames.DEMAND_KW, demand);
        }
        if (reactiveDemand != null && !reactiveDemand.isBlank()) {
            scraper.setTextbox(PucoFieldNames.REACTIVE_DEMAND_KVAR, reactiveDemand);
        }
        if (netServicePeakLoad != null && !netServicePeakLoad.isBlank()) {
            scraper.setTextbox(PucoFieldNames.NET_SERVICE_PEAK_LOAD_KW, netServicePeakLoad);
        }
        if (choiceRatePerKwhOverride != null && !choiceRatePerKwhOverride.isBlank()) {
            scraper.setTextbox(PucoFieldNames.CHOICE_RATE_PER_KWH_OVERRIDE, choiceRatePerKwhOverride);
        }
    }

    @Override
    public String getIdentifierText() {
        return reportDate + " - " + customerType + " - " + city
                + ": MonthlyUsage(kWh)=" + monthlyUsage
                + ", Demand(kW)=" + demand
                + ", Reactive(kVAR)=" + reactiveDemand
                + ", NetServicePeakLoad(kW)=" + netServicePeakLoad
                + ", ChoiceRatePerKwhOverride=" + choiceRatePerKwhOverride;
    }
}