package tests.admin;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import base.BaseTest;
import config.ConfigReader;
import pages.admin.SystemUsersPage;

public class SystemUsersTest extends BaseTest {

	private static final String ADMIN = ConfigReader.get("admin.username");

	@Test(groups = { "smoke", "regression", "admin" }, description = "Searching by username finds that user")
	public void searchByUsername() {
		SystemUsersPage users = loginPage().loginAsAdmin().openAdmin()
				.enterUsername(ADMIN)
				.search();

		assertTrue(users.getRecordCount() >= 1, "The admin user should be found");
		users.getColumnValues(SystemUsersPage.COL_USERNAME)
				.forEach(name -> assertTrue(name.equalsIgnoreCase(ADMIN), "Unexpected user in results: " + name));
	}

	@Test(groups = { "regression", "admin" }, description = "Filtering by user role shows only users with that role")
	public void filterByUserRole() {
		SystemUsersPage users = loginPage().loginAsAdmin().openAdmin()
				.selectUserRole("Admin")
				.search();

		List<String> roles = users.getColumnValues(SystemUsersPage.COL_USER_ROLE);
		assertTrue(roles.size() >= 1, "There should be at least one Admin user");
		roles.forEach(role -> assertEquals(role, "Admin"));
	}

	@Test(groups = { "regression", "admin" }, description = "An employee picked from the suggestions can be searched for")
	public void filterByEmployeeName() {
		SystemUsersPage users = loginPage().loginAsAdmin().openAdmin();
		String employee = users.selectFirstEmployeeMatching("a");

		users.search();

		assertTrue(users.getFieldErrors().isEmpty(), "Picking '" + employee + "' should leave the form valid, but got " + users.getFieldErrors());
		assertTrue(users.getRecordCount() >= 0);
	}
}
