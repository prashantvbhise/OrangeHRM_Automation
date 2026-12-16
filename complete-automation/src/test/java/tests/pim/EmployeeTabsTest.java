package tests.pim;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.testng.annotations.Test;

import components.AttachmentsSection;
import components.OxdDatePicker;
import data.ContactDetails;
import data.Dependent;
import data.EmergencyContact;
import data.Employee;
import data.TestDataFactory;
import pages.pim.ContactDetailsPage;
import pages.pim.DependentsPage;
import pages.pim.EmergencyContactsPage;
import pages.pim.EmployeeListPage;
import pages.pim.JobDetailsPage;
import pages.pim.PersonalDetailsPage;
import pages.pim.ReportToPage;

/** The tabs of an employee's record, after Personal Details (covered in EmployeeTest). */
public class EmployeeTabsTest extends PimTestBase {

	@Test(groups = { "regression", "pim" }, description = "Contact details are saved and still there after a reload")
	public void contactDetailsAreSaved() {
		ContactDetails expected = TestDataFactory.newContactDetails();
		ContactDetailsPage contact = addAsAdmin(TestDataFactory.newEmployee()).openContactDetails();

		String message = contact.fill(expected).save();

		assertEquals(message, "Successfully Updated");
		assertEquals(contact.reload().read(), expected);
	}

	@Test(groups = { "regression", "pim" }, description = "An emergency contact can be added, then deleted")
	public void emergencyContactCanBeAddedAndDeleted() {
		EmergencyContact contact = TestDataFactory.newEmergencyContact();
		EmergencyContactsPage page = addAsAdmin(TestDataFactory.newEmployee()).openEmergencyContacts();

		assertEquals(page.add(contact), "Successfully Saved");
		int row = page.findRow(contact.name());
		assertTrue(row >= 0, contact.name() + " should be listed");
		assertEquals(page.getCellText(row, EmergencyContactsPage.COL_RELATIONSHIP), contact.relationship());
		assertEquals(page.getCellText(row, EmergencyContactsPage.COL_MOBILE), contact.mobile());

		assertEquals(page.delete(contact.name()), "Successfully Deleted");
		assertEquals(page.findRow(contact.name()), -1, contact.name() + " should be gone");
	}

	@Test(groups = { "regression", "pim" }, description = "A dependent can be added")
	public void dependentCanBeAdded() {
		Dependent dependent = TestDataFactory.newDependent();
		DependentsPage page = addAsAdmin(TestDataFactory.newEmployee()).openDependents();

		assertEquals(page.add(dependent), "Successfully Saved");

		int row = page.findRow(dependent.name());
		assertTrue(row >= 0, dependent.name() + " should be listed");
		assertEquals(page.getCellText(row, DependentsPage.COL_RELATIONSHIP), dependent.relationship());
		assertEquals(page.getCellText(row, DependentsPage.COL_DATE_OF_BIRTH),
				dependent.dateOfBirth().format(OxdDatePicker.format()));
	}

	@Test(groups = { "regression", "pim" }, description = "A file can be attached to an employee's record")
	public void attachmentCanBeUploaded() {
		Path file = TestDataFactory.testFile("employee-attachment.txt");
		PersonalDetailsPage details = addAsAdmin(TestDataFactory.newEmployee());

		AttachmentsSection attachments = details.attachments();
		String message = attachments.upload(file, "Uploaded by automated test");

		assertEquals(message, "Successfully Saved");
		assertEquals(attachments.getRecordCount(), 1);
		assertEquals(attachments.getFileNames(), List.of(file.getFileName().toString()));
		assertEquals(attachments.getDescriptions(), List.of("Uploaded by automated test"));
	}

	@Test(groups = { "regression", "pim" }, description = "Job details are saved and still there after a reload")
	public void jobDetailsAreSaved() {
		LocalDate joined = LocalDate.now().minusYears(2).withDayOfMonth(15);
		JobDetailsPage job = addAsAdmin(TestDataFactory.newEmployee()).openJob();

		String title = job.selectFirstOption(JobDetailsPage.JOB_TITLE);
		String status = job.selectFirstOption(JobDetailsPage.EMPLOYMENT_STATUS);
		job.setJoinedDate(joined);
		String message = job.save();
		job.reload();

		assertEquals(message, "Successfully Updated");
		assertEquals(job.getSelected(JobDetailsPage.JOB_TITLE), title);
		assertEquals(job.getSelected(JobDetailsPage.EMPLOYMENT_STATUS), status);
		assertEquals(job.getJoinedDate(), joined.format(OxdDatePicker.format()));
	}

	@Test(groups = { "regression", "pim" }, description = "A terminated employee is listed only as a past employee")
	public void terminatedEmployeeIsAPastEmployee() {
		Employee employee = TestDataFactory.newEmployee();
		JobDetailsPage job = addAsAdmin(employee).openJob();

		String message = job.terminate(LocalDate.now());

		assertEquals(message, "Successfully Updated");
		assertEquals(job.getEmploymentActionButton(), "Activate Employment", "The Job tab should offer to activate employment again");
		EmployeeListPage list = job.sideMenu().openPim();
		assertEquals(list.searchById(employee.getEmployeeId()).getRecordCount(), 0, "Hidden from current employees");
		list.selectInclude(EmployeeListPage.INCLUDE_PAST_ONLY).search();
		assertEquals(list.getRecordCount(), 1, "Listed among past employees");
	}

	@Test(groups = { "regression", "pim" }, description = "A supervisor assigned on Report-to shows on both employees' records")
	public void supervisorIsShownOnBothRecords() {
		Employee employee = TestDataFactory.newEmployee();
		Employee supervisor = TestDataFactory.newEmployee();
		addAsAdmin(supervisor);
		ReportToPage reportTo = addAnother(employee).openReportTo();

		// Other people on the demo site add and remove reporting methods (even "Direct"): use the first one listed
		String method = reportTo.addSupervisorWithAnyMethod(supervisor.getLastName(), supervisor.getFirstAndLastName());

		assertTrue(reportTo.getSupervisorNames().contains(supervisor.getFirstAndLastName()),
				"Supervisors should include " + supervisor.getFirstAndLastName() + " but are " + reportTo.getSupervisorNames());
		assertEquals(reportTo.getSupervisorReportingMethod(0), method);

		ReportToPage supervisorsPage = reportTo.sideMenu().openPim().openEmployee(supervisor.getEmployeeId()).openReportTo();
		assertTrue(supervisorsPage.getSubordinateNames().contains(employee.getFirstAndLastName()),
				"Subordinates should include " + employee.getFirstAndLastName() + " but are " + supervisorsPage.getSubordinateNames());
		assertFalse(supervisorsPage.getSupervisorNames().contains(employee.getFirstAndLastName()));
	}
}
