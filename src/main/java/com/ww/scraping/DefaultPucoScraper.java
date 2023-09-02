package com.ww.scraping;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DefaultPucoScraper implements IPucoScraper {
	private final WebDriver _driver = new ChromeDriver();
	private final Wait<WebDriver> wait = new WebDriverWait(_driver, Duration.ofSeconds(45));
	
	private void pauseExecution(int seconds) {
		try {
			TimeUnit.SECONDS.sleep(seconds);
		} catch (InterruptedException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	private void loadPucoTableauDashboard() {
		_driver.get("https://analytics.das.ohio.gov/t/PUCPUB/views/UtilityRateSurvey/BillComponents");
		wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
				By.xpath("//*[@id=\"typein_[Parameters].[Parameter 2]\"]/span[1]/input")));
	}

	private void setDemandValue(int demand) {
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"typein_[Parameters].[Parameter 2]\"]/span[1]/input")));
		var demandElement = _driver
				.findElement(By.xpath("//*[@id=\"typein_[Parameters].[Parameter 2]\"]/span[1]/input"));
		demandElement.click();
		demandElement.sendKeys(Keys.CONTROL + "A");
		demandElement.sendKeys(Keys.DELETE);
		demandElement.sendKeys(String.valueOf(demand));	
	}
	
	private void setReportDate(String reportDate) {
		var dropdownElement = _driver.findElement(By.xpath("//*[@id=\"tableau_base_widget_LegacyCategoricalQuickFilter_4\"]/div/div[3]/span"));
		dropdownElement.click();
		
		IReportDateProcessor processor = new DefaultReportDateProcessor();
//		var dateEl = processor.getReportDateElement(_driver.findElements(By.xpath("//*[@id=\"tab-ui-id-1693619147277\"]/div")), reportDate);
		var dateEl = processor.getReportDateElement(_driver.findElements(By.xpath("//*[@class=\"tileContainer\"]/div/div")), reportDate);
		dateEl.click();
	}

	private void clickInEmptyArea() {
		_driver.findElement(By.xpath("//*[@id=\"title8719939456359191566_12547043019288207132\"]/div[1]/div")).click();
		pauseExecution(10);
	}

	private void downloadData() {
		_driver.findElement(By.xpath("//*[@id=\"download\"]")).click();
		_driver.findElement(By.xpath("//*[@id=\"viz-viewer-toolbar-download-menu\"]/div[2]")).click();

		String originalWindow = _driver.getWindowHandle();
		wait.until(ExpectedConditions.numberOfWindowsToBe(2));
		for (String windowHandle : _driver.getWindowHandles()) {
			if (!originalWindow.contentEquals(windowHandle)) {
				_driver.switchTo().window(windowHandle);
				break;
			}
		}
		wait.until(ExpectedConditions.titleIs("View Data: Bill Components WKS"));

		wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@title=\"Full Data\"]")));
		_driver.findElement(By.xpath("//*[@title=\"Full Data\"]")).click();

		var downloadButton = _driver.findElement(By.xpath("/html/body/div[1]/div/div/div/div[2]/div[1]/div[2]/button"));
		wait.until(ExpectedConditions.elementToBeClickable(downloadButton));
		downloadButton.click();
	}

	public DefaultPucoScraper() {
	}

	@Override
	public void scrape() {
		loadPucoTableauDashboard();
		setReportDate("July 2022");
		pauseExecution(15);
		setDemandValue(1000);
		clickInEmptyArea();
		downloadData();
	}

}
