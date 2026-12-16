package tests.auth;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.auth.LoginPage;
import pages.dashboard.DashboardPage;

public class LoginTest extends BaseTest {

	@Test(groups = { "smoke", "regression", "auth" }, description = "Admin can log in and sees their name in the header")
	public void adminCanLogIn() {
		DashboardPage dashboard = loginPage().loginAsAdmin();

		assertFalse(dashboard.header().getUserName().isEmpty(), "Logged-in user name should be shown in the header");
		assertEquals(dashboard.header().getModuleTitle(), "Dashboard");
	}

	@Test(groups = { "regression", "auth" }, description = "A wrong password is rejected")
	public void wrongPasswordIsRejected() {
		LoginPage login = loginPage().attemptLogin("Admin", "wrong-password");

		assertEquals(login.getErrorMessage(), "Invalid credentials");
		assertTrue(login.getCurrentUrl().contains("/auth/login"), "Should stay on the login page");
	}

	@Test(groups = { "regression", "auth" }, description = "Empty username and password are both reported as required")
	public void emptyCredentialsAreRequired() {
		List<String> errors = loginPage().attemptLogin("", "").waitForFieldErrors();

		assertEquals(errors, List.of("Required", "Required"));
	}

	@Test(groups = { "smoke", "regression", "auth" }, description = "Logging out returns to the login page")
	public void logoutReturnsToLogin() {
		LoginPage login = loginPage().loginAsAdmin().header().logout();

		assertTrue(login.getCurrentUrl().contains("/auth/login"));
	}
}
