package com.orangehrm.driver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ThreadGuard;


public final class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    private DriverManager() {}

    public static void setDriver(WebDriver driver) {
        driverThread.set(ThreadGuard.protect(driver));
        log.debug("Driver set for thread: {}", Thread.currentThread().getName());
    }

    public static WebDriver getDriver() {
        WebDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException(
                "WebDriver not initialized for thread: " + Thread.currentThread().getName());
        }
        return driver;
    }

    public static void unload() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            try {
                driver.quit();
                log.debug("Driver quit for thread: {}", Thread.currentThread().getName());
            } catch (Exception e) {
                log.warn("Exception while quitting driver (safe to ignore): {}", e.getMessage());
            } finally {
                driverThread.remove();
            }
        }
    }

    public static boolean isDriverActive() {
        return driverThread.get() != null;
    }
}
