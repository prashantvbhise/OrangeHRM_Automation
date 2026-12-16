package components;

/** Left-hand menu entries, with the part of the URL each one opens (for an Admin user). */
public enum MenuItem {
	ADMIN("Admin", "/admin/"),
	PIM("PIM", "/pim/"),
	LEAVE("Leave", "/leave/"),
	TIME("Time", "/time/"),
	RECRUITMENT("Recruitment", "/recruitment/"),
	MY_INFO("My Info", "/pim/viewPersonalDetails"),
	PERFORMANCE("Performance", "/performance/"),
	DASHBOARD("Dashboard", "/dashboard/"),
	DIRECTORY("Directory", "/directory/"),
	MAINTENANCE("Maintenance", "/maintenance/"),
	CLAIM("Claim", "/claim/"),
	BUZZ("Buzz", "/buzz/");

	private final String label;
	private final String urlFragment;

	MenuItem(String label, String urlFragment) {
		this.label = label;
		this.urlFragment = urlFragment;
	}

	public String label() {
		return label;
	}

	public String urlFragment() {
		return urlFragment;
	}
}
