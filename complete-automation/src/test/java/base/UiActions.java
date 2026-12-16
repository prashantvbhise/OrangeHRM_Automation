package base;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import driver.DriverFactory;
import utils.WaitUtils;

/** Safe element actions shared by pages and components: every action waits first. */
public abstract class UiActions {

	protected WebDriver driver() {
		return DriverFactory.getDriver();
	}

	/** Clicks once the element is clickable, retrying while a loading overlay is still in the way. */
	protected void click(WebElement element) {
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.getWait()
				.ignoring(ElementClickInterceptedException.class)
				.ignoring(StaleElementReferenceException.class)
				.until(d -> {
					clickOrCentre(WaitUtils.waitForClickable(element));
					return true;
				});
	}

	protected void click(By locator) {
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.getWait()
				.ignoring(ElementClickInterceptedException.class)
				.ignoring(StaleElementReferenceException.class)
				.until(d -> {
					clickOrCentre(WaitUtils.waitForClickable(locator));
					return true;
				});
	}

	/**
	 * Clicks; if something covers the element, scrolls it to the middle of the window and rethrows, so the
	 * caller's wait clicks again. Selenium scrolls an element only just into view, where in a small window
	 * OrangeHRM's sticky top menu can cover it.
	 */
	private void clickOrCentre(WebElement element) {
		try {
			element.click();
		} catch (ElementClickInterceptedException e) {
			((JavascriptExecutor) driver()).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
			throw e;
		}
	}

	/** Replaces the field's text. WebElement.clear() doesn't reliably update OrangeHRM's Vue inputs, so select-all and delete instead. */
	protected void type(WebElement element, String text) {
		WebElement field = WaitUtils.waitForVisible(element);
		clearField(field);
		field.sendKeys(text);
	}

	protected void type(By locator, String text) {
		type(WaitUtils.waitForVisible(locator), text);
	}

	protected void clearField(WebElement field) {
		field.sendKeys(Keys.chord(selectAllModifier(), "a"), Keys.DELETE);
	}

	protected String text(WebElement element) {
		return WaitUtils.waitForVisible(element).getText().trim();
	}

	/**
	 * The visible text of the element. Found and read inside one wait, so if the page redraws the element
	 * in between (OrangeHRM often does after loading data), it is simply found again.
	 */
	protected String text(By locator) {
		return WaitUtils.getWait()
				.ignoring(StaleElementReferenceException.class)
				.until(d -> {
					WebElement element = d.findElement(locator);
					return element.isDisplayed() ? element.getText().trim() : null;
				});
	}

	/** The texts of all matching elements (possibly none), read again if the page redraws them meanwhile. */
	protected List<String> texts(By locator) {
		return WaitUtils.getWait()
				.ignoring(StaleElementReferenceException.class)
				.until(d -> d.findElements(locator).stream()
						.map(e -> e.getText().trim())
						.collect(Collectors.toList()));
	}

	protected boolean isDisplayed(By locator) {
		return driver().findElements(locator).stream().anyMatch(e -> {
			try {
				return e.isDisplayed();
			} catch (StaleElementReferenceException ex) {
				return false;
			}
		});
	}

	public String getCurrentUrl() {
		return driver().getCurrentUrl();
	}

	private Keys selectAllModifier() {
		Platform platform = ((RemoteWebDriver) driver()).getCapabilities().getPlatformName();
		return platform != null && platform.is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
	}
}
