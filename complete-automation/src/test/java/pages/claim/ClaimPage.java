package pages.claim;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;

import components.OxdDatePicker;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * One claim: /claim/submitClaim/id/N when the employee opens it, /claim/assignClaim/id/N when an admin does.
 * Shows the claim's details, its expenses and attachments, and the buttons for what can be done next.
 */
public class ClaimPage extends ClaimBasePage {

	public static final String INITIATED = "Initiated";
	public static final String SUBMITTED = "Submitted";
	public static final String REJECTED = "Rejected";

	public static final String COL_EXPENSE_TYPE = "Expense Type";
	public static final String COL_DATE = "Date";
	public static final String COL_NOTE = "Note";

	private static final String EXPENSES = "Expenses";
	private static final By REFERENCE_ID = XPathUtil.inputByLabel("Reference Id");
	private static final By STATUS = XPathUtil.inputByLabel("Status");
	private static final By EVENT = XPathUtil.inputByLabel("Event");
	private static final By TOTAL = By.xpath("//*[starts-with(normalize-space(),'Total Amount')]");
	private static final By ADD_EXPENSE = By.xpath("(//h6[normalize-space()='" + EXPENSES + "']/following::button[normalize-space()='Add'])[1]");
	private static final By DIALOG = By.cssSelector("div.oxd-dialog-sheet");
	private static final By DIALOG_SAVE = By.xpath("//div[contains(@class,'oxd-dialog-sheet')]//button[@type='submit']");
	private static final By BUTTONS = By.cssSelector("button.orangehrm-sm-button");
	private static final Pattern AMOUNT = Pattern.compile(":\\s*([\\d,]+\\.\\d{2})");

	/** Waits for the claim to load: its reference id is filled in once it has. */
	public ClaimPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/id/");
		WaitUtils.waitForVisible(XPathUtil.heading(EXPENSES));
		WaitUtils.getWait().until(d -> !value(REFERENCE_ID).isEmpty() && !value(STATUS).isEmpty());
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public String getReferenceId() {
		return value(REFERENCE_ID);
	}

	public String getStatus() {
		return value(STATUS);
	}

	public String getEvent() {
		return value(EVENT);
	}

	/** The total of the expenses, as shown, e.g. "1,234.50". */
	public String getTotalAmount() {
		Matcher matcher = AMOUNT.matcher(text(TOTAL));
		return matcher.find() ? matcher.group(1) : "";
	}

	/** Adds an expense from the claim's Add Expense dialog and returns the message, e.g. "Successfully Saved". */
	public String addExpense(String expenseType, LocalDate date, String amount, String note) {
		int before = expenses().getRecordCount();
		click(ADD_EXPENSE);
		WaitUtils.waitForVisible(DIALOG);
		new OxdDropdown("Expense Type").select(expenseType);
		new OxdDatePicker("Date").setDate(date);
		type(XPathUtil.inputByLabel("Amount"), amount);
		type(XPathUtil.textareaByLabel("Note"), note);
		click(DIALOG_SAVE);
		String message = toast().waitForSuccess();
		WaitUtils.waitForInvisible(DIALOG);
		WaitUtils.getWait().until(d -> expenses().getRecordCount() > before);
		return message;
	}

	public int getExpenseCount() {
		return expenses().getRecordCount();
	}

	public String getExpenseCell(int row, String column) {
		return expenses().getCellText(row, column);
	}

	/** The buttons at the foot of the claim, e.g. [Back, Cancel, Submit] or [Back, Reject, Approve]. */
	public List<String> getAvailableActions() {
		WaitUtils.waitForLoadersToDisappear();
		return texts(BUTTONS);
	}

	/** The employee sends the claim for approval. */
	public ClaimPage submit() {
		return act("Submit");
	}

	public ClaimPage approve() {
		return act("Approve");
	}

	public ClaimPage reject() {
		return act("Reject");
	}

	private ClaimPage act(String button) {
		String before = getStatus();
		click(By.xpath("//button[normalize-space()=" + XPathUtil.literal(button) + "]"));
		toast().waitForSuccess();
		// The claim is redrawn with its new status
		WaitUtils.getWait().ignoring(StaleElementReferenceException.class).until(d -> {
			String status = value(STATUS);
			return !status.isEmpty() && !status.equals(before);
		});
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	private OxdTable expenses() {
		return OxdTable.inSection(EXPENSES);
	}

	private String value(By locator) {
		return WaitUtils.waitForVisible(locator).getDomProperty("value");
	}
}
