package com.ww.scraping;

import java.util.List;
import java.util.regex.Pattern;

import org.openqa.selenium.NotFoundException;
import org.openqa.selenium.WebElement;

class DefaultReportDateProcessor implements IReportDateProcessor {
	
	private final Pattern _dropdownElementPattern;
	
	public DefaultReportDateProcessor() {
		String dropdownElementRegex = """
				<div class=\"facetOverflow\"><a title=\"(.+?)\"
				""";
		this._dropdownElementPattern = Pattern.compile(dropdownElementRegex);
	}
	
	private boolean compareElementToDate(WebElement element, String date) {
		var elementText = element.getText();
		
//		var matcher = _dropdownElementPattern.matcher(elementText);
//		// TODO: handle null below?
//		if (matcher.find()) {			
//			return matcher.group(1).equalsIgnoreCase(date);
//		}
//		return false;
		
		return date.equals(elementText);
	}

	@Override
	public WebElement getReportDateElement(List<WebElement> elements, String date) throws NotFoundException {
		for (WebElement webElement : elements) {
			if (compareElementToDate(webElement, date)) {
				return webElement;
			}
		}
		throw new NotFoundException();
	}

}
