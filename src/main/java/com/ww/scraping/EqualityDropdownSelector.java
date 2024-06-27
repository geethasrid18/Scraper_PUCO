package com.ww.scraping;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

abstract class EqualityDropdownSelector implements IFieldProcessor {
	protected final By _locator;
	protected final WebDriver _driver;
	protected final WebElement _parent;
	protected final Wait<WebDriver> _wait;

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

		_wait.until(ExpectedConditions.elementToBeClickable(_locator));
		_parent = driver.findElement(_locator);
	}

	protected abstract WebElement findMatchingElement(String value);

	

	@Override
	public void setValue(String value) {
		_parent.click();
		var element = findMatchingElement(value);
		element.click();
		
		Helpers.pauseExecution(3);
		Helpers.waitForLoadingToFinish(_driver, _wait);
	}

}
