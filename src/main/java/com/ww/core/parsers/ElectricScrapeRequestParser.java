package com.ww.core.parsers;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVRecord;

import com.ww.core.ElectricScrapeRequest;
import com.ww.core.IScrapeRequest;
import com.ww.csv.CsvFieldNames;

public class ElectricScrapeRequestParser implements IScrapeRequestParser {
	public List<IScrapeRequest> parseCsv(List<CSVRecord> records) {
		List<IScrapeRequest> requests = new ArrayList<IScrapeRequest>();
		for (CSVRecord record : records) {
			requests.add(new ElectricScrapeRequest(record.get(CsvFieldNames.CITY), record.get(CsvFieldNames.CUSTOMER_TYPE), record.get(CsvFieldNames.REPORT_DATE), 
					record.get(CsvFieldNames.MONTHLY_USAGE_KWH), record.get(CsvFieldNames.DEMAND_KW), record.get(CsvFieldNames.REACTIVE_DEMAND_KVAR)));
		}
		return requests;
	}
	
}
