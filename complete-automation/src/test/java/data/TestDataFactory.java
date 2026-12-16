package data;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds test data that no other run, or other person on the shared demo site, will have.
 * Tests search for their records by employee ID or username, never by name alone.
 */
public final class TestDataFactory {

	private static final String[] FIRST_NAMES = { "Asha", "Ravi", "Meera", "Daniel", "Sofia", "Kenji", "Amara", "Lucas" };
	private static final String[] LAST_NAMES = { "Patil", "Kulkarni", "Fernandes", "Novak", "Okafor", "Lindqvist", "Tanaka", "Moreau" };

	// Meets OrangeHRM's rules: at least 7 characters, with a letter, a number and a symbol
	private static final String PASSWORD = "Auto@Test123";

	private TestDataFactory() {
	}

	/** An employee with a unique ID and no login details. */
	public static Employee newEmployee() {
		String id = uniqueDigits(10);
		return new Employee()
				.firstName(pick(FIRST_NAMES))
				// Unique last name, so a name search finds only this employee
				.lastName(pick(LAST_NAMES) + "Auto" + id.substring(4))
				.employeeId(id);
	}

	/** An employee with a unique ID and an enabled ESS login. */
	public static Employee newEmployeeWithLogin() {
		Employee employee = newEmployee();
		return employee.loginDetails("auto" + employee.getEmployeeId(), PASSWORD, true);
	}

	/** Contact details with a unique work email (OrangeHRM rejects one another employee already has). */
	public static ContactDetails newContactDetails() {
		String digits = uniqueDigits(10);
		return new ContactDetails("12 MG Road", "Pune", "Maharashtra", "411001", "India",
				"98" + digits.substring(2), "auto" + digits + "@example.com");
	}

	public static EmergencyContact newEmergencyContact() {
		return new EmergencyContact(pick(FIRST_NAMES) + " " + pick(LAST_NAMES), "Sibling", "97" + uniqueDigits(8));
	}

	public static Dependent newDependent() {
		return new Dependent(pick(FIRST_NAMES) + " " + pick(LAST_NAMES), "Child", LocalDate.of(2015, 6, 12));
	}

	/** A string of digits, unique per call in practice: the clock plus random digits. Employee IDs allow 10 characters. */
	public static String uniqueDigits(int length) {
		String millis = String.valueOf(System.currentTimeMillis());
		String random = String.format("%04d", ThreadLocalRandom.current().nextInt(10_000));
		String digits = millis + random;
		return digits.substring(digits.length() - length);
	}

	/** A file under src/test/resources/testdata, as an absolute path a file input can be given. */
	public static Path testFile(String name) {
		URL url = TestDataFactory.class.getClassLoader().getResource("testdata/" + name);
		if (url == null) {
			throw new IllegalArgumentException("No file testdata/" + name + " in src/test/resources");
		}
		try {
			return Paths.get(url.toURI()).toAbsolutePath();
		} catch (URISyntaxException e) {
			throw new IllegalStateException(e);
		}
	}

	private static String pick(String[] values) {
		return values[ThreadLocalRandom.current().nextInt(values.length)];
	}
}
