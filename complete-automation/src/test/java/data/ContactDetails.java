package data;

/** The fields of an employee's Contact Details tab that the tests fill in. */
public record ContactDetails(String street1, String city, String state, String zip, String country,
		String mobile, String workEmail) {
}
