package pages.claim;

import org.openqa.selenium.By;

import components.OxdAutocomplete;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** A list of claims: My Claims (/claim/viewClaim) for the employee, or Employee Claims (/claim/viewAssignClaim) for an admin. */
public class ClaimListPage extends ClaimBasePage {

	public static final String MY_CLAIMS = "My Claims";
	public static final String EMPLOYEE_CLAIMS = "Employee Claims";

	public static final String COL_REFERENCE_ID = "Reference Id";
	public static final String COL_EMPLOYEE_NAME = "Employee Name";
	public static final String COL_EVENT_NAME = "Event Name";
	public static final String COL_DESCRIPTION = "Description";
	public static final String COL_CURRENCY = "Currency";
	public static final String COL_STATUS = "Status";
	public static final String COL_AMOUNT = "Amount";

	private static final By SEARCH = By.xpath("//button[normalize-space()='Search']");

	private final OxdTable table = new OxdTable();

	public ClaimListPage waitUntilLoaded(String title) {
		WaitUtils.waitForVisible(By.xpath("//h5[normalize-space()=" + XPathUtil.literal(title) + "]"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Employee Claims only: shows just the claims of the employee whose name contains {@code uniqueNamePart}. */
	public ClaimListPage searchForEmployee(String uniqueNamePart) {
		new OxdAutocomplete("Employee Name").selectFirstMatch(uniqueNamePart);
		click(SEARCH);
		WaitUtils.waitForReload();
		return this;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	/** A cell of the claim with this reference id. */
	public String getCellText(String referenceId, String column) {
		return table.getCellText(rowOf(referenceId), column);
	}

	/** Opens a claim with its View Details button. */
	public ClaimPage viewDetails(String referenceId) {
		table.clickRowButton(rowOf(referenceId), "View Details");
		return new ClaimPage().waitUntilLoaded();
	}

	private int rowOf(String referenceId) {
		int row = table.findRow(COL_REFERENCE_ID, referenceId);
		if (row < 0) {
			throw new IllegalArgumentException("Claim " + referenceId + " is not in the list");
		}
		return row;
	}
}
