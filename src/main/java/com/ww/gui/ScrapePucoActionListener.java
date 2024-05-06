package com.ww.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Supplier;

import org.apache.commons.csv.CSVFormat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ww.MainWindow;
import com.ww.core.enums.EntryType;
import com.ww.core.enums.UtilityType;
import com.ww.core.parsers.ElectricScrapeRequestParser;
import com.ww.csv.CsvReader;
import com.ww.scraping.DefaultPucoScraper;
import com.ww.scraping.IPucoScraper;

public class ScrapePucoActionListener implements ActionListener {
	private Supplier<EntryType> entryTypeSupplier;
	private UtilityType utilityType;
	private MainWindow form;
	private Supplier<String> csvPathSupplier;
	private Logger logger = LogManager.getLogger(this);
	
	public ScrapePucoActionListener(Supplier<EntryType> entryTypeSupplier, UtilityType utilityType, MainWindow form, 
			Supplier<String> csvPathSupplier) {
		this.entryTypeSupplier = entryTypeSupplier;
		this.utilityType = utilityType;
		this.form = form;
		this.csvPathSupplier = csvPathSupplier;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		var entryType = entryTypeSupplier.get();
		switch(entryType) {
			case Bulk:
				CsvReader reader = new CsvReader(csvPathSupplier.get());
				try {
					MainWindow.ScrapeTask scrapeTask = form.new ScrapeTask(reader.readCsv(CSVFormat.EXCEL));
					scrapeTask.execute();	
				} catch (Exception ex) {
					logger.error("Error: " + ex.getMessage());
				}
				break;
			case Simple:
				IPucoScraper scraper = new DefaultPucoScraper();
				switch(utilityType) {
					case Electric:
						// TODO : process multiple
						scraper.scrape(new ElectricScrapeRequestParser().parseForm(form).get(0));
						break;
					case Gas:
						break;
					default:
						break;
				}
				break;
			default:
				break;
			
		}
	}

}
