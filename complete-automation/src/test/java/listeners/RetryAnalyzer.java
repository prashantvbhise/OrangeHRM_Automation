package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import config.ConfigReader;

/**
 * Runs a failed test again, up to retry.count times. Meant for the shared demo site's slowness:
 * a test that needs a retry is still shown in the report under "Retried", so real flakiness stays visible.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

	private int attempts;

	@Override
	public boolean retry(ITestResult result) {
		if (attempts < ConfigReader.getInt("retry.count")) {
			attempts++;
			return true;
		}
		return false;
	}
}
