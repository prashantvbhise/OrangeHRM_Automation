package components;

import org.openqa.selenium.By;

import base.UiActions;
import pages.admin.SystemUsersPage;
import pages.buzz.BuzzPage;
import pages.claim.ClaimMenu;
import pages.directory.DirectoryPage;
import pages.leave.LeaveMenu;
import pages.performance.PerformanceMenu;
import pages.pim.EmployeeListPage;
import pages.recruitment.RecruitmentMenu;
import pages.time.TimeMenu;
import utils.WaitUtils;
import utils.XPathUtil;

/** The left-hand main menu. */
public class SideMenu extends UiActions {

	/** Opens a module and waits until its page has loaded. Build the module's page object afterwards. */
	public void open(MenuItem item) {
		click(By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()=" + XPathUtil.literal(item.label()) + "]]"));
		WaitUtils.waitForUrlToContain(item.urlFragment());
		WaitUtils.waitForLoadersToDisappear();
	}

	public SystemUsersPage openAdmin() {
		open(MenuItem.ADMIN);
		return new SystemUsersPage().waitUntilLoaded();
	}

	public EmployeeListPage openPim() {
		open(MenuItem.PIM);
		return new EmployeeListPage().waitUntilLoaded();
	}

	/** Opens the Leave module, where the top menu leads to its pages. */
	public LeaveMenu openLeave() {
		open(MenuItem.LEAVE);
		return new LeaveMenu();
	}

	/** Opens the Time module, where the top menu leads to its pages. */
	public TimeMenu openTime() {
		open(MenuItem.TIME);
		return new TimeMenu();
	}

	/** Opens the Recruitment module, where the top menu leads to its pages. */
	public RecruitmentMenu openRecruitment() {
		open(MenuItem.RECRUITMENT);
		return new RecruitmentMenu();
	}

	/** Opens the Claim module, where the top menu leads to its pages. */
	public ClaimMenu openClaim() {
		open(MenuItem.CLAIM);
		return new ClaimMenu();
	}

	/** Opens the Performance module, where the top menu leads to its pages. */
	public PerformanceMenu openPerformance() {
		open(MenuItem.PERFORMANCE);
		return new PerformanceMenu();
	}

	public DirectoryPage openDirectory() {
		open(MenuItem.DIRECTORY);
		return new DirectoryPage().waitUntilLoaded();
	}

	public BuzzPage openBuzz() {
		open(MenuItem.BUZZ);
		return new BuzzPage().waitUntilLoaded();
	}
}
