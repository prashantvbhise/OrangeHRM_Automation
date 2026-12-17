package tests.admin;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Test;

import api.RecordType;
import api.Records;
import base.BaseTest;
import data.Location;
import data.TestDataFactory;
import pages.admin.LocationsPage;

public class LocationsTest extends BaseTest {

	@Test(groups = { "regression", "admin" }, description = "A location can be added, found by name and deleted")
	public void locationCanBeAddedFoundAndDeleted() {
		Location location = TestDataFactory.newLocation();
		String name = location.name();
		cleanUpAfterTest("delete location " + name, () -> Records.deleteNamed(RecordType.LOCATIONS, name));
		LocationsPage locations = loginPage().loginAsAdmin().openAdmin().openLocations();

		assertEquals(locations.add(name, location.city(), location.country()), "Successfully Saved");

		locations.searchByName(name);
		assertEquals(locations.getRecordCount(), 1);
		assertEquals(locations.getCellText(name, LocationsPage.COL_CITY), location.city());
		assertEquals(locations.getCellText(name, LocationsPage.COL_COUNTRY), location.country());
		assertEquals(locations.getCellText(name, LocationsPage.COL_EMPLOYEES), "0");

		assertEquals(locations.delete(name), "Successfully Deleted");
		assertEquals(locations.searchByName(name).getRecordCount(), 0, "The location should be gone after deleting");
	}
}
