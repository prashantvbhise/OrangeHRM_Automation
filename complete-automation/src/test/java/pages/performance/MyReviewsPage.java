package pages.performance;

import org.openqa.selenium.By;

import components.OxdTable;
import utils.WaitUtils;

/** Performance > Manage Reviews > My Reviews (/performance/myPerformanceReview): the signed-in employee's reviews. */
public class MyReviewsPage extends PerformanceBasePage {

	public static final String COL_JOB_TITLE = "Job Title";
	public static final String COL_REVIEW_PERIOD = "Review Period";
	public static final String COL_DUE_DATE = "Due Date";
	public static final String COL_SELF_EVALUATION_STATUS = "Self Evaluation Status";
	public static final String COL_REVIEW_STATUS = "Review Status";

	private final OxdTable table = new OxdTable();

	public MyReviewsPage waitUntilLoaded() {
		waitForList("/performance/myPerformanceReview", "My Reviews");
		return this;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	public String getCellText(int row, String column) {
		return table.getCellText(row, column);
	}

	/** Opens a review with its row's button, for self-evaluation or, once completed, to view it. */
	public ReviewPage open(int row) {
		WaitUtils.waitForLoadersToDisappear();
		click(By.xpath("(//div[contains(@class,'oxd-table-card')])[" + (row + 1) + "]//button"));
		return new ReviewPage().waitUntilLoaded();
	}
}
