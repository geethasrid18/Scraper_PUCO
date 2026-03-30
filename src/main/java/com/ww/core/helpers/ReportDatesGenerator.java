package com.ww.core.helpers;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;

public class ReportDatesGenerator {
    private static final int minimumMonth = 11;
    private static final int minimumYear = 1995;

    public static ArrayList<String> getCurrentReportDates() {
        int currentYear = LocalDateTime.now().getYear();
        int currentMonth = LocalDateTime.now().getMonthValue();

        ArrayList<String> reportDates = new ArrayList<>();

        do {
            while (currentMonth >= 1) {
                if (currentYear == minimumYear && currentMonth < minimumMonth) {
                    break;
                }

                Month month = Month.of(currentMonth);
                String label = toTitleCase(month) + " " + currentYear; // e.g., "March 2026"
                reportDates.add(label);

                currentMonth -= 1;
            }

            currentYear -= 1;

            if (currentMonth < 1) {
                currentMonth = 12;
            }
        } while (currentYear >= minimumYear);

        return reportDates;
    }

    private static String toTitleCase(Month month) {
        // Month.MARCH -> "March"
        String s = month.name().toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}