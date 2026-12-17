package tests.admin;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import org.testng.annotations.Test;

import api.RecordType;
import api.Records;
import base.BaseTest;
import data.ReferenceData;
import pages.admin.PayGradePage;
import pages.admin.PayGradesPage;
import utils.TestDataUtil;

public class PayGradesTest extends BaseTest {

	// The drop-down shows the code too ("INR - Indian Rupee"); the tables show the name only
	private static final String CURRENCY_OPTION = ReferenceData.get().currency().option();
	private static final String CURRENCY = ReferenceData.get().currency().name();

	@Test(groups = { "regression", "admin" }, description = "A pay grade gets a currency with a salary range, shown in the list")
	public void payGradeWithCurrency() {
		String name = TestDataUtil.uniqueName("PayGrade");
		cleanUpAfterTest("delete pay grade " + name, () -> Records.deleteNamed(RecordType.PAY_GRADES, name));
		PayGradePage grade = loginPage().loginAsAdmin().openAdmin().openPayGrades().add(name);

		grade.addCurrency(CURRENCY_OPTION, "10000", "20000");
		assertEquals(grade.getCurrencyCell(CURRENCY, PayGradePage.COL_MINIMUM), "10,000.00");
		assertEquals(grade.getCurrencyCell(CURRENCY, PayGradePage.COL_MAXIMUM), "20,000.00");

		PayGradesPage grades = grade.backToList();
		assertEquals(grades.getCellText(name, PayGradesPage.COL_CURRENCY), CURRENCY);

		assertEquals(grades.delete(name), "Successfully Deleted");
		assertFalse(grades.isListed(name), name + " should be gone after deleting");
	}
}
