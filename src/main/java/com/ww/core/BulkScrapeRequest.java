package com.ww.core;

import java.util.ArrayList;
import java.util.List;

public class BulkScrapeRequest {
	private ArrayList<ScrapeRequest> scrapeRequests = new ArrayList<ScrapeRequest>();
	
	
	public BulkScrapeRequest(ArrayList<ScrapeRequest> scrapeRequests) {
		this.scrapeRequests = scrapeRequests;
	}


	List<ScrapeRequest> getScrapeRequests() {
		return scrapeRequests;
	}
}
