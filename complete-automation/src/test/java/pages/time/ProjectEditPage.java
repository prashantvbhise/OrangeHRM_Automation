package pages.time;

import org.openqa.selenium.By;

import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** A project's edit page (/time/saveProject/{id}), with its Activities list. */
public class ProjectEditPage extends TimeBasePage {

	public static final String COL_ACTIVITY_NAME = "Activity Name";

	private static final String DIALOG = "//div[contains(@class,'oxd-dialog-sheet')]";
	private static final By ADD_ACTIVITY = By.xpath("//div[contains(@class,'orangehrm-header-container')][h6[normalize-space()='Activities']]//button[normalize-space()='Add']");
	private static final By ACTIVITY_NAME = By.xpath(DIALOG + XPathUtil.formGroupByLabel("Name") + "//input");
	private static final By ACTIVITY_SAVE = By.xpath(DIALOG + "//button[@type='submit']");

	// The only table on the page
	private final OxdTable activities = new OxdTable();

	public ProjectEditPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/time/saveProject/");
		WaitUtils.waitForVisible(XPathUtil.heading("Edit Project"));
		WaitUtils.waitForVisible(XPathUtil.heading("Activities"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds an activity and returns the confirmation message. */
	public String addActivity(String name) {
		click(ADD_ACTIVITY);
		type(ACTIVITY_NAME, name);
		click(ACTIVITY_SAVE);
		String message = toast().waitForSuccess();
		WaitUtils.waitForInvisible(By.xpath(DIALOG));
		WaitUtils.waitForReload();
		return message;
	}

	public boolean hasActivity(String name) {
		return activities.findRow(COL_ACTIVITY_NAME, name) >= 0;
	}
}
