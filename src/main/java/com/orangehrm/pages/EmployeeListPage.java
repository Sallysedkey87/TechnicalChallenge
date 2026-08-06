package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page object for PIM > Employee List and its asynchronous search results.
 */
public class EmployeeListPage extends BasePage {
    private final By pimMenu = By.xpath(
            "//aside[contains(@class,'oxd-sidepanel')]//span[normalize-space()='PIM']/ancestor::a");
    private final By employeeListTab = By.xpath(
            "//a[contains(normalize-space(.),'Employee List')]");
    private final By employeeNameInput = By.xpath(
            "//label[normalize-space()='Employee Name']/parent::div/following-sibling::div//input");
    private final By employeeIdInput = By.xpath(
            "//label[normalize-space()='Employee Id']/parent::div/following-sibling::div//input");
    private final By searchButton = By.xpath(
            "//button[@type='submit' and contains(normalize-space(.),'Search')]");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By loadingSpinner = By.cssSelector(".oxd-loading-spinner");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToEmployeeList() {
        click(pimMenu);
        wait.until(ExpectedConditions.urlContains("/pim/"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingSpinner));
        click(employeeListTab);
        wait.until(ExpectedConditions.visibilityOfElementLocated(employeeNameInput));
    }

    public void searchByEmployeeName(String fullName) {
        type(employeeNameInput, fullName);

        By matchingSuggestion = By.xpath(
                "//div[contains(@class,'oxd-autocomplete-dropdown')]//div[@role='option']" +
                        "//span[contains(normalize-space(.)," + xpathLiteral(fullName) + ")]");
        click(matchingSuggestion);
        submitSearch();
    }

    public void searchByEmployeeId(String employeeId) {
        type(employeeIdInput, employeeId);
        submitSearch();
    }

    public void waitForExactlyOneResult() {
        wait.until(driver -> getResultRowCount() == 1);
    }

    public int getResultRowCount() {
        return driver.findElements(resultRows).size();
    }

    /**
     * Finds the row by its visible first and last names, then traverses from the
     * first-name cell to its preceding sibling Employee ID cell. No row order or
     * generated DOM identifier is assumed.
     */
    public String getEmployeeIdForName(String firstName, String lastName) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                employeeRow(firstName, lastName)));

        By employeeIdCell = By.xpath(
                ".//div[contains(@class,'oxd-table-cell')]" +
                        "[.//*[normalize-space()=" + xpathLiteral(firstName) + "]]" +
                        "/preceding-sibling::div[contains(@class,'oxd-table-cell')][1]");
        return row.findElement(employeeIdCell).getText().trim();
    }

    public String getDisplayedFullName(String firstName, String lastName) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                employeeRow(firstName, lastName)));
        List<WebElement> nameParts = row.findElements(By.xpath(
                ".//*[normalize-space()=" + xpathLiteral(firstName) +
                        " or normalize-space()=" + xpathLiteral(lastName) + "]"));
        return nameParts.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(text -> text.equals(firstName) || text.equals(lastName))
                .distinct()
                .reduce((first, last) -> first + " " + last)
                .orElse("");
    }

    private void submitSearch() {
        click(searchButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingSpinner));
    }

    private By employeeRow(String firstName, String lastName) {
        return By.xpath(
                "//div[contains(@class,'oxd-table-card')]" +
                        "[.//*[normalize-space()=" + xpathLiteral(firstName) + "]]" +
                        "[.//*[normalize-space()=" + xpathLiteral(lastName) + "]]");
    }

    private static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        String[] parts = value.split("'", -1);
        StringBuilder literal = new StringBuilder("concat(");
        for (int index = 0; index < parts.length; index++) {
            if (index > 0) {
                literal.append(", \"'\", ");
            }
            literal.append("'").append(parts[index]).append("'");
        }
        return literal.append(')').toString();
    }
}
