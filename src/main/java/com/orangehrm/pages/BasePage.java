package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Base Page class that all page objects should extend.
 * Contains common methods used across all pages.
 *
 * NOTE: method names are unchanged from the original version so that no
 * existing page object (AddUserPage, SystemUsersPage, etc.) needs to be
 * modified to keep compiling. Only internal implementation details were
 * refactored.
 */
public class BasePage {

    private static final Logger logger = LoggerFactory.getLogger(BasePage.class);

    private static final int EXPLICIT_WAIT_SECONDS =
            Integer.parseInt(System.getProperty("explicit.wait", "20"));

    private static final int PAGE_LOAD_WAIT_SECONDS = 15;

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT_SECONDS));
    }

    /**
     * @throws TimeoutException if the element is not visible within the configured wait
     */
    protected WebElement waitForElementToBeVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * @throws TimeoutException if the element is not clickable within the configured wait
     */
    protected WebElement waitForElementToBeClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * @throws TimeoutException if the element is still visible after the configured wait
     */
    protected void waitForElementToBeInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * @throws TimeoutException if the element never becomes clickable
     */
    protected void click(By locator) {
        waitForElementToBeClickable(locator).click();
    }

    /**
     * @throws TimeoutException if the element never becomes visible
     */
    protected void type(By locator, String text) {
        WebElement element = waitForElementToBeVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * @throws TimeoutException if the element never becomes visible
     */
    protected String getText(By locator) {
        return waitForElementToBeVisible(locator).getText();
    }

    /**
     * FIX: narrowed from a broad Exception catch to NoSuchElementException,
     * so unrelated failures (e.g. a crashed session) aren't silently hidden.
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * FIX: same reasoning as isElementDisplayed().
     */
    protected boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Waits for the page to be completely loaded (DOM ready state = complete).
     *
     * FIX: previously swallowed timeouts and only printed a warning via
     * System.out.println, letting the test continue in a broken state and
     * fail later with a confusing, unrelated error. Now logs clearly through
     * a real logger. Kept as a non-throwing "best effort" wait (does not
     * rethrow) to preserve the original method's behavior and avoid
     * changing how existing callers handle it.
     */
    protected void waitForPageToLoad() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(PAGE_LOAD_WAIT_SECONDS));
            shortWait.until(d -> {
                JavascriptExecutor js = (JavascriptExecutor) d;
                Object readyState = js.executeScript("return document.readyState");
                return readyState != null && readyState.toString().equals("complete");
            });
        } catch (TimeoutException e) {
            // FIX: replaced System.out.println with a real logger.
            logger.warn("Page did not reach 'complete' ready state within {}s on URL: {}",
                    PAGE_LOAD_WAIT_SECONDS, driver.getCurrentUrl());
        }
    }

    /**
     * Waits for the page to be loaded and a specific element to be visible.
     *
     * @throws TimeoutException if the element never becomes visible
     *                          (waitForPageToLoad itself does not throw)
     */
    protected void waitForPageToLoad(By locator) {
        waitForPageToLoad();
        waitForElementToBeVisible(locator);
    }

    /**
     * @throws TimeoutException if jQuery remains active beyond the configured wait
     */
    protected void waitForJQueryToLoad() {
        wait.until(d -> {
            JavascriptExecutor js = (JavascriptExecutor) d;
            return (Boolean) js.executeScript(
                    "return (typeof jQuery !== 'undefined') ? jQuery.active === 0 : true");
        });
    }
}