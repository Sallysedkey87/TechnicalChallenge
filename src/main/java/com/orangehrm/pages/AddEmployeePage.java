package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddEmployeePage extends BasePage {

    private final By pimMenu =
            By.xpath("//span[normalize-space()='PIM']/ancestor::a");

    private final By addEmployeeHeader =
            By.xpath("//h6[normalize-space()='Add Employee']");
    private final By addEmployeeMenu =
            By.xpath("//a[normalize-space()='Add Employee']");

    private final By firstNameTextbox =
            By.name("firstName");

    private final By lastNameTextbox =
            By.name("lastName");

    private final By saveButton =
            By.xpath("//button[normalize-space()='Save']");

    private final By employeeIdTextbox =
            By.xpath("//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");

    private final By successToast =
            By.xpath("//div[contains(@class,'oxd-toast')]//p[contains(text(),'Successfully Saved')]");

    private final By personalDetailsHeader =
            By.xpath("//h6[normalize-space()='Personal Details']");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToAddEmployee() {

        click(pimMenu);

        click(addEmployeeMenu);

        waitForElementToBeVisible(addEmployeeHeader);
    }

    public void addEmployee(String firstName, String lastName) {

        type(firstNameTextbox, firstName);
        type(lastNameTextbox, lastName);

        clickSave();
    }

    public void clickSave() {


        click(saveButton);

        waitForSuccessToast();

        waitForElementToBeVisible(personalDetailsHeader);
    }

    public void waitForSuccessToast() {

        waitForElementToBeVisible(successToast);
        waitForElementToBeInvisible(successToast);
    }

    public String getEmployeeId() {

        waitForElementToBeVisible(employeeIdTextbox);

        return driver.findElement(employeeIdTextbox)
                .getAttribute("value")
                .trim();
    }

    public boolean isPersonalDetailsPageDisplayed() {

        return isElementDisplayed(personalDetailsHeader);
    }
}