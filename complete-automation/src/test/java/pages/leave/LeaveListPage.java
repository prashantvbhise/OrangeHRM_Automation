package pages.leave;

import java.time.LocalDate;

import org.openqa.selenium.By;

import base.BasePage;
import components.OxdAutocomplete;
import components.OxdDatePicker;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;

/**
 * Leave > Leave List (/leave/viewLeaveList), where the Leave menu item lands for an Admin.
 * The filter fields are found through their labels, because the inputs have no unique attributes.
 */
public class LeaveListPage extends BasePage {

	private static final By TITLE = By.xpath("//h5[normalize-space()='Leave List']");
	private static final By SEARCH = By.xpath("//button[@type='submit' and normalize-space()='Search']");
	private static final By RESET = By.xpath("//button[@type='reset' and normalize-space()='Reset']");

	private final OxdDatePicker fromDate = new OxdDatePicker("From Date");
	private final OxdDatePicker toDate = new OxdDatePicker("To Date");
	// Multi-select and required: each call adds one status chip
	private final OxdDropdown leaveStatus = new OxdDropdown("Show Leave with Status");
	private final OxdDropdown leaveType = new OxdDropdown("Leave Type");
	private final OxdAutocomplete employeeName = new OxdAutocomplete("Employee Name");
	private final OxdDropdown subUnit = new OxdDropdown("Sub Unit");
	private final OxdTable results = new OxdTable();

	public LeaveListPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/leave/viewLeaveList");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public LeaveListPage setDateRange(LocalDate from, LocalDate to) {
		fromDate.setDate(from);
		toDate.setDate(to);
		return this;
	}

	public String getFromDate() {
		return fromDate.getValue();
	}

	public String getToDate() {
		return toDate.getValue();
	}

	public LeaveListPage addLeaveStatus(String status) {
		leaveStatus.select(status);
		return this;
	}

	public LeaveListPage selectLeaveType(String type) {
		leaveType.select(type);
		return this;
	}

	public String selectFirstEmployeeMatching(String partialName) {
		return employeeName.selectFirstMatch(partialName);
	}

	public LeaveListPage selectSubUnit(String unit) {
		subUnit.select(unit);
		return this;
	}

	public LeaveListPage search() {
		click(SEARCH);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public LeaveListPage reset() {
		click(RESET);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public int getRecordCount() {
		return results.getRecordCount();
	}
}
