package com.ww.scraping;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

class TextFieldProcessor implements IFieldProcessor {
	private final By _locator;
	private final WebDriver _driver;
	private final WebElement _inputField;
	private final Wait<WebDriver> _wait;

	public TextFieldProcessor(By locator, WebDriver driver) {
		_locator = locator;
		_driver = driver;
		
		_wait = new WebDriverWait(driver, Duration.ofSeconds(20));

		_wait.until(ExpectedConditions.elementToBeClickable(_locator));
		_inputField = _driver.findElement(locator);
	}
	
	public TextFieldProcessor(String filterName, WebDriver driver) {
		this(By.xpath(String.format("//*/h3[@title='%s']/../../div[contains(@class,'PCContent')]//input", filterName)), driver);
	}

	@Override
	public void setValue(String value) {
		_inputField.click();
		_inputField.sendKeys(Keys.CONTROL + "A");
		_inputField.sendKeys(Keys.BACK_SPACE);
		_inputField.sendKeys(value);
		_inputField.sendKeys(Keys.ENTER);
		Helpers.pauseExecution(3);
		Helpers.waitForLoadingToFinish(_driver, _wait);
	}

}
