package utils;

import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

import api.ApiException;
import driver.DriverFactory;

/**
 * Looks at a failed test, and at its browser while that is still open, for signs that the shared demo site caused
 * the failure rather than the application or the test: the site ended the session, returned a server error, or was
 * still loading when a wait ran out. A cause found is shown in the report and the run summary, so those failures
 * can be told apart from real ones at a glance. No cause found means the failure needs looking at.
 */
public final class FailureDiagnosis {

	/** A likely cause: a short label for the report's categories, and an explanation. */
	public record Cause(String label, String explanation) {
	}

	/** What the browser showed when the test failed. */
	public record Diagnosis(String pageUrl, Optional<Cause> cause) {
	}

	private static final By LOADERS = By.cssSelector(".oxd-loading-spinner, .oxd-form-loader");

	private FailureDiagnosis() {
	}

	/**
	 * Diagnoses a failure. Call it before the browser is closed. {@code loginExpected} is true for tests whose page
	 * is the login page anyway (the auth tests), so being on it isn't taken as a sign of being signed out.
	 */
	public static Diagnosis diagnose(Throwable error, boolean loginExpected) {
		String url = "";
		String pageText = "";
		boolean loading = false;
		if (DriverFactory.hasDriver()) {
			try {
				WebDriver driver = DriverFactory.getDriver();
				url = driver.getCurrentUrl();
				pageText = driver.findElement(By.tagName("body")).getText();
				loading = driver.findElements(LOADERS).stream().anyMatch(FailureDiagnosis::isShown);
			} catch (WebDriverException e) {
				// The browser can't be read: diagnose from the error alone
			}
		}
		return new Diagnosis(url, cause(error, url, pageText, loading, loginExpected));
	}

	private static Optional<Cause> cause(Throwable error, String url, String pageText, boolean loading,
			boolean loginExpected) {
		String text = pageText.toLowerCase();
		if (text.contains("session expired")) {
			return cause("Site ended the session",
					"The site showed \"Session Expired\": it signed the user out during the test. On the shared demo"
							+ " this usually happens when the site is reset or busy, not because of the test.");
		}
		if (!loginExpected && url.contains("/auth/login")) {
			return cause("Site ended the session",
					"The browser was back on the login page: the session ended during the test.");
		}
		if (text.contains("internal server error") || text.contains("unexpected error") || text.contains("http error 5")) {
			return cause("Site server error", "The page showed a server error.");
		}
		Optional<ApiException> apiError = find(error, ApiException.class);
		if (apiError.isPresent() && apiError.get().getMessage().matches("(?s).*HTTP 5\\d\\d.*")) {
			return cause("Site server error", "The site's API returned a server error: " + apiError.get().getMessage());
		}
		if (find(error, TimeoutException.class).isPresent() && loading) {
			return cause("Site slow", "A wait ran out while the page was still loading: the site was slow.");
		}
		return Optional.empty();
	}

	private static Optional<Cause> cause(String label, String explanation) {
		return Optional.of(new Cause(label, explanation));
	}

	/** The error, or one of its causes, of the given type. */
	private static <T extends Throwable> Optional<T> find(Throwable error, Class<T> type) {
		for (Throwable t = error; t != null; t = t.getCause() == t ? null : t.getCause()) {
			if (type.isInstance(t)) {
				return Optional.of(type.cast(t));
			}
		}
		return Optional.empty();
	}

	private static boolean isShown(WebElement element) {
		try {
			return element.isDisplayed();
		} catch (WebDriverException e) {
			return false;
		}
	}
}
