package pages.admin;

import org.openqa.selenium.By;

import base.BasePage;
import components.ConfirmDialog;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Admin > Job > Job Titles: the list (/admin/viewJobTitleList) and its add form (/admin/saveJobTitle). */
public class JobTitlesPage extends BasePage {

	public static final String COL_JOB_TITLE = "Job Titles";

	private static final String LIST_URL = "/admin/viewJobTitleList";
	private static final By LIST_TITLE = By.xpath("//h6[normalize-space()='Job Titles']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By JOB_TITLE = By.xpath(XPathUtil.formGroupByLabel("Job Title") + "//input");
	private static final By DESCRIPTION = By.xpath(XPathUtil.formGroupByLabel("Job Description") + "//textarea");
	private static final By SAVE = By.xpath("//button[@type='submit' and normalize-space()='Save']");

	private final OxdTable table = new OxdTable();

	public JobTitlesPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(LIST_URL);
		WaitUtils.waitForVisible(LIST_TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a job title and returns the confirmation message, e.g. "Successfully Saved". */
	public String addJobTitle(String title, String description) {
		click(ADD);
		WaitUtils.waitForUrlToContain("/admin/saveJobTitle");
		type(JOB_TITLE, title);
		type(DESCRIPTION, description);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	public boolean isListed(String title) {
		return table.findRow(COL_JOB_TITLE, title) >= 0;
	}

	/** Deletes a job title and returns the confirmation message, e.g. "Successfully Deleted". */
	public String deleteJobTitle(String title) {
		int row = table.findRow(COL_JOB_TITLE, title);
		if (row < 0) {
			throw new IllegalArgumentException("Job title '" + title + "' is not in the list");
		}
		table.clickRowAction(row, OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}
}
