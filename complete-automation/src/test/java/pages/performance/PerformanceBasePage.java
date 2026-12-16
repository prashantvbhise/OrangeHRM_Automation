package pages.performance;

import org.openqa.selenium.By;

import base.BasePage;
import utils.WaitUtils;
import utils.XPathUtil;

/** Parent of the Performance module's pages, which all show the Performance menu. */
public abstract class PerformanceBasePage extends BasePage {

	public PerformanceMenu performanceMenu() {
		return new PerformanceMenu();
	}

	/** Waits for a list page: its URL, its h5 title, and the end of loading. */
	protected void waitForList(String url, String title) {
		WaitUtils.waitForUrlToContain(url);
		// Some lists have an h5 title, others (an employee's own) an h6
		WaitUtils.waitForVisible(By.xpath("//*[self::h5 or self::h6][normalize-space()=" + XPathUtil.literal(title) + "]"));
		WaitUtils.waitForLoadersToDisappear();
	}
}
