package com.orangehrm.pages;

import com.orangehrm.base.BasePage;
import com.orangehrm.utils.ElementActions;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class DashboardPage extends BasePage {

    private final By pimMenuLink = By.xpath("//a[contains(@href,'pim')]");
    private final By userDropdown = By.cssSelector(".oxd-userdropdown-tab");

    @Step("Check dashboard is loaded")
    public boolean isLoaded() {
        return getCurrentUrl().contains("/dashboard");
    }

    @Step("Check dashboard is displayed")
    public boolean isDashboardDisplayed() {
        return ElementActions.isDisplayed(userDropdown);
    }

    @Step("Navigate to PIM module")
    public void navigateToPim() {
        ElementActions.click(pimMenuLink);
    }

}
