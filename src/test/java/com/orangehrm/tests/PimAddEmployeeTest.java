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

import java.time.Duration;
import java.time.Instant;

public class PimAddEmployeeTest extends BaseTest {
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AddEmployeePage addEmployeePage;
    private EmployeeListPage employeeListPage;

    @BeforeMethod
    public void setUpPages() {
        // BaseTest configures a legacy implicit wait; this scenario deliberately
        // disables it so all synchronization is owned by explicit page-object waits.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        addEmployeePage = new AddEmployeePage(driver);
        employeeListPage = new EmployeeListPage(driver);
    }

    @Test(description = "Add a PIM employee and verify the generated ID by name and ID searches")
    public void testAddEmployeeAndVerifyInEmployeeList() {
        ExtentTest test = extent.createTest(
                "PIM Add Employee and Verify",
                "Create a unique employee and cross-check the generated ID in Employee List");
        ExtentReportManager.setExtentTest(test);

        String uniqueSuffix = String.valueOf(Instant.now().toEpochMilli());
        String firstName = "Auto" + uniqueSuffix;
        String lastName = "Candidate" + uniqueSuffix;
        String fullName = firstName + " " + lastName;

        test.log(Status.INFO, "Logging in as Admin");
        loginPage.login(ConfigReader.getValidUsername(), ConfigReader.getValidPassword());
        Assert.assertTrue(dashboardPage.isLoginSuccessful(), "Admin login did not reach the dashboard");

        test.log(Status.INFO, "Creating unique employee: " + fullName);
        addEmployeePage.navigateToAddEmployee();
        addEmployeePage.enterEmployeeName(firstName, lastName);
        addEmployeePage.save();

        String toastMessage = addEmployeePage.waitForSuccessfulSaveToast();
        Assert.assertTrue(toastMessage.contains("Successfully Saved"),
                "Unexpected save confirmation: " + toastMessage);

        String generatedEmployeeId = addEmployeePage.waitForGeneratedEmployeeId();
        Assert.assertFalse(generatedEmployeeId.isBlank(), "OrangeHRM did not generate an Employee ID");
        test.log(Status.INFO, "Captured generated Employee ID: " + generatedEmployeeId);

        employeeListPage.navigateToEmployeeList();
        employeeListPage.searchByEmployeeName(fullName);
        employeeListPage.waitForExactlyOneResult();

        Assert.assertEquals(employeeListPage.getResultRowCount(), 1,
                "Full-name search should return exactly one employee");
        Assert.assertEquals(employeeListPage.getDisplayedFullName(firstName, lastName), fullName,
                "The returned row does not contain the created employee's full name");
        Assert.assertEquals(employeeListPage.getEmployeeIdForName(firstName, lastName), generatedEmployeeId,
                "Employee ID in the name-matched row differs from the generated ID");

        test.log(Status.INFO, "Cross-checking the record by Employee ID");
        employeeListPage.navigateToEmployeeList();
        employeeListPage.searchByEmployeeId(generatedEmployeeId);
        employeeListPage.waitForExactlyOneResult();

        Assert.assertEquals(employeeListPage.getResultRowCount(), 1,
                "Employee ID search should return exactly one employee");
        Assert.assertEquals(employeeListPage.getDisplayedFullName(firstName, lastName), fullName,
                "Employee ID search returned a different employee");
        Assert.assertEquals(employeeListPage.getEmployeeIdForName(firstName, lastName), generatedEmployeeId,
                "Employee ID cross-check did not return the captured ID");
    }
}
