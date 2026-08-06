package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private By usernameField = By.name("username");
    private By passwordField = By.name("password");
    private By loginButton = By.xpath("//button[@type='submit']");
    private By errorMessage = By.xpath("//p[@class='oxd-text oxd-text--p oxd-alert-content-text']");
    private By requiredFieldMessage = By.xpath("//span[@class='oxd-text oxd-text--span oxd-input-field-error-message oxd-input-group__message']");
    private By forgotPasswordLink = By.xpath("//p[@class='oxd-text oxd-text--p orangehrm-login-forgot-header']");
    private By usernameRequiredError = By.xpath("(//span[@class='oxd-text oxd-text--span oxd-input-field-error-message oxd-input-group__message'])[1]");
    private By passwordRequiredError = By.xpath("(//span[@class='oxd-text oxd-text--span oxd-input-field-error-message oxd-input-group__message'])[2]");

    public LoginPage(WebDriver driver) {
        super(driver);
        boolean simulateUsernameRename = Boolean.parseBoolean(
                System.getProperty("simulate.username.rename", "false"));
        if (simulateUsernameRename) {
            try {
                waitForElementToBeVisible(usernameField);
                Thread.sleep(2000);
                ((JavascriptExecutor) driver).executeScript(
                        "const u = document.querySelector('input[name=\"username\"]');" +
                                "if (u) { u.setAttribute('placeholder', 'Username_broken_for_healing'); }");
            } catch (Exception e) {
                System.out.println("Warning: Unable to simulate username rename: " + e.getMessage());
            }
        }
        try {
            waitForElementToBeVisible(usernameField);
        } catch (Exception e) {
            System.out.println("Warning: Login panel not immediately visible: " + e.getMessage());
        }
    }

    public void enterUsername(String username) {
        type(usernameField, username);
    }

    public void enterPassword(String password) {
        type(passwordField, password);
    }

    public void clickLoginButton() {
        click(loginButton);
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    public boolean isErrorMessageDisplayed() {
        try {
            return waitForElementToBeVisible(errorMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isRequiredFieldMessageDisplayed() {
        return isElementDisplayed(requiredFieldMessage);
    }

    public String getRequiredFieldMessage() {
        return getText(requiredFieldMessage);
    }

    public boolean isUsernameRequiredErrorDisplayed() {
        return isElementDisplayed(usernameRequiredError);
    }

    public boolean isPasswordRequiredErrorDisplayed() {
        return isElementDisplayed(passwordRequiredError);
    }

    public String getUsernameRequiredError() {
        return getText(usernameRequiredError);
    }

    public String getPasswordRequiredError() {
        return getText(passwordRequiredError);
    }

    public boolean isLoginPageDisplayed() {
        return isElementDisplayed(usernameField) && isElementDisplayed(passwordField);
    }

    public boolean isForgotPasswordLinkDisplayed() {
        return isElementDisplayed(forgotPasswordLink);
    }

    public void clearUsername() {
        driver.findElement(usernameField).clear();
    }

    public void clearPassword() {
        driver.findElement(passwordField).clear();
    }
}
