package com.orangehrm.stepdefinitions;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.Assert;

import java.time.Duration;

public class LoginSteps {

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private String savedEmployeeId;
    private static String sharedSavedEmployeeId;

    @Before
    public void setup() {
        String browser = ConfigReader.getProperty("browser");
        String selectedBrowser = browser == null ? "chrome" : browser.toLowerCase();

        switch (selectedBrowser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver(new FirefoxOptions());
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver(new EdgeOptions());
                break;
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--window-size=1920,1080");
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().window().maximize();

    }

    @After
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Given("Open OrangeHRM website")
    public void openOrangeHrmWebsite() {
        String applicationUrl = ConfigReader.getProperty("application.url");
        if (applicationUrl == null || applicationUrl.isBlank()) {
            applicationUrl = ConfigReader.getProperty("app.url");
        }

        Assert.assertTrue(applicationUrl != null && !applicationUrl.isBlank(),
                "application.url is missing in config.properties");

        driver.get(applicationUrl);
        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
    }

    @And("Navigate to Login page")
    public void navigateToLoginPage() {
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page is not displayed");
    }

    @When("Enter Username")
    public void enterUsername() {
        String username = ConfigReader.getProperty("username");
        Assert.assertTrue(username != null && !username.isBlank(), "username is missing in config.properties");
        loginPage.enterUsername(username);
    }

    @And("Enter Password")
    public void enterPassword() {
        String password = ConfigReader.getProperty("password");
        Assert.assertTrue(password != null && !password.isBlank(), "password is missing in config.properties");
        loginPage.enterPassword(password);
    }

    @And("Click Login button")
    public void clickLoginButton() {
        loginPage.clickLoginButton();
    }

    @Then("Verify user is redirected to Dashboard")
    public void verifyUserIsRedirectedToDashboard() {
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl != null && currentUrl.contains("/dashboard"),
                "User was not redirected to dashboard URL");
    }

    @And("Validate Dashboard page is displayed successfully")
    public void validateDashboardPageIsDisplayedSuccessfully() {
        Assert.assertTrue(dashboardPage.isLoginSuccessful(), "Dashboard page is not displayed");
    }

    @And("Navigate to PIM tab")
    public void navigateToPimTab() {
        dashboardPage.navigateToPimTab();
    }

    @And("Click Add Employee button")
    public void clickAddEmployeeButton() {
        dashboardPage.clickAddEmployeeButton();
    }

    @Then("Verify Add Employee page is displayed")
    public void verifyAddEmployeePageIsDisplayed() {
        Assert.assertTrue(dashboardPage.isAddEmployeePageDisplayed(), "Add Employee page is not displayed");
    }

    @And("Enter First name {string}, middle name {string}, last name {string}, employee ID {string}")
    public void enterEmployeeDetails(String firstName, String middleName, String lastName, String employeeId) {
        savedEmployeeId = employeeId;
        dashboardPage.enterEmployeeDetails(firstName, middleName, lastName, employeeId);
    }

    @And("Click Save button")
    public void clickSaveButton() {
        dashboardPage.clickSaveButton();
    }

    @And("Save entered employee ID for search")
    public void saveEnteredEmployeeIdForSearch() {
        Assert.assertTrue(savedEmployeeId != null && !savedEmployeeId.isBlank(),
                "Employee ID from scenario data was not captured");

        String employeeIdFromPersonalDetails = dashboardPage.getSavedEmployeeIdFromPersonalDetails();
        if (employeeIdFromPersonalDetails != null && !employeeIdFromPersonalDetails.isBlank()) {
            savedEmployeeId = employeeIdFromPersonalDetails;
        }
        sharedSavedEmployeeId = savedEmployeeId;
    }

    @And("Go to Employee List page")
    public void goToEmployeeListPage() {
        dashboardPage.navigateToEmployeeListPage();
    }

    @When("Search by saved employee ID")
    public void searchBySavedEmployeeId() {
        if (savedEmployeeId == null || savedEmployeeId.isBlank()) {
            savedEmployeeId = sharedSavedEmployeeId;
        }
        Assert.assertTrue(savedEmployeeId != null && !savedEmployeeId.isBlank(),
                "No saved employee ID available. Run the create employee scenario first.");
        dashboardPage.searchByEmployeeId(savedEmployeeId);
    }

    @Then("Verify only one employee record appears")
    public void verifyOnlyOneEmployeeRecordAppears() {
        Assert.assertEquals(dashboardPage.getMatchingEmployeeIdCount(savedEmployeeId), 1,
                "Expected exactly one employee record for searched employee ID");
    }

    @And("Verify searched employee ID matches entered employee ID")
    public void verifySearchedEmployeeIdMatchesEnteredEmployeeId() {
        Assert.assertTrue(dashboardPage.getMatchingEmployeeIdCount(savedEmployeeId) > 0,
                "Employee ID in search results does not match the entered employee ID");

    }
}

