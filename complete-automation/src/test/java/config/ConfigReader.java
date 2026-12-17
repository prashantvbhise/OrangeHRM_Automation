package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Properties;

/**
 * Reads settings from config.properties. A JVM property (-Dkey=value) wins over an environment
 * variable (ORANGEHRM_KEY_NAME), which wins over the files, so CI can change anything without edits.
 *
 * With an environment chosen (-Denv=local, or ORANGEHRM_ENV=local), config-local.properties is read too, and its
 * values replace those in config.properties. Use it for another OrangeHRM instance, e.g. one running in Docker.
 */
public final class ConfigReader {

	private static final String FILE = "config.properties";
	private static final Optional<String> ENVIRONMENT = readEnvironment();
	private static final Properties PROPERTIES = load();

	private ConfigReader() {
	}

	public static String get(String key) {
		return find(key).orElseThrow(() -> new IllegalStateException("No value for config key '" + key + "' in " + files()
				+ ", the JVM properties or the environment"));
	}

	/** The setting's value, or empty if it isn't set anywhere (or is blank). */
	public static Optional<String> find(String key) {
		String value = System.getProperty(key);
		if (isBlank(value)) {
			value = System.getenv("ORANGEHRM_" + key.toUpperCase().replace('.', '_'));
		}
		if (isBlank(value)) {
			value = PROPERTIES.getProperty(key);
		}
		return isBlank(value) ? Optional.empty() : Optional.of(value.trim());
	}

	public static int getInt(String key) {
		return Integer.parseInt(get(key));
	}

	public static boolean getBoolean(String key) {
		return Boolean.parseBoolean(get(key));
	}

	/** The environment chosen with -Denv or ORANGEHRM_ENV, if any, e.g. "local". */
	public static Optional<String> environment() {
		return ENVIRONMENT;
	}

	private static Optional<String> readEnvironment() {
		String env = System.getProperty("env");
		if (isBlank(env)) {
			env = System.getenv("ORANGEHRM_ENV");
		}
		return isBlank(env) ? Optional.empty() : Optional.of(env.trim());
	}

	private static Properties load() {
		Properties properties = new Properties();
		read(FILE, properties);
		ENVIRONMENT.ifPresent(env -> read("config-" + env + ".properties", properties));
		return properties;
	}

	/** Reads a file from the test classpath (src/test/resources) into {@code properties}, replacing values already there. */
	private static void read(String file, Properties properties) {
		try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(file)) {
			if (in == null) {
				throw new IllegalStateException(file + " was not found on the test classpath (src/test/resources)");
			}
			properties.load(in);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + file, e);
		}
	}

	private static String files() {
		return ENVIRONMENT.map(env -> FILE + " or config-" + env + ".properties").orElse(FILE);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
