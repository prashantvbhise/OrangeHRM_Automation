package tests.recruitment;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import pages.recruitment.VacanciesPage;

public class VacancyTest extends RecruitmentTestBase {

	@Test(groups = { "regression", "recruitment" }, description = "A vacancy can be added, then deleted")
	public void vacancyCanBeAddedAndDeleted() {
		OpenVacancy vacancy = addVacancyThroughForm();

		VacanciesPage vacancies = recruitmentMenu().openVacancies();
		assertTrue(vacancies.isListed(vacancy.name()), vacancy.name() + " should be listed after saving");
		assertEquals(vacancies.getCellText(vacancy.name(), VacanciesPage.COL_JOB_TITLE), vacancy.jobTitle());
		assertEquals(vacancies.getCellText(vacancy.name(), VacanciesPage.COL_HIRING_MANAGER),
				vacancy.hiringManager().getFirstAndLastName());
		assertEquals(vacancies.getCellText(vacancy.name(), VacanciesPage.COL_STATUS), "Active");

		assertEquals(vacancies.deleteVacancy(vacancy.name()), "Successfully Deleted");
		assertFalse(vacancies.isListed(vacancy.name()), vacancy.name() + " should be gone after deleting");
	}
}
