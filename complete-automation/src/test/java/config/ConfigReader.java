package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings from config.properties. A JVM property (-Dkey=value) wins over an environment
 * variable (ORANGEHRM_KEY_NAME), which wins over the file, so CI can change anything without edits.
 */
public final class ConfigReader {

	private static final String FILE = "config.properties";
	private static final Properties PROPERTIES = load();

	private ConfigReader() {
	}

	public static String get(String key) {
		String value = System.getProperty(key);
		if (isBlank(value)) {
			value = System.getenv("ORANGEHRM_" + key.toUpperCase().replace('.', '_'));
		}
		if (isBlank(value)) {
			value = PROPERTIES.getProperty(key);
		}
		if (isBlank(value)) {
			throw new IllegalStateException("No value for config key '" + key + "' in " + FILE
					+ ", the JVM properties or the environment");
		}
		return value.trim();
	}

	public static int getInt(String key) {
		return Integer.parseInt(get(key));
	}

	public static boolean getBoolean(String key) {
		return Boolean.parseBoolean(get(key));
	}

	private static Properties load() {
		Properties properties = new Properties();
		try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(FILE)) {
			if (in == null) {
				throw new IllegalStateException(FILE + " was not found on the test classpath (src/test/resources)");
			}
			properties.load(in);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + FILE, e);
		}
		return properties;
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
