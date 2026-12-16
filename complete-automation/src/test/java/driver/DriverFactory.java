package driver;

import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import config.ConfigReader;

/**
 * Holds one WebDriver per thread, so tests can run in parallel without sharing a browser.
 * Selenium Manager downloads the matching driver binary, so no driver path is needed.
 */
public final class DriverFactory {

	private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

	// Stops Chrome and Edge from showing "save password" and "password found in a data breach"
	// pop-ups, which cover the page after logging in with the demo's well-known password
	private static final Map<String, Object> NO_PASSWORD_PROMPTS = Map.of(
			"credentials_enable_service", false,
			"profile.password_manager_enabled", false,
			"profile.password_manager_leak_detection", false);

	private DriverFactory() {
	}

	public static void initDriver() {
		BrowserType browser = BrowserType.from(ConfigReader.get("browser"));
		boolean headless = ConfigReader.getBoolean("headless");
		WebDriver driver = create(browser, headless);
		if (!headless) {
			driver.manage().window().maximize();
		}
		DRIVER.set(driver);
	}

	public static WebDriver getDriver() {
		WebDriver driver = DRIVER.get();
		if (driver == null) {
			throw new IllegalStateException("No browser is open on this thread. Tests must extend base.BaseTest");
		}
		return driver;
	}

	public static boolean hasDriver() {
		return DRIVER.get() != null;
	}

	public static void quitDriver() {
		WebDriver driver = DRIVER.get();
		if (driver != null) {
			try {
				driver.quit();
			} finally {
				DRIVER.remove();
			}
		}
	}

	private static WebDriver create(BrowserType browser, boolean headless) {
		switch (browser) {
		case FIREFOX:
			FirefoxOptions firefox = new FirefoxOptions();
			if (headless) {
				firefox.addArguments("-headless", "--width=1920", "--height=1080");
			}
			return new FirefoxDriver(firefox);
		case EDGE:
			EdgeOptions edge = new EdgeOptions();
			edge.setExperimentalOption("prefs", NO_PASSWORD_PROMPTS);
			if (headless) {
				edge.addArguments("--headless=new", "--window-size=1920,1080");
			}
			return new EdgeDriver(edge);
		case CHROME:
		default:
			ChromeOptions chrome = new ChromeOptions();
			chrome.setExperimentalOption("prefs", NO_PASSWORD_PROMPTS);
			if (headless) {
				chrome.addArguments("--headless=new", "--window-size=1920,1080");
			}
			return new ChromeDriver(chrome);
		}
	}
}
