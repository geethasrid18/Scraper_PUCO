package com.ww.scraping;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.NotFoundException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

class EqualityDropdownSelector implements IDropdownSelector {
	private final By _locator;
	private final WebDriver _driver;
	private final WebElement _parent;
	private final Wait<WebDriver> _wait;

	/**
	 * Provides a default equality-based method to select a drop-down value in the
	 * field identified by `locator`.
	 * 
	 * @param locator - a Selenium By referencing the dropdown element
	 * @param driver  - the active webdriver
	 */
	public EqualityDropdownSelector(By locator, WebDriver driver) {
		_locator = locator;
		_driver = driver;

		_wait = new WebDriverWait(_driver, Duration.ofSeconds(20));

		_wait.until(ExpectedConditions.elementToBeClickable(locator));
		_parent = driver.findElement(locator);
	}

	private List<WebElement> getDropdownOptions() {
		var elements = _parent.findElements(By.xpath("//*[@class='tileContainer']/div/div"));

		if (elements.size() == 0) {
			throw new RuntimeException("No dropdown items found.");
		}

		return elements;
	}

	private boolean compareElementToValue(WebElement element, String value) {
		var elementText = element.getText();
		return value.equals(elementText);
	}

	private WebElement findMatchingElement(String value) {
		var childElements = getDropdownOptions();
		for (WebElement webElement : childElements) {
			if (compareElementToValue(webElement, value)) {
				return webElement;
			}
		}
		throw new NotFoundException("No matching element found.");
	}

	private void waitForLoadingToFinish() {
		var loadingPane = _driver.findElement(By.id("loadingGlassPane"));
		_wait.until(e -> {
			return loadingPane.getCssValue("cursor").equals("default");
		});
	}

	@Override
	public void selectValue(String value) {
		_parent.click();
		var element = findMatchingElement(value);
		element.click();
		waitForLoadingToFinish();
		System.out.println("We done");
	}

}
