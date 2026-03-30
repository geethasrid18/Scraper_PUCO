package com.ww.core.parsers;

import java.util.List;

import org.apache.commons.csv.CSVRecord;

import com.ww.MainWindow;
import com.ww.core.IScrapeRequest;

public interface IScrapeRequestParser {
    List<IScrapeRequest> parseCsv(List<CSVRecord> records);
    List<IScrapeRequest> parseForm(MainWindow window);
}