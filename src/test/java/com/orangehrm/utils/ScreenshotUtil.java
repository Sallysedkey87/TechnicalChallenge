package com.orangehrm.utils;

import com.orangehrm.driver.DriverManager;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;

public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);

    private ScreenshotUtil() {}

    public static void captureAndAttach(String name) {
        if (!DriverManager.isDriverActive()) {
            log.warn("Screenshot skipped — no active driver");
            return;
        }
        try {
            byte[] png = ((TakesScreenshot) DriverManager.getDriver())
                .getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
        } catch (Exception e) {
            log.error("Failed to capture screenshot '{}': {}", name, e.getMessage());
        }
    }

    @Attachment(value = "Page Source", type = "text/html")
    public static String capturePageSource() {
        if (!DriverManager.isDriverActive()) return "No driver active";
        return DriverManager.getDriver().getPageSource();
    }
}
