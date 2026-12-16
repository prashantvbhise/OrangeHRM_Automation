package pages.recruitment;

import base.BasePage;

/** Parent of the Recruitment module's pages, which all show the Recruitment menu. */
public abstract class RecruitmentBasePage extends BasePage {

	public RecruitmentMenu recruitmentMenu() {
		return new RecruitmentMenu();
	}
}
