package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    private By dashboardHeader = By.xpath("//h6[@class='oxd-text oxd-text--h6 oxd-topbar-header-breadcrumb-module']");
    private By userDropdown = By.xpath("//p[@class='oxd-userdropdown-name']");
    private By sideMenu = By.xpath("//aside[@class='oxd-sidepanel']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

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
}
