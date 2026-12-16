package driver;

import java.util.Arrays;

public enum BrowserType {
	CHROME, FIREFOX, EDGE;

	public static BrowserType from(String name) {
		try {
			return valueOf(name.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Unknown browser '" + name + "'. Use one of " + Arrays.toString(values()), e);
		}
	}
}
