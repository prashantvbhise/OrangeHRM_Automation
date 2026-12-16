package pages.pim;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;

import base.BasePage;
import utils.WaitUtils;

/**
 * A report being viewed (/pim/displayPredefinedReport/N). Reports use their own grid
 * (oxd-report-table), not the table used by list pages, so OxdTable doesn't apply here.
 */
public class ReportViewPage extends BasePage {

	private static final By REPORT = By.cssSelector("div.oxd-report-table");
	private static final By TITLE = By.cssSelector("h6.orangehrm-main-title");
	private static final By HEADER_CELLS = By.cssSelector("div.oxd-report-table .rgHeaderCell");
	private static final By COUNT = By.cssSelector("div.oxd-report-table span.oxd-text--count");
	private static final Pattern NUMBER = Pattern.compile("\\((\\d+)\\)");

	public ReportViewPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/pim/displayPredefinedReport");
		WaitUtils.waitForVisible(REPORT);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public String getTitle() {
		return text(TITLE);
	}

	public List<String> getColumnHeaders() {
		WaitUtils.waitForVisible(HEADER_CELLS);
		return texts(HEADER_CELLS);
	}

	/** The number in "(n) Records Found", or 0 if there are none. */
	public int getRecordCount() {
		Matcher matcher = NUMBER.matcher(text(COUNT));
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
	}
}
