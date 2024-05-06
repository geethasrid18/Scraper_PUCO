package com.ww.csv.parsers;

import java.util.List;

import org.apache.commons.csv.CSVRecord;

import com.ww.core.IScrapeRequest;

public interface ICsvParser {
	List<IScrapeRequest> parseCsv(List<CSVRecord> records);
}
