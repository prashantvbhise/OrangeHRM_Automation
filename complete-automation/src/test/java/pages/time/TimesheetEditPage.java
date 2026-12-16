package pages.time;

import java.time.DayOfWeek;

import org.openqa.selenium.By;

import components.OxdAutocomplete;
import components.OxdDropdown;
import utils.WaitUtils;
import utils.XPathUtil;

/** Editing a week's timesheet (/time/editTimesheet/{id}): rows of project, activity and hours per day. Rows start at 0. */
public class TimesheetEditPage extends TimeBasePage {

	private static final String TABLE = "//table[contains(@class,'orangehrm-timesheet-table')]";
	private static final By HEADERS = By.xpath(TABLE + "//th");
	private static final String ROWS = TABLE + "//tbody/tr";
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	public TimesheetEditPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/time/editTimesheet");
		WaitUtils.waitForVisible(XPathUtil.heading("Edit Timesheet"));
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.waitForVisible(By.xpath(ROWS));
		return this;
	}

	/** Types part of a project's name and picks the first suggestion, e.g. "ACME Ltd - ACME Ltd". Returns it. */
	public String selectProject(int row, String partialName) {
		return OxdAutocomplete.inside(cellXpath(row, 1), "Project in row " + row).selectFirstMatch(partialName);
	}

	/** Picks the row's first activity and returns its name. A project's activities can change on the demo site. */
	public String selectFirstActivity(int row) {
		OxdDropdown activity = OxdDropdown.inside(cellXpath(row, 2), "Activity in row " + row);
		// The list is refilled when the project's activities arrive, which can undo a choice made just before
		for (int attempt = 1; ; attempt++) {
			String chosen = activity.selectFirstOption();
			WaitUtils.waitForLoadersToDisappear();
			if (chosen.equals(activity.getSelected()) || attempt == 3) {
				return chosen;
			}
		}
	}

	/** Enters hours for a day, e.g. "8" or "4.5". */
	public TimesheetEditPage enterHours(int row, DayOfWeek day, String hours) {
		type(By.xpath(cellXpath(row, timesheetColumn(HEADERS, dayName(day))) + "//input"), hours);
		return this;
	}

	/** Saves and returns the timesheet, which OrangeHRM shows next. */
	public TimesheetPage save() {
		click(SAVE);
		WaitUtils.waitForUrlToNotContain("/time/editTimesheet");
		return new TimesheetPage().waitUntilLoaded();
	}

	private static String cellXpath(int row, int column) {
		return "(" + ROWS + ")[" + (row + 1) + "]/td[" + column + "]";
	}
}
