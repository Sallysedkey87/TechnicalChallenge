package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class EmployeeListPage extends BasePage {

    private static final By ADD_BUTTON = By.xpath("//button[normalize-space()='Add']");

    private static final By NAME_FILTER_INPUT =
            By.xpath("//label[text()='Employee Name']/parent::div/following-sibling::div/input");
    private static final By ID_FILTER_INPUT =
            By.xpath("//label[text()='Employee Id']/parent::div/following-sibling::div/input");
    private static final By SEARCH_BUTTON = By.xpath("//button[@type='submit']");

    private static final By TABLE_ROWS = By.xpath("//div[@class='oxd-table-body']//div[@role='row']");
    private static final By NO_RECORDS = By.xpath("//div[@class='oxd-table-body']//span[text()='No Records Found']");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage clickAdd() {
        log.info("Opening Add Employee form from Employee List");
        click(ADD_BUTTON);
        return new AddEmployeePage(driver);
    }

    public EmployeeListPage searchByEmployeeName(String fullName) {
        log.info("Searching Employee List by name '{}'", fullName);
        type(NAME_FILTER_INPUT, fullName);

        By matchingSuggestion = By.xpath(
                "//div[contains(@class,'oxd-autocomplete-dropdown')]//span[contains(., '" + fullName + "')]");
        click(matchingSuggestion);

        click(SEARCH_BUTTON);
        waitForResultsToSettle();
        return this;
    }

    public EmployeeListPage searchByEmployeeId(String employeeId) {
        log.info("Searching Employee List by Employee Id '{}'", employeeId);
        type(ID_FILTER_INPUT, employeeId);
        click(SEARCH_BUTTON);
        waitForResultsToSettle();
        return this;
    }

    private void waitForResultsToSettle() {
        waitUtils.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(TABLE_ROWS),
                ExpectedConditions.visibilityOfElementLocated(NO_RECORDS)));
    }

    public int getResultRowCount() {
        if (!driver.findElements(NO_RECORDS).isEmpty()) {
            return 0;
        }
        return driver.findElements(TABLE_ROWS).size();
    }

    public String getEmployeeIdForRow(String fullName) {
        String rowXpath =
                "//div[@class='oxd-table-body']//div[@role='row'][.//div[@role='cell'][contains(normalize-space(.), \""
                        + fullName + "\")]]";
        String rowText = waitUtils.waitForVisible(By.xpath(rowXpath)).getText();
        String employeeId = driver.findElement(By.xpath(rowXpath + "//div[@role='cell'][2]")).getText().trim();
        log.debug("Row for '{}' resolved to text '{}', Employee Id '{}'", fullName, rowText, employeeId);
        return employeeId;
    }
}
