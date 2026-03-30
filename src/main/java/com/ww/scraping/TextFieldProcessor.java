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
    private final WebElement inputField;
    private final WebDriver driver;
    private final Wait<WebDriver> wait;

    public TextFieldProcessor(By locator, WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        this.inputField = driver.findElement(locator);
    }

    public TextFieldProcessor(String filterName, WebDriver driver) {
        this(By.xpath(String.format(
                "//*/h3[@title='%s']/../../div[contains(@class,'PCContent')]//*[self::input or self::textarea or @contenteditable='true']",
                filterName
        )), driver);
    }

    @Override
    public void setValue(String value) {
        inputField.click();
        inputField.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        inputField.sendKeys(Keys.BACK_SPACE);
        inputField.sendKeys(value);
        inputField.sendKeys(Keys.ENTER);

        Helpers.pauseExecution(1);
        Helpers.waitForLoadingToFinish(driver, wait);
    }
}