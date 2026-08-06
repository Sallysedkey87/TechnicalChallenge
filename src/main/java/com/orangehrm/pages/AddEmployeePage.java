package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page object for PIM > Add Employee and the post-save Personal Details screen.
 */
public class AddEmployeePage extends BasePage {
    private final By pimMenu = By.xpath(
            "//aside[contains(@class,'oxd-sidepanel')]//span[normalize-space()='PIM']/ancestor::a");
    private final By addEmployeeTab = By.xpath(
            "//a[contains(normalize-space(.),'Add Employee')]");
    private final By firstNameInput = By.cssSelector("input[placeholder*='First']");
    private final By lastNameInput = By.cssSelector("input[placeholder*='Last']");
    private final By employeeIdInput = By.xpath(
            "//label[normalize-space()='Employee Id']/parent::div/following-sibling::div//input");
    private final By saveButton = By.xpath(
            "//button[@type='submit' and contains(normalize-space(.),'Save')]");
    private final By savedToast = By.xpath(
            "//div[contains(@class,'oxd-toast') and .//p[contains(normalize-space(.),'Successfully Saved')]]");
    private final By employeeIdError = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]" +
                    "//span[contains(@class,'oxd-input-field-error-message')]");
    private final By loadingSpinner = By.cssSelector(".oxd-loading-spinner");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToAddEmployee() {
        click(pimMenu);
        wait.until(ExpectedConditions.urlContains("/pim/"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingSpinner));
        click(addEmployeeTab);
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput));
    }

    public void enterEmployeeName(String firstName, String lastName) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
    }

    public void save() {
        click(saveButton);
    }

    public String waitForSuccessfulSaveToast() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(savedToast),
                ExpectedConditions.visibilityOfElementLocated(employeeIdError)));

        if (!driver.findElements(employeeIdError).isEmpty()
                && driver.findElement(employeeIdError).isDisplayed()) {
            throw new IllegalStateException(
                    "Employee save rejected: " + driver.findElement(employeeIdError).getText().trim());
        }
        return wait.until(ExpectedConditions.visibilityOfElementLocated(savedToast)).getText().trim();
    }

    public String waitForGeneratedEmployeeId() {
        wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails/empNumber/"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingSpinner));
        return wait.until(driver -> {
            String employeeId = driver.findElement(employeeIdInput).getAttribute("value");
            return employeeId == null || employeeId.isBlank() ? null : employeeId.trim();
        });
    }
}
