package pages.pim;

import java.time.LocalDate;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

import components.OxdDatePicker;
import components.OxdDropdown;
import utils.WaitUtils;

/** An employee's Job tab (/pim/viewJobDetails/empNumber/N), including termination. */
public class JobDetailsPage extends EmployeeRecordPage {

	public static final String JOB_TITLE = "Job Title";
	public static final String JOB_CATEGORY = "Job Category";
	public static final String SUB_UNIT = "Sub Unit";
	public static final String LOCATION = "Location";
	public static final String EMPLOYMENT_STATUS = "Employment Status";

	private static final String TITLE = "Job Details";
	private static final By TERMINATE = By.xpath("//button[normalize-space()='Terminate Employment']");
	private static final By ACTIVATE = By.xpath("//button[normalize-space()='Activate Employment']");
	// The heading really is spelled "Activiation" on the site
	private static final By EMPLOYMENT_ACTION = By.xpath("(//h6[starts-with(normalize-space(),'Employee Termination')]/following::button)[1]");
	private static final By DIALOG = By.cssSelector("div.oxd-dialog-sheet");
	private static final By DIALOG_SAVE = By.cssSelector("div.oxd-dialog-sheet button[type='submit']");

	public JobDetailsPage waitUntilLoaded() {
		waitForTab("/pim/viewJobDetails", TITLE);
		return this;
	}

	public JobDetailsPage setJoinedDate(LocalDate date) {
		new OxdDatePicker("Joined Date").setDate(date);
		return this;
	}

	public String getJoinedDate() {
		return new OxdDatePicker("Joined Date").getValue();
	}

	public JobDetailsPage select(String field, String value) {
		new OxdDropdown(field).select(value);
		return this;
	}

	/**
	 * Picks the first real option of a drop-down, such as JOB_TITLE, and returns it.
	 * The demo site's lists change, so tests use whatever is there instead of a fixed value.
	 */
	public String selectFirstOption(String field) {
		return new OxdDropdown(field).selectFirstOption();
	}

	/** The real options of a drop-down, such as LOCATION, without the "-- Select --" placeholder. */
	public List<String> getOptions(String field) {
		return new OxdDropdown(field).getOptions().stream().filter(o -> !o.equals("-- Select --")).toList();
	}

	public String getSelected(String field) {
		return new OxdDropdown(field).getSelected();
	}

	/** Saves the Job Details form and returns the message, e.g. "Successfully Updated". */
	public String save() {
		return saveForm(TITLE);
	}

	/** Terminates employment on {@code date} with the first reason listed, and returns the message. */
	public String terminate(LocalDate date) {
		click(TERMINATE);
		WaitUtils.waitForVisible(DIALOG);
		new OxdDatePicker("Termination Date").setDate(date);
		new OxdDropdown("Termination Reason").selectFirstOption();
		click(DIALOG_SAVE);
		String message = toast().waitForSuccess();
		WaitUtils.waitForInvisible(DIALOG);
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/**
	 * The button in the termination section: "Terminate Employment" for a current employee,
	 * "Activate Employment" once terminated. Allows the page time to redraw after a termination.
	 */
	public String getEmploymentActionButton() {
		try {
			WaitUtils.waitForVisible(ACTIVATE);
		} catch (TimeoutException e) {
			// Not terminated, or the button reads differently: return whatever it says
		}
		return text(EMPLOYMENT_ACTION);
	}

	public JobDetailsPage reload() {
		driver().navigate().refresh();
		return waitUntilLoaded();
	}
}
