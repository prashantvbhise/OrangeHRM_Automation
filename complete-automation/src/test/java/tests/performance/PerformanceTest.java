package tests.performance;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;

import org.testng.annotations.Test;

import components.OxdDatePicker;
import components.SideMenu;
import data.Employee;
import data.TestDataFactory;
import pages.admin.JobTitlesPage;
import pages.performance.KpisPage;
import pages.performance.MyReviewsPage;
import pages.performance.PerformanceMenu;
import pages.performance.ReviewPage;
import pages.performance.TrackersPage;
import pages.pim.JobDetailsPage;
import tests.pim.PimTestBase;
import utils.TestDataUtil;

/**
 * Performance: KPIs, reviews and trackers. Each test makes its own job title and KPI, so it does not depend on the
 * shared demo site's.
 *
 * On the demo site the admin and the supervisor cannot open reviews (their review lists are empty and a review's
 * page answers "Credential Required"), so the supervisor's final evaluation is not covered. For the same reason a
 * review can't be deleted, nor can its KPI: each run of the review test leaves one review and one KPI behind.
 */
public class PerformanceTest extends PimTestBase {

	@Test(groups = { "regression", "performance" }, description = "A KPI can be added for a job title, found by it, and deleted")
	public void kpiCanBeAddedFoundAndDeleted() {
		loginPage().loginAsAdmin();
		String jobTitle = addJobTitle();
		String kpi = TestDataUtil.uniqueName("KPI");

		KpisPage kpis = performanceMenu().openKpis();
		assertEquals(kpis.add(kpi, jobTitle, 1, 5), "Successfully Saved");

		kpis.filterByJobTitle(jobTitle);
		assertEquals(kpis.getRecordCount(), 1);
		assertEquals(kpis.getCellText(kpi, KpisPage.COL_JOB_TITLE), jobTitle);
		assertEquals(kpis.getCellText(kpi, KpisPage.COL_MIN_RATE), "1");
		assertEquals(kpis.getCellText(kpi, KpisPage.COL_MAX_RATE), "5");

		assertEquals(kpis.delete(kpi), "Successfully Deleted");
		assertFalse(kpis.isListed(kpi), kpi + " should be gone");
	}

	@Test(groups = { "regression", "performance", "e2e" }, description = "An employee completes the self-evaluation of a review the admin activated")
	public void employeeCompletesSelfEvaluation() {
		Employee supervisor = TestDataFactory.newEmployee();
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(supervisor);
		String jobTitle = addJobTitle();
		String kpi = TestDataUtil.uniqueName("KPI");
		performanceMenu().openKpis().add(kpi, jobTitle, 1, 5);

		// The review is of the employee's job title's KPIs, by one of their supervisors
		JobDetailsPage job = addAnother(employee).openJob();
		job.select(JobDetailsPage.JOB_TITLE, jobTitle);
		job.save();
		job.openReportTo().addSupervisorWithAnyMethod(supervisor.getLastName(), supervisor.getFirstAndLastName());

		LocalDate start = LocalDate.now().minusDays(30);
		LocalDate end = LocalDate.now().plusDays(30);
		String message = job.sideMenu().openPerformance().openAddReview()
				.fill(employee.getLastName(), supervisor.getLastName(), start, end, end.plusDays(10)).activate();
		assertEquals(message, "Successfully Activated");

		MyReviewsPage myReviews = switchUser(employee.getUsername(), employee.getPassword()).openPerformance().openMyReviews();
		assertEquals(myReviews.getRecordCount(), 1);
		assertEquals(myReviews.getCellText(0, MyReviewsPage.COL_JOB_TITLE), jobTitle);
		assertEquals(myReviews.getCellText(0, MyReviewsPage.COL_REVIEW_PERIOD),
				start.format(OxdDatePicker.format()) + " - " + end.format(OxdDatePicker.format()));
		assertEquals(myReviews.getCellText(0, MyReviewsPage.COL_SELF_EVALUATION_STATUS), ReviewPage.ACTIVATED);
		assertEquals(myReviews.getCellText(0, MyReviewsPage.COL_REVIEW_STATUS), ReviewPage.ACTIVATED);

		ReviewPage review = myReviews.open(0);
		assertEquals(review.getReviewStatus(), ReviewPage.ACTIVATED);
		assertTrue(review.getKpis().contains(kpi), "The review should ask for a rating of " + kpi + " but lists " + review.getKpis());
		review.rateKpi(kpi, "4", "Met the targets").enterGeneralComment("A good year");
		assertEquals(review.complete(), "Successfully Saved");

		myReviews = performanceMenu().openMyReviews();
		assertEquals(myReviews.getCellText(0, MyReviewsPage.COL_SELF_EVALUATION_STATUS), ReviewPage.COMPLETED);
		assertEquals(myReviews.getCellText(0, MyReviewsPage.COL_REVIEW_STATUS), ReviewPage.IN_PROGRESS);

		review = myReviews.open(0);
		// A saved rating is shown with two decimals
		assertEquals(review.getKpiRating(kpi), "4.00");
		assertFalse(review.isKpiRatingEditable(kpi), "A completed self-evaluation should be read-only");
	}

	@Test(groups = { "regression", "performance" }, description = "A tracker the admin adds for an employee is shown in their My Trackers")
	public void trackerIsShownToEmployee() {
		Employee reviewer = TestDataFactory.newEmployee();
		Employee employee = TestDataFactory.newEmployeeWithLogin();
		addAsAdmin(reviewer);
		addAnother(employee);
		String tracker = TestDataUtil.uniqueName("Tracker");
		cleanUpAfterTest("delete tracker " + tracker,
				() -> freshAdminSession().openPerformance().openTrackers().deleteIfPresent(tracker));

		TrackersPage trackers = new SideMenu().openPerformance().openTrackers();
		assertEquals(trackers.add(tracker, employee.getLastName(), reviewer.getLastName()), "Successfully Saved");
		assertTrue(trackers.isListed(tracker), tracker + " should be listed");
		assertEquals(trackers.getCellText(tracker, TrackersPage.COL_EMPLOYEE), employee.getFirstAndLastName());

		assertTrue(switchUser(employee.getUsername(), employee.getPassword()).openPerformance().openMyTrackers().isListed(tracker),
				tracker + " should be in the employee's My Trackers");
	}

	/** Adds a job title, deleted after the test, and ends on Performance. Needs an admin signed in. */
	private String addJobTitle() {
		String jobTitle = TestDataUtil.uniqueName("JobTitle");
		cleanUpAfterTest("delete job title " + jobTitle, () -> {
			JobTitlesPage jobTitles = freshAdminSession().openAdmin().openJobTitles();
			if (jobTitles.isListed(jobTitle)) {
				jobTitles.deleteJobTitle(jobTitle);
			}
		});
		new SideMenu().openAdmin().openJobTitles().addJobTitle(jobTitle, "Created by automated test");
		new SideMenu().openPerformance();
		return jobTitle;
	}

	private PerformanceMenu performanceMenu() {
		return new PerformanceMenu();
	}
}
