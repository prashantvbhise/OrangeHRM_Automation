package tests.recruitment;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.testng.annotations.Test;

import data.Candidate;
import data.CandidateStatus;
import data.TestDataFactory;
import pages.recruitment.CandidateProfilePage;
import pages.recruitment.CandidatesPage;

/** End-to-end: a candidate applies for a vacancy and is taken through the hiring steps. */
public class HiringTest extends RecruitmentTestBase {

	@Test(groups = { "regression", "recruitment", "e2e" }, description = "A candidate is shortlisted, interviewed, offered the job and hired")
	public void candidateIsHired() {
		OpenVacancy vacancy = addVacancy();
		Candidate candidate = TestDataFactory.newCandidate();
		deleteCandidateAfterTest(candidate.lastName());

		CandidateProfilePage profile = recruitmentMenu().openCandidates().clickAdd()
				.fill(candidate)
				.selectVacancy(vacancy.name())
				.attachResume(TestDataFactory.testFile("candidate-resume.txt"))
				.save();
		assertEquals(profile.getStatus(), CandidateStatus.APPLICATION_INITIATED);
		assertEquals(profile.getAvailableActions(), List.of("Reject", "Shortlist"));
		assertTrue(profile.showsResume("candidate-resume.txt"), "The uploaded resume should be shown");

		String interviewer = vacancy.hiringManager().getLastName();
		assertEquals(profile.shortlist("Strong CV").getStatus(), CandidateStatus.SHORTLISTED);
		assertEquals(profile.scheduleInterview("Technical interview", interviewer, LocalDate.now().plusDays(7)).getStatus(),
				CandidateStatus.INTERVIEW_SCHEDULED);
		assertEquals(profile.markInterviewPassed("Good answers").getStatus(), CandidateStatus.INTERVIEW_PASSED);
		assertEquals(profile.offerJob("Offer sent").getStatus(), CandidateStatus.JOB_OFFERED);
		assertEquals(profile.hire("Accepted the offer").getStatus(), CandidateStatus.HIRED);
		assertTrue(profile.getHistory().get(0).contains("hired " + candidate.fullName()),
				"The newest history entry should record the hire, but was: " + profile.getHistory().get(0));

		CandidatesPage candidates = profile.recruitmentMenu().openCandidates().searchByName(candidate.lastName());
		assertEquals(candidates.getRecordCount(), 1);
		assertEquals(candidates.getCellText(0, CandidatesPage.COL_VACANCY), vacancy.name());
		assertEquals(candidates.getCellText(0, CandidatesPage.COL_STATUS), CandidateStatus.HIRED);
	}

	@Test(groups = { "regression", "recruitment" }, description = "A shortlisted candidate can be rejected")
	public void candidateIsRejected() {
		OpenVacancy vacancy = addVacancy();
		Candidate candidate = TestDataFactory.newCandidate();
		deleteCandidateAfterTest(candidate.lastName());

		CandidateProfilePage profile = recruitmentMenu().openCandidates().clickAdd()
				.fill(candidate).selectVacancy(vacancy.name()).save();
		profile.shortlist("Worth a look");
		assertEquals(profile.reject("Position filled internally").getStatus(), CandidateStatus.REJECTED);
	}

	@Test(groups = { "regression", "recruitment" }, description = "A candidate can be added without a vacancy, then deleted")
	public void candidateCanBeAddedAndDeleted() {
		Candidate candidate = TestDataFactory.newCandidate();
		deleteCandidateAfterTest(candidate.lastName());

		loginPage().loginAsAdmin().openRecruitment().openCandidates().clickAdd().fill(candidate).save();

		CandidatesPage candidates = recruitmentMenu().openCandidates().searchByName(candidate.lastName());
		assertEquals(candidates.getRecordCount(), 1);
		assertEquals(candidates.getCellText(0, CandidatesPage.COL_CANDIDATE), candidate.fullName());

		assertEquals(candidates.deleteCandidate(0), "Successfully Deleted");
		assertEquals(candidates.getRecordCount(), 0);
	}
}
