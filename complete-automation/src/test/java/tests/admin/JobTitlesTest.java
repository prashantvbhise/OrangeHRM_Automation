package tests.admin;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.admin.JobTitlesPage;
import utils.TestDataUtil;

public class JobTitlesTest extends BaseTest {

	@Test(groups = { "regression", "admin" }, description = "A job title can be added, then deleted")
	public void addAndDeleteJobTitle() {
		String title = TestDataUtil.uniqueName("JobTitle");
		JobTitlesPage jobTitles = loginPage().loginAsAdmin().openAdmin().openJobTitles();

		assertEquals(jobTitles.addJobTitle(title, "Created by automated test"), "Successfully Saved");
		assertTrue(jobTitles.isListed(title), title + " should be listed after saving");

		assertEquals(jobTitles.deleteJobTitle(title), "Successfully Deleted");
		assertFalse(jobTitles.isListed(title), title + " should be gone after deleting");
	}
}
