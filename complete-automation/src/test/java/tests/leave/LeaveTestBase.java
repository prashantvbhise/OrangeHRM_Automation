package tests.leave;

import java.time.LocalDate;

import components.SideMenu;
import data.Employee;
import data.TestDataFactory;
import pages.leave.AddEntitlementPage;
import pages.leave.ApplyLeavePage;
import pages.leave.EmployeeEntitlementsPage;
import pages.leave.LeaveMenu;
import tests.pim.PimTestBase;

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
	 * Signs in as admin, adds an employee with a login, gives them {@code days} of the first leave type,
	 * and picks a working day for their leave, avoiding the holidays the site has now.
	 */
	protected EntitledEmployee addEmployeeWithEntitlement(String days) {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);
		String leaveType = addEntitlement(employee, days).leaveType();
		// Read the holidays each time: anyone can add one to the shared demo site
		LocalDate leaveDay = TestDataFactory.leaveDay(new LeaveMenu().openHolidays().getHolidayDates());
		return new EntitledEmployee(employee, leaveType, leaveDay);
	}

	/** As the signed-in admin, gives an employee {@code days} of the first leave type in the list. */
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
