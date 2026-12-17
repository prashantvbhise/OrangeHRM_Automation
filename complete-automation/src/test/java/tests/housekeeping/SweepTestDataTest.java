package tests.housekeeping;

import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.testng.Reporter;
import org.testng.annotations.Test;

import config.ConfigReader;
import housekeeping.TestDataSweeper;

/**
 * Deletes data earlier runs left on the site. Not part of the regression suite: run it with
 * mvn test -Dsuite=sweep. Uses only the API, so no browser opens.
 */
public class SweepTestDataTest {

	@Test(groups = "sweep", description = "Leftover test data is deleted from the site")
	public void sweepLeftoverTestData() {
		TestDataSweeper.Result result = new TestDataSweeper(Duration.ofMinutes(ConfigReader.getInt("sweep.min.age.minutes"))).sweep();
		System.out.println(result);
		Reporter.log(result.toString().replace("\n", "<br>"));
		assertTrue(result.failures().isEmpty(), "Some leftovers could not be deleted:\n" + String.join("\n", result.failures()));
	}
}
