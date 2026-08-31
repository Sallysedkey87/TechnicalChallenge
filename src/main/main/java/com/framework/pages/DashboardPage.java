package com.framework.pages;

import com.framework.core.ConfigReader;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeListPage openPimModule() {
        log.info("Navigating to PIM module");
        String employeeListUrl = ConfigReader.baseUrl().replace("/auth/login", "/pim/viewEmployeeList");
        driver.get(employeeListUrl);
        return new EmployeeListPage(driver);
    }
}
