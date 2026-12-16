package tests.recruitment;

import data.Employee;
import data.TestDataFactory;
import pages.recruitment.RecruitmentMenu;
import tests.pim.PimTestBase;
import utils.TestDataUtil;

/**
 * Shared set-up for Recruitment tests: a new employee to act as hiring manager and interviewer, and a
 * vacancy they manage. Clean-ups run newest first: candidates, then the vacancy, then the employee.
 */
public abstract class RecruitmentTestBase extends PimTestBase {

	/** A vacancy just added, and its hiring manager. */
	protected record OpenVacancy(String name, String jobTitle, Employee hiringManager) {
	}

	/** Signs in as admin, adds a hiring manager and an active vacancy they manage, and opens Recruitment. */
	protected OpenVacancy addVacancy() {
		Employee manager = TestDataFactory.newEmployee();
		addAsAdmin(manager);
		String vacancy = TestDataUtil.uniqueName("Vacancy");
		cleanUpAfterTest("delete vacancy " + vacancy,
				() -> freshAdminSession().openRecruitment().openVacancies().deleteVacancyIfPresent(vacancy));
		String jobTitle = new pages.pim.PersonalDetailsPage().sideMenu().openRecruitment().openVacancies()
				.addVacancy(vacancy, manager.getLastName(), 1);
		return new OpenVacancy(vacancy, jobTitle, manager);
	}

	/** Arranges for the candidate to be deleted after the test. Call before adding them. */
	protected void deleteCandidateAfterTest(String lastName) {
		cleanUpAfterTest("delete candidate " + lastName,
				() -> freshAdminSession().openRecruitment().openCandidates().deleteCandidateIfPresent(lastName));
	}

	protected RecruitmentMenu recruitmentMenu() {
		return new RecruitmentMenu();
	}
}
