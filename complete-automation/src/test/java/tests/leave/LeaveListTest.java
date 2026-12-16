package tests.leave;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;

import org.testng.annotations.Test;

import base.BaseTest;
import components.OxdDatePicker;
import pages.leave.LeaveListPage;

public class LeaveListTest extends BaseTest {

	@Test(groups = { "smoke", "regression", "leave" }, description = "Leave List can be filtered by a date range")
	public void filterByDateRange() {
		LocalDate from = LocalDate.now().withDayOfYear(1);
		LocalDate to = from.plusYears(1).minusDays(1);

		LeaveListPage leaveList = loginPage().loginAsAdmin().openLeave()
				.setDateRange(from, to)
				.search();

		assertEquals(leaveList.getFromDate(), from.format(OxdDatePicker.format()));
		assertEquals(leaveList.getToDate(), to.format(OxdDatePicker.format()));
		assertTrue(leaveList.getFieldErrors().isEmpty(), "Date range should be accepted, but got " + leaveList.getFieldErrors());
		assertTrue(leaveList.getRecordCount() >= 0);
	}
}
