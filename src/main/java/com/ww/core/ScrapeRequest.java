package com.ww.core;

public record ScrapeRequest(String city, String customerType, String reportDate,
		String monthlyUsage, String demand, String reactiveDemand) {}
