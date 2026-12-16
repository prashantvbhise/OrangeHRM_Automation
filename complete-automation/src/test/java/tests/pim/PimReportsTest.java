package tests.pim;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.pim.PimReportsPage;
import pages.pim.ReportViewPage;

public class PimReportsTest extends BaseTest {

	@Test(groups = { "smoke", "regression", "pim" }, description = "A PIM report opens and shows its columns")
	public void reportCanBeViewed() {
		PimReportsPage reports = loginPage().loginAsAdmin().openPim().openReports();
		List<String> names = reports.getReportNames();
		assertFalse(names.isEmpty(), "There should be at least one report");

		// The demo's reports change, so view whichever is listed first
		ReportViewPage report = reports.view(names.get(0));

		assertEquals(report.getTitle(), names.get(0));
		assertFalse(report.getColumnHeaders().isEmpty(), "The report should have columns");
		assertTrue(report.getRecordCount() >= 0);
	}
}
