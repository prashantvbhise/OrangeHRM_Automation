package pages.claim;

import base.UiActions;
import components.TopNavTabs;

/**
 * The Claim module's top menu. An admin sees all of it; an employee sees only Submit Claim and My Claims.
 */
public class ClaimMenu extends UiActions {

	private final TopNavTabs tabs = new TopNavTabs();

	public CreateClaimPage openSubmitClaim() {
		tabs.open("Submit Claim");
		return new CreateClaimPage().waitUntilLoaded();
	}

	public ClaimListPage openMyClaims() {
		tabs.open("My Claims");
		return new ClaimListPage().waitUntilLoaded(ClaimListPage.MY_CLAIMS);
	}

	public ClaimListPage openEmployeeClaims() {
		tabs.open("Employee Claims");
		return new ClaimListPage().waitUntilLoaded(ClaimListPage.EMPLOYEE_CLAIMS);
	}

	/** The admin's form for creating a claim on an employee's behalf. */
	public CreateClaimPage openAssignClaim() {
		tabs.open("Assign Claim");
		return new CreateClaimPage().waitUntilLoaded();
	}

	public ClaimConfigListPage openEvents() {
		tabs.openMenu("Configuration", "Events");
		return ClaimConfigListPage.events().waitUntilLoaded();
	}

	public ClaimConfigListPage openExpenseTypes() {
		tabs.openMenu("Configuration", "Expense Types");
		return ClaimConfigListPage.expenseTypes().waitUntilLoaded();
	}
}
