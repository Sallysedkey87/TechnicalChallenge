package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeListPage extends BasePage {


    private final By pimMenu = By.xpath("//span[normalize-space()='PIM']/ancestor::a");

    private final By employeeListMenu = By.xpath("//a[normalize-space()='Employee List']");

    private final By employeeNameTextbox = By.xpath("//label[normalize-space()='Employee Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");

    private final By employeeIdTextbox = By.xpath("//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");

    private final By employeeSuggestion = By.xpath("//div[@role='listbox']//span");

    private final By searchButton = By.xpath("//button[normalize-space()='Search']");

    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");

    private final By tableRows = By.xpath("//div[contains(@class,'oxd-table-body')]//div[@role='row']");

    private final By noRecordsFound = By.xpath("//span[contains(normalize-space(),'No Records Found')]");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToEmployeeList() {

        click(pimMenu);

        click(employeeListMenu);

        waitForElementToBeVisible(employeeNameTextbox);
    }


    public void searchByEmployeeName(String employeeName) {

        type(employeeNameTextbox, employeeName);

        try {

            waitForElementToBeVisible(employeeSuggestion);

            click(employeeSuggestion);

        } catch (Exception e) {

        }

        click(searchButton);

        waitForSearchResults();
    }

    public void searchByEmployeeId(String employeeId) {

        type(employeeIdTextbox, employeeId);

        click(searchButton);

        waitForSearchResults();
    }

    public void resetSearch() {

        click(resetButton);

        waitForElementToBeVisible(employeeNameTextbox);
    }

    private void waitForSearchResults() {

        try {

            waitForElementToBeVisible(tableRows);

        } catch (Exception e) {

            waitForElementToBeVisible(noRecordsFound);

        }
    }

    public int getReturnedRowsCount() {

        return driver.findElements(tableRows).size();
    }


    public String getEmployeeIdFromRow(String fullName) {

        By employeeIdLocator = By.xpath(

                "//div[@role='row']" +

                        "[.//div[contains(normalize-space(),'" + fullName + "')]]" +

                        "//div[contains(normalize-space(),'" + fullName + "')]" +

                        "/ancestor::div[@role='cell']" +

                        "/preceding-sibling::div[@role='cell'][1]"

        );

        return getText(employeeIdLocator).trim();
    }


    public String getEmployeeNameFromRow(String employeeId) {

        By employeeNameLocator = By.xpath(

                "//div[@role='row']" +

                        "[.//div[normalize-space()='" + employeeId + "']]" +

                        "//div[normalize-space()='" + employeeId + "']" +

                        "/ancestor::div[@role='cell']" +

                        "/following-sibling::div[@role='cell'][1]"

        );

        return getText(employeeNameLocator).trim();
    }


}