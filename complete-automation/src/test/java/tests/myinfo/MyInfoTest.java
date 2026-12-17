package tests.myinfo;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import data.ContactDetails;
import data.Dependent;
import data.EmergencyContact;
import data.Employee;
import data.ReferenceData;
import data.TestDataFactory;
import pages.pim.ContactDetailsPage;
import pages.pim.DependentsPage;
import pages.pim.EmergencyContactsPage;
import pages.pim.JobDetailsPage;
import pages.pim.PersonalDetailsPage;
import tests.pim.PimTestBase;

/**
 * My Info: an ESS employee's view of their own record. Each test adds a new employee as admin, then signs
 * in as them. Changes the employee makes are checked again from the admin's side, in PIM.
 */
public class MyInfoTest extends PimTestBase {

	private static final String NATIONALITY = ReferenceData.get().nationality();

	@Test(groups = { "regression", "myinfo" }, description = "An employee updates their own personal details, and the admin sees the change")
	public void ownPersonalDetailsCanBeUpdated() {
		Employee employee = addEmployeeAndSignInAs();

		PersonalDetailsPage myInfo = new PersonalDetailsPage().openPersonalDetails();
		String message = myInfo.selectNationality(NATIONALITY).selectMaritalStatus("Single").selectGender("Female").savePersonalDetails();
		assertEquals(message, "Successfully Updated");

		myInfo.reload();
		assertEquals(myInfo.getNationality(), NATIONALITY);
		assertEquals(myInfo.getMaritalStatus(), "Single");
		assertEquals(myInfo.getGender(), "Female");

		PersonalDetailsPage inPim = freshAdminSession().openPim().openEmployee(employee.getEmployeeId());
		assertEquals(inPim.getNationality(), NATIONALITY);
		assertEquals(inPim.getMaritalStatus(), "Single");
	}

	@Test(groups = { "regression", "myinfo" }, description = "An employee cannot change their Employee Id, Driver's License Number or Date of Birth")
	public void protectedPersonalFieldsAreReadOnly() {
		Employee employee = addEmployeeAndSignInAs();

		PersonalDetailsPage myInfo = new PersonalDetailsPage();
		assertEquals(myInfo.getEmployeeId(), employee.getEmployeeId());
		assertFalse(myInfo.isFieldEditable("Employee Id"), "Employee Id should be read-only");
		assertFalse(myInfo.isFieldEditable("Driver's License Number"), "Driver's License Number should be read-only");
		assertFalse(myInfo.isFieldEditable("Date of Birth"), "Date of Birth should be read-only");
		assertTrue(myInfo.isFieldEditable("Other Id"), "Other Id should be editable");
		assertTrue(myInfo.isFieldEditable("Nationality"), "Nationality should be editable");
	}

	@Test(groups = { "regression", "myinfo" }, description = "An employee updates their own contact details, and the admin sees the change")
	public void ownContactDetailsCanBeUpdated() {
		Employee employee = addEmployeeAndSignInAs();
		ContactDetails details = TestDataFactory.newContactDetails();

		ContactDetailsPage myContact = new PersonalDetailsPage().openContactDetails().fill(details);
		assertEquals(myContact.save(), "Successfully Updated");
		assertEquals(myContact.reload().read(), details);

		ContactDetails inPim = freshAdminSession().openPim().openEmployee(employee.getEmployeeId()).openContactDetails().read();
		assertEquals(inPim, details);
	}

	@Test(groups = { "regression", "myinfo" }, description = "An employee adds their own emergency contact and dependent")
	public void familyRecordsCanBeAdded() {
		addEmployeeAndSignInAs();
		EmergencyContact contact = TestDataFactory.newEmergencyContact();
		Dependent dependent = TestDataFactory.newDependent();

		EmergencyContactsPage contacts = new PersonalDetailsPage().openEmergencyContacts();
		assertEquals(contacts.add(contact), "Successfully Saved");
		assertTrue(contacts.findRow(contact.name()) >= 0, contact.name() + " should be listed");

		DependentsPage dependents = contacts.openDependents();
		assertEquals(dependents.add(dependent), "Successfully Saved");
		assertTrue(dependents.findRow(dependent.name()) >= 0, dependent.name() + " should be listed");
	}

	@Test(groups = { "regression", "myinfo" }, description = "An employee sees the job the admin gave them, but cannot change it")
	public void jobIsReadOnly() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		JobDetailsPage job = addAsAdmin(employee).openJob();
		String jobTitle = job.selectFirstOption(JobDetailsPage.JOB_TITLE);
		job.save();

		JobDetailsPage myJob = switchUser(employee.getUsername(), employee.getPassword()).openMyInfo().openJob();
		assertEquals(myJob.getSelected(JobDetailsPage.JOB_TITLE), jobTitle);
		assertFalse(myJob.isFieldEditable(JobDetailsPage.JOB_TITLE), "Job Title should be read-only");
		assertFalse(myJob.isFieldEditable("Joined Date"), "Joined Date should be read-only");
		assertFalse(myJob.hasSaveButton(), "The Job tab should have no Save button for the employee");
	}

	/** Adds an employee with a login as admin, signs in as them and opens My Info. */
	private Employee addEmployeeAndSignInAs() {
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(employee);
		switchUser(employee.getUsername(), employee.getPassword()).openMyInfo();
		return employee;
	}
}
