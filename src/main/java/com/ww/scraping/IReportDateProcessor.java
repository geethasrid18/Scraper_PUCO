package com.ww.scraping;

import java.util.List;

import org.openqa.selenium.WebElement;

interface IReportDateProcessor {
	public WebElement getReportDateElement(List<WebElement> elements, String date);
}
