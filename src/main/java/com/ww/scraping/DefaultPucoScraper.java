package com.ww.scraping;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.ww.core.IScrapeRequest;

public class DefaultPucoScraper implements IPucoScraper {
	private WebDriver _driver;
	private Wait<WebDriver> wait;
	private Logger logger = LogManager.getLogger(this.getClass());
	
	public DefaultPucoScraper() {
		_driver = new ChromeDriver(buildChromeOptions());
		wait = new WebDriverWait(_driver, Duration.ofSeconds(45));
	}
	
	private ChromeOptions buildChromeOptions() {
		ChromeOptions options = new ChromeOptions();
		Map<String, Object> prefs = new HashMap<String, Object>();
		prefs.put("download.default_directory", "C:\scrapes");
		options.setExperimentalOption("prefs", prefs);
//		options.addArguments("headless=new", "window-size=1920,1080");
		return options;
	}
	
	private void loadPucoTableauDashboard() {
		_driver.manage().window().maximize();
		_driver.get("https://analytics.das.ohio.gov/t/PUCPUB/views/UtilityRateSurvey/BillComponents");
		wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
				By.xpath("//*[@id=\"typein_[Parameters].[Parameter 2]\"]/span[1]/input")));
	}

	private void clickInEmptyArea() {
		_driver.findElement(By.xpath("//*[@id=\"title8719939456359191566_12547043019288207132\"]/div[1]/div")).click();
		Helpers.pauseExecution(5);
		Helpers.waitForLoadingToFinish(_driver, wait);
	}

	private void downloadData() throws InterruptedException {
		_driver.findElement(By.xpath("//*[@id=\"download\"]")).click();
		_driver.findElement(By.xpath("//*[@id=\"viz-viewer-toolbar-download-menu\"]/div[2]")).click();

		String originalWindow = _driver.getWindowHandle();
		wait.until(ExpectedConditions.numberOfWindowsToBe(2));
		for (String windowHandle : _driver.getWindowHandles()) {
			if (!originalWindow.contentEquals(windowHandle)) {
				_driver.switchTo().window(windowHandle);
				_driver.manage().window().setSize(new Dimension(1000, 800));
				break;
			}
		}
		wait.until(ExpectedConditions.titleIs("View Data: Bill Components WKS"));

		wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@title=\"Full Data\"]")));
		_driver.findElement(By.xpath("//*[@title=\"Full Data\"]")).click();

		var downloadButton = _driver.findElement(By.xpath("/html/body/div[1]/div/div/div/div[2]/div[1]/div[2]/button"));
		wait.until(ExpectedConditions.elementToBeClickable(downloadButton));
		downloadButton.click();
		Thread.sleep(15000L);
	}

	public void quitScraper() {
		_driver.quit();
	}

	@Override
	public void setDropdown(String filterName, String value) {
		IFieldProcessor processor = new EqualityDropdownSelector(filterName, _driver);
		processor.setValue(value);
	}

	@Override
	public void setTextbox(String fieldName, String value) {
		IFieldProcessor processor = new TextFieldProcessor(fieldName, _driver);
		processor.setValue(value);
	}

	@Override
	public void scrape(IScrapeRequest scrapeRequest) {
		try {
			loadPucoTableauDashboard();
			scrapeRequest.setValues(this);
			clickInEmptyArea();
			downloadData();
		} catch (Throwable e) {
			StringWriter buffer = new StringWriter();
			PrintWriter pw = new PrintWriter(buffer);
			e.printStackTrace(pw);
			
			logger.error("Failed scraping for " + scrapeRequest.getIdentifierText() + System.lineSeparator() + "Error: "
					+ e.getMessage() + System.lineSeparator() + buffer.toString());
		} finally {
			quitScraper();
		}
	}

}
