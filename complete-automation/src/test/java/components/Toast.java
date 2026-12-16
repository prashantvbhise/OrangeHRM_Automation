package components;

import org.openqa.selenium.By;

import base.UiActions;
import utils.WaitUtils;

/** The pop-up message shown after saving or deleting, e.g. "Successfully Saved". */
public class Toast extends UiActions {

	private static final By TOAST = By.cssSelector("div.oxd-toast");
	private static final By MESSAGE = By.cssSelector("div.oxd-toast p.oxd-text--toast-message");
	private static final By SUCCESS_MESSAGE = By.cssSelector("div.oxd-toast--success p.oxd-text--toast-message");

	/** Waits for any toast and returns its message. */
	public String waitForMessage() {
		return text(MESSAGE);
	}

	/**
	 * Waits for a success toast and returns its message. Times out if an error toast is shown instead.
	 * Reads the success toast itself: an earlier toast, such as "No Records Found", may still be showing.
	 */
	public String waitForSuccess() {
		return text(SUCCESS_MESSAGE);
	}

	public void waitUntilGone() {
		WaitUtils.waitForInvisible(TOAST);
	}
}
