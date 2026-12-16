package pages.leave;

import base.BasePage;

/** Parent of the Leave module's pages, which all show the Leave menu. */
public abstract class LeaveBasePage extends BasePage {

	public LeaveMenu leaveMenu() {
		return new LeaveMenu();
	}
}
