package data;

/** A job candidate. The last name is unique, so a name search finds only this candidate. */
public record Candidate(String firstName, String lastName, String email) {

	public String fullName() {
		return firstName + " " + lastName;
	}
}
