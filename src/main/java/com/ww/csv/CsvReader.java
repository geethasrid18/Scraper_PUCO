package com.ww.csv;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Map;

import java.util.List;

import com.ww.core.enums.City;
import com.ww.csv.validators.DoubleValidator;
import com.ww.csv.validators.EnumValidator;
import com.ww.csv.validators.IFieldValidator;
import com.ww.csv.validators.NonNullOrEmptyStringFieldValidator;
import com.ww.csv.validators.ReportDateValidator;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

public class CsvReader {
    private String filePath;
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

    public CsvReader(String filePath) {
        this.filePath = filePath;
    }

    public boolean readCsv(CSVFormat format) throws FileNotFoundException {
        Reader in = new FileReader(filePath);
        try {
            Iterable<CSVRecord> records = format.withFirstRecordAsHeader().parse(in);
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
        } catch (IllegalArgumentException | IOException e) {
            return false;
        }
    }
}
