package pages.performance;

import base.UiActions;
import components.TopNavTabs;

/**
 * The Performance module's top menu. An admin sees Configure (KPIs, Trackers), Manage Reviews, My Trackers and
 * Employee Trackers; an employee sees Manage Reviews (My Reviews) and My Trackers.
 */
public class PerformanceMenu extends UiActions {

	private final TopNavTabs tabs = new TopNavTabs();

	public KpisPage openKpis() {
		tabs.openMenu("Configure", "KPIs");
		return new KpisPage().waitUntilLoaded();
	}

	public TrackersPage openTrackers() {
		tabs.openMenu("Configure", "Trackers");
		return new TrackersPage().waitUntilLoaded();
	}

	/** The admin's form for a new review, reached from Manage Reviews. */
	public AddReviewPage openAddReview() {
		tabs.openMenu("Manage Reviews", "Manage Reviews");
		return new AddReviewPage().open();
	}

	public MyReviewsPage openMyReviews() {
		tabs.openMenu("Manage Reviews", "My Reviews");
		return new MyReviewsPage().waitUntilLoaded();
	}

	public MyTrackersPage openMyTrackers() {
		tabs.open("My Trackers");
		return new MyTrackersPage().waitUntilLoaded();
	}
}
