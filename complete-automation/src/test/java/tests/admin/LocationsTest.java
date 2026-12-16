package tests.admin;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.admin.LocationsPage;
import utils.TestDataUtil;

public class LocationsTest extends BaseTest {

	@Test(groups = { "regression", "admin" }, description = "A location can be added, found by name and deleted")
	public void locationCanBeAddedFoundAndDeleted() {
		String name = TestDataUtil.uniqueName("Location");
		cleanUpAfterTest("delete location " + name, () -> freshAdminSession().openAdmin().openLocations().deleteIfPresent(name));
		LocationsPage locations = loginPage().loginAsAdmin().openAdmin().openLocations();

		assertEquals(locations.add(name, "Pune", "India"), "Successfully Saved");

		locations.searchByName(name);
		assertEquals(locations.getRecordCount(), 1);
		assertEquals(locations.getCellText(name, LocationsPage.COL_CITY), "Pune");
		assertEquals(locations.getCellText(name, LocationsPage.COL_COUNTRY), "India");
		assertEquals(locations.getCellText(name, LocationsPage.COL_EMPLOYEES), "0");

		assertEquals(locations.delete(name), "Successfully Deleted");
		assertEquals(locations.searchByName(name).getRecordCount(), 0, "The location should be gone after deleting");
	}
}
