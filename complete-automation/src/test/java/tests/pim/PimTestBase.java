package tests.pim;

import base.BaseTest;
import data.Employee;
import pages.pim.PersonalDetailsPage;

/** Shared set-up for PIM tests: create employees that are deleted again after the test. */
public abstract class PimTestBase extends BaseTest {

	/** Signs in as admin, adds the employee, and arranges for them to be deleted after the test. */
	protected PersonalDetailsPage addAsAdmin(Employee employee) {
		deleteAfterTest(employee);
		return loginPage().loginAsAdmin().openPim().clickAdd().fill(employee).save();
	}

	/** Adds another employee when an admin is already signed in, e.g. a supervisor. */
	protected PersonalDetailsPage addAnother(Employee employee) {
		deleteAfterTest(employee);
		return new PersonalDetailsPage().sideMenu().openPim().clickAdd().fill(employee).save();
	}

	private void deleteAfterTest(Employee employee) {
		// Registered before the employee is created, so a test that fails part-way still cleans up
		cleanUpAfterTest("delete employee " + employee,
				() -> freshAdminSession().openPim().deleteEmployeeIfPresent(employee.getEmployeeId()));
	}
}
