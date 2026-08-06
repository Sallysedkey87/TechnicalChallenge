package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object Model for OrangeHRM Dashboard Page (After successful login)
 */
public class DashboardPage extends BasePage {

    // Locators
    private By dashboardHeader = By.xpath("//h6[@class='oxd-text oxd-text--h6 oxd-topbar-header-breadcrumb-module']");
    private By userDropdown = By.xpath("//p[@class='oxd-userdropdown-name']");
    private By dashboardMenu = By.xpath("//span[text()='Dashboard']");
    private By sideMenu = By.xpath("//aside[@class='oxd-sidepanel']");
    private By pimMenu = By.xpath("//span[normalize-space()='PIM']/parent::a");
    private By addEmployeeMenu = By.xpath("//a[normalize-space()='Add Employee']");
    private By addEmployeeHeader = By.xpath("//h6[normalize-space()='Add Employee']");
    private By firstNameInput = By.name("firstName");
    private By middleNameInput = By.name("middleName");
    private By lastNameInput = By.name("lastName");
    private By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/../following-sibling::div/input");
    private By saveButton = By.xpath("//button[@type='submit']");
    private By employeeListMenu = By.xpath("//a[normalize-space()='Employee List']");
    private By employeeIdSearchInput = By.xpath("//form//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private By employeeListHeader = By.xpath("//h5[normalize-space()='Employee Information']");
    private By employeeRows = By.xpath("//div[@class='oxd-table-body']/div[contains(@class,'oxd-table-card')]");
    private By firstRowEmployeeIdCell = By.xpath("((//div[@class='oxd-table-body']/div[contains(@class,'oxd-table-card')])[1]//div[@role='cell'])[2]");
    private By personalDetailsHeader = By.xpath("//h6[normalize-space()='Personal Details']");
    private By personalDetailsEmployeeIdInput = By.xpath("(//label[normalize-space()='Employee Id']/../following-sibling::div/input)[1]");

    // Constructor
    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // Page Actions
    public boolean isDashboardDisplayed() {
        try {
            return waitForElementToBeVisible(dashboardHeader).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getDashboardHeaderText() {
        return getText(dashboardHeader);
    }

    public boolean isUserDropdownDisplayed() {
        try {
            return waitForElementToBeVisible(userDropdown).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSideMenuDisplayed() {
        return isElementDisplayed(sideMenu);
    }

    public boolean isLoginSuccessful() {
        return isDashboardDisplayed() || isUserDropdownDisplayed();
    }

    public void navigateToPimTab() {
        click(pimMenu);
        waitForPageToLoad();
    }

    public void clickAddEmployeeButton() {
        click(addEmployeeMenu);
        waitForPageToLoad();
    }

    public boolean isAddEmployeePageDisplayed() {
        return isElementDisplayed(addEmployeeHeader);
    }

    public void enterEmployeeDetails(String firstName, String middleName, String lastName, String employeeId) {
        type(firstNameInput, firstName);
        type(middleNameInput, middleName);
        type(lastNameInput, lastName);
        type(employeeIdInput, employeeId);
    }

    public void clickSaveButton() {
        click(saveButton);
        waitForPageToLoad();
    }

    public void navigateToEmployeeListPage() {
        click(employeeListMenu);
        waitForPageToLoad(employeeListHeader);
    }

    public void searchByEmployeeId(String employeeId) {
        waitForElementToBeVisible(employeeListHeader);
        type(employeeIdSearchInput, employeeId);
        driver.findElement(employeeIdSearchInput).sendKeys(Keys.ENTER);
        click(searchButton);
        waitForPageToLoad();
    }

    public int getDisplayedEmployeeRecordCount() {
        List<WebElement> rows = driver.findElements(employeeRows);
        return rows.size();
    }

    public String getFirstResultEmployeeId() {
        return getText(firstRowEmployeeIdCell).trim();
    }

    public int getMatchingEmployeeIdCount(String employeeId) {
        By matchingRows = By.xpath("//div[@class='oxd-table-body']/div[contains(@class,'oxd-table-card')][.//*[contains(normalize-space(), '" + employeeId + "')]]");
        return driver.findElements(matchingRows).size();
    }

    public String getSavedEmployeeIdFromPersonalDetails() {
        try {
            waitForElementToBeVisible(personalDetailsHeader);
            WebElement employeeIdField = waitForElementToBeVisible(personalDetailsEmployeeIdInput);
            String value = employeeIdField.getAttribute("value");
            return value == null ? null : value.trim();
        } catch (Exception e) {
            return null;
        }
    }
}
