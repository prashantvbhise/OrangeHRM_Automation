package components;

import org.openqa.selenium.By;

import base.UiActions;
import utils.WaitUtils;
import utils.XPathUtil;

/** The tabs across the top of a module, e.g. "User Management", "Job" and "Organization" in Admin. */
public class TopNavTabs extends UiActions {

	private static final String TAB = "//nav[contains(@class,'oxd-topbar-body-nav')]//*[contains(@class,'oxd-topbar-body-nav-tab-item')]";

	/** Clicks a tab that opens a page directly, such as "Leave List". */
	public void open(String tab) {
		clickTab(tab);
		WaitUtils.waitForLoadersToDisappear();
	}

	/** Opens a tab's drop-down and picks an entry, e.g. openMenu("Job", "Job Titles"). */
	public void openMenu(String tab, String item) {
		clickTab(tab);
		click(By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()=" + XPathUtil.literal(item) + "]"));
		WaitUtils.waitForLoadersToDisappear();
	}

	private void clickTab(String tab) {
		click(By.xpath(TAB + "[normalize-space()=" + XPathUtil.literal(tab) + "]"));
	}
}
