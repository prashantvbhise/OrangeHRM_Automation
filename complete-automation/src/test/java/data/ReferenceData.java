package data;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import config.ConfigReader;

/**
 * Values tests pick from the site's own lists (a country, a nationality, a currency) and an address in that country,
 * read from src/test/resources/testdata/reference-data.json instead of being written into the tests. With an
 * environment chosen (-Denv=local), reference-data-local.json, if there is one, replaces any of them.
 */
public record ReferenceData(String country, String nationality, Currency currency, Address address) {

	/** A currency as the drop-downs offer it ("INR - Indian Rupee") and as the tables show it ("Indian Rupee"). */
	public record Currency(String option, String name) {
	}

	public record Address(String street, String city, String state, String zipCode) {
	}

	private static final String FILE = "testdata/reference-data.json";
	private static final ReferenceData INSTANCE = load();

	/** The reference data for this run. */
	public static ReferenceData get() {
		return INSTANCE;
	}

	private static ReferenceData load() {
		JsonObject json = read(FILE);
		ConfigReader.environment().ifPresent(env -> {
			JsonObject overrides = readIfPresent("testdata/reference-data-" + env + ".json");
			if (overrides != null) {
				overrides.entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
			}
		});
		return new Gson().fromJson(json, ReferenceData.class);
	}

	private static JsonObject read(String file) {
		JsonObject json = readIfPresent(file);
		if (json == null) {
			throw new IllegalStateException(file + " was not found on the test classpath (src/test/resources)");
		}
		return json;
	}

	private static JsonObject readIfPresent(String file) {
		try (InputStream in = ReferenceData.class.getClassLoader().getResourceAsStream(file)) {
			return in == null ? null : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + file, e);
		}
	}
}
