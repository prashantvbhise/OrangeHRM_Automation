package tests.claim;

import java.util.Map;

import api.RecordType;
import api.Records;
import data.Employee;
import data.ReferenceData;
import data.TestDataFactory;
import pages.claim.ClaimMenu;
import tests.pim.PimTestBase;
import utils.TestDataUtil;

/**
 * Shared set-up for Claim tests: a new employee with a login, and an event and expense type of the test's own,
 * so that claims don't depend on the shared demo site's configuration. All are removed after the test.
 */
public abstract class ClaimTestBase extends PimTestBase {

	protected static final String CURRENCY = ReferenceData.get().currency().name();

	/** An employee who can sign in, and an event and expense type they can claim for. */
	protected record ClaimSetup(Employee employee, String event, String expenseType) {
	}

	/**
	 * Adds an employee with a login, an event and an expense type (through the API), then signs in as admin and opens
	 * Claim.
	 */
	protected ClaimSetup addEmployeeAndClaimTypes() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addEmployee(employee);
		String event = addClaimType(RecordType.CLAIM_EVENTS, "Event");
		String expenseType = addClaimType(RecordType.EXPENSE_TYPES, "Expense");
		loginPage().loginAsAdmin().openClaim();
		return new ClaimSetup(employee, event, expenseType);
	}

	/** Adds an active event or expense type, deleted after the test, and returns its name. */
	private String addClaimType(RecordType type, String prefix) {
		String name = TestDataUtil.uniqueName(prefix);
		// OrangeHRM lets an event or expense type be deleted even when a claim uses it
		cleanUpAfterTest("delete " + name, () -> Records.deleteNamed(type, name));
		Records.create(type, Map.of("name", name, "description", "Created by automated test", "status", true));
		return name;
	}

	protected ClaimMenu claimMenu() {
		return new ClaimMenu();
	}
}
