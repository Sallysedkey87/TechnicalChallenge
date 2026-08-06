package com.orangehrm.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.orangehrm.base.BaseTest;
import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.ExtentReportManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * PIM: Add Employee & Verify in Employee List.
 *
 * Covers the full scenario: log in, add an employee with a unique
 * (timestamped) name, capture the auto-generated Employee ID, then verify
 * the employee can be found in the Employee List both by name and by ID —
 * asserting on the actual captured ID value rather than just element
 * visibility, and without relying on row position (the table can re-sort
 * and IDs are generated dynamically).
 */
public class PIMAddEmployeeTest extends BaseTest {

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AddEmployeePage addEmployeePage;
    private EmployeeListPage employeeListPage;

    @BeforeMethod
    public void setupPagesAndLogin() {
        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        addEmployeePage = new AddEmployeePage(driver);
        employeeListPage = new EmployeeListPage(driver);

        loginPage.login(ConfigReader.getValidUsername(), ConfigReader.getValidPassword());
        Assert.assertTrue(dashboardPage.isLoginSuccessful(), "Login failed");
    }

    @Test(description = "Add a new employee via PIM and verify it appears correctly in the Employee List")
    public void testAddEmployeeAndVerifyInList() {
        ExtentTest test = extent.createTest(
                "Add Employee and Verify in List",
                "Verify a new employee can be added and located reliably by name and by ID");
        ExtentReportManager.setExtentTest(test);

        // Step 3: unique name so the run is repeatable against the shared demo environment
        long timestamp = System.currentTimeMillis();
        String firstName = "AutoQA";
        String lastName = "Candidate" + timestamp;
        String fullName = firstName + " " + lastName;

        test.log(Status.INFO, "Navigating to PIM > Add Employee");
        // Navigating directly by URL rather than clicking through the PIM
        // menu — OrangeHRM's Add Employee screen has a stable route, and
        // this repo does not yet have a dedicated PIM menu page object.
        driver.get(ConfigReader.getProperty("app.url").replace("/auth/login", "")
                + "/pim/addEmployee");
        Assert.assertTrue(addEmployeePage.isAddEmployeePageDisplayed(), "Add Employee page not displayed");

        test.log(Status.INFO, "Entering employee name: " + fullName);
        addEmployeePage.enterFirstName(firstName);
        addEmployeePage.enterLastName(lastName);

        test.log(Status.INFO, "Saving employee (waits for transient success toast, no Thread.sleep)");
        addEmployeePage.clickSave();

        // Step 4: capture the auto-generated Employee ID
        String generatedEmployeeId = addEmployeePage.getGeneratedEmployeeId();
        test.log(Status.INFO, "Captured generated Employee ID: " + generatedEmployeeId);
        Assert.assertFalse(generatedEmployeeId.isBlank(), "Generated Employee ID was blank");

        test.log(Status.INFO, "Navigating to PIM > Employee List");
        driver.get(ConfigReader.getProperty("app.url").replace("/auth/login", "")
                + "/pim/employeeList");

        test.log(Status.INFO, "Searching by employee full name");
        employeeListPage.searchByEmployeeName(fullName);

        // Step 7: assert exactly one row, and the ID in that row matches
        int rowCountByName = employeeListPage.getResultRowCount();
        Assert.assertEquals(rowCountByName, 1,
                "Expected exactly one row for search by name '" + fullName + "', found " + rowCountByName);

        String idFromNameSearch = employeeListPage.getEmployeeIdFromRowByName(fullName);
        test.log(Status.INFO, "Employee ID found via name search: " + idFromNameSearch);
        Assert.assertEquals(idFromNameSearch, generatedEmployeeId,
                "Employee ID in the Employee List row did not match the ID captured at creation");

        // Step 8: cross-check by searching by Employee ID directly
        test.log(Status.INFO, "Cross-checking: searching by Employee ID directly");
        employeeListPage.searchByEmployeeId(generatedEmployeeId);

        int rowCountById = employeeListPage.getResultRowCount();
        Assert.assertEquals(rowCountById, 1,
                "Expected exactly one row when searching by Employee ID '" + generatedEmployeeId + "', found " + rowCountById);
    }
}