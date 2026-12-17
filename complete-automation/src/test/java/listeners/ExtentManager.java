package listeners;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import config.ConfigReader;

/** One Extent report per run, in reports/<date_time>/index.html, so runs on the same day don't overwrite each other. */
public final class ExtentManager {

	private static ExtentReports extent;
	private static Path reportFile;

	private ExtentManager() {
	}

	public static synchronized ExtentReports getInstance() {
		if (extent == null) {
			String runStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
			reportFile = Paths.get(System.getProperty("user.dir"), "reports", runStamp, "index.html");

			ExtentSparkReporter reporter = new ExtentSparkReporter(reportFile.toString());
			reporter.config().setReportName("OrangeHRM Automation Report");
			reporter.config().setDocumentTitle("Test Results");

			extent = new ExtentReports();
			extent.attachReporter(reporter);
			extent.setSystemInfo("Tester", ConfigReader.get("report.tester"));
			extent.setSystemInfo("Java", System.getProperty("java.version"));
		}
		return extent;
	}

	/** Adds a run setting to the report's environment details and to the run summary. */
	public static synchronized void addRunInfo(String name, String value) {
		getInstance().setSystemInfo(name, value);
		RunSummary.setting(name, value);
	}

	public static synchronized void flush() {
		if (extent != null) {
			extent.flush();
		}
	}

	public static synchronized Path getReportFile() {
		return reportFile;
	}
}
