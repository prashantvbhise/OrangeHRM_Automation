package pages.admin;

import java.util.List;

import org.openqa.selenium.By;

import base.BasePage;
import components.OxdAutocomplete;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Admin > User Management > Users (/admin/viewSystemUsers), where the Admin menu item lands. */
public class SystemUsersPage extends BasePage {

	public static final String COL_USERNAME = "Username";
	public static final String COL_USER_ROLE = "User Role";
	public static final String COL_EMPLOYEE_NAME = "Employee Name";
	public static final String COL_STATUS = "Status";

	private static final By TITLE = By.xpath("//h5[normalize-space()='System Users']");
	private static final By USERNAME = By.xpath(XPathUtil.formGroupByLabel("Username") + "//input");
	private static final By SEARCH = By.xpath("//button[@type='submit' and normalize-space()='Search']");
	private static final By RESET = By.xpath("//button[@type='reset' and normalize-space()='Reset']");

	private final OxdDropdown userRole = new OxdDropdown("User Role");
	private final OxdAutocomplete employeeName = new OxdAutocomplete("Employee Name");
	private final OxdDropdown status = new OxdDropdown("Status");
	private final OxdTable results = new OxdTable();

	public SystemUsersPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/admin/viewSystemUsers");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public SystemUsersPage enterUsername(String username) {
		type(USERNAME, username);
		return this;
	}

	public SystemUsersPage selectUserRole(String role) {
		userRole.select(role);
		return this;
	}

	/** Picks the first employee suggested for {@code partialName}, and returns the full name picked. */
	public String selectFirstEmployeeMatching(String partialName) {
		return employeeName.selectFirstMatch(partialName);
	}

	public SystemUsersPage selectStatus(String value) {
		status.select(value);
		return this;
	}

	public SystemUsersPage search() {
		click(SEARCH);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public SystemUsersPage reset() {
		click(RESET);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public int getRecordCount() {
		return results.getRecordCount();
	}

	public List<String> getColumnValues(String column) {
		return results.getColumnValues(column);
	}

	public JobTitlesPage openJobTitles() {
		topNav().openMenu("Job", "Job Titles");
		return new JobTitlesPage().waitUntilLoaded();
	}

	/** Opens one of the Admin lists of names, such as Employment Status or Skills. */
	public AdminListPage openList(AdminList list) {
		if (list.item() == null) {
			topNav().open(list.menu());
		} else {
			topNav().openMenu(list.menu(), list.item());
		}
		return new AdminListPage(list).waitUntilLoaded();
	}

	public PayGradesPage openPayGrades() {
		topNav().openMenu("Job", "Pay Grades");
		return new PayGradesPage().waitUntilLoaded();
	}

	public LocationsPage openLocations() {
		topNav().openMenu("Organization", "Locations");
		return new LocationsPage().waitUntilLoaded();
	}

	public OrganizationStructurePage openOrganizationStructure() {
		topNav().openMenu("Organization", "Structure");
		return new OrganizationStructurePage().waitUntilLoaded();
	}
}
