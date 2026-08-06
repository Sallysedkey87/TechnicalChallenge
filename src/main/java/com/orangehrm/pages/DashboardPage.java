package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

/**
 * Page Object Model for OrangeHRM Dashboard Page (After successful login).
 */
public class DashboardPage extends BasePage {

    // Locators
    // FIX: switched from an exact multi-class match to contains(), since
    // OrangeHRM's oxd- classes are shared across components and an exact
    // match breaks easily if the class list order/whitespace changes.
    private final By dashboardHeader = By.xpath("//h6[contains(@class, 'oxd-topbar-header-breadcrumb-module')]");
    private final By userDropdown = By.xpath("//p[@class='oxd-userdropdown-name']");
    private final By dashboardMenu = By.xpath("//span[text()='Dashboard']");
    private final By sideMenu = By.xpath("//aside[@class='oxd-sidepanel']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /**
     * FIX: previously caught a broad Exception and returned false, which
     * would also hide unrelated failures (e.g. a crashed session). Now only
     * catches TimeoutException, which is what waitForElementToBeVisible
     * actually throws when the element never appears.
     */
    public boolean isDashboardDisplayed() {
        try {
            return waitForElementToBeVisible(dashboardHeader).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getDashboardHeaderText() {
        return getText(dashboardHeader);
    }

    /**
     * FIX: same reasoning as isDashboardDisplayed() — narrowed the catch to
     * TimeoutException only.
     */
    public boolean isUserDropdownDisplayed() {
        try {
            return waitForElementToBeVisible(userDropdown).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isSideMenuDisplayed() {
        return isElementDisplayed(sideMenu);
    }

    /**
     * Confirms login succeeded by checking for either the dashboard header
     * or the user dropdown — either one being present is sufficient evidence
     * we've navigated past the login page.
     *
     * Note: in the worst case (login actually failed) this will wait through
     * both elements' full explicit-wait timeouts before returning false,
     * since isDashboardDisplayed() is checked first and only falls through
     * to isUserDropdownDisplayed() if it times out. This is a known
     * trade-off for the redundancy; if speed matters more than redundancy,
     * checking the login error message directly would fail faster.
     */
    public boolean isLoginSuccessful() {
        return isDashboardDisplayed() || isUserDropdownDisplayed();
    }
}