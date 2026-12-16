package components;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import base.UiActions;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * A results table on an OrangeHRM page (it is built from divs, not a &lt;table&gt;).
 * Cells are read by column header, so tests don't depend on column positions. Row numbers start at 0.
 *
 * new OxdTable() uses the first table on the page, which suits list pages. Pages with several tables,
 * such as an employee's tabs (each has its own Attachments table), use OxdTable.inSection("Heading").
 */
public class OxdTable extends UiActions {

	public static final String DELETE_ICON = "bi-trash";
	public static final String EDIT_ICON = "bi-pencil-fill";
	public static final String VIEW_ICON = "bi-file-text-fill";

	private static final String TABLE = "div[@role='table' and contains(concat(' ', normalize-space(@class), ' '), ' oxd-table ')]";
	private static final By CELLS = By.cssSelector("div.oxd-table-cell");
	private static final Pattern COUNT = Pattern.compile("\\((\\d+)\\)");

	private final By headers;
	private final String rowsXpath;
	private final By rows;
	// "No Records Found", "(1) Record Found" or "(25) Records Found"
	private final By recordCount;

	public OxdTable() {
		this("(//" + TABLE + ")[1]", "(//span[contains(@class,'oxd-text') and contains(normalize-space(),'Found')])[1]");
	}

	private OxdTable(String tableXpath, String recordCountXpath) {
		this.headers = By.xpath(tableXpath + "//div[" + hasClass("oxd-table-header") + "]//div[" + hasClass("oxd-table-th") + "]");
		this.rowsXpath = tableXpath + "//div[" + hasClass("oxd-table-body") + "]//div[" + hasClass("oxd-table-card") + "]";
		this.rows = By.xpath(rowsXpath);
		this.recordCount = By.xpath(recordCountXpath);
	}

	// Whole class name only: contains(@class,'oxd-table-card') would also match the cells' oxd-table-card-cell-checkbox
	private static String hasClass(String name) {
		return "contains(concat(' ', normalize-space(@class), ' '), ' " + name + " ')";
	}

	/** The table under the section whose heading reads {@code heading}, e.g. "Assigned Supervisors". */
	public static OxdTable inSection(String heading) {
		String header = "//div[contains(@class,'orangehrm-action-header')][h6[normalize-space()=" + XPathUtil.literal(heading) + "]]";
		return new OxdTable(
				"(" + header + "/following::" + TABLE + ")[1]",
				"(" + header + "/following::span[contains(@class,'oxd-text') and contains(normalize-space(),'Found')])[1]");
	}

	public List<String> getHeaders() {
		WaitUtils.waitForLoadersToDisappear();
		// Wait for the headers themselves: on list pages the table frame is drawn before its headers
		WaitUtils.waitForVisible(headers);
		return texts(headers);
	}

	/** The count in the "(n) Records Found" line, or 0 for "No Records Found". Covers every page of results. */
	public int getRecordCount() {
		WaitUtils.waitForLoadersToDisappear();
		Matcher matcher = COUNT.matcher(text(recordCount));
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
	}

	/** Rows on the current page of results. */
	public int getRowCount() {
		waitForTable();
		return readAgainIfRedrawn(d -> d.findElements(rows).size());
	}

	public String getCellText(int row, String header) {
		int column = columnIndex(header);
		return readAgainIfRedrawn(d -> cell(d.findElements(rows).get(row), column).getText().trim());
	}

	public List<String> getColumnValues(String header) {
		int column = columnIndex(header);
		return readAgainIfRedrawn(d -> d.findElements(rows).stream()
				.map(r -> cell(r, column).getText().trim())
				.collect(Collectors.toList()));
	}

	/** The first row whose {@code header} cell reads exactly {@code value}, or -1 if there is none on this page. */
	public int findRow(String header, String value) {
		return getColumnValues(header).indexOf(value);
	}

	/** Clicks a row, which opens the record on list pages such as PIM's Employee List. */
	public void clickRow(int row) {
		waitForTable();
		click(By.xpath("(" + rowsXpath + ")[" + (row + 1) + "]"));
	}

	/** Clicks an action button in a row, by its icon class, e.g. OxdTable.DELETE_ICON. */
	public void clickRowAction(int row, String iconClass) {
		waitForTable();
		click(By.xpath("(" + rowsXpath + ")[" + (row + 1) + "]//button[.//i[contains(@class,'" + iconClass + "')]]"));
	}

	/** Clicks a labelled button in a row, e.g. "Approve" in the Leave List. */
	public void clickRowButton(int row, String buttonText) {
		waitForTable();
		click(By.xpath("(" + rowsXpath + ")[" + (row + 1) + "]//button[normalize-space()=" + XPathUtil.literal(buttonText) + "]"));
	}

	private void waitForTable() {
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.waitForVisible(headers);
	}

	/** Reads the table inside a wait, so rows redrawn mid-read are simply read again. */
	private <T> T readAgainIfRedrawn(Function<WebDriver, T> read) {
		waitForTable();
		return WaitUtils.getWait().ignoring(StaleElementReferenceException.class).until(read::apply);
	}

	private int columnIndex(String header) {
		List<String> all = getHeaders();
		int index = all.indexOf(header);
		if (index < 0) {
			throw new IllegalArgumentException("No column '" + header + "'. Columns are " + all);
		}
		return index;
	}

	private static WebElement cell(WebElement row, int column) {
		return row.findElements(CELLS).get(column);
	}
}
