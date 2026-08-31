package com.framework.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected WebDriver driver;

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browserParam) {
        String browser = browserParam.isEmpty() ? ConfigReader.browser() : browserParam;
        log.info("===== Starting test with browser: {} =====", browser);
        driver = DriverFactory.initDriver(browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("===== Finished test: {} - Status: {} =====",
                result.getMethod().getMethodName(), statusName(result.getStatus()));
        DriverFactory.quitDriver();
    }

    public WebDriver getDriver() {
        return driver;
    }

    private String statusName(int status) {
        return switch (status) {
            case ITestResult.SUCCESS -> "PASSED";
            case ITestResult.FAILURE -> "FAILED";
            case ITestResult.SKIP -> "SKIPPED";
            default -> "UNKNOWN";
        };
    }
}
