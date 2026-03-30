package com.ww.csv;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.EmptyStackException;
import java.util.Map;
import java.util.List;

import com.ww.core.IScrapeRequest;
import com.ww.core.helpers.PucoFieldNames;
import com.ww.core.helpers.exceptions.InvalidFileException;
import com.ww.core.parsers.IScrapeRequestParser;
import com.ww.core.parsers.ElectricScrapeRequestParser;
import com.ww.csv.validators.strategies.ElectricValidationStrategy;
import com.ww.csv.validators.strategies.GasValidationStrategy;
import com.ww.csv.validators.strategies.IValidationStrategy;

import org.apache.commons.csv.CSVFormat;

public class CsvReader {
    private String filePath;
    
    private Map<String, IValidationStrategy> validationStrategies = Map.ofEntries(
    		Map.entry("electric", new ElectricValidationStrategy()),
    		Map.entry("gas", new GasValidationStrategy())
    		);
    
    private Map<String, IScrapeRequestParser> parserStrategies = Map.ofEntries(
    		Map.entry("electric", new ElectricScrapeRequestParser())
    		);

    public CsvReader(String filePath) {
        this.filePath = filePath;
    }

    public List<IScrapeRequest> readCsv(CSVFormat format) 
    		throws FileNotFoundException, EmptyStackException, InvalidFileException, IOException
    {
        Reader in = new FileReader(filePath);

        var parser = format.builder().setHeader().setSkipHeaderRecord(true).build().parse(in);
        var records = parser.getRecords();
        
        if (records.size() == 0) {
        	throw new EmptyStackException();
        }
        
        try {
        	String recordType = records.get(0).get(PucoFieldNames.RECORD_TYPE);
        	if (!validationStrategies.get(recordType.toLowerCase()).validateFields(records)) {
        		throw new InvalidFileException();
        	}
        	
        	return parserStrategies.get(recordType.toLowerCase()).parseCsv(records);
        } catch (Exception e) {
        	throw new InvalidFileException(e.getMessage());
        }
        
    }
}
