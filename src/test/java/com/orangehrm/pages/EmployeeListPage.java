package com.orangehrm.pages;

import com.orangehrm.base.BasePage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ElementActions;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;


public class EmployeeListPage extends BasePage {

    private final By employeeNameSearchInput = By.xpath(
            "//label[text()='Employee Name']/../following-sibling::div//input");
    private final By employeeIdSearchInput = By.xpath(
            "//label[text()='Employee Id']/../following-sibling::div/input");
    private final By searchButton = By.xpath("//button[@type='submit']");

    private final By addEmployeeTab = By.xpath(
            "//a[contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='Add Employee']");

    @Step("Click Add Employee tab")
    public AddEmployeePage clickAddEmployeeTab() {
        ElementActions.click(addEmployeeTab);
        return new AddEmployeePage();
    }

    private final By resultRows = By.xpath(
            "//div[contains(@class,'oxd-table-body')]//div[contains(@class,'oxd-table-card')]");

    @Step("Search employee list by name: {fullName}")
    public void searchByName(String fullName) {
        ElementActions.type(employeeNameSearchInput, fullName);
        clickSearchAndWaitForResultsToRefresh();
    }

    @Step("Search employee list by ID: {id}")
    public void searchById(String id) {
        ElementActions.type(employeeIdSearchInput, id);
        clickSearchAndWaitForResultsToRefresh();
    }

    @Step("Get result row count")
    public int getResultRowCount() {
        return ElementActions.getTextList(resultRows).size();
    }

    @Step("Get Employee ID for name: {fullName}")
    public String getEmployeeIdForName(String fullName) {
        String[] parts = fullName.trim().split("\\s+", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "";

        // Row identified by BOTH name parts present as cell text — content
        // match, never row index/position, so a re-sort or a concurrent
        // insert elsewhere in the table can't point this at the wrong row.
        String rowXPath = String.format(
                "//div[contains(@class,'oxd-table-card')]"
                        + "[.//div[contains(@class,'oxd-table-cell')][contains(normalize-space(.),'%s')]]"
                        + "[.//div[contains(@class,'oxd-table-cell')][contains(normalize-space(.),'%s')]]",
                firstName, lastName);

        By idCellInRow = By.xpath(rowXPath + "//div[contains(@class,'oxd-table-cell')][2]");
        return ElementActions.getText(idCellInRow);
    }

    private void clickSearchAndWaitForResultsToRefresh() {
        List<WebElement> existingRows = driver().findElements(resultRows);
        WebElement staleAnchor = existingRows.isEmpty() ? null : existingRows.get(0);

        ElementActions.click(searchButton);

        if (staleAnchor != null) {
            try {
                new WebDriverWait(driver(), Duration.ofSeconds(ConfigReader.getExplicitTimeout()))
                        .until(ExpectedConditions.stalenessOf(staleAnchor));
            } catch (TimeoutException e) {

            }
        }
    }
}

