package com.ww.core;

import java.util.ArrayList;
import java.util.List;

public class BulkScrapeRequest {
	private ArrayList<ElectricScrapeRequest> scrapeRequests = new ArrayList<ElectricScrapeRequest>();
	
	
	public BulkScrapeRequest() {
	}


	List<ElectricScrapeRequest> getScrapeRequests() {
		return scrapeRequests;
	}
}
