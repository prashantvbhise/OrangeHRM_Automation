package pages.leave;

import base.UiActions;
import components.TopNavTabs;

/**
 * The Leave module's top menu. An ESS user sees Apply, My Leave, Entitlements and Reports;
 * an admin also sees Configure, Leave List and Assign Leave.
 */
public class LeaveMenu extends UiActions {

	private final TopNavTabs tabs = new TopNavTabs();

	public ApplyLeavePage openApply() {
		tabs.open("Apply");
		return new ApplyLeavePage().waitUntilLoaded();
	}

	public MyLeaveListPage openMyLeave() {
		tabs.open("My Leave");
		return new MyLeaveListPage().waitUntilLoaded();
	}

	public LeaveListPage openLeaveList() {
		tabs.open("Leave List");
		return new LeaveListPage().waitUntilLoaded();
	}

	public AssignLeavePage openAssignLeave() {
		tabs.open("Assign Leave");
		return new AssignLeavePage().waitUntilLoaded();
	}

	public AddEntitlementPage openAddEntitlement() {
		tabs.openMenu("Entitlements", "Add Entitlements");
		return new AddEntitlementPage().waitUntilLoaded();
	}

	public EmployeeEntitlementsPage openEmployeeEntitlements() {
		tabs.openMenu("Entitlements", "Employee Entitlements");
		return new EmployeeEntitlementsPage().waitUntilLoaded();
	}

	public LeaveTypesPage openLeaveTypes() {
		tabs.openMenu("Configure", "Leave Types");
		return new LeaveTypesPage().waitUntilLoaded();
	}

	public HolidaysPage openHolidays() {
		tabs.openMenu("Configure", "Holidays");
		return new HolidaysPage().waitUntilLoaded();
	}
}
