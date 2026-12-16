package pages.leave;

import java.time.LocalDate;

import org.openqa.selenium.By;

import components.OxdDatePicker;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * What Leave List (an admin's view of everyone's leave) and My Leave List (an employee's own leave) share:
 * the date and status filters, and the table of leave requests. Row numbers start at 0.
 */
public abstract class LeaveRequestListPage extends LeaveBasePage {

	public static final String COL_DATE = "Date";
	public static final String COL_EMPLOYEE_NAME = "Employee Name";
	public static final String COL_LEAVE_TYPE = "Leave Type";
	public static final String COL_LEAVE_BALANCE = "Leave Balance (Days)";
	public static final String COL_NUMBER_OF_DAYS = "Number of Days";
	public static final String COL_STATUS = "Status";
	public static final String COL_COMMENTS = "Comments";

	private static final By SEARCH = By.xpath("//button[@type='submit' and normalize-space()='Search']");
	private static final By RESET = By.xpath("//button[@type='reset' and normalize-space()='Reset']");

	private final OxdDatePicker fromDate = new OxdDatePicker("From Date");
	private final OxdDatePicker toDate = new OxdDatePicker("To Date");
	// Multi-select: each call adds one status chip
	private final OxdDropdown leaveStatus = new OxdDropdown("Show Leave with Status");
	private final OxdDropdown leaveType = new OxdDropdown("Leave Type");
	protected final OxdTable results = new OxdTable();

	protected void waitForList(String url, String title) {
		WaitUtils.waitForUrlToContain(url);
		WaitUtils.waitForVisible(By.xpath("//h5[normalize-space()=" + XPathUtil.literal(title) + "]"));
		WaitUtils.waitForLoadersToDisappear();
	}

	protected void setDates(LocalDate from, LocalDate to) {
		fromDate.setDate(from);
		toDate.setDate(to);
	}

	public String getFromDate() {
		return fromDate.getValue();
	}

	public String getToDate() {
		return toDate.getValue();
	}

	protected void addStatus(String status) {
		leaveStatus.select(status);
	}

	protected void chooseLeaveType(String type) {
		leaveType.select(type);
	}

	protected void clickSearch() {
		click(SEARCH);
		WaitUtils.waitForReload();
	}

	protected void clickReset() {
		click(RESET);
		WaitUtils.waitForLoadersToDisappear();
	}

	public int getRecordCount() {
		return results.getRecordCount();
	}

	public String getCellText(int row, String column) {
		return results.getCellText(row, column);
	}

	/** The row's status without the day count, e.g. "Pending Approval" for "Pending Approval (1.00)". */
	public String getStatus(int row) {
		return getCellText(row, COL_STATUS).replaceAll("\\s*\\([\\d.]+\\)$", "");
	}

	/** Clicks a row's button, such as "Approve", and returns the confirmation message. */
	protected String clickRowButton(int row, String button) {
		results.clickRowButton(row, button);
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}
}
