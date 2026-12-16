package data;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.temporal.TemporalAdjusters;
import java.util.Set;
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

	// The demo site's holidays, which repeat every year: leave cannot be taken on them
	private static final Set<MonthDay> DEMO_HOLIDAYS = Set.of(
			MonthDay.of(1, 1), MonthDay.of(3, 16), MonthDay.of(4, 20), MonthDay.of(5, 18), MonthDay.of(6, 21),
			MonthDay.of(6, 22), MonthDay.of(6, 24), MonthDay.of(7, 1), MonthDay.of(7, 4), MonthDay.of(7, 9),
			MonthDay.of(7, 13), MonthDay.of(11, 11), MonthDay.of(11, 12), MonthDay.of(12, 25), MonthDay.of(12, 26),
			MonthDay.of(12, 28));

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

	/**
	 * A working day for a leave request: a weekday that is not one of the demo site's holidays, inside the
	 * current leave period (the calendar year on the demo site), so entitlements for this period cover it.
	 * The next such day after today, or the last one before today in the final days of the year.
	 */
	public static LocalDate leaveDay() {
		LocalDate today = LocalDate.now();
		for (LocalDate day = today.plusDays(1); day.getYear() == today.getYear(); day = day.plusDays(1)) {
			if (isWorkingDay(day)) {
				return day;
			}
		}
		for (LocalDate day = today.minusDays(1); day.getYear() == today.getYear(); day = day.minusDays(1)) {
			if (isWorkingDay(day)) {
				return day;
			}
		}
		throw new IllegalStateException("No working day in " + today.getYear());
	}

	/**
	 * A Saturday in the current leave period, for a test holiday: Saturday is not a working day,
	 * so the holiday changes no one's leave, including that of tests running at the same time.
	 */
	public static LocalDate saturdayThisYear() {
		LocalDate today = LocalDate.now();
		LocalDate saturday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
		return saturday.getYear() == today.getYear() ? saturday : today.with(TemporalAdjusters.previous(DayOfWeek.SATURDAY));
	}

	private static boolean isWorkingDay(LocalDate day) {
		DayOfWeek weekday = day.getDayOfWeek();
		return weekday != DayOfWeek.SATURDAY && weekday != DayOfWeek.SUNDAY && !DEMO_HOLIDAYS.contains(MonthDay.from(day));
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
