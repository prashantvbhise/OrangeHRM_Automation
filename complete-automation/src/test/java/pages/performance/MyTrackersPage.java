package pages.performance;

import components.OxdTable;

/** Performance > My Trackers (/performance/viewMyPerformanceTrackerList): the trackers kept on the signed-in employee. */
public class MyTrackersPage extends PerformanceBasePage {

	public static final String COL_TRACKER = "Tracker";

	private final OxdTable table = new OxdTable();

	public MyTrackersPage waitUntilLoaded() {
		waitForList("/performance/viewMyPerformanceTrackerList", "My Performance Trackers");
		return this;
	}

	public boolean isListed(String tracker) {
		return table.findRow(COL_TRACKER, tracker) >= 0;
	}
}
