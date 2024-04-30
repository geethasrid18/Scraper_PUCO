package com.ww.core;

import java.util.ArrayList;
import java.util.List;

public class BulkScrapeRequest {
	private ArrayList<ScrapeRequest> scrapeRequests = new ArrayList<ScrapeRequest>();
	
	
	public BulkScrapeRequest() {
	}


	List<ScrapeRequest> getScrapeRequests() {
		return scrapeRequests;
	}
}
