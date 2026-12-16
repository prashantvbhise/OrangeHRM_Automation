package pages.recruitment;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdAutocomplete;
import components.OxdTable;
import utils.WaitUtils;

/** Recruitment > Candidates (/recruitment/viewCandidates), where the Recruitment menu item lands. Rows start at 0. */
public class CandidatesPage extends RecruitmentBasePage {

	public static final String COL_VACANCY = "Vacancy";
	public static final String COL_CANDIDATE = "Candidate";
	public static final String COL_HIRING_MANAGER = "Hiring Manager";
	public static final String COL_DATE_OF_APPLICATION = "Date of Application";
	public static final String COL_STATUS = "Status";

	private static final By TITLE = By.xpath("//h5[normalize-space()='Candidates']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SEARCH = By.xpath("//button[@type='submit' and normalize-space()='Search']");

	private final OxdAutocomplete candidateName = new OxdAutocomplete("Candidate Name");
	private final OxdTable results = new OxdTable();

	public CandidatesPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/recruitment/viewCandidates");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public AddCandidatePage clickAdd() {
		click(ADD);
		return new AddCandidatePage().waitUntilLoaded();
	}

	/** Shows only the candidate whose name contains {@code uniqueName}, e.g. a unique last name. */
	public CandidatesPage searchByName(String uniqueName) {
		candidateName.selectFirstMatch(uniqueName);
		click(SEARCH);
		WaitUtils.waitForReload();
		return this;
	}

	public int getRecordCount() {
		return results.getRecordCount();
	}

	public String getCellText(int row, String column) {
		return results.getCellText(row, column);
	}

	/** Deletes the candidate in a row and returns the confirmation message, e.g. "Successfully Deleted". */
	public String deleteCandidate(int row) {
		results.clickRowAction(row, OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}

	/**
	 * Deletes the candidate whose name contains {@code uniqueName}, if there is one. For clean-up,
	 * where the test may have deleted the candidate already, or never added them.
	 */
	public void deleteCandidateIfPresent(String uniqueName) {
		try {
			searchByName(uniqueName);
		} catch (IllegalStateException noSuchCandidate) {
			return;
		}
		if (getRecordCount() > 0) {
			deleteCandidate(0);
		}
	}
}
