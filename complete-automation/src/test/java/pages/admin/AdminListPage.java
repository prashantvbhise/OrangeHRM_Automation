package pages.admin;

import org.openqa.selenium.By;

import base.BasePage;
import components.ConfirmDialog;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * One of the Admin lists of names, such as Employment Status or Skills (see {@link AdminList}). Long lists, such as
 * Nationalities, are split into pages of 50: finding a record looks through every page.
 */
public class AdminListPage extends BasePage {

	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SAVE = By.xpath("//form//button[@type='submit' and normalize-space()='Save']");
	private static final String PAGINATION = "//nav[@aria-label='Pagination Navigation']";
	private static final By NEXT_PAGE = By.xpath(PAGINATION + "//button[.//i[contains(@class,'bi-chevron-right')]]");
	private static final By FIRST_PAGE = By.xpath(PAGINATION + "//button[normalize-space()='1']");

	private final AdminList list;
	private final OxdTable table = new OxdTable();

	public AdminListPage(AdminList list) {
		this.list = list;
	}

	public AdminListPage waitUntilLoaded() {
		WaitUtils.waitForVisible(By.xpath("//*[self::h5 or self::h6][normalize-space()=" + XPathUtil.literal(list.title()) + "]"));
		WaitUtils.waitForVisible(ADD);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	/** Adds a record and returns the confirmation message, e.g. "Successfully Saved". */
	public String add(String name) {
		click(ADD);
		return saveForm(name, false);
	}

	/** Renames a record through its edit form and returns the confirmation message. */
	public String rename(String name, String newName) {
		table.clickRowAction(find(name), OxdTable.EDIT_ICON);
		return saveForm(newName, true);
	}

	public boolean isListed(String name) {
		return find(name) >= 0;
	}

	/** Deletes a record and returns the confirmation message, e.g. "Successfully Deleted". */
	public String delete(String name) {
		int row = find(name);
		if (row < 0) {
			throw new IllegalArgumentException("'" + name + "' is not in " + list.title());
		}
		table.clickRowAction(row, OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	public AdminListPage deleteIfPresent(String name) {
		if (isListed(name)) {
			delete(name);
		}
		return this;
	}

	private String saveForm(String name, boolean editing) {
		By field = XPathUtil.inputByLabel(list.field());
		WaitUtils.waitForVisible(field);
		WaitUtils.waitForLoadersToDisappear();
		if (editing) {
			// The edit form fills the field in after it opens: wait for that, so it can't overwrite what is typed
			WaitUtils.getWait().until(d -> !d.findElement(field).getAttribute("value").isEmpty());
		}
		type(field, name);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	/** The row of {@code name}, turning pages from the first until it is found; -1, on the last page, if it isn't. */
	private int find(String name) {
		if (isDisplayed(FIRST_PAGE)) {
			click(FIRST_PAGE);
			WaitUtils.waitForLoadersToDisappear();
		}
		while (true) {
			int row = table.findRow(list.column(), name);
			if (row >= 0 || !isDisplayed(NEXT_PAGE)) {
				return row;
			}
			click(NEXT_PAGE);
			WaitUtils.waitForLoadersToDisappear();
		}
	}
}
