package pages.claim;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Claim > Configuration > Events (/claim/viewEvents) or Expense Types (/claim/viewExpense): a list of names
 * with an add form. The two pages work the same way, so one class covers both.
 */
public class ClaimConfigListPage extends ClaimBasePage {

	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final String listUrl;
	private final String title;
	private final String addFormTitle;
	private final String nameLabel;
	private final OxdTable table = new OxdTable();

	private ClaimConfigListPage(String listUrl, String title, String addFormTitle, String nameLabel) {
		this.listUrl = listUrl;
		this.title = title;
		this.addFormTitle = addFormTitle;
		this.nameLabel = nameLabel;
	}

	public static ClaimConfigListPage events() {
		return new ClaimConfigListPage("/claim/viewEvents", "Events", "Add Event", "Event Name");
	}

	public static ClaimConfigListPage expenseTypes() {
		return new ClaimConfigListPage("/claim/viewExpense", "Expense Types", "Add Expense Type", "Name");
	}

	public ClaimConfigListPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(listUrl);
		WaitUtils.waitForVisible(By.xpath("//h5[normalize-space()=" + XPathUtil.literal(title) + "]"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds an active entry and returns the message, e.g. "Successfully Saved". Ends back on the list. */
	public String add(String name) {
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading(addFormTitle));
		type(XPathUtil.inputByLabel(nameLabel), name);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	public boolean isListed(String name) {
		return table.findRow(nameLabel, name) >= 0;
	}

	/** Deletes an entry and returns the message, e.g. "Successfully Deleted". */
	public String delete(String name) {
		int row = table.findRow(nameLabel, name);
		if (row < 0) {
			throw new IllegalArgumentException("'" + name + "' is not in the " + title + " list");
		}
		table.clickRowAction(row, OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForReload();
		return message;
	}

	/** For clean-up, where the test may have deleted the entry already. */
	public void deleteIfPresent(String name) {
		if (isListed(name)) {
			delete(name);
		}
	}
}
