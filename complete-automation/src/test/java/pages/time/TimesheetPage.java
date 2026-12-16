package pages.time;

import java.time.DayOfWeek;

import org.openqa.selenium.By;

import utils.WaitUtils;
import utils.XPathUtil;

/**
 * A week's timesheet, read-only: the employee's own (Timesheets > My Timesheets) or, for an admin or
 * supervisor, someone else's (opened from Employee Timesheets), where it can be approved or rejected.
 * Rows of time start at 0; the Total row is not counted. Hours read as "08:00".
 */
public class TimesheetPage extends TimeBasePage {

	public static final String STATUS_NOT_SUBMITTED = "Not Submitted";
	public static final String STATUS_SUBMITTED = "Submitted";
	public static final String STATUS_APPROVED = "Approved";
	public static final String STATUS_REJECTED = "Rejected";

	private static final String TABLE = "//table[contains(@class,'orangehrm-timesheet-table')]";
	private static final By HEADERS = By.xpath(TABLE + "//th");
	// Rows of time, not the Total row (--total)
	private static final String ROWS = TABLE + "//tr[contains(@class,'orangehrm-timesheet-table-body-row') and not(contains(@class,'--total'))]";
	private static final By STATUS = By.xpath("//p[starts-with(normalize-space(),'Status:')]");
	private static final By EDIT = By.xpath("//button[normalize-space()='Edit']");
	private static final By SUBMIT = By.xpath("//button[normalize-space()='Submit']");
	private static final By COMMENT = XPathUtil.textareaByLabel("Comment");
	private static final By APPROVE = By.xpath("//button[normalize-space()='Approve']");
	private static final By REJECT = By.xpath("//button[normalize-space()='Reject']");

	/** Waits for the timesheet and its status line, which is shown once its data has loaded. */
	public TimesheetPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/time/view");
		WaitUtils.waitForVisible(STATUS);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** The status, e.g. STATUS_SUBMITTED. */
	public String getStatus() {
		return text(STATUS).replaceFirst("^Status:\\s*", "");
	}

	/** Rows of time on the timesheet ("No Records Found" counts as none). */
	public int getRowCount() {
		WaitUtils.waitForLoadersToDisappear();
		return driver().findElements(By.xpath(ROWS + "[td[3]]")).size();
	}

	/** The row's project, shown as "Customer - Project". */
	public String getProject(int row) {
		return cell(row, 1);
	}

	public String getActivity(int row) {
		return cell(row, 2);
	}

	/** Hours on a day of the week, e.g. "08:00". */
	public String getHours(int row, DayOfWeek day) {
		return cell(row, timesheetColumn(HEADERS, dayName(day)));
	}

	/** The row's total for the week, e.g. "12:30". */
	public String getRowTotal(int row) {
		return cell(row, timesheetColumn(HEADERS, "Total"));
	}

	public TimesheetEditPage edit() {
		click(EDIT);
		return new TimesheetEditPage().waitUntilLoaded();
	}

	public TimesheetPage submit() {
		click(SUBMIT);
		return waitForStatus(STATUS_SUBMITTED);
	}

	/** Approves a submitted timesheet, as an admin or supervisor. */
	public TimesheetPage approve(String comment) {
		type(COMMENT, comment);
		click(APPROVE);
		return waitForStatus(STATUS_APPROVED);
	}

	/** Rejects a submitted timesheet, as an admin or supervisor. */
	public TimesheetPage reject(String comment) {
		type(COMMENT, comment);
		click(REJECT);
		return waitForStatus(STATUS_REJECTED);
	}

	// Submitting, approving and rejecting show no message: the status line changes instead
	private TimesheetPage waitForStatus(String status) {
		WaitUtils.getWait().until(d -> status.equals(getStatus()));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	private String cell(int row, int column) {
		return text(By.xpath("(" + ROWS + ")[" + (row + 1) + "]/td[" + column + "]"));
	}
}
