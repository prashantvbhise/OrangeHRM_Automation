package pages.leave;

import org.openqa.selenium.By;

import components.OxdTable;
import utils.WaitUtils;

/** Leave > Entitlements > Employee Entitlements (/leave/viewLeaveEntitlements): one employee's entitlements. */
public class EmployeeEntitlementsPage extends LeaveBasePage {

	public static final String COL_LEAVE_TYPE = "Leave Type";
	public static final String COL_ENTITLEMENT_TYPE = "Entitlement Type";
	public static final String COL_VALID_FROM = "Valid From";
	public static final String COL_VALID_TO = "Valid To";
	public static final String COL_DAYS = "Days";

	private static final By TITLE = By.xpath("//h5[normalize-space()='Leave Entitlements']");
	// "Total 10.00 Day(s)", shown once an employee has been searched for
	private static final By TOTAL = By.xpath("//span[starts-with(normalize-space(),'Total ')]");

	private final OxdTable table = new OxdTable();

	public EmployeeEntitlementsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/leave/viewLeaveEntitlements");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** The total, e.g. "10.00 Day(s)". */
	public String getTotal() {
		return text(TOTAL).replaceFirst("^Total\\s+", "");
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	/** A cell of the entitlement for {@code leaveType}. */
	public String getCellText(String leaveType, String column) {
		int row = table.findRow(COL_LEAVE_TYPE, leaveType);
		if (row < 0) {
			throw new IllegalArgumentException("No entitlement for " + leaveType + " in the list");
		}
		return table.getCellText(row, column);
	}
}
