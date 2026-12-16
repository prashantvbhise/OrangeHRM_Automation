package pages.performance;

import java.time.LocalDate;

import org.openqa.selenium.By;

import components.OxdAutocomplete;
import components.OxdDatePicker;
import utils.WaitUtils;
import utils.XPathUtil;

/** The admin's Add Review form (/performance/saveReview), opened from Manage Performance Reviews. */
public class AddReviewPage extends PerformanceBasePage {

	private static final By ADD = By.xpath("//button[normalize-space()='Add']");
	private static final By ACTIVATE = By.xpath("//button[normalize-space()='Activate']");

	/** From the Manage Performance Reviews list, opens the form. */
	AddReviewPage open() {
		waitForList("/performance/searchPerformanceReview", "Manage Performance Reviews");
		click(ADD);
		WaitUtils.waitForVisible(XPathUtil.heading("Add Review"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/**
	 * Fills in a review of the employee whose name contains {@code employeeName}, by the supervisor whose name
	 * contains {@code supervisorName}. The supervisor must be one of the employee's supervisors (Report-to).
	 */
	public AddReviewPage fill(String employeeName, String supervisorName, LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate) {
		new OxdAutocomplete("Employee Name").selectFirstMatch(employeeName);
		new OxdAutocomplete("Supervisor Reviewer").selectFirstMatch(supervisorName);
		new OxdDatePicker("Review Period Start Date").setDate(periodStart);
		new OxdDatePicker("Review Period End Date").setDate(periodEnd);
		new OxdDatePicker("Due Date").setDate(dueDate);
		return this;
	}

	/** Saves the review and makes it available to the employee and supervisor. Returns the message, "Successfully Activated". */
	public String activate() {
		click(ACTIVATE);
		String message = toast().waitForSuccess();
		WaitUtils.waitForUrlToContain("/performance/searchPerformanceReview");
		return message;
	}
}
