package pages.pim;

import java.util.List;

import base.BasePage;
import components.OxdTable;
import utils.WaitUtils;

/** PIM > Reports (/pim/viewDefinedPredefinedReports): the list of employee reports. */
public class PimReportsPage extends BasePage {

	public static final String COL_NAME = "Name";

	private final OxdTable table = new OxdTable();

	public PimReportsPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/pim/viewDefinedPredefinedReports");
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	public List<String> getReportNames() {
		return table.getColumnValues(COL_NAME);
	}

	/** Opens a report to view it. (Only views: the reports are shared by everyone using the demo site.) */
	public ReportViewPage view(String reportName) {
		int row = table.findRow(COL_NAME, reportName);
		if (row < 0) {
			throw new IllegalArgumentException("No report named " + reportName);
		}
		table.clickRowAction(row, OxdTable.VIEW_ICON);
		return new ReportViewPage().waitUntilLoaded();
	}
}
