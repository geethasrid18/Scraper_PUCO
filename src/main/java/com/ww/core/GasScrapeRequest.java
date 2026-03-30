package com.ww.core;

import javax.annotation.Nullable;

import com.ww.core.enums.UtilityType;
import com.ww.core.helpers.PucoFieldNames;
import com.ww.scraping.IPucoScraper;

public record GasScrapeRequest(
        String city,
        String customerType,
        String reportDate,
        String monthlyUsage,
        String usageUnits,

        // NEW UI field
        @Nullable String choiceRatePerMcfOverride
) implements IScrapeRequest {

    @Override
    public void setValues(IPucoScraper scraper) {
        scraper.setDropdown(PucoFieldNames.UTILITY_TYPE, UtilityType.Gas.toString());
        scraper.setDropdown(PucoFieldNames.CITY, city);
        scraper.setDropdown(PucoFieldNames.CUSTOMER_TYPE, customerType);
        scraper.setDropdown(PucoFieldNames.REPORT_DATE, reportDate);

        // Units + usage (keep your original labels, but via constants)
        scraper.setDropdown(PucoFieldNames.MCF_OR_CCF, usageUnits);
        scraper.setTextbox(PucoFieldNames.GAS_MONTHLY_USAGE, monthlyUsage);

        if (choiceRatePerMcfOverride != null && !choiceRatePerMcfOverride.isBlank()) {
            scraper.setTextbox(PucoFieldNames.CHOICE_RATE_PER_MCF_OVERRIDE, choiceRatePerMcfOverride);
        }
    }

    @Override
    public String getIdentifierText() {
        return reportDate + " - " + customerType + " - " + city
                + ": MonthlyUsage=" + monthlyUsage
                + ", Units=" + usageUnits
                + ", ChoiceRatePerMcfOverride=" + choiceRatePerMcfOverride;
    }
}