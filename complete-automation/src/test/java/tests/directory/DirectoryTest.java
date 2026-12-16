package tests.directory;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import components.SideMenu;
import data.Employee;
import data.TestDataFactory;
import pages.directory.DirectoryPage;
import pages.directory.DirectoryPage.Card;
import pages.pim.JobDetailsPage;
import tests.pim.PimTestBase;

/**
 * Directory: finding colleagues by name, job title and location. Each test makes its own job title, so a search by it
 * finds only the test's employees among everyone on the shared demo site.
 */
public class DirectoryTest extends PimTestBase {

	@Test(groups = { "regression", "directory" }, description = "An employee finds a colleague by name and sees their job title and location")
	public void colleagueIsFoundByName() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		Employee colleague = TestDataFactory.newEmployee();
		addAsAdmin(employee);
		String jobTitle = addJobTitle();
		JobDetailsPage job = addAnother(colleague).openJob();
		job.select(JobDetailsPage.JOB_TITLE, jobTitle);
		String location = job.selectFirstOption(JobDetailsPage.LOCATION);
		job.save();

		DirectoryPage directory = switchUser(employee.getUsername(), employee.getPassword()).openDirectory()
				.filterByName(colleague.getLastName()).search();
		assertEquals(directory.getRecordCount(), 1);
		Card expected = new Card(colleague.getFirstAndLastName(), jobTitle, List.of(location));
		assertEquals(directory.getCards(), List.of(expected));

		assertEquals(directory.openCard(colleague.getFirstAndLastName()), expected, "The side panel should show the same details");
	}

	@Test(groups = { "regression", "directory" }, description = "Filtering by job title, then also by location, narrows the directory")
	public void filtersNarrowTheDirectory() {
		Employee first = TestDataFactory.newEmployee();
		Employee second = TestDataFactory.newEmployee();
		addAsAdmin(first);
		String jobTitle = addJobTitle();

		// The same job title for both, in different locations
		JobDetailsPage job = new SideMenu().openPim().openEmployee(first.getEmployeeId()).openJob();
		List<String> locations = job.getOptions(JobDetailsPage.LOCATION);
		assertTrue(locations.size() >= 2, "The demo site should have at least two locations, but has " + locations);
		job.select(JobDetailsPage.JOB_TITLE, jobTitle).select(JobDetailsPage.LOCATION, locations.get(0)).save();
		addAnother(second).openJob().select(JobDetailsPage.JOB_TITLE, jobTitle).select(JobDetailsPage.LOCATION, locations.get(1)).save();

		DirectoryPage directory = new SideMenu().openDirectory().filterByJobTitle(jobTitle).search();
		assertEquals(directory.getRecordCount(), 2);
		assertEquals(names(directory), List.of(first.getFirstAndLastName(), second.getFirstAndLastName()).stream().sorted().toList());

		directory.filterByLocation(locations.get(0)).search();
		assertEquals(directory.getRecordCount(), 1);
		assertEquals(names(directory), List.of(first.getFirstAndLastName()));

		directory.reset();
		assertTrue(directory.getRecordCount() > 2, "Reset should show everyone again");
	}

	private static List<String> names(DirectoryPage directory) {
		return directory.getCards().stream().map(Card::name).sorted().toList();
	}

}
