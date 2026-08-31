package java.com.orangehrm.bdd;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "classpath:com/orangehrm/bdd",
        glue = {"com.orangehrm.bdd"},
        plugin = {
                "pretty",
                "html:test-output/cucumber-report/cucumber.html",
                "json:test-output/cucumber-report/cucumber.json"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
