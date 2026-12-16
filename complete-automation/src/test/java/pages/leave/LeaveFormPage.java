package pages.leave;

import java.util.List;

import org.openqa.selenium.By;

import components.OxdDatePicker;
import components.OxdDropdown;
import data.LeaveRequest;
import utils.WaitUtils;
import utils.XPathUtil;

/** What Apply Leave (for oneself) and Assign Leave (an admin, for an employee) share. */
public abstract class LeaveFormPage extends LeaveBasePage {

	private static final By SUBMIT = By.xpath("//form//button[@type='submit']");
	private static final By COMMENTS = XPathUtil.textareaByLabel("Comments");
	private static final By OVERLAP_TITLE = XPathUtil.heading("Overlapping Leave Request(s) Found");

	private final OxdDropdown leaveType = new OxdDropdown("Leave Type");
	private final OxdDatePicker fromDate = new OxdDatePicker("From Date");
	private final OxdDatePicker toDate = new OxdDatePicker("To Date");

	protected void waitForForm(String url, String title) {
		WaitUtils.waitForUrlToContain(url);
		WaitUtils.waitForVisible(XPathUtil.heading(title));
		WaitUtils.waitForLoadersToDisappear();
	}

	/** Fills in the leave type, dates and comment, and submits. Returns the message shown, success or not. */
	protected String fillAndSubmit(LeaveRequest request) {
		leaveType.select(request.leaveType());
		fromDate.setDate(request.from());
		toDate.setDate(request.to());
		if (request.comment() != null) {
			type(COMMENTS, request.comment());
		}
		click(SUBMIT);
		String message = toast().waitForMessage();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/** Leave types the form offers. For Apply Leave, only types the employee has an entitlement for. */
	public List<String> getLeaveTypes() {
		return leaveType.getOptions();
	}

	/** Whether the form was refused because of the "Overlapping Leave Request(s) Found" list. */
	public boolean isOverlapShown() {
		return isDisplayed(OVERLAP_TITLE);
	}
}
