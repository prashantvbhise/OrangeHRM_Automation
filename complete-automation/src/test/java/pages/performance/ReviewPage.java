package pages.performance;

import java.util.List;

import org.openqa.selenium.By;

import utils.WaitUtils;
import utils.XPathUtil;

/**
 * A performance review (/performance/reviewEvaluate/id/N): its summary, and the evaluation the signed-in
 * employee fills in, one rating and comment per KPI and a general comment.
 */
public class ReviewPage extends PerformanceBasePage {

	public static final String ACTIVATED = "Activated";
	public static final String IN_PROGRESS = "In Progress";
	public static final String COMPLETED = "Completed";

	private static final By TITLE = By.xpath("//h5[normalize-space()='Performance Review']");
	// The general comment has a paragraph, not a label, beside it
	private static final By GENERAL_COMMENT = By.xpath("//p[contains(@class,'orangehrm-evaluation-grid-general-label')]/parent::div/following-sibling::div[1]//textarea");
	private static final By BUTTONS = By.xpath("//div[contains(@class,'orangehrm-performance-review-actions')]//button");
	private static final By CONFIRM_OK = By.xpath("//div[contains(@class,'oxd-dialog-sheet')]//button[normalize-space()='Ok']");

	public ReviewPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/performance/reviewEvaluate");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.getWait().until(d -> !getSummary("Review Status").isEmpty());
		return this;
	}

	/** The review's status in its summary, e.g. "Activated". */
	public String getReviewStatus() {
		return getSummary("Review Status");
	}

	/** The review period in the summary, e.g. "2026-16-11 - 2027-15-01". */
	public String getReviewPeriod() {
		return getSummary("Review Period");
	}

	/** The KPIs to rate, by name. */
	public List<String> getKpis() {
		return texts(By.cssSelector("p.orangehrm-evaluation-grid-kpi-label"));
	}

	/** Rates a KPI, and comments on it. */
	public ReviewPage rateKpi(String kpi, String rating, String comment) {
		type(kpiField(kpi, 1, "input"), rating);
		type(kpiField(kpi, 2, "textarea"), comment);
		return this;
	}

	public String getKpiRating(String kpi) {
		return WaitUtils.waitForVisible(kpiField(kpi, 1, "input")).getDomProperty("value");
	}

	public boolean isKpiRatingEditable(String kpi) {
		return WaitUtils.waitForVisible(kpiField(kpi, 1, "input")).isEnabled();
	}

	public ReviewPage enterGeneralComment(String comment) {
		type(GENERAL_COMMENT, comment);
		return this;
	}

	/** The buttons under the evaluation, e.g. [Cancel, Save, Complete]; none but Back once it is completed. */
	public List<String> getAvailableActions() {
		WaitUtils.waitForLoadersToDisappear();
		return texts(BUTTONS);
	}

	/** Completes the evaluation, confirming that it becomes read-only. Returns the message, e.g. "Successfully Saved". */
	public String complete() {
		click(By.xpath("//button[normalize-space()='Complete']"));
		click(CONFIRM_OK);
		return toast().waitForSuccess();
	}

	/** The value under a label in the review's summary. */
	private String getSummary(String label) {
		By value = By.xpath("//div[contains(@class,'orangehrm-performance-review-column')]/p[normalize-space()=" + XPathUtil.literal(label)
				+ "]/following-sibling::p[1]");
		return isDisplayed(value) ? driver().findElement(value).getText().trim() : "";
	}

	/** The rating ({@code column} 1) or comment (2) next to a KPI's name. */
	private static By kpiField(String kpi, int column, String tag) {
		return By.xpath("//p[contains(@class,'orangehrm-evaluation-grid-kpi-label')][@title=" + XPathUtil.literal(kpi)
				+ "]/parent::div/following-sibling::div[" + column + "]//" + tag);
	}
}
