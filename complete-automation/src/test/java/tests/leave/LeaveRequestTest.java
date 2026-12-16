package tests.leave;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;

import org.testng.annotations.Test;

import components.OxdDatePicker;
import data.LeaveRequest;
import data.LeaveStatus;
import data.TestDataFactory;
import pages.leave.ApplyLeavePage;
import pages.leave.LeaveListPage;
import pages.leave.MyLeaveListPage;

/** End-to-end: an employee applies for leave, then an admin approves or rejects it, or the employee cancels it. */
public class LeaveRequestTest extends LeaveTestBase {

	private static final String SAVED = "Successfully Saved";
	private static final String UPDATED = "Successfully Updated";

	@Test(groups = { "regression", "leave", "e2e" }, description = "An employee's leave request waits for approval, and an admin approves it")
	public void leaveRequestIsApproved() {
		EntitledEmployee employee = addEmployeeWithEntitlement("10");
		LocalDate day = TestDataFactory.leaveDay();

		ApplyLeavePage apply = signInAndOpenApply(employee.employee());
		assertTrue(apply.getLeaveTypes().contains(employee.leaveType()),
				"The employee should be able to apply for " + employee.leaveType() + ", the type they are entitled to");
		assertEquals(apply.apply(LeaveRequest.oneDay(employee.leaveType(), day, "Family event")), SAVED);

		MyLeaveListPage myLeave = apply.leaveMenu().openMyLeave();
		assertEquals(myLeave.getRecordCount(), 1);
		assertEquals(myLeave.getCellText(0, MyLeaveListPage.COL_DATE), day.format(OxdDatePicker.format()));
		assertEquals(myLeave.getCellText(0, MyLeaveListPage.COL_LEAVE_TYPE), employee.leaveType());
		assertEquals(myLeave.getStatus(0), LeaveStatus.PENDING_APPROVAL);
		// Pending leave already counts against the balance
		assertEquals(myLeave.getCellText(0, MyLeaveListPage.COL_LEAVE_BALANCE), "9.00");

		LeaveListPage leaveList = freshAdminSession().openLeave().searchForEmployee(employee.lastName());
		assertEquals(leaveList.getRecordCount(), 1, "The request should wait in the admin's Leave List");
		assertEquals(leaveList.getCellText(0, LeaveListPage.COL_COMMENTS), "Family event");
		assertEquals(leaveList.approve(0), UPDATED);

		String approved = LeaveStatus.approvedStatusFor(day);
		leaveList.addLeaveStatus(approved).search();
		assertEquals(leaveList.getRecordCount(), 1);
		assertEquals(leaveList.getStatus(0), approved);
		assertEquals(leaveList.getCellText(0, LeaveListPage.COL_LEAVE_BALANCE), "9.00");
	}

	@Test(groups = { "regression", "leave", "e2e" }, description = "An admin rejects a leave request, and its day returns to the balance")
	public void leaveRequestIsRejected() {
		EntitledEmployee employee = addEmployeeWithEntitlement("10");
		LocalDate day = TestDataFactory.leaveDay();
		assertEquals(signInAndOpenApply(employee.employee()).apply(LeaveRequest.oneDay(employee.leaveType(), day, "Short trip")), SAVED);

		LeaveListPage leaveList = freshAdminSession().openLeave().searchForEmployee(employee.lastName());
		assertEquals(leaveList.getRecordCount(), 1);
		assertEquals(leaveList.reject(0), UPDATED);

		leaveList.addLeaveStatus(LeaveStatus.REJECTED).search();
		assertEquals(leaveList.getRecordCount(), 1);
		assertEquals(leaveList.getStatus(0), LeaveStatus.REJECTED);
		assertEquals(leaveList.getCellText(0, LeaveListPage.COL_LEAVE_BALANCE), "10.00");
	}

	@Test(groups = { "regression", "leave", "e2e" }, description = "An employee cancels their own pending leave request")
	public void pendingRequestCanBeCancelled() {
		EntitledEmployee employee = addEmployeeWithEntitlement("10");
		LocalDate day = TestDataFactory.leaveDay();
		ApplyLeavePage apply = signInAndOpenApply(employee.employee());
		assertEquals(apply.apply(LeaveRequest.oneDay(employee.leaveType(), day, "Plans changed")), SAVED);

		MyLeaveListPage myLeave = apply.leaveMenu().openMyLeave();
		assertEquals(myLeave.getStatus(0), LeaveStatus.PENDING_APPROVAL);
		assertEquals(myLeave.cancel(0), UPDATED);

		myLeave.search();
		assertEquals(myLeave.getRecordCount(), 1);
		assertEquals(myLeave.getStatus(0), LeaveStatus.CANCELLED);
		assertEquals(myLeave.getCellText(0, MyLeaveListPage.COL_LEAVE_BALANCE), "10.00");
	}
}
