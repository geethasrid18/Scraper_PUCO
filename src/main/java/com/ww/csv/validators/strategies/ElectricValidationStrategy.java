package com.ww.csv.validators.strategies;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVRecord;

import com.ww.core.enums.City;
import com.ww.csv.validators.DoubleValidator;
import com.ww.csv.validators.EnumValidator;
import com.ww.csv.validators.IFieldValidator;
import com.ww.csv.validators.NonNullOrEmptyStringFieldValidator;
import com.ww.csv.validators.ReportDateValidator;

public class ElectricValidationStrategy implements IValidationStrategy {
	
	private Map<String, List<IFieldValidator>> fieldNames = Map.ofEntries(
            new AbstractMap.SimpleEntry<String, List<IFieldValidator>>("City", List.<IFieldValidator>of(new NonNullOrEmptyStringFieldValidator(),
                    new EnumValidator(City.class))),
            new AbstractMap.SimpleEntry<String, List<IFieldValidator>>("Customer Type", List.<IFieldValidator>of(new NonNullOrEmptyStringFieldValidator())),
            new AbstractMap.SimpleEntry<String, List<IFieldValidator>>("Report Date", List.<IFieldValidator>of(new NonNullOrEmptyStringFieldValidator(),
                    new ReportDateValidator())),
            new AbstractMap.SimpleEntry<String, List<IFieldValidator>>("Monthly Usage (kWh)", List.of(new NonNullOrEmptyStringFieldValidator(),
                    new DoubleValidator())),
            new AbstractMap.SimpleEntry<String, List<IFieldValidator>>("Demand (kW)", List.of(new NonNullOrEmptyStringFieldValidator(),
                    new DoubleValidator())),
            new AbstractMap.SimpleEntry<String, List<IFieldValidator>>("Reactive Demand (kVAR)", List.of(new NonNullOrEmptyStringFieldValidator(),
                    new DoubleValidator()))
    );

	@Override
	public boolean validateFields(List<CSVRecord> records) {
		for (CSVRecord record : records) {
            for (var field : fieldNames.entrySet()) {
                var value = record.get(field.getKey());

                for (var validator : field.getValue()) {
                    if (!validator.validateField(value)) {
                        return false;
                    }
                }
            }
            break;
        }
		
		return true;
	}

}
