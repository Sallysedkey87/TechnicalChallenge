package com.framework.pages;

import com.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

    private static final int CLICK_INTERCEPTED_RETRIES = 3;

    protected final WebDriver driver;
    protected final WaitUtils waitUtils;
    protected final Logger log = LogManager.getLogger(this.getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

    protected void click(By locator) {
        log.debug("Clicking element: {}", locator);
        for (int attempt = 1; ; attempt++) {
            try {
                waitUtils.waitForClickable(locator).click();
                return;
            } catch (ElementClickInterceptedException e) {
                if (attempt >= CLICK_INTERCEPTED_RETRIES) {
                    throw e;
                }
                log.debug("Click intercepted on {}, retrying ({}/{})", locator, attempt, CLICK_INTERCEPTED_RETRIES);
            }
        }
    }

    protected void type(By locator, String text) {
        log.debug("Typing '{}' into element: {}", text, locator);
        WebElement element = waitUtils.waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        String text = waitUtils.waitForVisible(locator).getText();
        log.debug("Read text '{}' from element: {}", text, locator);
        return text;
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitUtils.waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getTitle() {
        return driver.getTitle();
    }
}
