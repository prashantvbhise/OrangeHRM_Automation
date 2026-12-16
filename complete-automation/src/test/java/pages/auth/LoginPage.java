package pages.auth;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import base.BasePage;
import config.ConfigReader;
import pages.dashboard.DashboardPage;
import utils.WaitUtils;

public class LoginPage extends BasePage {

	private static final By ERROR_ALERT = By.cssSelector("p.oxd-alert-content-text");

	@FindBy(name = "username")
	private WebElement txtUsername;

	@FindBy(name = "password")
	private WebElement txtPassword;

	@FindBy(css = "button[type='submit']")
	private WebElement btnLogin;

	public LoginPage waitUntilLoaded() {
		WaitUtils.waitForVisible(txtUsername);
		return this;
	}

	public DashboardPage loginAs(String username, String password) {
		submit(username, password);
		return new DashboardPage().waitUntilLoaded();
	}

	/** Logs in with admin.username and admin.password from the config. */
	public DashboardPage loginAsAdmin() {
		return loginAs(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
	}

	/** Submits the form and stays on this page, for tests that expect the login to fail. */
	public LoginPage attemptLogin(String username, String password) {
		submit(username, password);
		return this;
	}

	/** The alert shown after a rejected login, e.g. "Invalid credentials". */
	public String getErrorMessage() {
		return text(ERROR_ALERT);
	}

	/** Messages under the fields after submitting them empty, e.g. ["Required", "Required"]. */
	public List<String> waitForFieldErrors() {
		WaitUtils.waitForVisible(By.cssSelector("span.oxd-input-field-error-message"));
		return getFieldErrors();
	}

	private void submit(String username, String password) {
		type(txtUsername, username);
		type(txtPassword, password);
		click(btnLogin);
	}
}
