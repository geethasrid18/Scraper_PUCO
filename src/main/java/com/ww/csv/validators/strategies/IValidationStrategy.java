package com.ww.csv.validators.strategies;

import java.util.List;

import org.apache.commons.csv.CSVRecord;

public interface IValidationStrategy {
	boolean validateFields(List<CSVRecord> records);
}
