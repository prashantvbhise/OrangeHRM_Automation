package data;

/** A location (Admin > Organization > Locations): a unique name, and a city in a country from the site's list. */
public record Location(String name, String city, String country) {
}
