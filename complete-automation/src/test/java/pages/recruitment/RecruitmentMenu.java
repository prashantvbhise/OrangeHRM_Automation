package pages.recruitment;

import base.UiActions;
import components.TopNavTabs;

/** The Recruitment module's top menu: Candidates and Vacancies. */
public class RecruitmentMenu extends UiActions {

	private final TopNavTabs tabs = new TopNavTabs();

	public CandidatesPage openCandidates() {
		tabs.open("Candidates");
		return new CandidatesPage().waitUntilLoaded();
	}

	public VacanciesPage openVacancies() {
		tabs.open("Vacancies");
		return new VacanciesPage().waitUntilLoaded();
	}
}
