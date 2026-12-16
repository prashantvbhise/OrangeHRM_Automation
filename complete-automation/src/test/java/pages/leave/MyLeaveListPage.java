package pages.leave;

/**
 * Leave > My Leave (/leave/viewMyLeaveList): the signed-in employee's own leave requests.
 * By default it lists requests of every status in the current leave period.
 */
public class MyLeaveListPage extends LeaveRequestListPage {

	public MyLeaveListPage waitUntilLoaded() {
		waitForList("/leave/viewMyLeaveList", "My Leave List");
		return this;
	}

	public MyLeaveListPage search() {
		clickSearch();
		return this;
	}

	/** Cancels a request (only pending or scheduled ones can be) and returns the confirmation message. */
	public String cancel(int row) {
		return clickRowButton(row, "Cancel");
	}
}
