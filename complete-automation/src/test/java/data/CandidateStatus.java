package data;

/** A candidate's status for a vacancy, in hiring order, as the candidate's page and list show it. */
public final class CandidateStatus {

	public static final String APPLICATION_INITIATED = "Application Initiated";
	public static final String SHORTLISTED = "Shortlisted";
	public static final String INTERVIEW_SCHEDULED = "Interview Scheduled";
	public static final String INTERVIEW_PASSED = "Interview Passed";
	public static final String INTERVIEW_FAILED = "Interview Failed";
	public static final String JOB_OFFERED = "Job Offered";
	public static final String OFFER_DECLINED = "Offer Declined";
	public static final String HIRED = "Hired";
	public static final String REJECTED = "Rejected";

	private CandidateStatus() {
	}
}
