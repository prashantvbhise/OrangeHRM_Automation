package tests.admin;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.Arrays;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import api.RecordType;
import api.Records;
import base.BaseTest;
import pages.admin.AdminList;
import pages.admin.AdminListPage;
import utils.TestDataUtil;

/** The Admin lists of names (Employment Status, Job Categories, Nationalities and the Qualifications lists). */
public class AdminListsTest extends BaseTest {

	@DataProvider(name = "lists")
	public Object[][] lists() {
		return Arrays.stream(AdminList.values()).map(list -> new Object[] { list }).toArray(Object[][]::new);
	}

	@Test(groups = { "regression", "admin" }, dataProvider = "lists", description = "A record can be added, renamed and deleted")
	public void recordCanBeAddedRenamedAndDeleted(AdminList list) {
		String name = TestDataUtil.uniqueName(list.name());
		String renamed = name + "_Renamed";
		cleanUpAfterTest("delete " + name + " from " + list.title(), () -> {
			Records.deleteNamed(recordType(list), name);
			Records.deleteNamed(recordType(list), renamed);
		});
		AdminListPage page = loginPage().loginAsAdmin().openAdmin().openList(list);
		int before = page.getRecordCount();

		assertEquals(page.add(name), "Successfully Saved");
		assertTrue(page.isListed(name), name + " should be listed after saving");
		assertEquals(page.getRecordCount(), before + 1);

		assertEquals(page.rename(name, renamed), "Successfully Updated");
		assertTrue(page.isListed(renamed), "The new name should be listed");
		assertFalse(page.isListed(name), "The old name should be gone");

		assertEquals(page.delete(renamed), "Successfully Deleted");
		assertFalse(page.isListed(renamed), renamed + " should be gone after deleting");
	}

	/** The API's name for the list. */
	private static RecordType recordType(AdminList list) {
		return switch (list) {
		case EMPLOYMENT_STATUS -> RecordType.EMPLOYMENT_STATUSES;
		case JOB_CATEGORIES -> RecordType.JOB_CATEGORIES;
		case NATIONALITIES -> RecordType.NATIONALITIES;
		case SKILLS -> RecordType.SKILLS;
		case EDUCATION -> RecordType.EDUCATIONS;
		case LICENSES -> RecordType.LICENSES;
		case LANGUAGES -> RecordType.LANGUAGES;
		case MEMBERSHIPS -> RecordType.MEMBERSHIPS;
		};
	}
}
