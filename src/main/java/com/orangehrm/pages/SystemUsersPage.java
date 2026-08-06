package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

public class SystemUsersPage extends BasePage {

    // Locators
    private final By adminMenu = By.xpath("//span[text()='Admin']/parent::a");
    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By systemUsersHeader = By.xpath("//h5[text()='System Users']");

    // FIX: previously hardcoded a specific toaster id (oxd-toaster_1), which
    // only matches the very first toast shown in a session. Toast ids can
    // increment for subsequent toasts. Matching on the toast message class
    // instead works regardless of how many toasts have appeared before it.
    private final By successToast = By.xpath("//p[contains(@class, 'oxd-text--toast-message')]");

    public SystemUsersPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToAdmin() {
        click(adminMenu);
        // FIX: kept as waitForPageToLoad() to match BasePage's unchanged
        // method name — no rename applied, so this stays consistent.
        waitForPageToLoad();
    }

    /**
     * FIX: previously duplicated the try/catch pattern that already exists
     * as isElementDisplayed() in BasePage. Reusing it here keeps the check
     * consistent with the rest of the framework.
     */
    public boolean isSystemUsersPageDisplayed() {
        return isElementDisplayed(systemUsersHeader);
    }

    public void clickAddButton() {
        click(addButton);
        waitForPageToLoad();
    }

    /**
     * FIX: narrowed from a broad Exception catch to TimeoutException, which
     * is what waitForElementToBeVisible actually throws when the toast never
     * appears.
     */
    public boolean isSuccessToastDisplayed() {
        try {
            return waitForElementToBeVisible(successToast).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getSuccessToastMessage() {
        return getText(successToast);
    }
}