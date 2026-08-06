package com.orangehrm.base;

import com.orangehrm.utils.ConfigReader;
import com.orangehrm.driver.DriverManager;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    @Step("Navigate to: {url}")
    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver().get(url);
    }

    @Step("Navigate to base URL")
    public void navigateToBaseUrl() {
        navigateTo(ConfigReader.getBaseUrl());
    }

    @Step("Get current URL")
    public String getCurrentUrl() {
        return driver().getCurrentUrl();
    }
}
