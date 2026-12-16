package pages.pim;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import base.BasePage;
import data.Employee;
import utils.WaitUtils;
import utils.XPathUtil;

/** PIM > Add Employee (/pim/addEmployee). */
public class AddEmployeePage extends BasePage {

	private static final By TITLE = By.xpath("//h6[normalize-space()='Add Employee']");
	// The three name inputs share one label ("Employee Full Name"), so use their name attributes
	private static final By FIRST_NAME = By.name("firstName");
	private static final By MIDDLE_NAME = By.name("middleName");
	private static final By LAST_NAME = By.name("lastName");
	private static final By EMPLOYEE_ID = By.xpath(XPathUtil.formGroupByLabel("Employee Id") + "//input");
	private static final By LOGIN_TOGGLE_INPUT = By.xpath("//p[normalize-space()='Create Login Details']/following::input[@type='checkbox'][1]");
	private static final By LOGIN_TOGGLE = By.xpath("//p[normalize-space()='Create Login Details']/following::span[contains(@class,'oxd-switch-input')][1]");
	private static final By USERNAME = By.xpath(XPathUtil.formGroupByLabel("Username") + "//input");
	private static final By PASSWORD = By.xpath(XPathUtil.formGroupByLabel("Password") + "//input");
	private static final By CONFIRM_PASSWORD = By.xpath(XPathUtil.formGroupByLabel("Confirm Password") + "//input");
	private static final By SAVE = By.xpath("//button[@type='submit' and normalize-space()='Save']");

	public AddEmployeePage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/pim/addEmployee");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Fills in the form from {@code employee}, including login details if it has them. Does not save. */
	public AddEmployeePage fill(Employee employee) {
		type(FIRST_NAME, employee.getFirstName());
		type(MIDDLE_NAME, employee.getMiddleName());
		type(LAST_NAME, employee.getLastName());
		// The form suggests the next free ID; replace it with ours so the test can find this employee
		type(EMPLOYEE_ID, employee.getEmployeeId());
		if (employee.hasLoginDetails()) {
			turnOnLoginDetails();
			type(USERNAME, employee.getUsername());
			click(By.xpath("//label[normalize-space()=" + XPathUtil.literal(employee.isLoginEnabled() ? "Enabled" : "Disabled") + "]"));
			type(PASSWORD, employee.getPassword());
			type(CONFIRM_PASSWORD, employee.getPassword());
		}
		return this;
	}

	/**
	 * Saves and returns the new employee's Personal Details. Waits for that page, not the success message:
	 * on the slow demo site the message can come and go unseen, although the employee was saved.
	 */
	public PersonalDetailsPage save() {
		click(SAVE);
		WaitUtils.waitForUrlToContain("/pim/viewPersonalDetails");
		return new PersonalDetailsPage().waitUntilLoaded();
	}

	/** Saves when the form is expected to be rejected, and returns the messages under the fields. */
	public List<String> saveExpectingErrors() {
		click(SAVE);
		WaitUtils.waitForVisible(By.cssSelector("span.oxd-input-field-error-message"));
		return getFieldErrors();
	}

	/** The message under a field, e.g. getFieldError("Employee Id") is "Employee Id already exists". */
	public String getFieldError(String label) {
		return text(By.xpath(XPathUtil.formGroupByLabel(label) + "//span[contains(@class,'oxd-input-field-error-message')]"));
	}

	private void turnOnLoginDetails() {
		WebElement checkbox = driver().findElement(LOGIN_TOGGLE_INPUT);
		if (!checkbox.isSelected()) {
			click(LOGIN_TOGGLE);
		}
		WaitUtils.waitForVisible(USERNAME);
	}
}
