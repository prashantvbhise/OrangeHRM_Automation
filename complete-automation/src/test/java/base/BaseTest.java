package base;

import java.util.ArrayDeque;
import java.util.Deque;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import config.ConfigReader;
import driver.DriverFactory;
import listeners.TestListener;
import pages.auth.LoginPage;
import pages.dashboard.DashboardPage;
import utils.ScreenshotUtil;
import utils.WaitUtils;

/** Parent of every test class: opens a fresh browser on the login page before each test and closes it after. */
public abstract class BaseTest {

	// Per thread, because parallel test methods share one instance of their test class
	private static final ThreadLocal<Deque<Runnable>> CLEANUPS = ThreadLocal.withInitial(ArrayDeque::new);

	@BeforeMethod(alwaysRun = true)
	public void openBrowser() {
		CLEANUPS.get().clear();
		DriverFactory.initDriver();
		openLoginPage();
	}

	@AfterMethod(alwaysRun = true)
	public void closeBrowser(ITestResult result) {
		// Capture the failure first, while the page still shows it; the listener adds it to the report
		if (result.getThrowable() != null) {
			String screenshot = ScreenshotUtil.captureBase64();
			if (screenshot != null) {
				result.setAttribute(TestListener.SCREENSHOT_ATTRIBUTE, screenshot);
			}
		}
		runCleanups();
		DriverFactory.quitDriver();
	}

	/**
	 * Registers a step that removes data this test created. Steps run after the test, newest first,
	 * whether it passed or failed, in the same browser. A step that fails is logged and does not fail the test.
	 */
	protected void cleanUpAfterTest(String description, Runnable step) {
		CLEANUPS.get().push(() -> {
			try {
				step.run();
			} catch (RuntimeException e) {
				System.err.println("Clean-up failed (" + description + "): " + e);
			}
		});
	}

	protected LoginPage loginPage() {
		return new LoginPage().waitUntilLoaded();
	}

	/** Signs out whoever is signed in and signs in as the admin from the config. Also for clean-up steps. */
	protected DashboardPage freshAdminSession() {
		return switchUser(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
	}

	/** Signs out whoever is signed in, signs in as another user and opens their dashboard. */
	protected DashboardPage switchUser(String username, String password) {
		// Use the server's logout, not deleting cookies: an open page that loses its session redirects
		// itself to the login page, which can reload it while the credentials are being typed
		DriverFactory.getDriver().get(appUrl("/auth/logout"));
		WaitUtils.waitForUrlToContain("/auth/login");
		loginPage().attemptLogin(username, password);
		// After logging back in, OrangeHRM may return to the page that was open before, not the dashboard
		WaitUtils.waitForUrlToNotContain("/auth/login");
		DriverFactory.getDriver().get(appUrl("/dashboard/index"));
		return new DashboardPage().waitUntilLoaded();
	}

	/** Opens a page of the application directly, e.g. openAppPage("/pim/viewPersonalDetails/empNumber/7"). */
	protected void openAppPage(String path) {
		DriverFactory.getDriver().get(appUrl(path));
	}

	/** A page of the application, e.g. appUrl("/dashboard/index"), based on base.url. */
	private static String appUrl(String path) {
		return ConfigReader.get("base.url").replace("/auth/login", path);
	}

	private static void openLoginPage() {
		DriverFactory.getDriver().get(ConfigReader.get("base.url"));
	}

	private static void runCleanups() {
		Deque<Runnable> steps = CLEANUPS.get();
		if (DriverFactory.hasDriver()) {
			while (!steps.isEmpty()) {
				steps.pop().run();
			}
		}
		steps.clear();
	}
}
