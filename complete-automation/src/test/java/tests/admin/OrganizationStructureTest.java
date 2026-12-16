package tests.admin;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import base.BaseTest;
import data.TestDataFactory;
import pages.admin.OrganizationStructurePage;
import utils.TestDataUtil;

public class OrganizationStructureTest extends BaseTest {

	@Test(groups = { "regression", "admin" }, description = "A unit and a sub-unit are added to the tree; deleting the unit removes both")
	public void unitWithSubUnit() {
		String unitId = TestDataFactory.uniqueDigits(5);
		String unitName = TestDataUtil.uniqueName("Unit");
		String subUnitId = TestDataFactory.uniqueDigits(5);
		String subUnitName = TestDataUtil.uniqueName("SubUnit");
		String unit = OrganizationStructurePage.label(unitId, unitName);
		String subUnit = OrganizationStructurePage.label(subUnitId, subUnitName);
		cleanUpAfterTest("delete unit " + unit, () -> freshAdminSession().openAdmin().openOrganizationStructure().deleteIfPresent(unit));
		OrganizationStructurePage structure = loginPage().loginAsAdmin().openAdmin().openOrganizationStructure().edit();

		structure.addUnit(unitId, unitName);
		assertTrue(structure.isListed(unit), unit + " should be in the tree");
		structure.addSubUnit(unit, subUnitId, subUnitName);
		assertEquals(structure.getSubUnits(unit), List.of(subUnit));

		assertEquals(structure.delete(unit), "Successfully Deleted");
		assertFalse(structure.isListed(unit), "The unit should be gone");
		assertFalse(structure.isListed(subUnit), "Its sub-unit should be gone too");
	}
}
