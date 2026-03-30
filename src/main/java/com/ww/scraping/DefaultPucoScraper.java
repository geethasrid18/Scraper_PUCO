package com.ww.scraping;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.ww.core.IScrapeRequest;
import com.ww.core.helpers.PucoFieldNames;

public class DefaultPucoScraper implements IPucoScraper {
    private WebDriver _driver;
    private Wait<WebDriver> wait;
    private final Logger logger = LogManager.getLogger(this.getClass());

    private final TableauParameterControl parameterControl;

    public DefaultPucoScraper() {
        _driver = new ChromeDriver(buildChromeOptions());
        wait = new WebDriverWait(_driver, Duration.ofSeconds(45));
        parameterControl = new TableauParameterControl(_driver);
    }

    private ChromeOptions buildChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", "C:\\scrapes");
        options.setExperimentalOption("prefs", prefs);
        // options.addArguments("headless=new", "window-size=1920,1080");
        return options;
    }

    private void loadPucoTableauDashboard() {
        _driver.manage().window().maximize();
        _driver.get("https://analytics.das.ohio.gov/t/PUCPUB/views/UtilityRateSurvey/BillComponents?%3Aembed=y&%3AisGuestRedirectFromVizportal=y");

        // Wait until Tableau overlay exists and the main viz container is present.
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("loadingGlassPane")));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("viz-client-container")));

        Helpers.waitForLoadingToFinish(_driver, wait);

        // Wait for worksheet container
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".tab-tiledViewer[tb-test-id='Bill Components WKS'], .tab-tiledViewer[tb-test-id=\"Bill Components WKS\"]")));
    }

    private void clickInEmptyArea() {
        // Click title region (still exists per your DOM paste)
        var title = _driver.findElement(By.cssSelector("#title8719939456359191566_12547043019288207132"));
        title.click();

        new Actions(_driver)
                .pause(Duration.ofMillis(500))
                .build()
                .perform();

        Helpers.waitForLoadingToFinish(_driver, wait);
    }

    /**
     * TEMP: Option 2 path (no Download menu). We'll scrape the visible grid and
     * write CSV ourselves.
     *
     * For now, this method just logs what we find so we can refine the scraping selectors.
     */
    private void scrapeGridToCsv(IScrapeRequest scrapeRequest) {
        var grids = _driver.findElements(By.cssSelector("[role='grid'], [role='table']"));
        logger.info("Found grid/table elements: " + grids.size());

        var canvases = _driver.findElements(By.cssSelector("canvas"));
        logger.info("Found canvases: " + canvases.size());

        var viz = _driver.findElement(By.cssSelector(
                ".tab-tiledViewer[tb-test-id='Bill Components WKS'], .tab-tiledViewer[tb-test-id=\"Bill Components WKS\"]"));
        String t = viz.getText();
        logger.info("Viz text (first 500 chars): " + t.substring(0, Math.min(500, t.length())));
    }

    @Override
    public void setDropdown(String filterName, String value) {
        // ParameterControl mappings (from your console output)
        switch (filterName) {
            case PucoFieldNames.CITY:
                parameterControl.setDropdownById(3, value);
                return;

            case PucoFieldNames.ELECTRIC_SCHEDULE_TYPE:
                parameterControl.setDropdownById(0, value);
                return;

            case PucoFieldNames.UTILITY_TYPE:
                parameterControl.setDropdownById(4, value);
                return;

            case PucoFieldNames.REPORT_DATE:
                parameterControl.setDropdownById(8, value);
                return;

            case PucoFieldNames.GAS_SCHEDULE_TYPE:
                parameterControl.setDropdownById(9, value);
                return;

            case PucoFieldNames.TELEPHONE_SCHEDULE_TYPE:
                parameterControl.setDropdownById(12, value);
                return;

            default:
                // fallback to old processors (might still work for some filters)
                IFieldProcessor processor = new EqualityLegacyDropdownSelector(filterName, _driver);
                processor.setValue(value);
                return;
        }
    }

    @Override
    public void setTextbox(String fieldName, String value) {
        // ParameterControl mappings (from your console output)
        switch (fieldName) {
            case PucoFieldNames.MONTHLY_USAGE_KWH:
                parameterControl.setTextById(4, value);
                return;

            case PucoFieldNames.DEMAND_KW:
                parameterControl.setTextById(2, value);
                return;

            case PucoFieldNames.NET_SERVICE_PEAK_LOAD_KW:
                parameterControl.setTextById(5, value);
                return;

            case PucoFieldNames.REACTIVE_DEMAND_KVAR:
                parameterControl.setTextById(6, value);
                return;

            case PucoFieldNames.CHOICE_RATE_PER_KWH_OVERRIDE:
                parameterControl.setTextById(7, value);
                return;

            case PucoFieldNames.GAS_MONTHLY_USAGE:
                parameterControl.setTextById(10, value);
                return;

            case PucoFieldNames.CHOICE_RATE_PER_MCF_OVERRIDE:
                parameterControl.setTextById(11, value);
                return;

            default:
                IFieldProcessor processor = new TextFieldProcessor(fieldName, _driver);
                processor.setValue(value);
                return;
        }
    }

    /**
     * IMPORTANT: do NOT kill all Chrome processes.
     * That causes "invalid session id / disconnected from DevTools" errors.
     */
    public void quitScraper() {
        try {
            if (_driver != null) {
                _driver.quit();
            }
        } catch (Throwable ignored) {
        } finally {
            _driver = null;
        }
    }

    @Override
    public void scrape(IScrapeRequest scrapeRequest) {
        try {
            loadPucoTableauDashboard();
            scrapeRequest.setValues(this);

            // Make sure any open dropdowns close and viz is stable
            clickInEmptyArea();

            // Option 2: scrape grid directly (stub for now)
            scrapeGridToCsv(scrapeRequest);

        } catch (Throwable e) {
            StringWriter buffer = new StringWriter();
            PrintWriter pw = new PrintWriter(buffer);
            e.printStackTrace(pw);

            logger.error("Failed scraping for " + scrapeRequest.getIdentifierText()
                    + System.lineSeparator()
                    + "Error: " + e.getMessage()
                    + System.lineSeparator()
                    + buffer.toString());
        } finally {
            // Quit exactly once; no retries that depend on a possibly-dead driver
            quitScraper();
        }
    }
}