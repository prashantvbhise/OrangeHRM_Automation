package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TestDataUtil {

	private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

	// What uniqueName makes, perhaps with more after it (a test may rename a record, e.g. "..._Renamed")
	private static final Pattern TEST_NAME = Pattern.compile("^Auto_.+?_(\\d{14})_\\d{3}");
	// Names used by throw-away probes while writing tests, which have no time stamp
	private static final Pattern PROBE_NAME = Pattern.compile("^Auto_(Api)?Probe");

	private TestDataUtil() {
	}

	/**
	 * A name no other test run will have, e.g. Auto_JobTitle_20261216143005_042.
	 * The demo site is shared, so every record a test creates must be unique.
	 * The time stamp (local time) also tells the leftover sweeper how old a record is.
	 */
	public static String uniqueName(String prefix) {
		return "Auto_" + prefix + "_" + LocalDateTime.now().format(STAMP) + "_"
				+ String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
	}

	/** Whether {@code name} was made by uniqueName (or is a probe's name), i.e. belongs to these tests. */
	public static boolean isTestName(String name) {
		return name != null && (TEST_NAME.matcher(name).find() || PROBE_NAME.matcher(name).find());
	}

	/** When a record named by uniqueName was created; empty for other names, including probes' names. */
	public static Optional<LocalDateTime> createdAt(String name) {
		Matcher matcher = name == null ? null : TEST_NAME.matcher(name);
		return matcher != null && matcher.find() ? Optional.of(LocalDateTime.parse(matcher.group(1), STAMP)) : Optional.empty();
	}
}
