package pages.claim;

import base.BasePage;

/** Parent of the Claim module's pages, which all show the Claim menu. */
public abstract class ClaimBasePage extends BasePage {

	public ClaimMenu claimMenu() {
		return new ClaimMenu();
	}
}
