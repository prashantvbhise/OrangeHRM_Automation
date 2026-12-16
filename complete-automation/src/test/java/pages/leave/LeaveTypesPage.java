package pages.leave;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Leave > Configure > Leave Types: the list (/leave/leaveTypeList) and its add form (/leave/defineLeaveType). */
public class LeaveTypesPage extends LeaveBasePage {

	public static final String COL_NAME = "Name";

	private static final String LIST_URL = "/leave/leaveTypeList";
	private static final By LIST_TITLE = XPathUtil.heading("Leave Types");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By FORM_TITLE = XPathUtil.heading("Add Leave Type");
	private static final By NAME = XPathUtil.inputByLabel("Name");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public LeaveTypesPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(LIST_URL);
		WaitUtils.waitForVisible(LIST_TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a leave type and returns the confirmation message, e.g. "Successfully Saved". */
	public String addLeaveType(String name) {
		click(ADD);
		WaitUtils.waitForVisible(FORM_TITLE);
		type(NAME, name);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	public boolean isListed(String name) {
		return table.findRow(COL_NAME, name) >= 0;
	}

	/** Deletes a leave type and returns the confirmation message, e.g. "Successfully Deleted". */
	public String deleteLeaveType(String name) {
		int row = table.findRow(COL_NAME, name);
		if (row < 0) {
			throw new IllegalArgumentException("Leave type '" + name + "' is not in the list");
		}
		table.clickRowAction(row, OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/** For clean-up, where the test may have deleted the leave type already. */
	public void deleteLeaveTypeIfPresent(String name) {
		if (isListed(name)) {
			deleteLeaveType(name);
		}
	}
}
