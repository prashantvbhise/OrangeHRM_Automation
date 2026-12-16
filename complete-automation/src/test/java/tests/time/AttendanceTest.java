package tests.time;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;

import org.testng.annotations.Test;

import components.OxdDatePicker;
import data.Employee;
import data.TestDataFactory;
import pages.time.MyAttendanceRecordsPage;
import pages.time.PunchInOutPage;
import tests.pim.PimTestBase;

public class AttendanceTest extends PimTestBase {

	@Test(groups = { "regression", "time" }, description = "An employee punches in and out, and sees the record in My Records")
	public void employeeCanPunchInAndOut() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);

		PunchInOutPage punch = switchUser(employee.getUsername(), employee.getPassword()).openTime().openPunchInOut();
		assertFalse(punch.isPunchedIn(), "A new employee should start punched out");

		punch.punchIn("Started work");
		assertTrue(punch.isPunchedIn());
		// The browser's date, as the form fills it in
		assertTrue(punch.getPunchedInTime().startsWith(LocalDate.now().format(OxdDatePicker.format())),
				"Punched in at " + punch.getPunchedInTime());

		punch.punchOut("Finished work");
		assertFalse(punch.isPunchedIn());

		MyAttendanceRecordsPage records = punch.timeMenu().openMyAttendanceRecords().view();
		assertEquals(records.getRecordCount(), 1);
		assertEquals(records.getCellText(0, MyAttendanceRecordsPage.COL_PUNCH_IN_NOTE), "Started work");
		assertEquals(records.getCellText(0, MyAttendanceRecordsPage.COL_PUNCH_OUT_NOTE), "Finished work");
		// Punched out within the same minute or two
		assertEquals(records.getCellText(0, MyAttendanceRecordsPage.COL_DURATION), "0.00");
	}
}
