package java.com.framework.tests;

import com.framework.core.BaseTest;
import com.framework.core.ConfigReader;
import com.framework.pages.AddEmployeePage;
import com.framework.pages.DashboardPage;
import com.framework.pages.EmployeeListPage;
import com.framework.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class AddEmployeeTest extends BaseTest {

    @Test(description = "Add an employee via PIM and verify it by name and by Employee Id in Employee List")
    public void addEmployee_isFindableByNameAndById() {
        String password = System.getProperty("admin.password", System.getenv("ADMIN_PASSWORD"));
        Assert.assertNotNull(password,
                "Admin password not supplied. Pass -Dadmin.password=... or set the ADMIN_PASSWORD env var.");

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
        String firstName = "Auto" + timestamp;
        String lastName = "QA" + timestamp;
        String fullName = firstName + " " + lastName;

        driver.get(ConfigReader.baseUrl());

        DashboardPage dashboardPage = new LoginPage(driver)
                .login(ConfigReader.get("admin.username"), password);

        AddEmployeePage addEmployeePage = dashboardPage.openPimModule().clickAdd();
        String createdEmployeeId = addEmployeePage
                .enterFirstName(firstName)
                .enterLastName(lastName)
                .saveAndCaptureEmployeeId();

        Assert.assertNotNull(createdEmployeeId, "Employee Id was not captured after save");
        Assert.assertFalse(createdEmployeeId.isBlank(), "Captured Employee Id is blank");

        EmployeeListPage employeeListPage = new DashboardPage(driver).openPimModule();

        employeeListPage.searchByEmployeeName(fullName);
        int rowCountByName = employeeListPage.getResultRowCount();
        Assert.assertEquals(rowCountByName, 1,
                "Expected exactly one row when searching by name '" + fullName + "'");

        String employeeIdFromNameSearch = employeeListPage.getEmployeeIdForRow(fullName);
        Assert.assertEquals(employeeIdFromNameSearch, createdEmployeeId,
                "Employee Id shown in Employee List row does not match the Id captured at creation");

        employeeListPage = new DashboardPage(driver).openPimModule();
        employeeListPage.searchByEmployeeId(createdEmployeeId);
        int rowCountById = employeeListPage.getResultRowCount();
        Assert.assertEquals(rowCountById, 1,
                "Expected exactly one row when searching by Employee Id '" + createdEmployeeId + "'");

        String employeeIdFromIdSearch = employeeListPage.getEmployeeIdForRow(fullName);
        Assert.assertEquals(employeeIdFromIdSearch, createdEmployeeId,
                "Employee Id search did not return the same employee that was created");
    }
}
