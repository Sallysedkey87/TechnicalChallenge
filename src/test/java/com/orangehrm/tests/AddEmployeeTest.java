package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class AddEmployeeTest extends BaseTest {

    @Test(description = "Add an employee with a unique timestamped name, "
            + "verify the generated Employee ID by name search and by ID search")
    public void addEmployeeAndVerifyInList() {
        LoginPage loginPage = new LoginPage();
        loginPage.navigateToBaseUrl();

        DashboardPage dashboardPage = loginPage.login(
                ConfigReader.get("app.username"), ConfigReader.get("app.password"));
        Assert.assertTrue(dashboardPage.isLoaded(), "Login should land on the dashboard");

        String timestamp = String.valueOf(System.currentTimeMillis());
        String firstName =  ConfigReader.get("app.firstname") + timestamp;;
        String lastName =  ConfigReader.get("app.lastname");
        String fullName = firstName + " " + lastName;

        dashboardPage.navigateToPim();
        EmployeeListPage employeeListPage = new EmployeeListPage();
        AddEmployeePage addEmployeePage = employeeListPage.clickAddEmployeeTab();

        addEmployeePage.enterFirstName(firstName).enterLastName(lastName).clickSave();
        addEmployeePage.waitForSuccessToastToAppearAndDisappear();

        String employeeId = addEmployeePage.getEmployeeId();
        Assert.assertFalse(employeeId.isBlank(), "Employee ID should be generated after save");

        employeeListPage = addEmployeePage.clickEmployeeListTab();
        employeeListPage.searchByName(fullName);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(employeeListPage.getResultRowCount(), 1,
                "Searching by name should return exactly one row for " + fullName);
        soft.assertEquals(employeeListPage.getEmployeeIdForName(fullName), employeeId,
                "Employee ID in the list row should match the ID captured at creation");
        soft.assertAll();

        employeeListPage.searchById(employeeId);
        Assert.assertEquals(employeeListPage.getResultRowCount(), 1,
                "Searching by Employee ID alone should also return exactly one row");
        Assert.assertEquals(employeeListPage.getEmployeeIdForName(fullName), employeeId,
                "Row found by ID search should still match the same Employee ID");
    }

    @Test(description = "Save with an explicitly entered Employee ID and verify "
            + "OrangeHRM honors it rather than auto-generating a different one")
    public void addEmployeeWithExplicitEmployeeId() {
        LoginPage loginPage = new LoginPage();
        loginPage.navigateToBaseUrl();

        DashboardPage dashboardPage = loginPage.login(
                ConfigReader.get("app.username"), ConfigReader.get("app.password"));
        Assert.assertTrue(dashboardPage.isLoaded(), "Login should land on the dashboard");

        String timestamp = String.valueOf(System.currentTimeMillis());
        String firstName = "AutoExplicitId" + timestamp;
        String lastName = "QA";
        String fullName = firstName + " " + lastName;

        dashboardPage.navigateToPim();
        EmployeeListPage employeeListPage = new EmployeeListPage();
        AddEmployeePage addEmployeePage = employeeListPage.clickAddEmployeeTab();

        addEmployeePage.enterFirstName(firstName).enterLastName(lastName);
        String enteredId = addEmployeePage.enterRandomEmployeeId();
        addEmployeePage.clickSave();
        addEmployeePage.waitForSuccessToastToAppearAndDisappear();

        String savedId = addEmployeePage.getEmployeeId();
        Assert.assertEquals(savedId, enteredId,
                "Employee ID after save should match the explicitly entered ID, "
                        + "not an auto-generated one");

        employeeListPage = addEmployeePage.clickEmployeeListTab();
        employeeListPage.searchByName(fullName);
        Assert.assertEquals(employeeListPage.getEmployeeIdForName(fullName), enteredId,
                "Employee ID in the list should match the explicitly entered ID");
    }
}

