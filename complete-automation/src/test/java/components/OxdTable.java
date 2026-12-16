package components;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import base.UiActions;
import utils.WaitUtils;

/**
 * The results table on OrangeHRM list pages (it is built from divs, not a &lt;table&gt;).
 * Cells are read by column header, so tests don't depend on column positions.
 * Row numbers start at 0.
 */
public class OxdTable extends UiActions {

	public static final String DELETE_ICON = "bi-trash";
	public static final String EDIT_ICON = "bi-pencil-fill";

	private static final By HEADERS = By.cssSelector("div.oxd-table-header div.oxd-table-th");
	private static final By ROWS = By.cssSelector("div.oxd-table-body div.oxd-table-card");
	private static final By CELLS = By.cssSelector("div.oxd-table-cell");
	// "No Records Found", "(1) Record Found" or "(25) Records Found"
	private static final By RECORD_COUNT = By.xpath("//span[contains(@class,'oxd-text') and contains(normalize-space(),'Found')]");
	private static final Pattern COUNT = Pattern.compile("\\((\\d+)\\)");

	public List<String> getHeaders() {
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.waitForVisible(HEADERS);
		return texts(HEADERS);
	}

	/** The count in the "(n) Records Found" line, or 0 for "No Records Found". Covers every page of results. */
	public int getRecordCount() {
		WaitUtils.waitForLoadersToDisappear();
		Matcher matcher = COUNT.matcher(text(RECORD_COUNT));
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
	}

	/** Rows on the current page of results. */
	public int getRowCount() {
		return rows().size();
	}

	public String getCellText(int row, String header) {
		return cell(rows().get(row), columnIndex(header)).getText().trim();
	}

	public List<String> getColumnValues(String header) {
		int column = columnIndex(header);
		return rows().stream().map(r -> cell(r, column).getText().trim()).collect(Collectors.toList());
	}

	/** The first row whose {@code header} cell reads exactly {@code value}, or -1 if there is none on this page. */
	public int findRow(String header, String value) {
		List<String> values = getColumnValues(header);
		return values.indexOf(value);
	}

	/** Clicks a row, which opens the record on list pages such as PIM's Employee List. */
	public void clickRow(int row) {
		click(rows().get(row));
	}

	/** Clicks an action button in a row, by its icon class, e.g. OxdTable.DELETE_ICON. */
	public void clickRowAction(int row, String iconClass) {
		WebElement button = rows().get(row).findElement(By.xpath(".//button[.//i[contains(@class,'" + iconClass + "')]]"));
		click(button);
	}

	private List<WebElement> rows() {
		WaitUtils.waitForLoadersToDisappear();
		return driver().findElements(ROWS);
	}

	private int columnIndex(String header) {
		List<String> headers = getHeaders();
		int index = headers.indexOf(header);
		if (index < 0) {
			throw new IllegalArgumentException("No column '" + header + "'. Columns are " + headers);
		}
		return index;
	}

	private static WebElement cell(WebElement row, int column) {
		return row.findElements(CELLS).get(column);
	}
}
