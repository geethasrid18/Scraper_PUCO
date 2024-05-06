package com.ww.core.parsers;

import java.util.List;

import org.apache.commons.csv.CSVRecord;

import com.ww.core.IScrapeRequest;

public interface IScrapeRequestParser {
	List<IScrapeRequest> parseCsv(List<CSVRecord> records);
}
