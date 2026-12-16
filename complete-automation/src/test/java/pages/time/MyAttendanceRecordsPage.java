package pages.time;

import org.openqa.selenium.By;

import components.OxdTable;
import utils.WaitUtils;

/** Time > Attendance > My Records (/attendance/viewMyAttendanceRecord): the employee's punches on a date (today by default). */
public class MyAttendanceRecordsPage extends TimeBasePage {

	public static final String COL_PUNCH_IN = "Punch In";
	public static final String COL_PUNCH_IN_NOTE = "Punch In Note";
	public static final String COL_PUNCH_OUT = "Punch Out";
	public static final String COL_PUNCH_OUT_NOTE = "Punch Out Note";
	public static final String COL_DURATION = "Duration (Hours)";

	private static final By TITLE = By.xpath("//h5[normalize-space()='My Attendance Records']");
	private static final By VIEW = By.xpath("//button[@type='submit' and normalize-space()='View']");

	private final OxdTable records = new OxdTable();

	public MyAttendanceRecordsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/attendance/viewMyAttendanceRecord");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Shows the records for the date in the filter (today unless changed). */
	public MyAttendanceRecordsPage view() {
		click(VIEW);
		WaitUtils.waitForReload();
		return this;
	}

	public int getRecordCount() {
		return records.getRecordCount();
	}

	public String getCellText(int row, String column) {
		return records.getCellText(row, column);
	}
}
