package utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;

import driver.DriverFactory;

public final class ScreenshotUtil {

	private ScreenshotUtil() {
	}

	/**
	 * A screenshot of this thread's browser as Base64, so it can be embedded in the report.
	 * Returns null when there is no browser or it can no longer take one.
	 */
	public static String captureBase64() {
		if (!DriverFactory.hasDriver()) {
			return null;
		}
		try {
			return ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BASE64);
		} catch (WebDriverException e) {
			return null;
		}
	}
}
