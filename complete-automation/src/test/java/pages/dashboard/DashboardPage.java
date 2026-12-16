package pages.dashboard;

import org.openqa.selenium.By;

import base.BasePage;
import components.MenuItem;
import pages.admin.SystemUsersPage;
import pages.buzz.BuzzPage;
import pages.claim.ClaimMenu;
import pages.directory.DirectoryPage;
import pages.leave.LeaveListPage;
import pages.leave.LeaveMenu;
import pages.performance.PerformanceMenu;
import pages.pim.EmployeeListPage;
import pages.pim.PersonalDetailsPage;
import pages.recruitment.RecruitmentMenu;
import pages.time.TimeMenu;
import utils.WaitUtils;
import utils.XPathUtil;

public class DashboardPage extends BasePage {

	private static final By QUICK_LAUNCH_WIDGET = By.cssSelector("div.orangehrm-quick-launch");

	// The dashboard's widgets load slowly on the demo site, so wait for Quick Launch, not just the URL
	public DashboardPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(MenuItem.DASHBOARD.urlFragment());
		WaitUtils.waitForVisible(QUICK_LAUNCH_WIDGET);
		return this;
	}

	/** Clicks a Quick Launch button and returns the URL of the page it opened. */
	public String openQuickLaunch(QuickLaunch link) {
		click(By.xpath("//button[@title=" + XPathUtil.literal(link.title()) + "]"));
		WaitUtils.waitForUrlToNotContain(MenuItem.DASHBOARD.urlFragment());
		return getCurrentUrl();
	}

	public SystemUsersPage openAdmin() {
		return sideMenu().openAdmin();
	}

	public EmployeeListPage openPim() {
		return sideMenu().openPim();
	}

	public LeaveListPage openLeave() {
		sideMenu().open(MenuItem.LEAVE);
		return new LeaveListPage().waitUntilLoaded();
	}

	/** Opens the Leave module for any user; an ESS user does not land on Leave List. */
	public LeaveMenu openLeaveMenu() {
		return sideMenu().openLeave();
	}

	public TimeMenu openTime() {
		return sideMenu().openTime();
	}

	public RecruitmentMenu openRecruitment() {
		return sideMenu().openRecruitment();
	}

	public ClaimMenu openClaim() {
		return sideMenu().openClaim();
	}

	public PerformanceMenu openPerformance() {
		return sideMenu().openPerformance();
	}

	public BuzzPage openBuzz() {
		return sideMenu().openBuzz();
	}

	public DirectoryPage openDirectory() {
		return sideMenu().openDirectory();
	}

	/** Opens the signed-in user's own record, at Personal Details. */
	public PersonalDetailsPage openMyInfo() {
		sideMenu().open(MenuItem.MY_INFO);
		return new PersonalDetailsPage().waitUntilLoaded();
	}
}
