package base;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import config.ConfigReader;
import driver.DriverFactory;
import listeners.TestListener;
import pages.auth.LoginPage;
import utils.ScreenshotUtil;

/** Parent of every test class: opens a fresh browser on the login page before each test and closes it after. */
public abstract class BaseTest {

	@BeforeMethod(alwaysRun = true)
	public void openBrowser() {
		DriverFactory.initDriver();
		DriverFactory.getDriver().get(ConfigReader.get("base.url"));
	}

	@AfterMethod(alwaysRun = true)
	public void closeBrowser(ITestResult result) {
		// Capture the failure here, while the browser is still open; the listener adds it to the report
		if (result.getThrowable() != null) {
			String screenshot = ScreenshotUtil.captureBase64();
			if (screenshot != null) {
				result.setAttribute(TestListener.SCREENSHOT_ATTRIBUTE, screenshot);
			}
		}
		DriverFactory.quitDriver();
	}

	protected LoginPage loginPage() {
		return new LoginPage().waitUntilLoaded();
	}
}
