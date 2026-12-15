package pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

import common.BaseSeleniumPage;

public class HomePage extends BaseSeleniumPage {

	// The demo site's user name changes on every reset, so locate the name by its class, not its text
	@FindBy(css = "p.oxd-userdropdown-name")
	private WebElement welcomeText;

	@FindBy(xpath = "//button[@title='Assign Leave']")
	private WebElement btnAssignLeave;

	@FindBy(xpath = "//button[@title='Leave List']")
	private WebElement btnLeaveList;

	@FindBy(xpath = "//button[@title='Timesheets']")
	private WebElement btnTimesheets;

	@FindBy(xpath = "//button[@title='Apply Leave']")
	private WebElement btnApplyLeave;

	@FindBy(xpath = "//button[@title='My Leave']")
	private WebElement btnMyLeave;

	@FindBy(xpath = "//button[@title='My Timesheet']")
	private WebElement btnMyTimesheet;

	@FindBy(xpath = "//span[text()='Dashboard']")
	private WebElement btnDashboard;

	@FindBy(xpath = "//span[text()='PIM']")
	private WebElement btnPIM;

	@FindBy(xpath = "//span[text()='Leave']")
	private WebElement btnLeave;

	@FindBy(xpath = "//span[text()='Time']")
	private WebElement btnTime;

	@FindBy(xpath = "//span[text()='Admin']")
	private WebElement btnAdmin;

	public HomePage verifyWelcomeText() {
		//wait.until(ExpectedConditions.visibilityOf(welcomeText));
		waitForElementToAppear(welcomeText);
		Assert.assertFalse(welcomeText.getText().trim().isEmpty(), "Logged-in user name should be shown in the header");
		return this;
	}

	// Opens a Quick Launch link, waits until that page has loaded, then returns to the Dashboard
	// and waits until it has loaded, so the next Quick Launch button is looked for on the right page
	private HomePage clickQuickLaunchAndReturnToDashboard(WebElement quickLaunchButton) {
		waitForElementToAppear(quickLaunchButton);
		quickLaunchButton.click();
		waitForUrlToNotContain("/dashboard");
		waitForElementToAppear(btnDashboard);
		btnDashboard.click();
		waitForUrlToContain("/dashboard");
		return this;
	}

	public HomePage verifyClickingOnAssignLeave() {
		return clickQuickLaunchAndReturnToDashboard(btnAssignLeave);
	}

	public HomePage verifyClickingOnLeaveList() {
		return clickQuickLaunchAndReturnToDashboard(btnLeaveList);
	}

	public HomePage verifyClickingOnTimeSheets() {
		return clickQuickLaunchAndReturnToDashboard(btnTimesheets);
	}

	public HomePage verifyClickingOnApplyLeave() {
		return clickQuickLaunchAndReturnToDashboard(btnApplyLeave);
	}

	public HomePage verifyClickingOnMyLeave() {
		return clickQuickLaunchAndReturnToDashboard(btnMyLeave);
	}

	public HomePage verifyClickingOnMyTimesheets() {
		return clickQuickLaunchAndReturnToDashboard(btnMyTimesheet);
	}

	public AdminPage verifyClickingOnMenuAdmin() {
		waitForElementToAppear(btnAdmin);
		//wait.until(ExpectedConditions.visibilityOf(btnAdmin));
		btnAdmin.click();
		AdminPage ap= new AdminPage();
		return ap;

	}
}
