package pages.recruitment;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdAutocomplete;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Recruitment > Vacancies: the list (/recruitment/viewJobVacancy) and its add form (/recruitment/addJobVacancy). */
public class VacanciesPage extends RecruitmentBasePage {

	public static final String COL_VACANCY = "Vacancy";
	public static final String COL_JOB_TITLE = "Job Title";
	public static final String COL_HIRING_MANAGER = "Hiring Manager";
	public static final String COL_STATUS = "Status";

	private static final String LIST_URL = "/recruitment/viewJobVacancy";
	private static final By TITLE = By.xpath("//h5[normalize-space()='Vacancies']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By NAME = XPathUtil.inputByLabel("Vacancy Name");
	private static final By POSITIONS = XPathUtil.inputByLabel("Number of Positions");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public VacanciesPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(LIST_URL);
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/**
	 * Adds an active vacancy for the first job title in the list, managed by the employee whose name
	 * contains {@code hiringManager}. Returns the job title chosen. Ends back on the list.
	 */
	public String addVacancy(String name, String hiringManager, int positions) {
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading("Add Vacancy"));
		type(NAME, name);
		// The demo site's job titles change, so take whichever comes first
		String jobTitle = new OxdDropdown("Job Title").selectFirstOption();
		new OxdAutocomplete("Hiring Manager").selectFirstMatch(hiringManager);
		type(POSITIONS, String.valueOf(positions));
		click(SAVE);
		// Saving opens the vacancy's edit page; unlike most forms, it shows no success message
		WaitUtils.waitForVisible(XPathUtil.heading("Edit Vacancy"));
		recruitmentMenu().openVacancies();
		return jobTitle;
	}

	public boolean isListed(String vacancy) {
		return table.findRow(COL_VACANCY, vacancy) >= 0;
	}

	/** A cell of the vacancy called {@code vacancy}. */
	public String getCellText(String vacancy, String column) {
		return table.getCellText(rowOf(vacancy), column);
	}

	/** Deletes a vacancy and returns the confirmation message, e.g. "Successfully Deleted". */
	public String deleteVacancy(String vacancy) {
		table.clickRowAction(rowOf(vacancy), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}

	/** For clean-up, where the test may have deleted the vacancy already. */
	public void deleteVacancyIfPresent(String vacancy) {
		if (isListed(vacancy)) {
			deleteVacancy(vacancy);
		}
	}

	private int rowOf(String vacancy) {
		int row = table.findRow(COL_VACANCY, vacancy);
		if (row < 0) {
			throw new IllegalArgumentException("Vacancy '" + vacancy + "' is not in the list");
		}
		return row;
	}
}
