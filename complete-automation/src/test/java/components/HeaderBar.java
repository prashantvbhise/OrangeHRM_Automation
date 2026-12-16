package components;

import org.openqa.selenium.By;

import base.UiActions;
import pages.auth.LoginPage;
import utils.WaitUtils;

/** The bar at the top of every page after login: module title and the user menu. */
public class HeaderBar extends UiActions {

	private static final By MODULE_TITLE = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
	// The demo site's user name changes on every reset, so find it by class, not text
	private static final By USER_NAME = By.cssSelector("p.oxd-userdropdown-name");
	private static final By USER_MENU = By.cssSelector("span.oxd-userdropdown-tab");
	private static final By LOGOUT = By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()='Logout']");

	public String getModuleTitle() {
		return text(MODULE_TITLE);
	}

	public String getUserName() {
		return text(USER_NAME);
	}

	public LoginPage logout() {
		click(USER_MENU);
		click(LOGOUT);
		WaitUtils.waitForUrlToContain("/auth/login");
		return new LoginPage().waitUntilLoaded();
	}
}
