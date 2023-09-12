package com.ww.csv.validators;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

public class ExcelCsvValidator extends CsvValidator {
	private String filePath;
	
	public ExcelCsvValidator(String filePath) {
		super(filePath);
	}

	public boolean validateCsvFormat() throws FileNotFoundException {
		return super.validateCsvFormat(CSVFormat.EXCEL);
	}

}
