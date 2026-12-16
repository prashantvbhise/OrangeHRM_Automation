package tests.time;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.time.CustomersPage;
import pages.time.ProjectEditPage;
import pages.time.ProjectsPage;
import utils.TestDataUtil;

/** Time > Project Info. No time is logged against these projects, so they can be deleted again. */
public class ProjectInfoTest extends BaseTest {

	@Test(groups = { "regression", "time" }, description = "A customer can be added, then deleted")
	public void customerCanBeAddedAndDeleted() {
		String customer = TestDataUtil.uniqueName("Customer");
		deleteCustomerAfterTest(customer);

		CustomersPage customers = loginPage().loginAsAdmin().openTime().openCustomers();
		assertEquals(customers.addCustomer(customer, "Created by automated test"), "Successfully Saved");
		assertTrue(customers.isListed(customer), customer + " should be listed after saving");
		assertEquals(customers.getDescription(customer), "Created by automated test");

		assertEquals(customers.deleteCustomer(customer), "Successfully Deleted");
		assertFalse(customers.isListed(customer), customer + " should be gone after deleting");
	}

	@Test(groups = { "regression", "time" }, description = "A project with an activity can be added for a customer, then deleted")
	public void projectCanBeAddedAndDeleted() {
		String customer = TestDataUtil.uniqueName("Customer");
		String project = TestDataUtil.uniqueName("Project");
		// Clean-ups run newest first: the project, then its customer
		deleteCustomerAfterTest(customer);
		cleanUpAfterTest("delete project " + project,
				() -> freshAdminSession().openTime().openProjects().deleteProjectIfPresent(project));

		CustomersPage customers = loginPage().loginAsAdmin().openTime().openCustomers();
		customers.addCustomer(customer, "Customer for a project test");

		ProjectEditPage edit = customers.timeMenu().openProjects().addProject(project, customer);
		assertEquals(edit.addActivity("Testing"), "Successfully Saved");
		assertTrue(edit.hasActivity("Testing"), "The new activity should be listed");

		ProjectsPage projects = edit.timeMenu().openProjects();
		assertTrue(projects.isListed(project), project + " should be listed");
		assertEquals(projects.getCellText(project, ProjectsPage.COL_CUSTOMER_NAME), customer);

		assertEquals(projects.deleteProject(project), "Successfully Deleted");
		assertFalse(projects.isListed(project), project + " should be gone after deleting");
	}

	private void deleteCustomerAfterTest(String customer) {
		cleanUpAfterTest("delete customer " + customer,
				() -> freshAdminSession().openTime().openCustomers().deleteCustomerIfPresent(customer));
	}
}
