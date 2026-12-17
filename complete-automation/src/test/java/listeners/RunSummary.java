package listeners;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import utils.FailureDiagnosis.Cause;

/**
 * Collects the results of a run and writes them as summary.md next to the Extent report: totals, then each failed
 * test with its likely cause, the tests that needed a retry, and failed clean-up steps. It's Markdown so that CI
 * can show it on the run's page (e.g. GitHub Actions' job summary). The same text is printed when the run ends.
 */
public final class RunSummary {

	/** One finished attempt of a test. */
	record Attempt(String test, Outcome outcome, String error, Optional<Cause> cause, String pageUrl) {
	}

	enum Outcome {
		PASSED, FAILED, RETRIED, SKIPPED
	}

	private static final Instant STARTED = Instant.now();
	private static final List<Attempt> ATTEMPTS = new ArrayList<>();
	private static final List<String> CLEANUP_FAILURES = new ArrayList<>();
	private static final Map<String, String> SETTINGS = new LinkedHashMap<>();

	private RunSummary() {
	}

	static synchronized void record(Attempt attempt) {
		ATTEMPTS.add(attempt);
	}

	static synchronized void recordCleanUpFailures(String test, List<String> failures) {
		failures.forEach(failure -> CLEANUP_FAILURES.add(test + ": " + failure));
	}

	/** A run setting to show at the top of the summary, e.g. "Threads" -> "2". */
	static synchronized void setting(String name, String value) {
		SETTINGS.put(name, value);
	}

	/** Writes summary.md into the report's folder and returns its text. */
	static synchronized String write(Path reportFolder) {
		String text = text();
		try {
			Files.createDirectories(reportFolder);
			Files.writeString(reportFolder.resolve("summary.md"), text, StandardCharsets.UTF_8);
		} catch (IOException e) {
			System.err.println("Could not write the run summary: " + e);
		}
		return text;
	}

	private static String text() {
		List<Attempt> failed = only(Outcome.FAILED);
		List<Attempt> retried = only(Outcome.RETRIED);
		long passed = only(Outcome.PASSED).size();
		long skipped = only(Outcome.SKIPPED).size();
		long passedAfterRetry = only(Outcome.PASSED).stream()
				.filter(p -> retried.stream().anyMatch(r -> r.test().equals(p.test()))).count();

		StringBuilder md = new StringBuilder();
		md.append("## OrangeHRM test run: ").append(failed.isEmpty() ? "passed" : "FAILED").append("\n\n");
		md.append("| Passed | Failed | Skipped | Passed after a retry | Time |\n|---|---|---|---|---|\n");
		md.append("| ").append(passed).append(" | ").append(failed.size()).append(" | ").append(skipped).append(" | ")
				.append(passedAfterRetry).append(" | ").append(duration()).append(" |\n\n");
		if (!SETTINGS.isEmpty()) {
			SETTINGS.forEach((name, value) -> md.append("- **").append(name).append(":** ").append(value).append('\n'));
			md.append('\n');
		}
		if (!failed.isEmpty()) {
			md.append("### Failed\n\n");
			failed.forEach(attempt -> md.append(line(attempt)));
			md.append('\n');
		}
		if (!retried.isEmpty()) {
			md.append("### Needed a retry\n\n");
			retried.forEach(attempt -> md.append(line(attempt)));
			md.append('\n');
		}
		if (!CLEANUP_FAILURES.isEmpty()) {
			md.append("### Clean-up failed\n\nRun `mvn test -Dsuite=sweep` to remove what was left.\n\n");
			CLEANUP_FAILURES.forEach(failure -> md.append("- ").append(oneLine(failure)).append('\n'));
			md.append('\n');
		}
		return md.toString();
	}

	private static String line(Attempt attempt) {
		String cause = attempt.cause().map(c -> " **" + c.label() + ".**").orElse("");
		String page = attempt.pageUrl().isEmpty() ? "" : " (page: " + attempt.pageUrl() + ")";
		return "- `" + attempt.test() + "`:" + cause + " " + oneLine(attempt.error()) + page + "\n";
	}

	private static List<Attempt> only(Outcome outcome) {
		return ATTEMPTS.stream().filter(a -> a.outcome() == outcome).toList();
	}

	private static String duration() {
		Duration d = Duration.between(STARTED, Instant.now());
		return d.toMinutes() + " min " + d.toSecondsPart() + " s";
	}

	/** The first line of a message, shortened, so the summary stays readable. */
	private static String oneLine(String text) {
		if (text == null) {
			return "";
		}
		String line = text.strip().lines().findFirst().orElse("");
		return line.length() > 220 ? line.substring(0, 220) + "..." : line;
	}
}
