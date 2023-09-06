package com.ww.scraping;

import java.util.concurrent.TimeUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Wait;

final class Helpers {
	
	private Helpers() {
	}
	
	/**
	 * Waits for the Tableau loading screen to finish
	 * @param driver - an active WebDriver
	 * @param wait - an explicit Selenium wait
	 */
	public static void waitForLoadingToFinish(WebDriver driver, Wait<WebDriver> wait) {
		var loadingPane = driver.findElement(By.id("loadingGlassPane"));
		wait.until(e -> {
			return loadingPane.getCssValue("cursor").equals("default");
		});
	}
	
	public static void pauseExecution(int seconds) {
		try {
			TimeUnit.SECONDS.sleep(seconds);
		} catch (InterruptedException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}
}
