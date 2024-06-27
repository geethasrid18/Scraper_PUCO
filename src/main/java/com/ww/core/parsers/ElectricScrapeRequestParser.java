package com.ww.core.parsers;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVRecord;

import com.ww.MainWindow;
import com.ww.core.ElectricScrapeRequest;
import com.ww.core.IScrapeRequest;
import com.ww.core.helpers.PucoFieldNames;

import javax.annotation.Nullable;

public class ElectricScrapeRequestParser implements IScrapeRequestParser {
	public List<IScrapeRequest> parseCsv(List<CSVRecord> records) {
		List<IScrapeRequest> requests = new ArrayList<IScrapeRequest>();
		for (CSVRecord record : records) {
			int monthlyUsage = 0;
			Integer demand = null;
			Integer reactiveDemand = null;

			var sMonthlyUsage = record.get(PucoFieldNames.MONTHLY_USAGE_KWH);
			var sDemand = record.get(PucoFieldNames.DEMAND_KW);
			var sReactiveDemand = record.get(PucoFieldNames.REACTIVE_DEMAND_KVAR);

			monthlyUsage = Double.valueOf(Math.ceil(Double.parseDouble(sMonthlyUsage))).intValue();
			demand = Double.valueOf(Math.ceil(Double.parseDouble(sDemand))).intValue();
			reactiveDemand = Double.valueOf(Math.ceil(Double.parseDouble(sReactiveDemand))).intValue();

			requests.add(new ElectricScrapeRequest(record.get(PucoFieldNames.CITY), record.get(PucoFieldNames.CUSTOMER_TYPE),
					record.get(PucoFieldNames.REPORT_DATE), String.valueOf(monthlyUsage), String.valueOf(demand),
					String.valueOf(reactiveDemand)));
		}
		return requests;
	}
	
	public List<IScrapeRequest> parseForm(MainWindow window) {
		List<IScrapeRequest> requests = new ArrayList<IScrapeRequest>();
		
		window.getSelectedCities().forEach(city -> {
			window.getSelectedMonths().forEach(reportDate -> {
				window.getSelectedCustomerTypes().forEach(customerType -> {
					requests.add(new ElectricScrapeRequest(city, customerType, reportDate, window.getMonthlyUsage(), window.getElectricDemand(), 
							window.getElectricReactiveDemand()));
				});
			});
		});
		
		return requests;
	}
}
