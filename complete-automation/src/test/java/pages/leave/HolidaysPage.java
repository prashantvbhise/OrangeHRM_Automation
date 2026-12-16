package pages.leave;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import org.openqa.selenium.By;

import components.ConfirmDialog;
import components.OxdDatePicker;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Leave > Configure > Holidays: the list (/leave/viewHolidayList), which shows the current leave
 * period's holidays by default, and its add form (/leave/saveHolidays).
 */
public class HolidaysPage extends LeaveBasePage {

	public static final String COL_NAME = "Name";
	public static final String COL_DATE = "Date";
	public static final String COL_LENGTH = "Full Day/ Half Day";
	public static final String COL_REPEATS_ANNUALLY = "Repeats Annually";

	private static final String LIST_URL = "/leave/viewHolidayList";
	private static final By LIST_TITLE = By.xpath("//h5[normalize-space()='Holidays']");
	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By FORM_TITLE = XPathUtil.heading("Add Holiday");
	private static final By NAME = XPathUtil.inputByLabel("Name");
	private static final By SAVE = By.xpath("//form//button[@type='submit']");

	private final OxdTable table = new OxdTable();

	public HolidaysPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain(LIST_URL);
		WaitUtils.waitForVisible(LIST_TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Adds a full-day holiday that does not repeat, and returns the confirmation message. */
	public String addHoliday(String name, LocalDate date) {
		click(ADD);
		WaitUtils.waitForVisible(FORM_TITLE);
		type(NAME, name);
		new OxdDatePicker("Date").setDate(date);
		click(XPathUtil.radioOption("Repeats Annually", "No"));
		click(SAVE);
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	/** The dates of the holidays listed (the current leave period's, unless the filter was changed). */
	public Set<LocalDate> getHolidayDates() {
		return table.getColumnValues(COL_DATE).stream()
				.map(date -> LocalDate.parse(date, OxdDatePicker.format()))
				.collect(Collectors.toSet());
	}

	public boolean isListed(String name) {
		return table.findRow(COL_NAME, name) >= 0;
	}

	/** A cell of the holiday called {@code name}. */
	public String getCellText(String name, String column) {
		return table.getCellText(rowOf(name), column);
	}

	/** Deletes a holiday and returns the confirmation message, e.g. "Successfully Deleted". */
	public String deleteHoliday(String name) {
		table.clickRowAction(rowOf(name), OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/** For clean-up, where the test may have deleted the holiday already. */
	public void deleteHolidayIfPresent(String name) {
		if (isListed(name)) {
			deleteHoliday(name);
		}
	}

	private int rowOf(String name) {
		int row = table.findRow(COL_NAME, name);
		if (row < 0) {
			throw new IllegalArgumentException("Holiday '" + name + "' is not in the list");
		}
		return row;
	}
}
