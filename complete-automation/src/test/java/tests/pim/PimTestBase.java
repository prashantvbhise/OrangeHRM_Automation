package tests.pim;

import java.util.Map;

import api.EmployeeApi;
import api.RecordType;
import api.Records;
import base.BaseTest;
import data.Employee;
import pages.pim.PersonalDetailsPage;
import utils.TestDataUtil;

/**
 * Shared set-up for tests that need employees, and job titles for them. The data is created through the API, which is
 * much faster than the screens, and deleted through the API after the test. Tests about the Add Employee form itself
 * use {@link #addThroughForm}.
 */
public abstract class PimTestBase extends BaseTest {

	/** Adds the employee (and their login, if they have login details), signs in as admin and opens their record. */
	protected PersonalDetailsPage addAsAdmin(Employee employee) {
		int empNumber = addEmployee(employee);
		loginPage().loginAsAdmin();
		return openRecord(empNumber);
	}

	/** Adds another employee when an admin is already signed in, e.g. a supervisor, and opens their record. */
	protected PersonalDetailsPage addAnother(Employee employee) {
		return openRecord(addEmployee(employee));
	}

	/**
	 * Adds the employee, and their login if they have login details, without the browser. Returns their empNumber.
	 * They are deleted after the test.
	 */
	protected int addEmployee(Employee employee) {
		deleteAfterTest(employee);
		return EmployeeApi.create(employee);
	}

	/** Signs in as admin and adds the employee through PIM's Add Employee form, for tests of the form itself. */
	protected PersonalDetailsPage addThroughForm(Employee employee) {
		deleteAfterTest(employee);
		return loginPage().loginAsAdmin().openPim().clickAdd().fill(employee).save();
	}

	/** Adds a job title, deleted after the test, and returns its name. Doesn't use or change the browser. */
	protected String addJobTitle() {
		String jobTitle = TestDataUtil.uniqueName("JobTitle");
		cleanUpAfterTest("delete job title " + jobTitle, () -> Records.deleteNamed(RecordType.JOB_TITLES, jobTitle));
		Records.create(RecordType.JOB_TITLES, Map.of("title", jobTitle, "description", "Created by automated test"));
		return jobTitle;
	}

	/** Opens an employee's record (Personal Details) by their empNumber. */
	protected PersonalDetailsPage openRecord(int empNumber) {
		openAppPage("/pim/viewPersonalDetails/empNumber/" + empNumber);
		return new PersonalDetailsPage().waitUntilLoaded();
	}

	private void deleteAfterTest(Employee employee) {
		// Registered before the employee is created, so a test that fails part-way still cleans up
		cleanUpAfterTest("delete employee " + employee, () -> EmployeeApi.deleteIfPresent(employee.getEmployeeId()));
	}
}
