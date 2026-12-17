package listeners;

import java.time.Duration;

import org.testng.ISuite;
import org.testng.ISuiteListener;

import config.ConfigReader;
import housekeeping.TestDataSweeper;

/**
 * With sweep.before.run=true, deletes leftover test data before a suite starts, so the site doesn't fill up with
 * records earlier runs couldn't clean up. A sweep that fails is reported and the run goes on.
 * Registered for every run in META-INF/services/org.testng.ITestNGListener.
 */
public class SweepBeforeRunListener implements ISuiteListener {

	@Override
	public void onStart(ISuite suite) {
		if (!ConfigReader.getBoolean("sweep.before.run")) {
			return;
		}
		try {
			System.out.println(new TestDataSweeper(Duration.ofMinutes(ConfigReader.getInt("sweep.min.age.minutes"))).sweep());
		} catch (RuntimeException e) {
			System.err.println("Test data sweep before the run failed: " + e);
		}
	}
}
