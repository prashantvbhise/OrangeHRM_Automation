package data;

import java.time.LocalDate;

/** Leave request statuses, as the leave lists show them (without the day count in brackets). */
public final class LeaveStatus {

	public static final String PENDING_APPROVAL = "Pending Approval";
	public static final String SCHEDULED = "Scheduled";
	public static final String TAKEN = "Taken";
	public static final String REJECTED = "Rejected";
	public static final String CANCELLED = "Cancelled";

	private LeaveStatus() {
	}

	/** Approved leave is "Scheduled" while it is in the future and "Taken" once its day has come. */
	public static String approvedStatusFor(LocalDate day) {
		return day.isAfter(LocalDate.now()) ? SCHEDULED : TAKEN;
	}
}
