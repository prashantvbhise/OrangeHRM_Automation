package tests.recruitment;

import api.RecordType;
import api.Records;
import api.RecruitmentApi;
import data.Employee;
import data.TestDataFactory;
import pages.pim.PersonalDetailsPage;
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

	/**
	 * Adds a hiring manager and an active vacancy they manage, for the first job title listed (through the API),
	 * then signs in as admin and opens Recruitment.
	 */
	protected OpenVacancy addVacancy() {
		Employee manager = TestDataFactory.newEmployee();
		int managerEmpNumber = addEmployee(manager);
		String vacancy = deleteVacancyAfterTest();
		// Not a job title another test made: it may be deleted while this test runs
		Records.Named jobTitle = Records.find(RecordType.JOB_TITLES, name -> !TestDataUtil.isTestName(name)).get(0);
		RecruitmentApi.createVacancy(vacancy, jobTitle.id(), managerEmpNumber);
		loginPage().loginAsAdmin().openRecruitment();
		return new OpenVacancy(vacancy, jobTitle.name(), manager);
	}

	/** Signs in as admin, adds a hiring manager, and adds a vacancy they manage through the Add Vacancy form. */
	protected OpenVacancy addVacancyThroughForm() {
		Employee manager = TestDataFactory.newEmployee();
		PersonalDetailsPage record = addAsAdmin(manager);
		String vacancy = deleteVacancyAfterTest();
		String jobTitle = record.sideMenu().openRecruitment().openVacancies().addVacancy(vacancy, manager.getLastName(), 1);
		return new OpenVacancy(vacancy, jobTitle, manager);
	}

	/** Arranges for the candidate to be deleted after the test. Call before adding them. */
	protected void deleteCandidateAfterTest(String lastName) {
		cleanUpAfterTest("delete candidate " + lastName, () -> RecruitmentApi.deleteCandidates(
				RecruitmentApi.candidates().stream().filter(c -> c.lastName().equals(lastName)).map(RecruitmentApi.ListedCandidate::id).toList()));
	}

	protected RecruitmentMenu recruitmentMenu() {
		return new RecruitmentMenu();
	}

	/** A new vacancy name, deleted after the test. */
	private String deleteVacancyAfterTest() {
		String vacancy = TestDataUtil.uniqueName("Vacancy");
		cleanUpAfterTest("delete vacancy " + vacancy, () -> Records.deleteNamed(RecordType.VACANCIES, vacancy));
		return vacancy;
	}
}
