package tests.leave;

import java.time.LocalDate;
import java.util.Set;

import api.LeaveApi;
import api.RecordType;
import api.Records;
import components.SideMenu;
import data.Employee;
import data.TestDataFactory;
import pages.leave.AddEntitlementPage;
import pages.leave.ApplyLeavePage;
import pages.leave.EmployeeEntitlementsPage;
import tests.pim.PimTestBase;
import utils.TestDataUtil;

/**
 * Shared set-up for Leave tests. Each test gets its own new employee, with an ESS login and an
 * entitlement, so its leave requests never meet anyone else's on the shared demo site.
 * The employee is deleted after the test, which also removes their leave.
 */
public abstract class LeaveTestBase extends PimTestBase {

	/**
	 * An employee who has days of {@code leaveType} in the current leave period, and a working day
	 * they can take it on.
	 */
	protected record EntitledEmployee(Employee employee, String leaveType, LocalDate leaveDay) {

		public String lastName() {
			return employee.getLastName();
		}
	}

	/** An entitlement just saved, and the employee's entitlements page that OrangeHRM shows next. */
	protected record EntitlementAdded(String leaveType, EmployeeEntitlementsPage entitlements) {
	}

	/**
	 * Adds an employee with a login and gives them {@code days} of a leave type (both through the API), picks a
	 * working day for their leave that avoids the holidays the site has now, then signs in as admin and opens Leave.
	 */
	protected EntitledEmployee addEmployeeWithEntitlement(String days) {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		int empNumber = addEmployee(employee);
		// Not a leave type another test made: it may be deleted while this test runs
		Records.Named leaveType = Records.find(RecordType.LEAVE_TYPES, name -> !TestDataUtil.isTestName(name)).get(0);
		LeaveApi.addEntitlement(empNumber, leaveType.id(), days);
		// Read the holidays each time: anyone can add one to the shared demo site
		LeaveApi.Period period = LeaveApi.currentPeriod();
		LocalDate leaveDay = TestDataFactory.leaveDay(Set.copyOf(LeaveApi.holidayDates(period.start(), period.end())));
		loginPage().loginAsAdmin().openLeaveMenu();
		return new EntitledEmployee(employee, leaveType.name(), leaveDay);
	}

	/** Through the screens, as the signed-in admin, gives an employee {@code days} of the first leave type listed. */
	protected EntitlementAdded addEntitlement(Employee employee, String days) {
		AddEntitlementPage form = new SideMenu().openLeave().openAddEntitlement().selectEmployee(employee.getLastName());
		String leaveType = form.selectFirstLeaveType();
		return new EntitlementAdded(leaveType, form.enterEntitlement(days).save());
	}

	/** Signs out the admin, signs in as the employee and opens Apply Leave. */
	protected ApplyLeavePage signInAndOpenApply(Employee employee) {
		return switchUser(employee.getUsername(), employee.getPassword()).openLeaveMenu().openApply();
	}
}
