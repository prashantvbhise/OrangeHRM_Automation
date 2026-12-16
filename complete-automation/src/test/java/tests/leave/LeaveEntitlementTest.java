package tests.leave;

import static org.testng.Assert.assertEquals;

import java.time.LocalDate;

import org.testng.annotations.Test;

import components.OxdDatePicker;
import data.Employee;
import data.TestDataFactory;
import pages.leave.EmployeeEntitlementsPage;

public class LeaveEntitlementTest extends LeaveTestBase {

	@Test(groups = { "regression", "leave" }, description = "An entitlement is listed for the employee for the current leave period")
	public void entitlementIsAdded() {
		Employee employee = TestDataFactory.newEmployee();
		addAsAdmin(employee);

		EntitlementAdded added = addEntitlement(employee, "12.5");
		EmployeeEntitlementsPage entitlements = added.entitlements();

		// The demo site's leave period is the calendar year
		int year = LocalDate.now().getYear();
		assertEquals(entitlements.getRecordCount(), 1);
		assertEquals(entitlements.getTotal(), "12.50 Day(s)");
		assertEquals(entitlements.getCellText(added.leaveType(), EmployeeEntitlementsPage.COL_ENTITLEMENT_TYPE), "Added");
		assertEquals(entitlements.getCellText(added.leaveType(), EmployeeEntitlementsPage.COL_VALID_FROM),
				LocalDate.of(year, 1, 1).format(OxdDatePicker.format()));
		assertEquals(entitlements.getCellText(added.leaveType(), EmployeeEntitlementsPage.COL_VALID_TO),
				LocalDate.of(year, 12, 31).format(OxdDatePicker.format()));
		assertEquals(entitlements.getCellText(added.leaveType(), EmployeeEntitlementsPage.COL_DAYS), "12.5");
	}
}
