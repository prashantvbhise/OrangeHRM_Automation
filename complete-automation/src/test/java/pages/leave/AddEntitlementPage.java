package pages.leave;

import org.openqa.selenium.By;

import components.OxdAutocomplete;
import components.OxdDropdown;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Leave > Entitlements > Add Entitlements (/leave/addLeaveEntitlement): gives an employee days of
 * a leave type for a leave period (the current one by default).
 */
public class AddEntitlementPage extends LeaveBasePage {

	private static final By TITLE = By.xpath("//p[contains(@class,'orangehrm-main-title') and normalize-space()='Add Leave Entitlement']");
	private static final By ENTITLEMENT = XPathUtil.inputByLabel("Entitlement");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");
	// "Updating Entitlement: Existing Entitlement value 0.00 will be updated to 10.00", shown on every save
	private static final By CONFIRM = By.xpath("//div[contains(@class,'oxd-dialog-sheet')]//button[normalize-space()='Confirm']");

	private final OxdAutocomplete employeeName = new OxdAutocomplete("Employee Name");
	private final OxdDropdown leaveType = new OxdDropdown("Leave Type");

	public AddEntitlementPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/leave/addLeaveEntitlement");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Picks the employee whose name contains {@code uniqueName}, e.g. a unique last name. */
	public AddEntitlementPage selectEmployee(String uniqueName) {
		employeeName.selectFirstMatch(uniqueName);
		return this;
	}

	public AddEntitlementPage selectLeaveType(String type) {
		leaveType.select(type);
		return this;
	}

	/** Picks the first leave type in the list and returns its name. The demo site's types can change. */
	public String selectFirstLeaveType() {
		return leaveType.selectFirstOption();
	}

	public AddEntitlementPage enterEntitlement(String days) {
		type(ENTITLEMENT, days);
		return this;
	}

	/** Saves, confirms the update and returns the employee's entitlements, which OrangeHRM opens next. */
	public EmployeeEntitlementsPage save() {
		click(SAVE);
		// Not click(): the form keeps its loader spinning behind the dialog until it is confirmed
		WaitUtils.waitForClickable(CONFIRM).click();
		return new EmployeeEntitlementsPage().waitUntilLoaded();
	}
}
