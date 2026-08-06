package com.orangehrm.utils;

import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.ConfigReader;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public final class ElementActions {

    private static final Logger log = LogManager.getLogger(ElementActions.class);
    private static final int TIMEOUT = ConfigReader.getExplicitTimeout();

    private ElementActions() {}

    @Step("Click element: {locator}")
    public static void click(By locator) {
        log.debug("Click -> {}", locator);
        try {
            WebElement element = waitForClickable(locator);
            scrollIntoView(element);
            element.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            log.warn("Standard click intercepted for [{}], falling back to JS click", locator);
            jsClick(locator);
        } catch (Exception e) {
            throw new ElementInteractionException("Click failed on: " + locator, e);
        }
    }

    @Step("Type '{text}' into: {locator}")
    public static void type(By locator, String text) {
        log.debug("Type -> {}", locator);
        try {
            WebElement element = waitForVisible(locator);
            scrollIntoView(element);
            element.clear();
            element.sendKeys(text);

            String actual = element.getAttribute("value");
            if (actual == null || !actual.equals(text)) {
                log.warn("sendKeys didn't land for [{}], using JS fallback", locator);
                js().executeScript(
                        "arguments[0].setAttribute('value', arguments[1]);", element, text);
            }
        } catch (Exception e) {
            throw new ElementInteractionException("Type failed on: " + locator, e);
        }
    }

    @Step("Get text from: {locator}")
    public static String getText(By locator) {
        log.debug("GetText -> {}", locator);
        try {
            return waitForVisible(locator).getText();
        } catch (Exception e) {
            throw new ElementInteractionException("getText failed on: " + locator, e);
        }
    }

    @Step("Get attribute '{attribute}' from: {locator}")
    public static String getAttribute(By locator, String attribute) {
        log.debug("GetAttribute '{}' -> {}", attribute, locator);
        try {
            return waitForVisible(locator).getAttribute(attribute);
        } catch (Exception e) {
            throw new ElementInteractionException(
                    "getAttribute('" + attribute + "') failed on: " + locator, e);
        }
    }

    @Step("Check element is displayed: {locator}")
    public static boolean isDisplayed(By locator) {
        log.debug("IsDisplayed -> {}", locator);
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    @Step("Select '{visibleText}' in dropdown: {locator}")
    public static void selectByVisibleText(By locator, String visibleText) {
        log.debug("SelectByVisibleText '{}' -> {}", visibleText, locator);
        try {
            WebElement element = waitForVisible(locator);
            new Select(element).selectByVisibleText(visibleText);
        } catch (Exception e) {
            throw new ElementInteractionException(
                    "selectByVisibleText('" + visibleText + "') failed on: " + locator, e);
        }
    }

    @Step("Get text list from: {locator}")
    public static List<String> getTextList(By locator) {
        log.debug("GetTextList -> {}", locator);
        try {
            return getWait()
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator))
                    .stream().map(WebElement::getText).toList();
        } catch (Exception e) {
            throw new ElementInteractionException("getTextList failed on: " + locator, e);
        }
    }

    // ── wait helpers — private, never used directly by pages ──────────────

    private static WebElement waitForVisible(By locator) {
        try {
            return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw new ElementInteractionException(
                    "Element not visible after " + TIMEOUT + "s: " + locator, e);
        }
    }

    private static WebElement waitForClickable(By locator) {
        try {
            return getWait().until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            throw new ElementInteractionException(
                    "Element not clickable after " + TIMEOUT + "s: " + locator, e);
        }
    }

    private static void scrollIntoView(WebElement element) {
        js().executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    private static void jsClick(By locator) {
        try {
            WebElement element = DriverManager.getDriver().findElement(locator);
            js().executeScript("arguments[0].click();", element);
        } catch (Exception e) {
            throw new ElementInteractionException("JS click fallback also failed on: " + locator, e);
        }
    }

    private static WebDriverWait getWait() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(TIMEOUT));
    }

    private static JavascriptExecutor js() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }
}
