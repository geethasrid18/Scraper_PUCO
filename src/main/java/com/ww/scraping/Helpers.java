package com.ww.scraping;

import java.util.concurrent.TimeUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Wait;

final class Helpers {

    private Helpers() {}

    /** Waits for the Tableau loading screen to finish */
    public static void waitForLoadingToFinish(WebDriver driver, Wait<WebDriver> wait) {
        var loadingPane = driver.findElement(By.id("loadingGlassPane"));
        wait.until(d -> "default".equals(loadingPane.getCssValue("cursor")));
    }

    public static void pauseExecution(int seconds) {
        try {
            TimeUnit.SECONDS.sleep(seconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}