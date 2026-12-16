package pages.performance;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Performance > Configure > KPIs (/performance/searchKpi), with its add form (/performance/saveKpi). */
public class KpisPage extends PerformanceBasePage {

	public static final String COL_KPI = "Key Performance Indicator";
	public static final String COL_JOB_TITLE = "Job Title";
	public static final String COL_MIN_RATE = "Min Rate";
	public static final String COL_MAX_RATE = "Max Rate";

	private static final String LIST_URL = "/performance/searchKpi";
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SEARCH = By.xpath("//button[normalize-space()='Search']");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public KpisPage waitUntilLoaded() {
		waitForList(LIST_URL, "Key Performance Indicators for Job Title");
		return this;
	}

	/** Adds a KPI for a job title, rated from {@code min} to {@code max}. Returns the message; ends back on the list. */
	public String add(String kpi, String jobTitle, int min, int max) {
		click(ADD);
		// Unlike other forms, its title is a paragraph, not a heading
		WaitUtils.waitForVisible(By.xpath("//p[contains(@class,'orangehrm-main-title')][normalize-space()='Add Key Performance Indicator']"));
		type(XPathUtil.inputByLabel("Key Performance Indicator"), kpi);
		new OxdDropdown("Job Title").select(jobTitle);
		type(XPathUtil.inputByLabel("Minimum Rating"), String.valueOf(min));
		type(XPathUtil.inputByLabel("Maximum Rating"), String.valueOf(max));
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	/** Shows only the KPIs of one job title. */
	public KpisPage filterByJobTitle(String jobTitle) {
		new OxdDropdown("Job Title").select(jobTitle);
		click(SEARCH);
		WaitUtils.waitForReload();
		return this;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	public boolean isListed(String kpi) {
		return table.findRow(COL_KPI, kpi) >= 0;
	}

	public String getCellText(String kpi, String column) {
		return table.getCellText(rowOf(kpi), column);
	}

	/** Deletes a KPI and returns the message. OrangeHRM offers no delete for a KPI that a review uses. */
	public String delete(String kpi) {
		table.clickRowAction(rowOf(kpi), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}

	private int rowOf(String kpi) {
		int row = table.findRow(COL_KPI, kpi);
		if (row < 0) {
			throw new IllegalArgumentException("KPI '" + kpi + "' is not in the list");
		}
		return row;
	}
}
