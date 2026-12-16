package data;

/** An emergency contact. OrangeHRM needs a name, a relationship and at least one phone number. */
public record EmergencyContact(String name, String relationship, String mobile) {
}
