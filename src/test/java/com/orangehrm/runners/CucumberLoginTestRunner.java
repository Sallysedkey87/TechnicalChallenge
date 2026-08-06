package com.orangehrm.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = "com.orangehrm.stepdefinitions",
        plugin = {"pretty", "summary"},
        monochrome = true
)
public class CucumberLoginTestRunner extends AbstractTestNGCucumberTests {
}

