package data;

import java.time.LocalDate;

/** A leave request, as entered on Apply Leave or Assign Leave. */
public record LeaveRequest(String leaveType, LocalDate from, LocalDate to, String comment) {

	/** A full-day request for one day. */
	public static LeaveRequest oneDay(String leaveType, LocalDate day, String comment) {
		return new LeaveRequest(leaveType, day, day, comment);
	}
}
