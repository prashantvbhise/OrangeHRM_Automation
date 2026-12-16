package pages.pim;

import java.util.List;

import org.openqa.selenium.By;

import base.BasePage;
import components.ConfirmDialog;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** PIM > Employee List (/pim/viewEmployeeList), where the PIM menu item lands. */
public class EmployeeListPage extends BasePage {

	public static final String COL_ID = "Id";
	public static final String COL_FIRST_MIDDLE_NAME = "First (& Middle) Name";
	public static final String COL_LAST_NAME = "Last Name";
	public static final String COL_JOB_TITLE = "Job Title";
	public static final String COL_EMPLOYMENT_STATUS = "Employment Status";

	public static final String INCLUDE_CURRENT_ONLY = "Current Employees Only";
	public static final String INCLUDE_CURRENT_AND_PAST = "Current and Past Employees";
	public static final String INCLUDE_PAST_ONLY = "Past Employees Only";

	private static final String URL = "/pim/viewEmployeeList";
	private static final By TITLE = By.xpath("//h5[normalize-space()='Employee Information']");
	// Free-text search: the list matches what is typed, so no suggestion has to be picked
	private static final By EMPLOYEE_NAME = By.xpath(XPathUtil.formGroupByLabel("Employee Name") + "//input");
	private static final By EMPLOYEE_ID = By.xpath(XPathUtil.formGroupByLabel("Employee Id") + "//input");
	private static final By SEARCH = By.xpath("//button[@type='submit' and normalize-space()='Search']");
	private static final By RESET = By.xpath("//button[@type='reset' and normalize-space()='Reset']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");

	private final OxdDropdown employmentStatus = new OxdDropdown("Employment Status");
	private final OxdDropdown include = new OxdDropdown("Include");
	private final OxdTable results = new OxdTable();

	public EmployeeListPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(URL);
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public AddEmployeePage clickAdd() {
		click(ADD);
		return new AddEmployeePage().waitUntilLoaded();
	}

	public EmployeeListPage enterEmployeeName(String name) {
		type(EMPLOYEE_NAME, name);
		return this;
	}

	public EmployeeListPage enterEmployeeId(String id) {
		type(EMPLOYEE_ID, id);
		return this;
	}

	public EmployeeListPage selectEmploymentStatus(String status) {
		employmentStatus.select(status);
		return this;
	}

	/** One of the INCLUDE_ constants: whether to list current employees, past ones, or both. */
	public EmployeeListPage selectInclude(String option) {
		include.select(option);
		return this;
	}

	public EmployeeListPage search() {
		click(SEARCH);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public EmployeeListPage reset() {
		click(RESET);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public EmployeeListPage searchById(String id) {
		return enterEmployeeId(id).search();
	}

	public int getRecordCount() {
		return results.getRecordCount();
	}

	public List<String> getColumnValues(String column) {
		return results.getColumnValues(column);
	}

	public String getCellText(int row, String column) {
		return results.getCellText(row, column);
	}

	/** Searches by employee ID and opens that employee's Personal Details. */
	public PersonalDetailsPage openEmployee(String id) {
		searchById(id);
		results.clickRow(rowOf(id));
		return new PersonalDetailsPage().waitUntilLoaded();
	}

	/** Searches by employee ID, deletes that employee and returns the confirmation message. */
	public String deleteEmployee(String id) {
		searchById(id);
		results.clickRowAction(rowOf(id), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/**
	 * Deletes the employee if they exist, including past (terminated) employees, which the list hides
	 * by default. For clean-up, where the test may have deleted them already.
	 */
	public void deleteEmployeeIfPresent(String id) {
		selectInclude(INCLUDE_CURRENT_AND_PAST);
		searchById(id);
		if (results.findRow(COL_ID, id) >= 0) {
			deleteEmployee(id);
		}
	}

	public PimReportsPage openReports() {
		topNav().open("Reports");
		return new PimReportsPage().waitUntilLoaded();
	}

	private int rowOf(String id) {
		int row = results.findRow(COL_ID, id);
		if (row < 0) {
			throw new IllegalArgumentException("No employee with ID " + id + " in the results");
		}
		return row;
	}
}
