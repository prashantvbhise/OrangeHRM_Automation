package pages.pim;

import java.util.List;

import components.OxdAutocomplete;
import components.OxdDropdown;
import components.OxdTable;

/** An employee's Report-to tab (/pim/viewReportToDetails/empNumber/N): supervisors and subordinates. */
public class ReportToPage extends EmployeeRecordPage {

	public static final String COL_NAME = "Name";
	public static final String COL_REPORTING_METHOD = "Reporting Method";

	private static final String SUPERVISORS = "Assigned Supervisors";
	private static final String SUBORDINATES = "Assigned Subordinates";
	private static final String ADD_SUPERVISOR = "Add Supervisor";

	public ReportToPage waitUntilLoaded() {
		waitForTab("/pim/viewReportToDetails", SUPERVISORS);
		return this;
	}

	/**
	 * Assigns a supervisor and returns the message, e.g. "Successfully Saved".
	 * {@code searchText} is typed into the name field; {@code suggestion} is the entry to pick.
	 */
	public String addSupervisor(String searchText, String suggestion, String reportingMethod) {
		openAddForm(SUPERVISORS, ADD_SUPERVISOR);
		new OxdAutocomplete("Name").select(searchText, suggestion);
		new OxdDropdown("Reporting Method").select(reportingMethod);
		return saveForm(ADD_SUPERVISOR);
	}

	/**
	 * Assigns a supervisor with the first reporting method on the list, and returns that method. For the shared
	 * demo site, where other people add and remove reporting methods.
	 */
	public String addSupervisorWithAnyMethod(String searchText, String suggestion) {
		openAddForm(SUPERVISORS, ADD_SUPERVISOR);
		new OxdAutocomplete("Name").select(searchText, suggestion);
		String method = new OxdDropdown("Reporting Method").selectFirstOption();
		saveForm(ADD_SUPERVISOR);
		return method;
	}

	public List<String> getSupervisorNames() {
		return OxdTable.inSection(SUPERVISORS).getColumnValues(COL_NAME);
	}

	public List<String> getSubordinateNames() {
		return OxdTable.inSection(SUBORDINATES).getColumnValues(COL_NAME);
	}

	public String getSupervisorReportingMethod(int row) {
		return OxdTable.inSection(SUPERVISORS).getCellText(row, COL_REPORTING_METHOD);
	}
}
