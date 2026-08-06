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

public class AddEmployeeTest extends BaseTest {

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AddEmployeePage addEmployeePage;
    private EmployeeListPage employeeListPage;

    @BeforeMethod
    public void setupPages() {

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        addEmployeePage = new AddEmployeePage(driver);
        employeeListPage = new EmployeeListPage(driver);
    }

    @Test(description = "Verify employee can be added and verified from Employee List")
    public void verifyEmployeeCreationAndSearch() {

        ExtentTest test = extent.createTest(
                "PIM - Add Employee",
                "Verify employee creation and validation using Employee Name and Employee ID");

        ExtentReportManager.setExtentTest(test);


        test.log(Status.INFO, "Logging into OrangeHRM");

        loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword());

        Assert.assertTrue(
                dashboardPage.isLoginSuccessful(),
                "Login failed.");


        String firstName = "Auto" + System.currentTimeMillis();
        String lastName = "Tester";
        String fullName = firstName + " " + lastName;

        test.log(Status.INFO, "Generated Employee Name : " + fullName);


        test.log(Status.INFO, "Navigating to Add Employee");

        addEmployeePage.navigateToAddEmployee();

        Assert.assertTrue(
                addEmployeePage.isPersonalDetailsPageDisplayed(),
                "Add Employee page was not displayed.");

        test.log(Status.INFO, "Creating employee");

        addEmployeePage.addEmployee(firstName, lastName);


        String generatedEmployeeId =
                addEmployeePage.getEmployeeId();

        Assert.assertFalse(
                generatedEmployeeId.isBlank(),
                "Generated Employee ID should not be empty.");

        test.log(Status.INFO,
                "Generated Employee ID : " + generatedEmployeeId);

        employeeListPage.navigateToEmployeeList();


        test.log(Status.INFO,
                "Searching by Employee Name");

        employeeListPage.searchByEmployeeName(fullName);

        Assert.assertEquals(
                employeeListPage.getReturnedRowsCount(),
                1,
                "Expected exactly one employee to be returned.");

        String employeeIdFromTable =
                employeeListPage.getEmployeeIdFromRow(fullName);

        Assert.assertEquals(
                employeeIdFromTable,
                generatedEmployeeId,
                "Employee ID does not match the generated Employee ID.");

        test.log(Status.PASS,
                "Employee successfully verified by Name.");


        employeeListPage.resetSearch();

        test.log(Status.INFO,
                "Searching by Employee ID");

        employeeListPage.searchByEmployeeId(generatedEmployeeId);

        Assert.assertEquals(
                employeeListPage.getReturnedRowsCount(),
                1,
                "Searching by Employee ID should return exactly one employee.");


        String returnedEmployeeName =
                employeeListPage.getEmployeeNameFromRow(generatedEmployeeId);

        Assert.assertEquals(
                returnedEmployeeName,
                fullName,
                "Returned employee name does not match created employee.");

        test.log(Status.PASS,
                "Employee successfully verified using Employee ID.");
    }
}