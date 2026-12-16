package pages.admin;

import org.openqa.selenium.By;

import base.BasePage;
import components.OxdDropdown;
import components.OxdTable;
import utils.WaitUtils;
import utils.XPathUtil;

/** One pay grade (/admin/payGrade/{id}): its name, and the currencies with the salary range for each. */
public class PayGradePage extends BasePage {

	public static final String COL_CURRENCY = "Currency";
	public static final String COL_MINIMUM = "Minimum Salary";
	public static final String COL_MAXIMUM = "Maximum Salary";

	private static final By CURRENCIES_ADD = By.xpath("//h6[normalize-space()='Currencies']/following::button[normalize-space()='Add'][1]");
	private static final String ADD_CURRENCY = "Add Currency";

	public PayGradePage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/admin/payGrade/");
		WaitUtils.waitForVisible(XPathUtil.heading("Edit Pay Grade"));
		WaitUtils.waitForVisible(CURRENCIES_ADD);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Opens the Add Currency form and fills it in. Call save() after, or check getFieldErrors(). */
	public PayGradePage fillCurrency(String currency, String minimum, String maximum) {
		click(CURRENCIES_ADD);
		WaitUtils.waitForVisible(XPathUtil.heading(ADD_CURRENCY));
		new OxdDropdown("Currency").select(currency);
		type(XPathUtil.inputByLabel("Minimum Salary"), minimum);
		type(XPathUtil.inputByLabel("Maximum Salary"), maximum);
		return this;
	}

	/** Saves the Add Currency form and returns the confirmation message, e.g. "Successfully Saved". */
	public String saveCurrency() {
		click(XPathUtil.submitUnder(ADD_CURRENCY));
		String message = toast().waitForSuccess();
		WaitUtils.waitForInvisible(XPathUtil.heading(ADD_CURRENCY));
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	public PayGradePage addCurrency(String currency, String minimum, String maximum) {
		fillCurrency(currency, minimum, maximum).saveCurrency();
		return this;
	}

	/** A cell of the Currencies table, in the row for {@code currency}. */
	public String getCurrencyCell(String currency, String column) {
		OxdTable currencies = OxdTable.inSection("Currencies");
		int row = currencies.findRow(COL_CURRENCY, currency);
		if (row < 0) {
			throw new IllegalArgumentException(currency + " is not in the pay grade's currencies");
		}
		return currencies.getCellText(row, column);
	}

	public PayGradesPage backToList() {
		topNav().openMenu("Job", "Pay Grades");
		return new PayGradesPage().waitUntilLoaded();
	}
}
