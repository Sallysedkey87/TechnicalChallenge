package com.orangehrm.listeners;

import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ScreenshotUtil;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        log.info("START: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASSED: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error("FAILED: {} — {}", testName,
            result.getThrowable() != null ? result.getThrowable().getMessage() : "no message");

        if (ConfigReader.isScreenshotOnFailure()) {
            ScreenshotUtil.captureAndAttach("Failure Screenshot — " + testName);
            ScreenshotUtil.capturePageSource();
        }
        if (result.getThrowable() != null) {
            Allure.description("FAILURE REASON: " + result.getThrowable().getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("SKIPPED: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onStart(ITestContext context) {
        log.info("SUITE START: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("SUITE FINISH — Passed: {} | Failed: {} | Skipped: {}",
            context.getPassedTests().size(),
            context.getFailedTests().size(),
            context.getSkippedTests().size());
    }
}
