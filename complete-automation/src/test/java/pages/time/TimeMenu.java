package pages.time;

import base.UiActions;
import components.TopNavTabs;

/**
 * The Time module's top menu: Timesheets, Attendance, Reports and Project Info.
 * An ESS user sees only their own timesheet and attendance entries.
 */
public class TimeMenu extends UiActions {

	private final TopNavTabs tabs = new TopNavTabs();

	public TimesheetPage openMyTimesheet() {
		tabs.openMenu("Timesheets", "My Timesheets");
		return new TimesheetPage().waitUntilLoaded();
	}

	public EmployeeTimesheetsPage openEmployeeTimesheets() {
		tabs.openMenu("Timesheets", "Employee Timesheets");
		return new EmployeeTimesheetsPage().waitUntilLoaded();
	}

	public PunchInOutPage openPunchInOut() {
		tabs.openMenu("Attendance", "Punch In/Out");
		return new PunchInOutPage().waitUntilLoaded();
	}

	public MyAttendanceRecordsPage openMyAttendanceRecords() {
		tabs.openMenu("Attendance", "My Records");
		return new MyAttendanceRecordsPage().waitUntilLoaded();
	}

	public CustomersPage openCustomers() {
		tabs.openMenu("Project Info", "Customers");
		return new CustomersPage().waitUntilLoaded();
	}

	public ProjectsPage openProjects() {
		tabs.openMenu("Project Info", "Projects");
		return new ProjectsPage().waitUntilLoaded();
	}
}
