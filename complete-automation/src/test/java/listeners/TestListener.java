package listeners;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;

import utils.ScreenshotUtil;

/**
 * Writes each test result to the Extent report, with a screenshot on failure.
 * Each result keeps its own report entry as an attribute, so parallel tests can't write to each other's entry.
 * Registered for every run in META-INF/services/org.testng.ITestNGListener.
 */
public class TestListener implements ITestListener {

	public static final String SCREENSHOT_ATTRIBUTE = "screenshot.base64";
	private static final String EXTENT_TEST_ATTRIBUTE = "extent.test";

	@Override
	public void onTestStart(ITestResult result) {
		reportEntry(result);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		reportEntry(result).pass("Test passed");
	}

	@Override
	public void onTestFailure(ITestResult result) {
		logWithScreenshot(reportEntry(result), Status.FAIL, result);
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		ExtentTest entry = reportEntry(result);
		if (result.wasRetried()) {
			entry.assignCategory("Retried");
			logWithScreenshot(entry, Status.WARNING, result);
			entry.log(Status.WARNING, "This attempt failed and the test was run again: see the next entry for the final result");
		} else if (result.getThrowable() != null) {
			entry.skip(result.getThrowable());
		} else {
			entry.skip("Test skipped");
		}
	}

	@Override
	public void onFinish(ITestContext context) {
		ExtentManager.flush();
		System.out.println("Extent report: " + ExtentManager.getReportFile());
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

	private static String testName(ITestResult result) {
		String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
		Object[] parameters = result.getParameters();
		if (parameters != null && parameters.length > 0) {
			name += Arrays.stream(parameters).map(String::valueOf).collect(Collectors.joining(", ", " [", "]"));
		}
		return name;
	}

	private static void logWithScreenshot(ExtentTest entry, Status status, ITestResult result) {
		// BaseTest normally captures the screenshot before closing the browser; take one here if it hasn't
		String screenshot = (String) result.getAttribute(SCREENSHOT_ATTRIBUTE);
		if (screenshot == null) {
			screenshot = ScreenshotUtil.captureBase64();
		}
		Throwable error = result.getThrowable();
		if (screenshot != null) {
			entry.log(status, error, MediaEntityBuilder.createScreenCaptureFromBase64String(screenshot).build());
		} else {
			entry.log(status, error);
		}
	}
}
