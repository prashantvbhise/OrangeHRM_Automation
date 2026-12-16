package components;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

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
		By entry = By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()=" + XPathUtil.literal(item) + "]");
		clickTab(tab);
		// A menu opened while the page is still settling can close again as the page redraws: open it again if so
		try {
			new WebDriverWait(driver(), Duration.ofSeconds(3)).until(ExpectedConditions.visibilityOfElementLocated(entry));
		} catch (TimeoutException e) {
			clickTab(tab);
		}
		click(entry);
		WaitUtils.waitForLoadersToDisappear();
	}

	private void clickTab(String tab) {
		click(By.xpath(TAB + "[normalize-space()=" + XPathUtil.literal(tab) + "]"));
	}
}
