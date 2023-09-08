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
		
		boolean initialRun = true;
		
		ArrayList<String> reportDates = new ArrayList<String>();
		
		do {
			
			while (currentMonth >= 1) {
				if (currentYear == minimumYear) {
					if (currentMonth < minimumMonth) {
						break;
					}
				}
				var monthName = Month.of(currentMonth);
				reportDates.add(monthName + " " + String.valueOf(currentYear) + (initialRun ? " (IF AVAILABLE)" : ""));
				currentMonth -= 1;
				
				initialRun = false;
			}
			
			
			currentYear -= 1;
			
			if (currentMonth < 1) {
				currentMonth = 12;
			}
		} while (currentYear >= minimumYear);
		
		return reportDates;
	}
}
