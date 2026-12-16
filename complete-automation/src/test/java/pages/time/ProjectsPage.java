package pages.time;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdAutocomplete;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Time > Project Info > Projects (/time/viewProjects). Adding a project opens its edit page, where
 * activities are added. OrangeHRM will not delete a project once time has been logged against it.
 */
public class ProjectsPage extends TimeBasePage {

	public static final String COL_CUSTOMER_NAME = "Customer Name";
	public static final String COL_PROJECT = "Project";
	public static final String COL_PROJECT_ADMINS = "Project Admins";

	private static final String LIST_URL = "/time/viewProjects";
	private static final By TITLE = By.xpath("//h5[normalize-space()='Projects']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By NAME = XPathUtil.inputByLabel("Name");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public ProjectsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(LIST_URL);
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a project for a customer (picked by a unique part of its name) and returns its edit page. */
	public ProjectEditPage addProject(String name, String customerName) {
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading("Add Project"));
		type(NAME, name);
		new OxdAutocomplete("Customer Name").selectFirstMatch(customerName);
		click(SAVE);
		toast().waitForSuccess();
		return new ProjectEditPage().waitUntilLoaded();
	}

	public boolean isListed(String project) {
		return table.findRow(COL_PROJECT, project) >= 0;
	}

	/** A cell of the project called {@code project}. */
	public String getCellText(String project, String column) {
		return table.getCellText(rowOf(project), column);
	}

	/** Deletes a project and returns the confirmation message, e.g. "Successfully Deleted". */
	public String deleteProject(String project) {
		table.clickRowAction(rowOf(project), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}

	/** For clean-up, where the test may have deleted the project already. */
	public void deleteProjectIfPresent(String project) {
		if (isListed(project)) {
			deleteProject(project);
		}
	}

	private int rowOf(String project) {
		int row = table.findRow(COL_PROJECT, project);
		if (row < 0) {
			throw new IllegalArgumentException("Project '" + project + "' is not in the list");
		}
		return row;
	}
}
