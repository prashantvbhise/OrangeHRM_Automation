package pages.time;

import org.openqa.selenium.By;

import components.OxdAutocomplete;
import utils.WaitUtils;
import utils.XPathUtil;

/** Time > Timesheets > Employee Timesheets (/time/viewEmployeeTimesheet), where the Time menu item lands for an admin. */
public class EmployeeTimesheetsPage extends TimeBasePage {

	private static final By VIEW = By.xpath("//button[@type='submit' and normalize-space()='View']");

	private final OxdAutocomplete employeeName = new OxdAutocomplete("Employee Name");

	public EmployeeTimesheetsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/time/viewEmployeeTimesheet");
		WaitUtils.waitForVisible(XPathUtil.heading("Select Employee"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Opens the current week's timesheet of the employee whose name contains {@code uniqueName}. */
	public TimesheetPage viewTimesheetOf(String uniqueName) {
		employeeName.selectFirstMatch(uniqueName);
		click(VIEW);
		WaitUtils.waitForUrlToContain("/time/viewTimesheet/");
		return new TimesheetPage().waitUntilLoaded();
	}
}
