package com.orangehrm.pages;

import com.orangehrm.base.BasePage;
import com.orangehrm.utils.ElementActions;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By submitButton  = By.cssSelector("button[type='submit']");

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        ElementActions.type(usernameField, username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        ElementActions.type(passwordField, password);
        return this;
    }

    @Step("Login as: {username}")
    public DashboardPage login(String username, String password) {
        enterUsername(username).enterPassword(password);
        ElementActions.click(submitButton);
        return new DashboardPage();
    }
}
