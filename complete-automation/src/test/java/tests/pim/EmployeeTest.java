package tests.pim;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.testng.annotations.Test;

import base.BaseTest;
import components.OxdDatePicker;
import data.Employee;
import data.TestDataFactory;
import pages.dashboard.DashboardPage;
import pages.pim.AddEmployeePage;
import pages.pim.EmployeeListPage;
import pages.pim.PersonalDetailsPage;

public class EmployeeTest extends BaseTest {

	@Test(groups = { "smoke", "regression", "pim" }, description = "An employee can be added without login details")
	public void addEmployee() {
		Employee employee = TestDataFactory.newEmployee();

		PersonalDetailsPage details = addAsAdmin(employee);

		assertEquals(details.getFirstName(), employee.getFirstName());
		assertEquals(details.getLastName(), employee.getLastName());
		assertEquals(details.getEmployeeId(), employee.getEmployeeId());
	}

	@Test(groups = { "regression", "pim" }, description = "An employee added with login details can sign in")
	public void employeeWithLoginCanSignIn() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);

		DashboardPage dashboard = new PersonalDetailsPage().header().logout()
				.loginAs(employee.getUsername(), employee.getPassword());

		assertEquals(dashboard.header().getUserName(), employee.getFirstAndLastName());
	}

	@Test(groups = { "regression", "pim" }, description = "Searching by employee ID finds exactly that employee")
	public void searchById() {
		Employee employee = TestDataFactory.newEmployee();
		addAsAdmin(employee);

		EmployeeListPage list = new PersonalDetailsPage().sideMenu().openPim().searchById(employee.getEmployeeId());

		assertEquals(list.getRecordCount(), 1);
		assertEquals(list.getCellText(0, EmployeeListPage.COL_ID), employee.getEmployeeId());
		assertEquals(list.getCellText(0, EmployeeListPage.COL_LAST_NAME), employee.getLastName());
	}

	@Test(groups = { "regression", "pim" }, description = "Searching by name finds the employee")
	public void searchByName() {
		Employee employee = TestDataFactory.newEmployee();
		addAsAdmin(employee);

		EmployeeListPage list = new PersonalDetailsPage().sideMenu().openPim()
				.enterEmployeeName(employee.getFirstAndLastName())
				.search();

		assertTrue(list.getColumnValues(EmployeeListPage.COL_ID).contains(employee.getEmployeeId()),
				employee + " should be in the results");
	}

	@Test(groups = { "regression", "pim" }, description = "Personal details are saved and still there after a reload")
	public void editPersonalDetails() {
		Employee employee = TestDataFactory.newEmployee();
		LocalDate birthday = LocalDate.of(1990, 4, 23);
		PersonalDetailsPage details = addAsAdmin(employee);

		String message = details
				.selectNationality("Indian")
				.selectMaritalStatus("Married")
				.setDateOfBirth(birthday)
				.selectGender("Female")
				.savePersonalDetails();
		details.reload();

		assertEquals(message, "Successfully Updated");
		assertEquals(details.getNationality(), "Indian");
		assertEquals(details.getMaritalStatus(), "Married");
		assertEquals(details.getDateOfBirth(), birthday.format(OxdDatePicker.format()));
		assertEquals(details.getGender(), "Female");
	}

	@Test(groups = { "regression", "pim" }, description = "A deleted employee is no longer found")
	public void deleteEmployee() {
		Employee employee = TestDataFactory.newEmployee();
		addAsAdmin(employee);
		EmployeeListPage list = new PersonalDetailsPage().sideMenu().openPim();

		String message = list.deleteEmployee(employee.getEmployeeId());
		list.searchById(employee.getEmployeeId());

		assertEquals(message, "Successfully Deleted");
		assertEquals(list.getRecordCount(), 0);
	}

	@Test(groups = { "regression", "pim" }, description = "First and last name are required")
	public void namesAreRequired() {
		AddEmployeePage form = loginPage().loginAsAdmin().openPim().clickAdd();

		List<String> errors = form.saveExpectingErrors();

		assertEquals(errors, List.of("Required", "Required"));
	}

	@Test(groups = { "regression", "pim" }, description = "Two employees can't have the same ID")
	public void duplicateIdIsRejected() {
		Employee existing = TestDataFactory.newEmployee();
		addAsAdmin(existing);
		Employee duplicate = TestDataFactory.newEmployee().employeeId(existing.getEmployeeId());

		AddEmployeePage form = new PersonalDetailsPage().sideMenu().openPim().clickAdd().fill(duplicate);
		form.saveExpectingErrors();

		assertEquals(form.getFieldError("Employee Id"), "Employee Id already exists");
	}

	/** Adds the employee as admin and deletes them again after the test. */
	private PersonalDetailsPage addAsAdmin(Employee employee) {
		cleanUpAfterTest("delete employee " + employee,
				() -> freshAdminSession().openPim().deleteEmployeeIfPresent(employee.getEmployeeId()));
		return loginPage().loginAsAdmin().openPim().clickAdd().fill(employee).save();
	}
}
