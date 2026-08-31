package java.com.framework.listeners;

import com.framework.ai.AiReportSummarizer;
import com.framework.core.BaseTest;
import com.framework.core.ConfigReader;
import com.framework.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest baseTest && baseTest.getDriver() != null) {
            String path = ScreenshotUtils.capture(baseTest.getDriver(), result.getMethod().getMethodName());
            if (path != null) {
                try {
                    byte[] bytes = Files.readAllBytes(Paths.get(path));
                    Allure.addAttachment("Screenshot", "image/png", new ByteArrayInputStream(bytes), ".png");
                } catch (IOException e) {
                    log.warn("Could not attach screenshot to report", e);
                }
            }
        }
    }

    @Override
    public void onStart(ITestContext context) {
        log.info("===== Test Suite Started: {} =====", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("===== Test Suite Finished: {} =====", context.getName());
    }

    @Override
    public void onFinish(ISuite suite) {
        if (ConfigReader.getBoolean("aiSummary.enabled")) {
            try {
                AiReportSummarizer.summarize();
            } catch (Exception e) {
                log.warn("AI report summary failed", e);
            }
        }
    }
}
