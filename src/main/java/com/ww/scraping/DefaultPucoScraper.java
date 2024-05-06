package com.ww.scraping;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.ww.core.ElectricScrapeRequest;
import com.ww.core.IScrapeRequest;

public class DefaultPucoScraper implements IPucoScraper {
	private final WebDriver _driver = new ChromeDriver();
	private final Wait<WebDriver> wait = new WebDriverWait(_driver, Duration.ofSeconds(45));
	
	private void loadPucoTableauDashboard() {
		_driver.get("https://analytics.das.ohio.gov/t/PUCPUB/views/UtilityRateSurvey/BillComponents");
		wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
				By.xpath("//*[@id=\"typein_[Parameters].[Parameter 2]\"]/span[1]/input")));
	}

	private void clickInEmptyArea() {
		_driver.findElement(By.xpath("//*[@id=\"title8719939456359191566_12547043019288207132\"]/div[1]/div")).click();
		Helpers.pauseExecution(5);
		Helpers.waitForLoadingToFinish(_driver, wait);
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
	
	@Override
	public void setDropdown(String filterName, String value) {
		IFieldProcessor processor = new EqualityDropdownSelector(filterName, _driver);
		processor.setValue(value);
	}
	
	public void setTextbox(String fieldName, String value) {
		IFieldProcessor processor = new TextFieldProcessor(fieldName, _driver);
		processor.setValue(value);
	}

	@Override
	public void scrape(IScrapeRequest scrapeRequest) {
		loadPucoTableauDashboard();
//		setDropdown("City", "Canton");
//		setDropdown("Customer Type", "Commercial");
//		setDropdown("Report Date", "July 2022");
//		setTextbox("Monthly Usage (kWh)", "300000");
//		setTextbox("Demand (kW)", "1000");
//		setTextbox("Reactive Demand (kVAR)","484.3");
		scrapeRequest.setValues(this);
		clickInEmptyArea();
		downloadData();
	}

}
