package tests.leave;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;

import org.testng.annotations.Test;

import base.BaseTest;
import components.OxdDatePicker;
import data.TestDataFactory;
import pages.leave.HolidaysPage;
import pages.leave.LeaveTypesPage;
import utils.TestDataUtil;

/** Leave > Configure. Work Week and Leave Period are left alone: they are shared by everyone on the demo site. */
public class LeaveConfigurationTest extends BaseTest {

	@Test(groups = { "regression", "leave" }, description = "A leave type can be added, then deleted")
	public void leaveTypeCanBeAddedAndDeleted() {
		String name = TestDataUtil.uniqueName("LeaveType");
		cleanUpAfterTest("delete leave type " + name,
				() -> freshAdminSession().openLeaveMenu().openLeaveTypes().deleteLeaveTypeIfPresent(name));

		LeaveTypesPage leaveTypes = loginPage().loginAsAdmin().openLeaveMenu().openLeaveTypes();
		assertEquals(leaveTypes.addLeaveType(name), "Successfully Saved");
		assertTrue(leaveTypes.isListed(name), name + " should be listed after saving");

		assertEquals(leaveTypes.deleteLeaveType(name), "Successfully Deleted");
		assertFalse(leaveTypes.isListed(name), name + " should be gone after deleting");
	}

	@Test(groups = { "regression", "leave" }, description = "A holiday can be added, then deleted")
	public void holidayCanBeAddedAndDeleted() {
		String name = TestDataUtil.uniqueName("Holiday");
		// A Saturday, so the holiday changes no one's leave on the shared site
		LocalDate date = TestDataFactory.saturdayThisYear();
		cleanUpAfterTest("delete holiday " + name,
				() -> freshAdminSession().openLeaveMenu().openHolidays().deleteHolidayIfPresent(name));

		HolidaysPage holidays = loginPage().loginAsAdmin().openLeaveMenu().openHolidays();
		assertEquals(holidays.addHoliday(name, date), "Successfully Saved");
		assertTrue(holidays.isListed(name), name + " should be listed after saving");
		assertEquals(holidays.getCellText(name, HolidaysPage.COL_DATE), date.format(OxdDatePicker.format()));
		assertEquals(holidays.getCellText(name, HolidaysPage.COL_LENGTH), "Full Day");
		assertEquals(holidays.getCellText(name, HolidaysPage.COL_REPEATS_ANNUALLY), "No");

		assertEquals(holidays.deleteHoliday(name), "Successfully Deleted");
		assertFalse(holidays.isListed(name), name + " should be gone after deleting");
	}
}
