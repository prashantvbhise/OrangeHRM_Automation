package tests.leave;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;

import org.testng.annotations.Test;

import data.LeaveRequest;
import data.LeaveStatus;
import data.TestDataFactory;
import pages.leave.AssignLeavePage;
import pages.leave.LeaveListPage;
import pages.leave.LeaveMenu;

public class AssignLeaveTest extends LeaveTestBase {

	@Test(groups = { "regression", "leave" }, description = "Leave an admin assigns needs no approval")
	public void assignedLeaveIsApproved() {
		EntitledEmployee employee = addEmployeeWithEntitlement("10");
		LocalDate day = TestDataFactory.leaveDay();

		AssignLeavePage assign = new LeaveMenu().openAssignLeave();
		assertEquals(assign.assign(employee.lastName(), LeaveRequest.oneDay(employee.leaveType(), day, "Assigned by admin")),
				"Successfully Saved");

		String approved = LeaveStatus.approvedStatusFor(day);
		LeaveListPage leaveList = assign.leaveMenu().openLeaveList().addLeaveStatus(approved).searchForEmployee(employee.lastName());
		assertEquals(leaveList.getRecordCount(), 1);
		assertEquals(leaveList.getStatus(0), approved);
		assertEquals(leaveList.getCellText(0, LeaveListPage.COL_NUMBER_OF_DAYS), "1.00");
		assertEquals(leaveList.getCellText(0, LeaveListPage.COL_LEAVE_BALANCE), "9.00");
	}

	@Test(groups = { "regression", "leave" }, description = "Leave that overlaps an employee's existing leave is refused")
	public void overlappingLeaveIsRefused() {
		EntitledEmployee employee = addEmployeeWithEntitlement("10");
		LeaveRequest request = LeaveRequest.oneDay(employee.leaveType(), TestDataFactory.leaveDay(), "First request");

		assertEquals(new LeaveMenu().openAssignLeave().assign(employee.lastName(), request), "Successfully Saved");

		AssignLeavePage again = new LeaveMenu().openAssignLeave();
		assertEquals(again.assign(employee.lastName(), request), "Failed to Submit");
		assertTrue(again.isOverlapShown(), "The overlapping request should be listed");
	}
}
