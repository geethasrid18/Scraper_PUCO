package com.ww.csv.validators;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

public class CsvValidator {
	private String filePath;
	private String[] fieldNames = new String[] {"City","Customer Type","Report Date","Monthly Usage (kWh)","Demand (kW)","Reactive Demand (kVAR)"};
	
	public CsvValidator(String filePath) {
		this.filePath = filePath;
	}
	
	public boolean validateCsvFormat(CSVFormat format) throws FileNotFoundException {
		Reader in = new FileReader(filePath);
		try {
			Iterable<CSVRecord> records = format.withFirstRecordAsHeader().parse(in);
			for (CSVRecord record: records) {
				for (String field : fieldNames) {
					record.get(field);
				}
				break;
			}
			return true;
		} catch (IllegalArgumentException | IOException e) {
			return false;
		}
	}
}
