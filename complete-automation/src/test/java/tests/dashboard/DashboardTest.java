package tests.dashboard;

import static org.testng.Assert.assertTrue;

import java.util.Arrays;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.dashboard.QuickLaunch;

public class DashboardTest extends BaseTest {

	@DataProvider
	public Object[][] quickLaunchLinks() {
		return Arrays.stream(QuickLaunch.values()).map(link -> new Object[] { link }).toArray(Object[][]::new);
	}

	@Test(dataProvider = "quickLaunchLinks", groups = { "regression", "dashboard" },
			description = "Each Quick Launch button opens its page")
	public void quickLaunchOpensItsPage(QuickLaunch link) {
		String url = loginPage().loginAsAdmin().openQuickLaunch(link);

		assertTrue(url.contains(link.urlFragment()), link.title() + " should open " + link.urlFragment() + " but opened " + url);
	}
}
