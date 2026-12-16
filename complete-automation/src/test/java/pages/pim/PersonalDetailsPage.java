package pages.pim;

import java.time.LocalDate;

import org.openqa.selenium.By;

import base.BasePage;
import components.OxdDatePicker;
import components.OxdDropdown;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * An employee's Personal Details (/pim/viewPersonalDetails/empNumber/N), the first tab of their record.
 * The page has several forms (personal details, custom fields, attachments); this covers the first.
 */
public class PersonalDetailsPage extends BasePage {

	private static final By TITLE = By.xpath("//h6[normalize-space()='Personal Details']");
	private static final By FIRST_NAME = By.name("firstName");
	private static final By MIDDLE_NAME = By.name("middleName");
	private static final By LAST_NAME = By.name("lastName");
	private static final By EMPLOYEE_ID = By.xpath(XPathUtil.formGroupByLabel("Employee Id") + "//input");
	private static final By SAVE_PERSONAL_DETAILS = By.xpath("(//form)[1]//button[@type='submit']");

	private final OxdDropdown nationality = new OxdDropdown("Nationality");
	private final OxdDropdown maritalStatus = new OxdDropdown("Marital Status");
	private final OxdDatePicker dateOfBirth = new OxdDatePicker("Date of Birth");

	/** Waits until the employee's data has been loaded into the form, not just until the form is shown. */
	public PersonalDetailsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/pim/viewPersonalDetails");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.getWait().until(d -> !value(FIRST_NAME).isEmpty());
		return this;
	}

	/** The employee's internal number, from the URL. */
	public String getEmpNumber() {
		String url = getCurrentUrl();
		return url.substring(url.lastIndexOf('/') + 1);
	}

	public String getFirstName() {
		return value(FIRST_NAME);
	}

	public String getMiddleName() {
		return value(MIDDLE_NAME);
	}

	public String getLastName() {
		return value(LAST_NAME);
	}

	public String getEmployeeId() {
		return value(EMPLOYEE_ID);
	}

	public String getNationality() {
		return nationality.getSelected();
	}

	public String getMaritalStatus() {
		return maritalStatus.getSelected();
	}

	public String getDateOfBirth() {
		return dateOfBirth.getValue();
	}

	/** "Male", "Female" or "" if neither is chosen. */
	public String getGender() {
		for (String gender : new String[] { "Male", "Female" }) {
			if (driver().findElement(genderInput(gender)).isSelected()) {
				return gender;
			}
		}
		return "";
	}

	public PersonalDetailsPage enterFirstName(String firstName) {
		type(FIRST_NAME, firstName);
		return this;
	}

	public PersonalDetailsPage enterLastName(String lastName) {
		type(LAST_NAME, lastName);
		return this;
	}

	public PersonalDetailsPage selectNationality(String value) {
		nationality.select(value);
		return this;
	}

	public PersonalDetailsPage selectMaritalStatus(String value) {
		maritalStatus.select(value);
		return this;
	}

	public PersonalDetailsPage setDateOfBirth(LocalDate date) {
		dateOfBirth.setDate(date);
		return this;
	}

	public PersonalDetailsPage selectGender(String gender) {
		click(By.xpath("//label[normalize-space()=" + XPathUtil.literal(gender) + "]"));
		return this;
	}

	/** Saves the Personal Details form and returns the confirmation message, e.g. "Successfully Updated". */
	public String savePersonalDetails() {
		click(SAVE_PERSONAL_DETAILS);
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/** Reloads the page, to check that saved values come back from the server. */
	public PersonalDetailsPage reload() {
		driver().navigate().refresh();
		return waitUntilLoaded();
	}

	private String value(By locator) {
		return WaitUtils.waitForVisible(locator).getDomProperty("value");
	}

	private static By genderInput(String gender) {
		return By.xpath("//label[normalize-space()=" + XPathUtil.literal(gender) + "]//input[@type='radio']");
	}
}
