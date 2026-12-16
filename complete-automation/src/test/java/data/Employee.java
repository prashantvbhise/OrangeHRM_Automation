package data;

/** An employee to create in PIM. Login details are optional: leave username null to create none. */
public class Employee {

	private String firstName;
	private String middleName = "";
	private String lastName;
	private String employeeId;
	private String username;
	private String password;
	private boolean loginEnabled = true;

	public String getFirstName() {
		return firstName;
	}

	public Employee firstName(String firstName) {
		this.firstName = firstName;
		return this;
	}

	public String getMiddleName() {
		return middleName;
	}

	public Employee middleName(String middleName) {
		this.middleName = middleName;
		return this;
	}

	public String getLastName() {
		return lastName;
	}

	public Employee lastName(String lastName) {
		this.lastName = lastName;
		return this;
	}

	public String getEmployeeId() {
		return employeeId;
	}

	public Employee employeeId(String employeeId) {
		this.employeeId = employeeId;
		return this;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public boolean isLoginEnabled() {
		return loginEnabled;
	}

	public boolean hasLoginDetails() {
		return username != null;
	}

	public Employee loginDetails(String username, String password, boolean enabled) {
		this.username = username;
		this.password = password;
		this.loginEnabled = enabled;
		return this;
	}

	/** "First Last", as OrangeHRM shows it in the header and in most lists. */
	public String getFirstAndLastName() {
		return firstName + " " + lastName;
	}

	@Override
	public String toString() {
		return getFirstAndLastName() + " (" + employeeId + ")";
	}
}
