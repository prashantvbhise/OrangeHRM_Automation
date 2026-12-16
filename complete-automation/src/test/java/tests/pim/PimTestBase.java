package tests.pim;

import base.BaseTest;
import components.SideMenu;
import data.Employee;
import pages.admin.JobTitlesPage;
import pages.pim.PersonalDetailsPage;
import utils.TestDataUtil;

/** Shared set-up for tests that need employees, and job titles for them, which are deleted again after the test. */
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

	/** Adds a job title, deleted after the test, and returns its name. Needs an admin signed in; ends on Job Titles. */
	protected String addJobTitle() {
		String jobTitle = TestDataUtil.uniqueName("JobTitle");
		cleanUpAfterTest("delete job title " + jobTitle, () -> {
			JobTitlesPage jobTitles = freshAdminSession().openAdmin().openJobTitles();
			if (jobTitles.isListed(jobTitle)) {
				jobTitles.deleteJobTitle(jobTitle);
			}
		});
		new SideMenu().openAdmin().openJobTitles().addJobTitle(jobTitle, "Created by automated test");
		return jobTitle;
	}

	private void deleteAfterTest(Employee employee) {
		// Registered before the employee is created, so a test that fails part-way still cleans up
		cleanUpAfterTest("delete employee " + employee,
				() -> freshAdminSession().openPim().deleteEmployeeIfPresent(employee.getEmployeeId()));
	}
}
