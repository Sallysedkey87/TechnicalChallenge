package com.orangehrm.pages;

import com.orangehrm.utils.ConfigReader;
import com.orangehrm.base.BasePage;
import com.orangehrm.driver.DriverManager;
import com.orangehrm.utils.ElementActions;
import com.orangehrm.utils.ElementInteractionException;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AddEmployeePage extends BasePage {


    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By saveButton = By.xpath("//button[@type='submit']");
    private final By employeeIdInput = By.xpath(
            "//label[text()='Employee Id']/following::input[1]");

    private final By successToast = By.xpath(
            "//div[@id='oxd-toaster_1']//p[contains(@class,'oxd-text--toast-message')]");

    private final By employeeListTab = By.xpath(
            "//a[contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='Employee List']");

    @Step("Enter first name: {firstName}")
    public AddEmployeePage enterFirstName(String firstName) {
        ElementActions.type(firstNameInput, firstName);
        return this;
    }

    @Step("Enter last name: {lastName}")
    public AddEmployeePage enterLastName(String lastName) {
        ElementActions.type(lastNameInput, lastName);
        return this;
    }

    @Step("Enter Employee ID: {employeeId}")
    public AddEmployeePage enterEmployeeId(String employeeId) {
        ElementActions.type(employeeIdInput, employeeId);
        return this;
    }

    @Step("Enter a random Employee ID")
    public String enterRandomEmployeeId() {
        String randomId = String.valueOf(System.currentTimeMillis() % 1_000_000);
        ElementActions.type(employeeIdInput, randomId);
        return randomId;
    }

    @Step("Click Save")
    public void clickSave() {
        ElementActions.click(saveButton);
    }

    @Step("Get generated Employee ID")
    public String getEmployeeId() {
        return ElementActions.getAttribute(employeeIdInput, "value");
    }

    @Step("Click Employee List tab")
    public EmployeeListPage clickEmployeeListTab() {
        ElementActions.click(employeeListTab);
        return new EmployeeListPage();
    }

    @Step("Wait for success toast to appear and disappear")
    public void waitForSuccessToastToAppearAndDisappear() {
        WebDriverWait wait = new WebDriverWait(
                DriverManager.getDriver(), Duration.ofSeconds(ConfigReader.getExplicitTimeout()));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(successToast));
        } catch (TimeoutException e) {
            throw new ElementInteractionException("Success toast never appeared", e);
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(successToast));
    }
}
