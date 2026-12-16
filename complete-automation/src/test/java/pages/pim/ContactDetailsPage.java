package pages.pim;

import components.OxdDropdown;
import data.ContactDetails;
import utils.XPathUtil;

/** An employee's Contact Details tab (/pim/contactDetails/empNumber/N). */
public class ContactDetailsPage extends EmployeeRecordPage {

	private static final String TITLE = "Contact Details";

	private final OxdDropdown country = new OxdDropdown("Country");

	public ContactDetailsPage waitUntilLoaded() {
		waitForTab("/pim/contactDetails", TITLE);
		return this;
	}

	public ContactDetailsPage fill(ContactDetails details) {
		type(XPathUtil.inputByLabel("Street 1"), details.street1());
		type(XPathUtil.inputByLabel("City"), details.city());
		type(XPathUtil.inputByLabel("State/Province"), details.state());
		type(XPathUtil.inputByLabel("Zip/Postal Code"), details.zip());
		country.select(details.country());
		type(XPathUtil.inputByLabel("Mobile"), details.mobile());
		type(XPathUtil.inputByLabel("Work Email"), details.workEmail());
		return this;
	}

	/** Saves and returns the message, e.g. "Successfully Updated". */
	public String save() {
		return saveForm(TITLE);
	}

	/** The values now shown in the form. */
	public ContactDetails read() {
		return new ContactDetails(
				inputValue("Street 1"),
				inputValue("City"),
				inputValue("State/Province"),
				inputValue("Zip/Postal Code"),
				country.getSelected(),
				inputValue("Mobile"),
				inputValue("Work Email"));
	}

	public ContactDetailsPage reload() {
		driver().navigate().refresh();
		return waitUntilLoaded();
	}
}
