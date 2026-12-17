package tests.auth;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.auth.LoginPage;
import pages.dashboard.DashboardPage;
import utils.CsvData;

public class LoginTest extends BaseTest {

	@Test(groups = { "smoke", "regression", "auth" }, description = "Admin can log in and sees their name in the header")
	public void adminCanLogIn() {
		DashboardPage dashboard = loginPage().loginAsAdmin();

		assertFalse(dashboard.header().getUserName().isEmpty(), "Logged-in user name should be shown in the header");
		assertEquals(dashboard.header().getModuleTitle(), "Dashboard");
	}

	/** One run per row of testdata/invalid-logins.csv: a username and password, and the error the page should show. */
	@DataProvider(name = "invalidLogins")
	public Object[][] invalidLogins() {
		return CsvData.asDataProvider("testdata/invalid-logins.csv");
	}

	@Test(groups = { "regression", "auth" }, dataProvider = "invalidLogins",
			description = "A login with wrong or missing credentials is rejected with the right message")
	public void invalidLoginIsRejected(Map<String, String> login) {
		LoginPage page = loginPage().attemptLogin(login.get("username"), login.get("password"));

		String alert = login.get("alert");
		if (!alert.isEmpty()) {
			assertEquals(page.getErrorMessage(), alert, login.get("case"));
		} else {
			List<String> expected = Arrays.asList(login.get("fieldErrors").split("\\|"));
			assertEquals(page.waitForFieldErrors(), expected, login.get("case"));
		}
		assertTrue(page.getCurrentUrl().contains("/auth/login"), login.get("case") + ": should stay on the login page");
	}

	@Test(groups = { "smoke", "regression", "auth" }, description = "Logging out returns to the login page")
	public void logoutReturnsToLogin() {
		LoginPage login = loginPage().loginAsAdmin().header().logout();

		assertTrue(login.getCurrentUrl().contains("/auth/login"));
	}
}
