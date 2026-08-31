package java.com.orangehrm.bdd;

import com.framework.core.ConfigReader;
import com.framework.core.DriverFactory;
import com.framework.pages.AddEmployeePage;
import com.framework.pages.DashboardPage;
import com.framework.pages.EmployeeListPage;
import com.framework.pages.LoginPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AddEmployeeSteps {

    private DashboardPage dashboardPage;
    private EmployeeListPage employeeListPage;
    private AddEmployeePage addEmployeePage;

    private String fullName;
    private String createdEmployeeId;
    private int lastResultRowCount;
    private String lastLookedUpEmployeeId;

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    @Given("I am logged in to OrangeHRM as the Admin user")
    public void i_am_logged_in_to_orangehrm_as_the_admin_user() {
        String password = System.getProperty("admin.password", System.getenv("ADMIN_PASSWORD"));
        Assert.assertNotNull(password,
                "Admin password not supplied. Pass -Dadmin.password=... or set the ADMIN_PASSWORD env var.");

        driver().get(ConfigReader.baseUrl());
        dashboardPage = new LoginPage(driver()).login(ConfigReader.get("admin.username"), password);
    }

    @Given("I navigate to the Add Employee form")
    public void i_navigate_to_the_add_employee_form() {
        addEmployeePage = dashboardPage.openPimModule().clickAdd();
    }

    @When("I add a new employee with a unique name")
    public void i_add_a_new_employee_with_a_unique_name() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
        String firstName = "Auto" + timestamp;
        String lastName = "QA" + timestamp;
        fullName = firstName + " " + lastName;

        createdEmployeeId = addEmployeePage
                .enterFirstName(firstName)
                .enterLastName(lastName)
                .saveAndCaptureEmployeeId();
    }

    @Then("the employee should be created with a valid Employee Id")
    public void the_employee_should_be_created_with_a_valid_employee_id() {
        Assert.assertNotNull(createdEmployeeId, "Employee Id was not captured after save");
        Assert.assertFalse(createdEmployeeId.isBlank(), "Captured Employee Id is blank");
    }

    @When("I search the Employee List by the employee's full name")
    public void i_search_the_employee_list_by_the_employees_full_name() {
        employeeListPage = new DashboardPage(driver()).openPimModule();
        employeeListPage.searchByEmployeeName(fullName);
        lastResultRowCount = employeeListPage.getResultRowCount();
        lastLookedUpEmployeeId = employeeListPage.getEmployeeIdForRow(fullName);
    }

    @When("I search the Employee List by the captured Employee Id")
    public void i_search_the_employee_list_by_the_captured_employee_id() {
        employeeListPage = new DashboardPage(driver()).openPimModule();
        employeeListPage.searchByEmployeeId(createdEmployeeId);
        lastResultRowCount = employeeListPage.getResultRowCount();
        lastLookedUpEmployeeId = employeeListPage.getEmployeeIdForRow(fullName);
    }

    @Then("exactly one employee record should be returned")
    public void exactly_one_employee_record_should_be_returned() {
        Assert.assertEquals(lastResultRowCount, 1, "Expected exactly one matching row in Employee List");
    }

    @And("the Employee Id shown should match the Employee Id captured at creation")
    public void the_employee_id_shown_should_match_the_employee_id_captured_at_creation() {
        Assert.assertEquals(lastLookedUpEmployeeId, createdEmployeeId,
                "Employee Id shown in Employee List does not match the Id captured at creation");
    }
}
