package pages.pim;

import components.OxdDatePicker;
import components.OxdDropdown;
import components.OxdTable;
import data.Dependent;
import utils.XPathUtil;

/** An employee's Dependents tab (/pim/viewDependents/empNumber/N). */
public class DependentsPage extends EmployeeRecordPage {

	public static final String COL_NAME = "Name";
	public static final String COL_RELATIONSHIP = "Relationship";
	public static final String COL_DATE_OF_BIRTH = "Date of Birth";

	private static final String SECTION = "Assigned Dependents";
	private static final String FORM_TITLE = "Add Dependent";

	private final OxdTable table = OxdTable.inSection(SECTION);

	public DependentsPage waitUntilLoaded() {
		waitForTab("/pim/viewDependents", SECTION);
		return this;
	}

	/** Adds a dependent and returns the message, e.g. "Successfully Saved". */
	public String add(Dependent dependent) {
		openAddForm(SECTION, FORM_TITLE);
		type(XPathUtil.inputByLabel("Name"), dependent.name());
		new OxdDropdown("Relationship").select(dependent.relationship());
		new OxdDatePicker("Date of Birth").setDate(dependent.dateOfBirth());
		return saveForm(FORM_TITLE);
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	/** The row for this dependent's name, or -1. */
	public int findRow(String name) {
		return table.findRow(COL_NAME, name);
	}

	public String getCellText(int row, String column) {
		return table.getCellText(row, column);
	}
}
