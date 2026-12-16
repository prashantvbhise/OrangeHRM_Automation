package data;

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

	/** A string of digits, unique per call in practice: the clock plus random digits. Employee IDs allow 10 characters. */
	public static String uniqueDigits(int length) {
		String millis = String.valueOf(System.currentTimeMillis());
		String random = String.format("%04d", ThreadLocalRandom.current().nextInt(10_000));
		String digits = millis + random;
		return digits.substring(digits.length() - length);
	}

	private static String pick(String[] values) {
		return values[ThreadLocalRandom.current().nextInt(values.length)];
	}
}
