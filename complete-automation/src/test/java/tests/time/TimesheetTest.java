package tests.time;

import static org.testng.Assert.assertEquals;

import java.time.DayOfWeek;

import org.testng.annotations.Test;

import data.Employee;
import data.TestDataFactory;
import pages.time.TimesheetEditPage;
import pages.time.TimesheetPage;
import tests.pim.PimTestBase;

/**
 * End-to-end: a new employee fills in and submits this week's timesheet, then an admin approves or rejects it.
 * Time is logged against one of the demo site's own projects: OrangeHRM will not delete a project once
 * time has been logged against it, so a project made by the test could never be cleaned up.
 */
public class TimesheetTest extends PimTestBase {

	private static final String DEMO_PROJECT = "ACME Ltd";

	/** What the employee entered, as the timesheet shows it. */
	private record LoggedTime(String project, String activity) {
	}

	@Test(groups = { "regression", "time", "e2e" }, description = "An employee submits a timesheet and an admin approves it")
	public void timesheetIsSubmittedAndApproved() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);
		LoggedTime logged = submitTimesheetAs(employee);

		TimesheetPage timesheet = freshAdminSession().openTime().openEmployeeTimesheets().viewTimesheetOf(employee.getLastName());
		assertEquals(timesheet.getStatus(), TimesheetPage.STATUS_SUBMITTED);
		assertEquals(timesheet.getProject(0), logged.project());
		assertEquals(timesheet.getRowTotal(0), "12:30");

		assertEquals(timesheet.approve("Looks good").getStatus(), TimesheetPage.STATUS_APPROVED);
	}

	@Test(groups = { "regression", "time", "e2e" }, description = "An admin rejects a submitted timesheet")
	public void timesheetIsRejected() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);
		submitTimesheetAs(employee);

		TimesheetPage timesheet = freshAdminSession().openTime().openEmployeeTimesheets().viewTimesheetOf(employee.getLastName());
		assertEquals(timesheet.reject("Please split the hours by activity").getStatus(), TimesheetPage.STATUS_REJECTED);
	}

	/** Signs in as the employee, logs 8 hours on Monday and 4.5 on Tuesday of this week, and submits. */
	private LoggedTime submitTimesheetAs(Employee employee) {
		TimesheetPage timesheet = switchUser(employee.getUsername(), employee.getPassword()).openTime().openMyTimesheet();
		assertEquals(timesheet.getStatus(), TimesheetPage.STATUS_NOT_SUBMITTED, "A new employee's timesheet");

		TimesheetEditPage edit = timesheet.edit();
		String project = edit.selectProject(0, DEMO_PROJECT);
		String activity = edit.selectFirstActivity(0);
		timesheet = edit.enterHours(0, DayOfWeek.MONDAY, "8").enterHours(0, DayOfWeek.TUESDAY, "4.5").save();

		assertEquals(timesheet.getRowCount(), 1);
		assertEquals(timesheet.getProject(0), project);
		assertEquals(timesheet.getActivity(0), activity);
		assertEquals(timesheet.getHours(0, DayOfWeek.MONDAY), "08:00");
		assertEquals(timesheet.getHours(0, DayOfWeek.TUESDAY), "04:30");
		assertEquals(timesheet.getRowTotal(0), "12:30");

		assertEquals(timesheet.submit().getStatus(), TimesheetPage.STATUS_SUBMITTED);
		return new LoggedTime(project, activity);
	}
}
