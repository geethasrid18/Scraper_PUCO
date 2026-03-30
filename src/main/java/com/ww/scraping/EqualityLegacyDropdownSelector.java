package com.ww.scraping;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.NotFoundException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

class EqualityLegacyDropdownSelector extends EqualityDropdownSelector {
	
	public EqualityLegacyDropdownSelector(String filterName, WebDriver driver) {
		super(By.xpath(String.format("//*/h3[@title='%s']/ancestor::div[contains(concat(' ', @class, ' '),' CategoricalFilter ')]//div[@class='CFContent']/span", filterName)), driver);
	}

	private List<WebElement> getDropdownOptions() {
		var elements = _parent.findElements(By.xpath("//*[@class='tileContainer']/div/div"));

		if (elements.size() == 0) {
			throw new RuntimeException("No dropdown items found.");
		}

		return elements;
	}

	private boolean compareElementToValue(WebElement element, String value) {
		var elementText = element.getText().toLowerCase();
		return value.toLowerCase().equals(elementText);
	}

	protected WebElement findMatchingElement(String value) {
		var childElements = getDropdownOptions();
		for (WebElement webElement : childElements) {
			if (compareElementToValue(webElement, value)) {
				return webElement;
			}
		}
		throw new NotFoundException("No matching element found.");
	}

	

	@Override
	public void setValue(String value) {
		_parent.click();
		var element = findMatchingElement(value);
		element.click();
		
		Helpers.pauseExecution(3);
		Helpers.waitForLoadingToFinish(_driver, _wait);
	}

}
