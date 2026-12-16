package data;

import java.time.LocalDate;

/** A dependent. Relationship is "Child" or "Other". */
public record Dependent(String name, String relationship, LocalDate dateOfBirth) {
}
