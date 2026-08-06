package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    private final By formLoader = By.cssSelector(".oxd-form-loader");

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    protected WebElement waitForElementToBeVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForElementToBeClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void waitForElementToBeInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        waitForLoaderToDisappear();
        try {
            waitForElementToBeClickable(locator).click();
        } catch (ElementClickInterceptedException e) {
            // Retry once after the overlay disappears to handle brief loader flashes.
            waitForLoaderToDisappear();
            waitForElementToBeClickable(locator).click();
        }
    }

    protected void waitForLoaderToDisappear() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(formLoader));
        } catch (Exception ignored) {
            // Continue with element-based waits when loader is not present/trackable.
        }
    }

    protected void type(By locator, String text) {
        WebElement element = waitForElementToBeVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForElementToBeVisible(locator).getText();
    }

    protected boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }


    protected void waitForPageToLoad() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
            shortWait.until(driver -> {
                try {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    Object readyState = js.executeScript("return document.readyState");
                    return readyState != null && readyState.toString().equals("complete");
                } catch (Exception ex) {
                    return false;
                }
            });
        } catch (Exception e) {
            // Don't fail the test immediately, let the specific element waits handle failures
            System.out.println("Warning: waitForPageToLoad timed out or failed: " + e.getMessage());
        }
    }


    protected void waitForPageToLoad(By locator) {
        waitForPageToLoad();
        waitForElementToBeVisible(locator);
    }

    /**
     * Wait for jQuery to complete (if jQuery is used on the page)
     */
    protected void waitForJQueryToLoad() {
        wait.until(driver -> {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            return (Boolean) js.executeScript("return (typeof jQuery !== 'undefined') ? jQuery.active === 0 : true");
        });
    }
}
