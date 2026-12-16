package pages.recruitment;

import java.time.LocalDate;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

import components.OxdAutocomplete;
import components.OxdDatePicker;
import components.OxdTable;
import data.CandidateStatus;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * A candidate's page (/recruitment/addCandidate/{id}): Application Stage, with the status and the next
 * steps as buttons, then Candidate Profile and Candidate History. Each step opens a short form
 * (/recruitment/changeCandidateVacancyStatus) and, once saved, returns here with the new status.
 */
public class CandidateProfilePage extends RecruitmentBasePage {

	public static final String COL_HISTORY_DESCRIPTION = "Description";

	private static final By STATUS = By.xpath("//p[starts-with(normalize-space(),'Status:')]");
	// The next steps, e.g. "Reject" and "Shortlist"
	private static final String ACTIONS = "//div[contains(@class,'orangehrm-recruitment-actions')]//button";
	private static final By NOTES = XPathUtil.textareaByLabel("Notes");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");
	private static final By INTERVIEW_TITLE = XPathUtil.inputByLabel("Interview Title");

	// The only table on the page
	private final OxdTable history = new OxdTable();

	public CandidateProfilePage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/recruitment/addCandidate/");
		WaitUtils.waitForVisible(XPathUtil.heading("Application Stage"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** The status, e.g. CandidateStatus.SHORTLISTED. */
	public String getStatus() {
		return text(STATUS).replaceFirst("^Status:\\s*", "");
	}

	/** The next steps offered, as button labels, e.g. ["Reject", "Shortlist"]. */
	public List<String> getAvailableActions() {
		return texts(By.xpath(ACTIONS));
	}

	/** Whether the resume called {@code fileName} is shown under Candidate Profile. It loads after the page does. */
	public boolean showsResume(String fileName) {
		try {
			WaitUtils.waitForVisible(By.xpath("//*[text()[contains(normalize-space(.), " + XPathUtil.literal(fileName) + ")]]"));
			return true;
		} catch (TimeoutException e) {
			return false;
		}
	}

	/** What has happened to the candidate, newest first, e.g. "... hired Pat Smith for ...". */
	public List<String> getHistory() {
		return history.getColumnValues(COL_HISTORY_DESCRIPTION);
	}

	public CandidateProfilePage shortlist(String notes) {
		return takeStep("Shortlist", notes, CandidateStatus.SHORTLISTED);
	}

	/** Schedules an interview with the employee whose name contains {@code interviewer}. */
	public CandidateProfilePage scheduleInterview(String title, String interviewer, LocalDate date) {
		openStep("Schedule Interview");
		type(INTERVIEW_TITLE, title);
		new OxdAutocomplete("Interviewer").selectFirstMatch(interviewer);
		new OxdDatePicker("Date").setDate(date);
		return saveStep(CandidateStatus.INTERVIEW_SCHEDULED);
	}

	public CandidateProfilePage markInterviewPassed(String notes) {
		return takeStep("Mark Interview Passed", notes, CandidateStatus.INTERVIEW_PASSED);
	}

	public CandidateProfilePage markInterviewFailed(String notes) {
		return takeStep("Mark Interview Failed", notes, CandidateStatus.INTERVIEW_FAILED);
	}

	public CandidateProfilePage offerJob(String notes) {
		return takeStep("Offer Job", notes, CandidateStatus.JOB_OFFERED);
	}

	public CandidateProfilePage declineOffer(String notes) {
		return takeStep("Offer Declined", notes, CandidateStatus.OFFER_DECLINED);
	}

	public CandidateProfilePage hire(String notes) {
		return takeStep("Hire", notes, CandidateStatus.HIRED);
	}

	public CandidateProfilePage reject(String notes) {
		return takeStep("Reject", notes, CandidateStatus.REJECTED);
	}

	private CandidateProfilePage takeStep(String button, String notes, String newStatus) {
		openStep(button);
		type(NOTES, notes);
		return saveStep(newStatus);
	}

	private void openStep(String button) {
		click(By.xpath(ACTIONS + "[normalize-space()=" + XPathUtil.literal(button) + "]"));
		WaitUtils.waitForUrlToContain("/recruitment/changeCandidateVacancyStatus");
		WaitUtils.waitForVisible(SAVE);
		WaitUtils.waitForLoadersToDisappear();
	}

	private CandidateProfilePage saveStep(String newStatus) {
		click(SAVE);
		// Back on the candidate's page, where the status line changes once the step is saved
		waitUntilLoaded();
		WaitUtils.getWait().until(d -> newStatus.equals(getStatus()));
		return this;
	}
}
