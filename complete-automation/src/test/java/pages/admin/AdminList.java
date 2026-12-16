package pages.admin;

/**
 * Admin lists whose records are just a name: each is a list with Add, edit and delete, and an add form with one
 * required field. Opened from the Admin top menu: {@code menu} is the tab, and {@code item} its drop-down entry
 * (null for a tab that opens the page directly, such as Nationalities).
 */
public enum AdminList {
	EMPLOYMENT_STATUS("Job", "Employment Status", "Employment Status", "Name", "Employment Status"),
	JOB_CATEGORIES("Job", "Job Categories", "Job Categories", "Name", "Job Category"),
	NATIONALITIES("Nationalities", null, "Nationalities", "Name", "Nationality"),
	SKILLS("Qualifications", "Skills", "Skills", "Name", "Name"),
	EDUCATION("Qualifications", "Education", "Education", "Level", "Level"),
	LICENSES("Qualifications", "Licenses", "Licenses", "Name", "Name"),
	LANGUAGES("Qualifications", "Languages", "Languages", "Name", "Name"),
	MEMBERSHIPS("Qualifications", "Memberships", "Memberships", "Name", "Membership");

	private final String menu;
	private final String item;
	private final String title;
	private final String field;
	private final String column;

	AdminList(String menu, String item, String title, String field, String column) {
		this.menu = menu;
		this.item = item;
		this.title = title;
		this.field = field;
		this.column = column;
	}

	public String menu() {
		return menu;
	}

	public String item() {
		return item;
	}

	/** The list's heading. */
	public String title() {
		return title;
	}

	/** The label of the add form's one required field. */
	public String field() {
		return field;
	}

	/** The list column showing that field. */
	public String column() {
		return column;
	}
}
