package tests.housekeeping;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.testng.annotations.Test;

import api.ApiSession;
import api.BuzzApi;
import api.EmployeeApi;
import api.LeaveApi;
import api.OrganizationApi;
import api.RecordType;
import api.Records;
import data.Employee;
import data.TestDataFactory;
import housekeeping.TestDataSweeper;
import utils.TestDataUtil;

/**
 * Checks the leftover sweeper: it deletes old records named by these tests and keeps young ones and other people's.
 * Not in any suite (it would sweep up the data of tests running at the same time): run it alone after changing the
 * sweeper, with mvn test -Dtest=TestDataSweeperTest.
 */
public class TestDataSweeperTest {
	@Test(groups = "housekeeping", description = "The sweeper deletes old test data and keeps young test data and other people's data")
	public void sweeperDeletesOnlyOldTestData() {
		String stamp = LocalDateTime.now().minusHours(2).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String oldTitle = "Auto_JobTitle_" + stamp + "_001", oldEvent = "Auto_Event_" + stamp + "_002",
				oldPost = "Auto_Post_" + stamp + "_003", oldUnit = "Auto_Unit_" + stamp + "_004", oldHoliday = "Auto_Holiday_" + stamp + "_005";
		String youngTitle = TestDataUtil.uniqueName("JobTitle");
		Records.create(RecordType.JOB_TITLES, Map.of("title", oldTitle, "description", ""));
		Records.create(RecordType.JOB_TITLES, Map.of("title", youngTitle, "description", ""));
		Records.create(RecordType.CLAIM_EVENTS, Map.of("name", oldEvent, "description", "", "status", true));
		ApiSession.admin().post("/buzz/posts", Map.of("type", "text", "text", oldPost));
		ApiSession.admin().post("/admin/subunits", Map.of("name", oldUnit, "unitId", "", "description", "", "parentId", 1));
		LocalDate saturday = TestDataFactory.saturdayThisYear();
		ApiSession.admin().post("/leave/holidays", Map.of("name", oldHoliday, "date", saturday.toString(), "recurring", false, "length", 0));
		Employee ours = TestDataFactory.newEmployee();
		EmployeeApi.create(ours);
		Employee theirs = new Employee().firstName("AutoFirst999999").lastName("AutoLast999999").employeeId("99999999");
		EmployeeApi.create(theirs);

		TestDataSweeper.Result result = new TestDataSweeper(Duration.ofMinutes(60)).sweep();
		System.out.println(result);

		assertTrue(result.failures().isEmpty(), result.failures().toString());
		assertTrue(Records.find(RecordType.JOB_TITLES, oldTitle::equals).isEmpty(), "old job title");
		assertFalse(Records.find(RecordType.JOB_TITLES, youngTitle::equals).isEmpty(), "young job title kept");
		assertTrue(Records.find(RecordType.CLAIM_EVENTS, oldEvent::equals).isEmpty(), "old event");
		assertTrue(BuzzApi.findShares(oldPost::equals).isEmpty(), "old post");
		assertTrue(OrganizationApi.units().stream().noneMatch(u -> u.name().equals(oldUnit)), "old unit");
		assertTrue(LeaveApi.findHolidays(saturday, saturday, oldHoliday::equals).isEmpty(), "old holiday");
		assertTrue(EmployeeApi.findEmpNumber(ours.getEmployeeId()).isEmpty(), "our employee");
		assertTrue(EmployeeApi.findEmpNumber(theirs.getEmployeeId()).isPresent(), "their employee kept");

		Records.deleteNamed(RecordType.JOB_TITLES, youngTitle);
		EmployeeApi.deleteIfPresent(theirs.getEmployeeId());
		assertEquals(Records.find(RecordType.JOB_TITLES, youngTitle::equals).size(), 0);
	}
}
