package pages.leave;

import java.time.LocalDate;

import components.OxdAutocomplete;
import components.OxdDropdown;

/**
 * Leave > Leave List (/leave/viewLeaveList), where the Leave menu item lands for an admin.
 * By default it lists requests that are pending approval, in the current leave period.
 */
public class LeaveListPage extends LeaveRequestListPage {

	private final OxdAutocomplete employeeName = new OxdAutocomplete("Employee Name");
	private final OxdDropdown subUnit = new OxdDropdown("Sub Unit");

	public LeaveListPage waitUntilLoaded() {
		waitForList("/leave/viewLeaveList", "Leave List");
		return this;
	}

	public LeaveListPage setDateRange(LocalDate from, LocalDate to) {
		setDates(from, to);
		return this;
	}

	/** Adds a status to "Show Leave with Status", e.g. LeaveStatus.SCHEDULED. Pending Approval is there by default. */
	public LeaveListPage addLeaveStatus(String status) {
		addStatus(status);
		return this;
	}

	public LeaveListPage selectLeaveType(String type) {
		chooseLeaveType(type);
		return this;
	}

	/** Types part of an employee's name and picks the first suggestion. Returns the suggestion's text. */
	public String selectFirstEmployeeMatching(String partialName) {
		return employeeName.selectFirstMatch(partialName);
	}

	public LeaveListPage selectSubUnit(String unit) {
		subUnit.select(unit);
		return this;
	}

	public LeaveListPage search() {
		clickSearch();
		return this;
	}

	public LeaveListPage reset() {
		clickReset();
		return this;
	}

	/** Shows only the leave of the employee whose name contains {@code uniqueName}, e.g. a unique last name. */
	public LeaveListPage searchForEmployee(String uniqueName) {
		selectFirstEmployeeMatching(uniqueName);
		return search();
	}

	/** Approves the request in a row and returns the confirmation message. */
	public String approve(int row) {
		return clickRowButton(row, "Approve");
	}

	/** Rejects the request in a row and returns the confirmation message. */
	public String reject(int row) {
		return clickRowButton(row, "Reject");
	}
}
