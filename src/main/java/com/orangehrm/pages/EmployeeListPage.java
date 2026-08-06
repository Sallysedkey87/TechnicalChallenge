package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for PIM &gt; Employee List.
 *
 * Locates employees by searching, then resolves the matching row via XPath
 * axis traversal rather than row position — required because OrangeHRM
 * re-sorts this table and generates Employee IDs dynamically, so the row
 * order cannot be relied on between a create and a subsequent search.
 */
public class EmployeeListPage extends BasePage {

    // Locators
    private final By employeeNameSearchInput = By.xpath("//label[text()='Employee Name']/../following-sibling::div//input");
    private final By employeeIdSearchInput = By.xpath("//label[text()='Employee Id']/../following-sibling::div//input");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resultRows = By.xpath("//div[@class='oxd-table-body']//div[@role='row']");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public void searchByEmployeeName(String fullName) {
        type(employeeNameSearchInput, fullName);
        // Wait for the async name-suggestion dropdown to appear, then click
        // the matching suggestion — OrangeHRM's employee name search field
        // requires selecting from a dropdown rather than free text.
        By suggestion = By.xpath("//div[@role='listbox']//span[contains(text(), '" + fullName + "')]");
        waitForElementToBeClickable(suggestion);
        click(suggestion);
        click(searchButton);
        waitForPageToLoad();
    }

    public void searchByEmployeeId(String employeeId) {
        type(employeeIdSearchInput, employeeId);
        click(searchButton);
        waitForPageToLoad();
    }

    /**
     * Returns the number of result rows currently displayed.
     * Used to assert exactly one row is returned for a given search.
     */
    public int getResultRowCount() {
        waitForElementToBeVisible(resultRows);
        return driver.findElements(resultRows).size();
    }

    /**
     * Core locator-resilience requirement: given a visible employee name,
     * finds the table row containing that name, then walks the DOM via
     * XPath axis traversal (ancestor row -> sibling cell) to pull the
     * Employee ID from that same row — without assuming any fixed row
     * position, and without relying on a shared id or data-* attribute
     * tying the name and ID cells together (the app provides neither).
     *
     * Approach: locate the cell containing the employee's full name text,
     * walk up to its ancestor row (`ancestor::div[@role='row']`), then walk
     * back down into that row's Employee ID column cell. This survives the
     * table being re-sorted or another row being added concurrently, since
     * it never references a row by index — only by the content it actually
     * contains.
     *
     * Uses contains(normalize-space(), ...) rather than an exact text()
     * match, since normalize-space() collapses incidental whitespace
     * differences in the rendered name (e.g. from the timestamp suffix
     * appended for test-run uniqueness) that an exact match would be
     * brittle against.
     */
    public String getEmployeeIdFromRowByName(String fullName) {
        By rowByName = By.xpath(
                "//div[@role='row'][.//div[contains(normalize-space(.), \"" + fullName + "\")]]"
                        + "//div[@role='cell'][3]//div"
        );
        waitForElementToBeVisible(rowByName);
        return driver.findElement(rowByName).getText().trim();
    }

    /**
     * Returns the full text of every result row, primarily for debugging
     * and for assertions that need to confirm no unexpected extra rows
     * exist beyond the one expected match.
     */
    public List<WebElement> getAllResultRows() {
        waitForElementToBeVisible(resultRows);
        return driver.findElements(resultRows);
    }
}