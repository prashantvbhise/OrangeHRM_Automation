package pages.dashboard;

/** The Quick Launch buttons on the Dashboard, with the part of the URL each one should open. */
public enum QuickLaunch {
	ASSIGN_LEAVE("Assign Leave", "/leave/assignLeave"),
	LEAVE_LIST("Leave List", "/leave/viewLeaveList"),
	TIMESHEETS("Timesheets", "/time/viewEmployeeTimesheet"),
	APPLY_LEAVE("Apply Leave", "/leave/applyLeave"),
	MY_LEAVE("My Leave", "/leave/viewMyLeaveList"),
	MY_TIMESHEET("My Timesheet", "/time/viewMyTimesheet");

	private final String title;
	private final String urlFragment;

	QuickLaunch(String title, String urlFragment) {
		this.title = title;
		this.urlFragment = urlFragment;
	}

	public String title() {
		return title;
	}

	public String urlFragment() {
		return urlFragment;
	}
}
