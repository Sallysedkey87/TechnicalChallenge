package java.com.orangehrm.bdd;

import com.framework.core.ConfigReader;
import com.framework.core.DriverFactory;
import com.framework.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    @Before
    public void setUp(Scenario scenario) {
        String browser = ConfigReader.browser();
        log.info("===== Starting scenario '{}' with browser: {} =====", scenario.getName(), browser);
        DriverFactory.initDriver(browser);
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            String path = ScreenshotUtils.capture(DriverFactory.getDriver(), scenario.getName().replaceAll("\\s+", "_"));
            if (path != null) {
                try {
                    scenario.attach(Files.readAllBytes(Paths.get(path)), "image/png", "Screenshot");
                } catch (IOException e) {
                    log.warn("Could not attach screenshot to scenario", e);
                }
            }
        }
        log.info("===== Finished scenario '{}' - Status: {} =====", scenario.getName(), scenario.getStatus());
        DriverFactory.quitDriver();
    }
}
