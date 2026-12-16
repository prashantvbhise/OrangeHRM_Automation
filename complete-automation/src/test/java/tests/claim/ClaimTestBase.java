package tests.claim;

import data.Employee;
import data.TestDataFactory;
import pages.claim.ClaimMenu;
import pages.pim.PersonalDetailsPage;
import tests.pim.PimTestBase;
import utils.TestDataUtil;

/**
 * Shared set-up for Claim tests: a new employee with a login, and an event and expense type of the test's own,
 * so that claims don't depend on the shared demo site's configuration. All are removed after the test.
 */
public abstract class ClaimTestBase extends PimTestBase {

	protected static final String CURRENCY = "Indian Rupee";

	/** An employee who can sign in, and an event and expense type they can claim for. */
	protected record ClaimSetup(Employee employee, String event, String expenseType) {
	}

	/** Signs in as admin, adds an employee with a login, an event and an expense type. Ends signed in as admin. */
	protected ClaimSetup addEmployeeAndClaimTypes() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);
		String event = TestDataUtil.uniqueName("Event");
		String expenseType = TestDataUtil.uniqueName("Expense");
		// OrangeHRM lets an event or expense type be deleted even when a claim uses it
		cleanUpAfterTest("delete expense type " + expenseType,
				() -> freshAdminSession().openClaim().openExpenseTypes().deleteIfPresent(expenseType));
		cleanUpAfterTest("delete event " + event, () -> freshAdminSession().openClaim().openEvents().deleteIfPresent(event));
		ClaimMenu menu = new PersonalDetailsPage().sideMenu().openClaim();
		menu.openEvents().add(event);
		menu.openExpenseTypes().add(expenseType);
		return new ClaimSetup(employee, event, expenseType);
	}

	protected ClaimMenu claimMenu() {
		return new ClaimMenu();
	}
}
