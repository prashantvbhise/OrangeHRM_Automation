package pages.admin;

import org.openqa.selenium.By;

import base.BasePage;
import components.ConfirmDialog;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** Admin > Organization > Locations: the list (/admin/viewLocations), its filters and its add form (/admin/saveLocation). */
public class LocationsPage extends BasePage {

	public static final String COL_NAME = "Name";
	public static final String COL_CITY = "City";
	public static final String COL_COUNTRY = "Country";
	public static final String COL_EMPLOYEES = "Number of Employees";

	private static final By TITLE = By.xpath("//h5[normalize-space()='Locations']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By SEARCH = By.xpath("//button[@type='submit' and normalize-space()='Search']");
	private static final By SAVE = By.xpath("//form//button[@type='submit' and normalize-space()='Save']");

	private final OxdTable table = new OxdTable();

	public LocationsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/admin/viewLocations");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a location and returns the confirmation message, e.g. "Successfully Saved". */
	public String add(String name, String city, String country) {
		click(ADD);
		WaitUtils.waitForUrlToContain("/admin/saveLocation");
		type(XPathUtil.inputByLabel("Name"), name);
		type(XPathUtil.inputByLabel("City"), city);
		new OxdDropdown("Country").select(country);
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	/** Lists only the locations whose name contains {@code name}. */
	public LocationsPage searchByName(String name) {
		type(XPathUtil.inputByLabel("Name"), name);
		click(SEARCH);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	/** A cell of the row for location {@code name}, among the locations listed now. */
	public String getCellText(String name, String column) {
		return table.getCellText(row(name), column);
	}

	public boolean isListed(String name) {
		return table.findRow(COL_NAME, name) >= 0;
	}

	/** Deletes a location listed now and returns the confirmation message, e.g. "Successfully Deleted". */
	public String delete(String name) {
		table.clickRowAction(row(name), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/** Searches for the location and deletes it if it exists; for clean-up. */
	public void deleteIfPresent(String name) {
		if (searchByName(name).isListed(name)) {
			delete(name);
		}
	}

	private int row(String name) {
		int row = table.findRow(COL_NAME, name);
		if (row < 0) {
			throw new IllegalArgumentException("Location '" + name + "' is not listed");
		}
		return row;
	}
}
