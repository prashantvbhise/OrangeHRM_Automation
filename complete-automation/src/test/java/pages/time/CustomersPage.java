package pages.time;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Time > Project Info > Customers: the list (/time/viewCustomers) and its add form (/time/addCustomer). */
public class CustomersPage extends TimeBasePage {

	public static final String COL_NAME = "Name";
	public static final String COL_DESCRIPTION = "Description";

	private static final String LIST_URL = "/time/viewCustomers";
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By NAME = XPathUtil.inputByLabel("Name");
	private static final By DESCRIPTION = XPathUtil.textareaByLabel("Description");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public CustomersPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(LIST_URL);
		WaitUtils.waitForVisible(XPathUtil.heading("Customers"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a customer and returns the confirmation message, e.g. "Successfully Saved". */
	public String addCustomer(String name, String description) {
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading("Add Customer"));
		type(NAME, name);
		type(DESCRIPTION, description);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	public boolean isListed(String name) {
		return table.findRow(COL_NAME, name) >= 0;
	}

	public String getDescription(String name) {
		return table.getCellText(rowOf(name), COL_DESCRIPTION);
	}

	/**
	 * Deletes a customer and returns the message shown. OrangeHRM refuses while the customer has projects
	 * with time logged against them, so this does not insist on success.
	 */
	public String deleteCustomer(String name) {
		table.clickRowAction(rowOf(name), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForMessage();
		WaitUtils.waitForReload();
		return message;
	}

	/** For clean-up, where the test may have deleted the customer already. */
	public void deleteCustomerIfPresent(String name) {
		if (isListed(name)) {
			deleteCustomer(name);
		}
	}

	private int rowOf(String name) {
		int row = table.findRow(COL_NAME, name);
		if (row < 0) {
			throw new IllegalArgumentException("Customer '" + name + "' is not in the list");
		}
		return row;
	}
}
