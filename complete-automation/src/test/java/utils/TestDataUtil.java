package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class TestDataUtil {

	private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

	private TestDataUtil() {
	}

	/**
	 * A name no other test run will have, e.g. Auto_JobTitle_20261216143005_042.
	 * The demo site is shared, so every record a test creates must be unique.
	 */
	public static String uniqueName(String prefix) {
		return "Auto_" + prefix + "_" + LocalDateTime.now().format(STAMP) + "_"
				+ String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
	}
}
