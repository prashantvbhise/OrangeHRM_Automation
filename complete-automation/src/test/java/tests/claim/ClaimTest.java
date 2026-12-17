package tests.claim;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.testng.annotations.Test;

import api.RecordType;
import api.Records;
import components.OxdDatePicker;
import pages.claim.ClaimConfigListPage;
import pages.claim.ClaimListPage;
import pages.claim.ClaimPage;
import utils.TestDataUtil;

/**
 * Claim: events and expense types, and claims going from the employee to the admin and back. Each test uses
 * its own employee, event and expense type. OrangeHRM has no way to delete a claim: deleting the employee
 * takes their claims out of Employee Claims' default view.
 */
public class ClaimTest extends ClaimTestBase {

	@Test(groups = { "regression", "claim" }, description = "An event and an expense type can be added, offered on claims, and deleted")
	public void eventAndExpenseTypeCanBeAddedAndDeleted() {
		String event = TestDataUtil.uniqueName("Event");
		String expenseType = TestDataUtil.uniqueName("Expense");
		cleanUpAfterTest("delete expense type " + expenseType, () -> Records.deleteNamed(RecordType.EXPENSE_TYPES, expenseType));
		cleanUpAfterTest("delete event " + event, () -> Records.deleteNamed(RecordType.CLAIM_EVENTS, event));

		ClaimConfigListPage events = loginPage().loginAsAdmin().openClaim().openEvents();
		assertEquals(events.add(event), "Successfully Saved");
		assertTrue(events.isListed(event), event + " should be listed");
		assertTrue(claimMenu().openSubmitClaim().getEvents().contains(event), "Submit Claim should offer " + event);

		ClaimConfigListPage expenseTypes = claimMenu().openExpenseTypes();
		assertEquals(expenseTypes.add(expenseType), "Successfully Saved");
		assertTrue(expenseTypes.isListed(expenseType), expenseType + " should be listed");
		assertEquals(expenseTypes.delete(expenseType), "Successfully Deleted");
		assertFalse(expenseTypes.isListed(expenseType), expenseType + " should be gone");

		events = claimMenu().openEvents();
		assertEquals(events.delete(event), "Successfully Deleted");
		assertFalse(events.isListed(event), event + " should be gone");
		assertFalse(claimMenu().openSubmitClaim().getEvents().contains(event), "Submit Claim should no longer offer " + event);
	}

	@Test(groups = { "regression", "claim", "e2e" }, description = "An employee's claim is submitted with its expenses, and an admin approves it")
	public void claimIsSubmittedAndApproved() {
		ClaimSetup setup = addEmployeeAndClaimTypes();
		LocalDate day = LocalDate.now();

		ClaimPage claim = signInAndCreateClaim(setup, "Conference travel");
		assertEquals(claim.getStatus(), ClaimPage.INITIATED);
		assertEquals(claim.getEvent(), setup.event());
		assertEquals(claim.addExpense(setup.expenseType(), day, "1200.50", "Train"), "Successfully Saved");
		assertEquals(claim.addExpense(setup.expenseType(), day, "300", "Taxi"), "Successfully Saved");
		assertEquals(claim.getExpenseCount(), 2);
		assertEquals(claim.getTotalAmount(), "1,500.50");
		assertEquals(claim.getExpenseCell(0, ClaimPage.COL_DATE), day.format(OxdDatePicker.format()));

		String referenceId = claim.getReferenceId();
		assertEquals(claim.submit().getStatus(), ClaimPage.SUBMITTED);
		assertFalse(claim.getAvailableActions().contains("Submit"), "A submitted claim cannot be submitted again");

		ClaimListPage myClaims = claimMenu().openMyClaims();
		assertEquals(myClaims.getCellText(referenceId, ClaimListPage.COL_STATUS), ClaimPage.SUBMITTED);
		assertEquals(myClaims.getCellText(referenceId, ClaimListPage.COL_AMOUNT), "1,500.50");

		ClaimPage asAdmin = openAsAdmin(setup, referenceId);
		assertEquals(asAdmin.getAvailableActions(), List.of("Back", "Reject", "Approve"));
		String approved = asAdmin.approve().getStatus();
		assertFalse(asAdmin.getAvailableActions().contains("Approve"), "An approved claim cannot be approved again");

		ClaimListPage employeeView = switchUser(setup.employee().getUsername(), setup.employee().getPassword()).openClaim().openMyClaims();
		assertEquals(employeeView.getCellText(referenceId, ClaimListPage.COL_STATUS), approved);
	}

	@Test(groups = { "regression", "claim" }, description = "An admin rejects a submitted claim, and the employee sees it rejected")
	public void claimIsRejected() {
		ClaimSetup setup = addEmployeeAndClaimTypes();

		ClaimPage claim = signInAndCreateClaim(setup, "Hotel stay");
		claim.addExpense(setup.expenseType(), LocalDate.now(), "2500", "Two nights");
		String referenceId = claim.getReferenceId();
		claim.submit();

		assertEquals(openAsAdmin(setup, referenceId).reject().getStatus(), ClaimPage.REJECTED);

		ClaimListPage myClaims = switchUser(setup.employee().getUsername(), setup.employee().getPassword()).openClaim().openMyClaims();
		assertEquals(myClaims.getCellText(referenceId, ClaimListPage.COL_STATUS), ClaimPage.REJECTED);
	}

	@Test(groups = { "regression", "claim" }, description = "An admin creates a claim for an employee, and the employee sees it in My Claims")
	public void adminAssignsClaimToEmployee() {
		ClaimSetup setup = addEmployeeAndClaimTypes();

		ClaimPage claim = claimMenu().openAssignClaim().selectEmployee(setup.employee().getLastName())
				.create(setup.event(), CURRENCY, "Client visit");
		claim.addExpense(setup.expenseType(), LocalDate.now(), "750", "Lunch");
		String referenceId = claim.getReferenceId();
		String status = claim.getStatus();

		ClaimListPage myClaims = switchUser(setup.employee().getUsername(), setup.employee().getPassword()).openClaim().openMyClaims();
		assertEquals(myClaims.getCellText(referenceId, ClaimListPage.COL_EVENT_NAME), setup.event());
		assertEquals(myClaims.getCellText(referenceId, ClaimListPage.COL_AMOUNT), "750.00");
		assertEquals(myClaims.getCellText(referenceId, ClaimListPage.COL_STATUS), status);
	}

	/** Signs in as the employee and creates a claim for the test's event, ready for expenses. */
	private ClaimPage signInAndCreateClaim(ClaimSetup setup, String remarks) {
		return switchUser(setup.employee().getUsername(), setup.employee().getPassword()).openClaim().openSubmitClaim()
				.create(setup.event(), CURRENCY, remarks);
	}

	/** Signs in as admin and opens the claim from Employee Claims. */
	private ClaimPage openAsAdmin(ClaimSetup setup, String referenceId) {
		return freshAdminSession().openClaim().openEmployeeClaims().searchForEmployee(setup.employee().getLastName())
				.viewDetails(referenceId);
	}
}
