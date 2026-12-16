package utils;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import config.ConfigReader;
import driver.DriverFactory;

/** Explicit waits only. The framework never uses implicit waits or Thread.sleep. */
public final class WaitUtils {

	// OrangeHRM shows these while it loads data; they block clicks on the page underneath
	private static final By LOADERS = By.cssSelector(".oxd-loading-spinner, .oxd-form-loader");

	private WaitUtils() {
	}

	public static WebDriverWait getWait() {
		return new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(ConfigReader.getInt("timeout.seconds")));
	}

	public static WebElement waitForVisible(By locator) {
		return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
	}

	public static WebElement waitForVisible(WebElement element) {
		return getWait().until(ExpectedConditions.visibilityOf(element));
	}

	public static List<WebElement> waitForAllVisible(By locator) {
		return getWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
	}

	public static WebElement waitForClickable(By locator) {
		return getWait().until(ExpectedConditions.elementToBeClickable(locator));
	}

	public static WebElement waitForClickable(WebElement element) {
		return getWait().until(ExpectedConditions.elementToBeClickable(element));
	}

	public static void waitForInvisible(By locator) {
		getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
	}

	public static void waitForUrlToContain(String fragment) {
		getWait().until(ExpectedConditions.urlContains(fragment));
	}

	public static void waitForUrlToNotContain(String fragment) {
		getWait().until(ExpectedConditions.not(ExpectedConditions.urlContains(fragment)));
	}

	/** Waits until no OrangeHRM loading spinner is showing. Returns at once if there is none. */
	public static void waitForLoadersToDisappear() {
		getWait().until(driver -> driver.findElements(LOADERS).stream().noneMatch(WaitUtils::isDisplayedSafely));
	}

	/**
	 * After an action that reloads data, such as Search: waits for the loader to appear, then to go away.
	 * Waiting only for "no loader" can return before the loader has even appeared, and then the old
	 * results are read. If no loader appears within 2 seconds, the data is taken to have loaded already.
	 */
	public static void waitForReload() {
		try {
			new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(2), Duration.ofMillis(50))
					.until(driver -> driver.findElements(LOADERS).stream().anyMatch(WaitUtils::isDisplayedSafely));
		} catch (TimeoutException e) {
			// Loaded too fast to see the loader, or nothing to load
		}
		waitForLoadersToDisappear();
	}

	private static boolean isDisplayedSafely(WebElement element) {
		try {
			return element.isDisplayed();
		} catch (StaleElementReferenceException e) {
			return false;
		}
	}
}
