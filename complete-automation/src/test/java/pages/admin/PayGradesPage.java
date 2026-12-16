package pages.admin;

import org.openqa.selenium.By;

import base.BasePage;
import components.ConfirmDialog;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Admin > Job > Pay Grades: the list (/admin/viewPayGrades). Adding a grade opens its edit page, for currencies. */
public class PayGradesPage extends BasePage {

	public static final String COL_NAME = "Name";
	public static final String COL_CURRENCY = "Currency";

	private static final By TITLE = By.xpath("//h6[normalize-space()='Pay Grades']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SAVE = By.xpath("//form//button[@type='submit' and normalize-space()='Save']");

	private final OxdTable table = new OxdTable();

	public PayGradesPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/admin/viewPayGrades");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a pay grade; OrangeHRM then opens it, to add currencies. */
	public PayGradePage add(String name) {
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading("Add Pay Grade"));
		type(XPathUtil.inputByLabel("Name"), name);
		click(SAVE);
		// No toast to wait for: the new grade opens instead
		return new PayGradePage().waitUntilLoaded();
	}

	public boolean isListed(String name) {
		return table.findRow(COL_NAME, name) >= 0;
	}

	public String getCellText(String name, String column) {
		return table.getCellText(row(name), column);
	}

	/** Deletes a pay grade and returns the confirmation message, e.g. "Successfully Deleted". */
	public String delete(String name) {
		table.clickRowAction(row(name), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	public void deleteIfPresent(String name) {
		if (isListed(name)) {
			delete(name);
		}
	}

	private int row(String name) {
		int row = table.findRow(COL_NAME, name);
		if (row < 0) {
			throw new IllegalArgumentException("Pay grade '" + name + "' is not listed");
		}
		return row;
	}
}
