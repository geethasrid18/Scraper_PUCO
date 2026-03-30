package com.ww.scraping;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

final class TableauParameterControl {

    private final WebDriver driver;
    private final Wait<WebDriver> wait;

    TableauParameterControl(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private WebElement rootById(int id) {
        By root = By.id("tableau_base_widget_ParameterControl_" + id);
        wait.until(ExpectedConditions.presenceOfElementLocated(root));
        return driver.findElement(root);
    }

    public void setDropdownById(int id, String value) {
        WebElement root = rootById(id);

        WebElement clickTarget = firstOrThrow(root, List.of(
                By.cssSelector("div.PCContent span"),
                By.cssSelector("span"),
                By.cssSelector("div.PCContent"),
                By.cssSelector("div")
        ));

        wait.until(ExpectedConditions.elementToBeClickable(clickTarget));
        clickTarget.click();

        By menuItem = By.xpath(String.format(
                "//*[contains(concat(' ', @class, ' '),' tabMenu ')]//div[normalize-space()='%s']",
                value
        ));
        wait.until(ExpectedConditions.elementToBeClickable(menuItem));
        driver.findElement(menuItem).click();

        Helpers.pauseExecution(1);
        Helpers.waitForLoadingToFinish(driver, wait);
    }

    /**
     * Tableau often renders the actual editable textbox OUTSIDE the ParameterControl root.
     * So we:
     *  1) click the ParameterControl (or its PCContent) to activate edit mode
     *  2) wait for document.activeElement to become an editor (input/textarea/contenteditable)
     *  3) CLEAR the default value (e.g., 750) completely
     *  4) type value + ENTER to commit
     */
    public void setTextById(int id, String value) {
        WebElement root = rootById(id);

        // Scroll into view
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", root);

        // Click inside the control to activate its editor
        WebElement clickTarget = firstOrThrow(root, List.of(
                By.cssSelector("div.PCContent"),
                By.cssSelector(".PCContent"),
                By.cssSelector("span"),
                By.cssSelector("div")
        ));

        wait.until(ExpectedConditions.elementToBeClickable(clickTarget));
        clickTarget.click();

        // Wait for active editor to appear (global)
        WebElement editor = waitForActiveEditor();

        // ---- CLEAR DEFAULT VALUE COMPLETELY ----

        // 1) Select-all + delete (best case)
        editor.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        editor.sendKeys(Keys.DELETE);

        // 2) Do it again + brute-force backspaces (Tableau sometimes ignores selection)
        editor.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        for (int i = 0; i < 25; i++) {
            editor.sendKeys(Keys.BACK_SPACE);
        }

        // 3) If it's a real <input>/<textarea>, JS clear + fire events
        try {
            String tag = safeLower(editor.getTagName());
            if ("input".equals(tag) || "textarea".equals(tag)) {
                ((JavascriptExecutor) driver).executeScript(
                        "const el = arguments[0];" +
                        "el.value='';" +
                        "el.dispatchEvent(new Event('input', { bubbles: true }));" +
                        "el.dispatchEvent(new Event('change', { bubbles: true }));",
                        editor
                );
            }
        } catch (Throwable ignored) {
        }

        // ---- TYPE + COMMIT ----
        editor.sendKeys(value);
        editor.sendKeys(Keys.ENTER);

        // Blur (helps Tableau apply)
        new Actions(driver).moveByOffset(20, 20).click().perform();

        Helpers.pauseExecution(1);
        Helpers.waitForLoadingToFinish(driver, wait);
    }

    private WebElement waitForActiveEditor() {
        long end = System.currentTimeMillis() + 20000;

        while (System.currentTimeMillis() < end) {
            // a) prefer focused element
            try {
                WebElement active = (WebElement) ((JavascriptExecutor) driver)
                        .executeScript("return document.activeElement;");

                if (active != null) {
                    String tag = safeLower(active.getTagName());
                    if ("input".equals(tag) || "textarea".equals(tag)) {
                        if (active.isDisplayed() && active.isEnabled()) return active;
                    }
                    String ce = safeLower(active.getAttribute("contenteditable"));
                    if ("true".equals(ce)) {
                        if (active.isDisplayed() && active.isEnabled()) return active;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Tableau can replace the active element; retry
            } catch (Throwable ignored) {
            }

            // b) fallback: any visible editor
            List<WebElement> candidates = driver.findElements(By.cssSelector(
                    "input:not([type='hidden']), textarea, [contenteditable='true'], [role='textbox']"
            ));
            for (WebElement c : candidates) {
                try {
                    if (c.isDisplayed() && c.isEnabled()) return c;
                } catch (Throwable ignored) {
                }
            }

            Helpers.pauseExecution(1);
        }

        throw new RuntimeException("Could not find active Tableau editor (input/textarea/contenteditable).");
    }

    private WebElement firstOrThrow(WebElement root, List<By> selectors) {
        for (By s : selectors) {
            List<WebElement> els = root.findElements(s);
            if (!els.isEmpty()) return els.get(0);
        }
        throw new RuntimeException("Could not find click target inside " + root.getAttribute("id"));
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase();
    }
}