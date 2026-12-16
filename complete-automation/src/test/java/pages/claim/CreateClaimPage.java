package pages.claim;

import java.util.List;

import org.openqa.selenium.By;

import components.OxdAutocomplete;
import components.OxdDropdown;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * The "Create Claim Request" form: Submit Claim (/claim/submitClaim), for the signed-in employee, or Assign Claim
 * (/claim/assignClaim), where an admin also picks the employee. Create opens the new claim.
 */
public class CreateClaimPage extends ClaimBasePage {

	private static final By TITLE = XPathUtil.heading("Create Claim Request");
	private static final By REMARKS = XPathUtil.textareaByLabel("Remarks");
	private static final By CREATE = By.xpath("//button[normalize-space()='Create']");

	public CreateClaimPage waitUntilLoaded() {
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Assign Claim only: the employee the claim is for, by a unique part of their name. */
	public CreateClaimPage selectEmployee(String uniqueNamePart) {
		new OxdAutocomplete("Employee Name").selectFirstMatch(uniqueNamePart);
		return this;
	}

	/** The events that can be claimed for, with the "-- Select --" placeholder. */
	public List<String> getEvents() {
		return new OxdDropdown("Event").getOptions();
	}

	/** Fills in the form and creates the claim, which opens it, ready for expenses to be added. */
	public ClaimPage create(String event, String currency, String remarks) {
		new OxdDropdown("Event").select(event);
		new OxdDropdown("Currency").select(currency);
		type(REMARKS, remarks);
		click(CREATE);
		toast().waitForSuccess();
		return new ClaimPage().waitUntilLoaded();
	}
}
