package pages.performance;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdAutocomplete;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Performance > Configure > Trackers (/performance/viewPerformanceTracker), with its add form. */
public class TrackersPage extends PerformanceBasePage {

	public static final String COL_EMPLOYEE = "Employee";
	public static final String COL_TRACKER = "Tracker";

	private static final String LIST_URL = "/performance/viewPerformanceTracker";
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public TrackersPage waitUntilLoaded() {
		waitForList(LIST_URL, "Performance Trackers");
		return this;
	}

	/**
	 * Adds a tracker for the employee whose name contains {@code employeeName}, reviewed by the one whose name
	 * contains {@code reviewerName}. Returns the message; ends back on the list.
	 */
	public String add(String tracker, String employeeName, String reviewerName) {
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading("Add Performance Tracker"));
		type(XPathUtil.inputByLabel("Tracker Name"), tracker);
		new OxdAutocomplete("Employee Name").selectFirstMatch(employeeName);
		new OxdAutocomplete("Reviewers").selectFirstMatch(reviewerName);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	public boolean isListed(String tracker) {
		return table.findRow(COL_TRACKER, tracker) >= 0;
	}

	public String getCellText(String tracker, String column) {
		return table.getCellText(rowOf(tracker), column);
	}

	public String delete(String tracker) {
		table.clickRowAction(rowOf(tracker), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}

	/** For clean-up, where the test may have deleted the tracker already. */
	public void deleteIfPresent(String tracker) {
		if (isListed(tracker)) {
			delete(tracker);
		}
	}

	private int rowOf(String tracker) {
		int row = table.findRow(COL_TRACKER, tracker);
		if (row < 0) {
			throw new IllegalArgumentException("Tracker '" + tracker + "' is not in the list");
		}
		return row;
	}
}
