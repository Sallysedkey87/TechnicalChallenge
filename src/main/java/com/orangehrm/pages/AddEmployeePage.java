package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for PIM &gt; Add Employee.
 *
 * Handles entering a new employee's name, saving, and capturing the
 * auto-generated Employee ID that OrangeHRM displays after a successful save.
 */
public class AddEmployeePage extends BasePage {

    // Locators
    private final By addEmployeeHeader = By.xpath("//h6[text()='Add Employee']");
    // FIX: switched from label-based XPath traversal to a direct name
    // attribute match. The label-traversal locator failed to find the
    // element in the live app; these fields use standard name attributes.
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");

    // The Employee ID field appears on the same page after save, in the
    // "Employee Id" input near the personal details section.
    // FIX: uses a broader contains()-based match on the label text instead
    // of an exact label-traversal, since the equivalent pattern for First
    // Name/Last Name did not match the real DOM. This is a defensive
    // widening, not a confirmed-correct locator — verify against the live
    // app if this still fails.
    private final By employeeIdField = By.xpath("//label[contains(text(),'Employee Id')]/ancestor::div[contains(@class,'oxd-grid-item')]//input");

    // Transient "Successfully Saved" toast. Uses contains() rather than an
    // exact text match, since OrangeHRM's toast text can include surrounding
    // whitespace/icons in the DOM.
    private final By successToast = By.xpath("//*[contains(@class,'oxd-toast') and contains(., 'Successfully Saved')]");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public boolean isAddEmployeePageDisplayed() {
        try {
            return waitForElementToBeVisible(addEmployeeHeader).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public void enterFirstName(String firstName) {
        type(firstNameInput, firstName);
    }

    public void enterLastName(String lastName) {
        type(lastNameInput, lastName);
    }

    /**
     * Clicks Save, waits for the success toast to appear, then waits for it
     * to disappear again before proceeding. This avoids racing the UI: if we
     * moved on the instant the toast appeared, a subsequent navigation could
     * interrupt the save request still in flight.
     *
     * FIX / design note: no Thread.sleep anywhere here — both the appearance
     * and disappearance of the toast are driven by explicit waits on the
     * actual element state.
     */
    public void clickSave() {
        click(saveButton);
        waitForElementToBeVisible(successToast);
        waitForElementToBeInvisible(successToast);
        waitForPageToLoad();
    }

    /**
     * Captures the auto-generated Employee ID shown after a successful save.
     * Must be called after clickSave(), while still on the employee's
     * personal details page.
     */
    public String getGeneratedEmployeeId() {
        return getText(employeeIdField);
    }

    /**
     * Convenience method combining name entry to reduce duplication in tests.
     */
    public void addEmployee(String firstName, String lastName) {
        enterFirstName(firstName);
        enterLastName(lastName);
        clickSave();
    }
}