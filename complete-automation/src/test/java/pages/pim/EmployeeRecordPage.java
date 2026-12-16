package pages.pim;

import org.openqa.selenium.By;

import base.BasePage;
import components.AttachmentsSection;
import utils.WaitUtils;
import utils.XPathUtil;

/** What all tabs of an employee's record share: the tab list on the left and the Attachments section. */
public abstract class EmployeeRecordPage extends BasePage {

	public PersonalDetailsPage openPersonalDetails() {
		openTab("Personal Details");
		return new PersonalDetailsPage().waitUntilLoaded();
	}

	public ContactDetailsPage openContactDetails() {
		openTab("Contact Details");
		return new ContactDetailsPage().waitUntilLoaded();
	}

	public EmergencyContactsPage openEmergencyContacts() {
		openTab("Emergency Contacts");
		return new EmergencyContactsPage().waitUntilLoaded();
	}

	public DependentsPage openDependents() {
		openTab("Dependents");
		return new DependentsPage().waitUntilLoaded();
	}

	public JobDetailsPage openJob() {
		openTab("Job");
		return new JobDetailsPage().waitUntilLoaded();
	}

	public ReportToPage openReportTo() {
		openTab("Report-to");
		return new ReportToPage().waitUntilLoaded();
	}

	public AttachmentsSection attachments() {
		return new AttachmentsSection();
	}

	/** The employee's internal number, from the URL. */
	public String getEmpNumber() {
		String url = getCurrentUrl();
		return url.substring(url.lastIndexOf('/') + 1);
	}

	/** Waits for a tab's URL and heading, and for its data to finish loading. */
	protected void waitForTab(String urlFragment, String heading) {
		WaitUtils.waitForUrlToContain(urlFragment);
		WaitUtils.waitForVisible(XPathUtil.heading(heading));
		WaitUtils.waitForLoadersToDisappear();
	}

	/** Clicks Save on the form under {@code formTitle} and returns the success message. */
	protected String saveForm(String formTitle) {
		click(XPathUtil.submitUnder(formTitle));
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	/** Opens the add form of a section, e.g. openAddForm("Assigned Dependents", "Add Dependent"). */
	protected void openAddForm(String sectionHeading, String formTitle) {
		click(XPathUtil.sectionHeaderButton(sectionHeading));
		WaitUtils.waitForVisible(XPathUtil.heading(formTitle));
	}

	protected String inputValue(String label) {
		return WaitUtils.waitForVisible(XPathUtil.inputByLabel(label)).getDomProperty("value");
	}

	private void openTab(String name) {
		click(By.xpath("//a[contains(@class,'orangehrm-tabs-item') and normalize-space()=" + XPathUtil.literal(name) + "]"));
	}
}
