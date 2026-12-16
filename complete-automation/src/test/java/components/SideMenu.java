package components;

import org.openqa.selenium.By;

import base.UiActions;
import pages.pim.EmployeeListPage;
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

	public EmployeeListPage openPim() {
		open(MenuItem.PIM);
		return new EmployeeListPage().waitUntilLoaded();
	}
}
