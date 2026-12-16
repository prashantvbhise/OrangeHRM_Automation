package pages.pim;

import java.util.List;

import components.ConfirmDialog;
import components.OxdTable;
import data.EmergencyContact;
import utils.XPathUtil;

/** An employee's Emergency Contacts tab (/pim/viewEmergencyContacts/empNumber/N). */
public class EmergencyContactsPage extends EmployeeRecordPage {

	public static final String COL_NAME = "Name";
	public static final String COL_RELATIONSHIP = "Relationship";
	public static final String COL_MOBILE = "Mobile";

	private static final String SECTION = "Assigned Emergency Contacts";
	private static final String FORM_TITLE = "Save Emergency Contact";

	private final OxdTable table = OxdTable.inSection(SECTION);

	public EmergencyContactsPage waitUntilLoaded() {
		waitForTab("/pim/viewEmergencyContacts", SECTION);
		return this;
	}

	/** Adds a contact and returns the message, e.g. "Successfully Saved". */
	public String add(EmergencyContact contact) {
		openAddForm(SECTION, FORM_TITLE);
		type(XPathUtil.inputByLabel("Name"), contact.name());
		type(XPathUtil.inputByLabel("Relationship"), contact.relationship());
		type(XPathUtil.inputByLabel("Mobile"), contact.mobile());
		return saveForm(FORM_TITLE);
	}

	/** Deletes the contact with this name and returns the message, e.g. "Successfully Deleted". */
	public String delete(String name) {
		int row = table.findRow(COL_NAME, name);
		if (row < 0) {
			throw new IllegalArgumentException("No emergency contact named " + name);
		}
		table.clickRowAction(row, OxdTable.DELETE_ICON);
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		waitUntilLoaded();
		return message;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	public List<String> getColumnValues(String column) {
		return table.getColumnValues(column);
	}

	public String getCellText(int row, String column) {
		return table.getCellText(row, column);
	}

	public int findRow(String name) {
		return table.findRow(COL_NAME, name);
	}
}
