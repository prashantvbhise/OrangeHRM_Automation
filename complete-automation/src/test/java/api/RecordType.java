package api;

/**
 * Kinds of records the API lists in full (with limit=0), creates with POST and deletes in bulk by id. {@code nameField}
 * is the JSON field that holds each record's name, which is how tests and the sweeper recognise their own records.
 */
public enum RecordType {
	JOB_TITLES("/admin/job-titles", "title"),
	LOCATIONS("/admin/locations", "name"),
	PAY_GRADES("/admin/pay-grades", "name"),
	EMPLOYMENT_STATUSES("/admin/employment-statuses", "name"),
	JOB_CATEGORIES("/admin/job-categories", "name"),
	NATIONALITIES("/admin/nationalities", "name"),
	SKILLS("/admin/skills", "name"),
	EDUCATIONS("/admin/educations", "name"),
	LICENSES("/admin/licenses", "name"),
	LANGUAGES("/admin/languages", "name"),
	MEMBERSHIPS("/admin/memberships", "name"),
	LEAVE_TYPES("/leave/leave-types", "name"),
	CLAIM_EVENTS("/claim/events", "name"),
	EXPENSE_TYPES("/claim/expenses/types", "name"),
	VACANCIES("/recruitment/vacancies", "name"),
	KPIS("/performance/kpis", "title"),
	TRACKERS("/performance/config/trackers", "trackerName"),
	PROJECTS("/time/projects", "name"),
	CUSTOMERS("/time/customers", "name");

	private final String path;
	private final String nameField;

	RecordType(String path, String nameField) {
		this.path = path;
		this.nameField = nameField;
	}

	public String path() {
		return path;
	}

	public String nameField() {
		return nameField;
	}
}
