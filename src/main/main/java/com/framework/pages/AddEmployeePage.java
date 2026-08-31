package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddEmployeePage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.name("firstName");
    private static final By LAST_NAME_INPUT = By.name("lastName");
    private static final By SAVE_BUTTON = By.xpath("//button[normalize-space()='Save']");

    private static final By EMPLOYEE_ID_INPUT =
            By.xpath("//label[text()='Employee Id']/parent::div/following-sibling::div/input");

    private static final By SUCCESS_TOAST =
            By.xpath("//div[contains(@class,'oxd-toast--success')]//p[contains(@class,'oxd-toast-content-text')]");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage enterFirstName(String firstName) {
        type(FIRST_NAME_INPUT, firstName);
        return this;
    }

    public AddEmployeePage enterLastName(String lastName) {
        type(LAST_NAME_INPUT, lastName);
        return this;
    }

    public String saveAndCaptureEmployeeId() {
        log.info("Saving new employee");
        click(SAVE_BUTTON);

        waitUtils.waitForVisible(SUCCESS_TOAST);
        waitUtils.waitForInvisible(SUCCESS_TOAST);

        String employeeId = waitUtils.waitForNonBlankAttribute(EMPLOYEE_ID_INPUT, "value");
        log.info("Captured auto-generated Employee Id: {}", employeeId);
        return employeeId;
    }
}
