package pages.leave;

import data.LeaveRequest;

/** Leave > Apply (/leave/applyLeave): an employee asks for leave, which then awaits approval. */
public class ApplyLeavePage extends LeaveFormPage {

	public ApplyLeavePage waitUntilLoaded() {
		waitForForm("/leave/applyLeave", "Apply Leave");
		return this;
	}

	/** Applies for leave and returns the message shown: "Successfully Saved", or the reason it failed. */
	public String apply(LeaveRequest request) {
		return fillAndSubmit(request);
	}
}
