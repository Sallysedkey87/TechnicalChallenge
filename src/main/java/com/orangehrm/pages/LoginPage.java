package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginPage extends BasePage {

    private static final Logger logger = LoggerFactory.getLogger(LoginPage.class);

    // Locators
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By loginButton = By.xpath("//button[@type='submit']");
    private final By errorMessage = By.xpath("//p[@class='oxd-text oxd-text--p oxd-alert-content-text']");
    private final By requiredFieldMessage = By.xpath("//span[@class='oxd-text oxd-text--span oxd-input-field-error-message oxd-input-group__message']");
    private final By loginPanel = By.xpath("//div[@class='orangehrm-login-branding']");
    private final By forgotPasswordLink = By.xpath("//p[@class='oxd-text oxd-text--p orangehrm-login-forgot-header']");

    // FIX: previously these used positional indices ([1], [2]) on a shared
    // XPath, assuming the DOM always renders username's error before
    // password's. Now each is scoped to its own field's container, so
    // reordering the form or adding a new field above them won't silently
    // point at the wrong error.
    private final By usernameRequiredError = By.xpath("//input[@name='username']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");
    private final By passwordRequiredError = By.xpath("//input[@name='password']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");

    public LoginPage(WebDriver driver) {
        super(driver);
        // FIX: removed Thread.sleep and the username-rename simulation block
        // that previously lived here — see class-level javadoc.
        try {
            waitForElementToBeVisible(usernameField);
        } catch (TimeoutException e) {
            // FIX: replaced System.out.println with a real logger, and
            // narrowed the catch from Exception to TimeoutException, which
            // is what waitForElementToBeVisible actually throws.
            logger.warn("Login panel not immediately visible on page load", e);
        }
    }

    // Page Actions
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
        } catch (TimeoutException e) {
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