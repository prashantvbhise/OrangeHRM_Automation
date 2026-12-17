package listeners;

import java.util.Arrays;
import java.util.List;

import org.testng.IAlterSuiteListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import config.ConfigReader;

/**
 * Applies run settings to the suite XML before it starts, so they can be changed without editing the XML:
 * <ul>
 * <li>{@code thread.count}: how many tests (browsers) run at once, e.g. -Dthread.count=2. Unset keeps the suite's
 * thread-count. -DthreadCount is accepted too. A suite that isn't parallel, such as the one Surefire builds for
 * -Dtest, then runs its test methods in parallel.</li>
 * <li>{@code run.groups}: run only these TestNG groups, comma-separated, e.g. -Drun.groups=leave,e2e. Unset keeps
 * the suite's groups.</li>
 * </ul>
 * When a suite starts, the settings it really runs with are printed, so the console shows what a run did.
 * Registered for every run in META-INF/services/org.testng.ITestNGListener.
 */
public class RunSettingsListener implements IAlterSuiteListener, ISuiteListener {

	@Override
	public void alter(List<XmlSuite> suites) {
		ConfigReader.find("thread.count").or(() -> ConfigReader.find("threadCount"))
				.map(Integer::parseInt)
				.ifPresent(threads -> suites.forEach(suite -> setThreadCount(suite, threads)));
		ConfigReader.find("run.groups")
				.map(groups -> Arrays.stream(groups.split(",")).map(String::trim).filter(g -> !g.isEmpty()).toList())
				.ifPresent(groups -> suites.forEach(suite -> suite.getTests().forEach(test -> setGroups(test, groups))));
	}

	@Override
	public void onStart(ISuite suite) {
		XmlSuite xml = suite.getXmlSuite();
		List<String> groups = xml.getTests().stream().flatMap(test -> test.getIncludedGroups().stream()).distinct().toList();
		ExtentManager.addRunInfo("Suite", xml.getName());
		ExtentManager.addRunInfo("Environment", ConfigReader.environment().orElse("default") + " (" + ConfigReader.get("base.url") + ")");
		ExtentManager.addRunInfo("Browser", ConfigReader.get("browser") + (ConfigReader.getBoolean("headless") ? ", headless" : ""));
		ExtentManager.addRunInfo("Threads", String.valueOf(xml.getThreadCount()));
		ExtentManager.addRunInfo("Groups", groups.isEmpty() ? "all" : String.join(", ", groups));
		ExtentManager.addRunInfo("Retries", ConfigReader.get("retry.count"));
		System.out.printf("Run settings: suite '%s', %s, parallel %s with %d threads, groups %s, browser %s%s, retries %s, env %s%n",
				xml.getName(), ConfigReader.get("base.url"), xml.getParallel(), xml.getThreadCount(),
				groups.isEmpty() ? "(all)" : groups, ConfigReader.get("browser"),
				ConfigReader.getBoolean("headless") ? " (headless)" : "", ConfigReader.get("retry.count"),
				ConfigReader.environment().orElse("default"));
	}

	private static void setThreadCount(XmlSuite suite, int threads) {
		if (threads < 1) {
			throw new IllegalArgumentException("thread.count must be 1 or more, not " + threads);
		}
		suite.setThreadCount(threads);
		// A run chosen with -Dtest gets Surefire's own suite, which isn't parallel: asking for threads makes it so
		if (threads > 1 && suite.getParallel() == XmlSuite.ParallelMode.NONE) {
			suite.setParallel(XmlSuite.ParallelMode.METHODS);
		}
		suite.getTests().forEach(test -> test.setThreadCount(threads));
	}

	private static void setGroups(XmlTest test, List<String> groups) {
		test.setIncludedGroups(groups);
	}
}
