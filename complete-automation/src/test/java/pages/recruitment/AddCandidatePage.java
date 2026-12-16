package pages.recruitment;

import java.nio.file.Path;

import org.openqa.selenium.By;

import components.OxdDropdown;
import data.Candidate;
import utils.WaitUtils;
import utils.XPathUtil;

/** Recruitment > Candidates > Add (/recruitment/addCandidate). */
public class AddCandidatePage extends RecruitmentBasePage {

	private static final By FIRST_NAME = By.name("firstName");
	private static final By LAST_NAME = By.name("lastName");
	private static final By EMAIL = XPathUtil.inputByLabel("Email");
	// Hidden behind the "Browse" button; sendKeys on it uploads without the operating system's file dialog
	private static final By RESUME = By.cssSelector("input[type='file']");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	public AddCandidatePage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/recruitment/addCandidate");
		WaitUtils.waitForVisible(XPathUtil.heading("Add Candidate"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public AddCandidatePage fill(Candidate candidate) {
		type(FIRST_NAME, candidate.firstName());
		type(LAST_NAME, candidate.lastName());
		type(EMAIL, candidate.email());
		return this;
	}

	/** Applies the candidate to a vacancy. Without one, the candidate is saved with no status. */
	public AddCandidatePage selectVacancy(String vacancy) {
		new OxdDropdown("Vacancy").select(vacancy);
		return this;
	}

	public AddCandidatePage attachResume(Path file) {
		driver().findElement(RESUME).sendKeys(file.toString());
		return this;
	}

	/** Saves and returns the candidate's page, which OrangeHRM opens next. */
	public CandidateProfilePage save() {
		click(SAVE);
		toast().waitForSuccess();
		return new CandidateProfilePage().waitUntilLoaded();
	}
}
