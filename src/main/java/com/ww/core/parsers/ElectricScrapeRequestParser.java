package com.ww.core.parsers;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVRecord;

import com.ww.MainWindow;
import com.ww.core.ElectricScrapeRequest;
import com.ww.core.IScrapeRequest;
import com.ww.core.helpers.PucoFieldNames;

public class ElectricScrapeRequestParser implements IScrapeRequestParser {

    @Override
    public List<IScrapeRequest> parseCsv(List<CSVRecord> records) {
        List<IScrapeRequest> requests = new ArrayList<>();

        for (CSVRecord record : records) {
            // Required
            String city = record.get(PucoFieldNames.CITY);
            String customerType = record.get(PucoFieldNames.CUSTOMER_TYPE);
            String reportDate = record.get(PucoFieldNames.REPORT_DATE);

            // Required numeric (stored as strings in request)
            String monthlyUsage = normalizeCeilIntString(record, PucoFieldNames.MONTHLY_USAGE_KWH, true);

            // Optional numeric
            String demand = normalizeCeilIntString(record, PucoFieldNames.DEMAND_KW, false);
            String reactiveDemand = normalizeCeilIntString(record, PucoFieldNames.REACTIVE_DEMAND_KVAR, false);

            // NEW optional numeric fields
            String netServicePeakLoad = normalizeCeilIntString(record, PucoFieldNames.NET_SERVICE_PEAK_LOAD_KW, false);

            // NEW override (can be decimal); don’t ceil this
            String choiceRateOverride = getOptional(record, PucoFieldNames.CHOICE_RATE_PER_KWH_OVERRIDE);

            requests.add(new ElectricScrapeRequest(
                    city,
                    customerType,
                    reportDate,
                    monthlyUsage,
                    demand,
                    reactiveDemand,
                    netServicePeakLoad,
                    choiceRateOverride
            ));
        }

        return requests;
    }

    @Override
    public List<IScrapeRequest> parseForm(MainWindow window) {
        List<IScrapeRequest> requests = new ArrayList<>();

        String monthlyUsage = window.getMonthlyUsage();
        String demand = window.getElectricDemand();
        String reactiveDemand = window.getElectricReactiveDemand();

        // NEW from UI
        String netServicePeakLoad = window.getElectricNetServicePeakLoad();
        String choiceRateOverride = window.getChoiceRatePerKwhOverride();

        window.getSelectedCities().forEach(city -> {
            window.getSelectedMonths().forEach(reportDate -> {
                window.getSelectedCustomerTypes().forEach(customerType -> {
                    requests.add(new ElectricScrapeRequest(
                            city,
                            customerType,
                            reportDate,
                            monthlyUsage,
                            blankToNull(demand),
                            blankToNull(reactiveDemand),
                            blankToNull(netServicePeakLoad),
                            blankToNull(choiceRateOverride)
                    ));
                });
            });
        });

        return requests;
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    /**
     * Returns null if the column doesn't exist or value is blank.
     */
    private static String getOptional(CSVRecord record, String colName) {
        try {
            String v = record.get(colName);
            return blankToNull(v);
        } catch (IllegalArgumentException ex) {
            // Column not present in CSV header
            return null;
        }
    }

    /**
     * For integer-like numeric inputs we used before: ceil to int string.
     * If required=true and missing/blank, throws.
     */
    private static String normalizeCeilIntString(CSVRecord record, String colName, boolean required) {
        String raw = getOptional(record, colName);

        if (raw == null) {
            if (required) {
                throw new IllegalArgumentException("Missing required CSV column/value: " + colName);
            }
            return null;
        }

        // allow "123", "123.0", etc.
        double parsed = Double.parseDouble(raw);
        int ceiled = Double.valueOf(Math.ceil(parsed)).intValue();
        return String.valueOf(ceiled);
    }
}