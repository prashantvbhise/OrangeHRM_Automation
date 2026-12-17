package listeners;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;

import listeners.RunSummary.Attempt;
import listeners.RunSummary.Outcome;
import utils.FailureDiagnosis;
import utils.FailureDiagnosis.Diagnosis;
import utils.ScreenshotUtil;

/**
 * Writes each test result to the Extent report, with a screenshot on failure, the page the browser was on, the
 * likely cause when the site was at fault (see utils.FailureDiagnosis) and any clean-up step that failed. Also feeds
 * the run summary (RunSummary), written when the run ends.
 * Each result keeps its own report entry as an attribute, so parallel tests can't write to each other's entry.
 * Registered for every run in META-INF/services/org.testng.ITestNGListener.
 */
public class TestListener implements ITestListener {

	private static final String DIAGNOSIS_ATTRIBUTE = "failure.diagnosis";
	private static final String EXTENT_TEST_ATTRIBUTE = "extent.test";
	// Extent drops spaces from category names, so they are hyphenated
	private static final String CLEANUP_CATEGORY = "Clean-up-failed";

	@Override
	public void onTestStart(ITestResult result) {
		reportEntry(result);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		ExtentTest entry = reportEntry(result);
		entry.pass("Test passed");
		finish(result, entry, Outcome.PASSED);
	}

	@Override
	public void onTestFailure(ITestResult result) {
		ExtentTest entry = reportEntry(result);
		logWithScreenshot(entry, Status.FAIL, result);
		finish(result, entry, Outcome.FAILED);
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		ExtentTest entry = reportEntry(result);
		if (result.wasRetried()) {
			entry.assignCategory("Retried");
			logWithScreenshot(entry, Status.WARNING, result);
			entry.log(Status.WARNING, "This attempt failed and the test was run again: see the next entry for the final result");
			finish(result, entry, Outcome.RETRIED);
		} else {
			if (result.getThrowable() != null) {
				entry.skip(result.getThrowable());
			} else {
				entry.skip("Test skipped");
			}
			finish(result, entry, Outcome.SKIPPED);
		}
	}

	@Override
	public void onFinish(ITestContext context) {
		ExtentManager.flush();
		String summary = RunSummary.write(ExtentManager.getReportFile().getParent());
		System.out.println();
		System.out.println(summary);
		System.out.println("Extent report: " + ExtentManager.getReportFile());
		System.out.println("Run summary: " + ExtentManager.getReportFile().resolveSibling("summary.md"));
	}

	/**
	 * Adds clean-up steps that failed to the test's report entry and the run summary. BaseTest calls it after the
	 * clean-up, which runs once TestNG has already reported the result.
	 */
	public static void reportCleanUpFailures(ITestResult result, List<String> failures) {
		ExtentTest entry = (ExtentTest) result.getAttribute(EXTENT_TEST_ATTRIBUTE);
		if (entry != null) {
			entry.assignCategory(CLEANUP_CATEGORY);
			failures.forEach(failure -> entry.log(Status.WARNING, failure
					+ ". The record may be left on the site: mvn test -Dsuite=sweep removes it."));
		}
		RunSummary.recordCleanUpFailures(testName(result), failures);
	}

	/** Adds the attempt to the run summary. */
	private static void finish(ITestResult result, ExtentTest entry, Outcome outcome) {
		Optional<Diagnosis> diagnosis = diagnosis(result);
		Throwable error = result.getThrowable();
		RunSummary.record(new Attempt(testName(result), outcome, error == null ? null : error.toString(),
				diagnosis.flatMap(Diagnosis::cause), diagnosis.map(Diagnosis::pageUrl).orElse("")));
	}

	private ExtentTest reportEntry(ITestResult result) {
		Object existing = result.getAttribute(EXTENT_TEST_ATTRIBUTE);
		if (existing != null) {
			return (ExtentTest) existing;
		}
		ExtentTest entry = ExtentManager.getInstance()
				.createTest(testName(result), result.getMethod().getDescription())
				.assignCategory(result.getMethod().getGroups());
		result.setAttribute(EXTENT_TEST_ATTRIBUTE, entry);
		return entry;
	}

	/** Class.method, plus the data provider's values: a row's "case" column, if it has one, or all its values. */
	static String testName(ITestResult result) {
		String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
		Object[] parameters = result.getParameters();
		if (parameters != null && parameters.length > 0) {
			name += Arrays.stream(parameters).map(TestListener::describe).collect(Collectors.joining(", ", " [", "]"));
		}
		return name;
	}

	private static String describe(Object parameter) {
		if (parameter instanceof Map<?, ?> row && row.containsKey("case")) {
			return String.valueOf(row.get("case"));
		}
		return String.valueOf(parameter);
	}

	private static Optional<Diagnosis> diagnosis(ITestResult result) {
		return Optional.ofNullable((Diagnosis) result.getAttribute(DIAGNOSIS_ATTRIBUTE));
	}

	private static void logWithScreenshot(ExtentTest entry, Status status, ITestResult result) {
		// TestNG calls this before @AfterMethod, so the browser still shows the page the test failed on
		String screenshot = ScreenshotUtil.captureBase64();
		boolean loginExpected = Arrays.asList(result.getMethod().getGroups()).contains("auth");
		Diagnosis found = FailureDiagnosis.diagnose(result.getThrowable(), loginExpected);
		result.setAttribute(DIAGNOSIS_ATTRIBUTE, found);
		diagnosis(result).ifPresent(diagnosis -> {
			diagnosis.cause().ifPresent(cause -> {
				entry.assignCategory(cause.label().replace(' ', '-'));
				entry.log(status, "Likely cause: " + cause.label() + ". " + cause.explanation());
			});
			if (!diagnosis.pageUrl().isEmpty()) {
				entry.info("Page when it failed: " + diagnosis.pageUrl());
			}
		});
		Throwable error = result.getThrowable();
		if (screenshot != null) {
			entry.log(status, error, MediaEntityBuilder.createScreenCaptureFromBase64String(screenshot).build());
		} else {
			entry.log(status, error);
		}
	}
}
