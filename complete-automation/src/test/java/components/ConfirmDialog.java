package components;

import org.openqa.selenium.By;

import base.UiActions;
import utils.WaitUtils;

/** The "Are you Sure?" dialog shown before deleting. */
public class ConfirmDialog extends UiActions {

	private static final By DIALOG = By.cssSelector("div.orangehrm-dialog-popup");
	private static final By MESSAGE = By.cssSelector("div.orangehrm-dialog-popup div.orangehrm-text-center-align p");
	private static final By CONFIRM = By.cssSelector("div.orangehrm-dialog-popup button.oxd-button--label-danger");
	private static final By CANCEL = By.cssSelector("div.orangehrm-dialog-popup button.oxd-button--ghost");

	public String getMessage() {
		return text(MESSAGE);
	}

	public void confirm() {
		click(CONFIRM);
		WaitUtils.waitForInvisible(DIALOG);
	}

	public void cancel() {
		click(CANCEL);
		WaitUtils.waitForInvisible(DIALOG);
	}
}
