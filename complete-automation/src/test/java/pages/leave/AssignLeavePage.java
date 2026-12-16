package pages.leave;

import components.OxdAutocomplete;
import data.LeaveRequest;

/** Leave > Assign Leave (/leave/assignLeave): an admin books leave for an employee, with no approval step. */
public class AssignLeavePage extends LeaveFormPage {

	private final OxdAutocomplete employeeName = new OxdAutocomplete("Employee Name");

	public AssignLeavePage waitUntilLoaded() {
		waitForForm("/leave/assignLeave", "Assign Leave");
		return this;
	}

	/**
	 * Assigns leave to the employee whose name contains {@code uniqueName}, e.g. a unique last name.
	 * Returns the message shown: "Successfully Saved", or the reason it failed, e.g. "Failed to Submit".
	 */
	public String assign(String uniqueName, LeaveRequest request) {
		employeeName.selectFirstMatch(uniqueName);
		return fillAndSubmit(request);
	}
}
