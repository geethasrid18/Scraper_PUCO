package com.ww.csv.validators;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

public class Rfc4180CsvValidator extends CsvValidator {
	private String filePath;
	
	public Rfc4180CsvValidator(String filePath) {
		super(filePath);
	}

	public boolean validateCsvFormat() throws FileNotFoundException {
		return super.validateCsvFormat(CSVFormat.RFC4180);
	}
}
