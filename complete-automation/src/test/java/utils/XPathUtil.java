package utils;

public final class XPathUtil {

	private XPathUtil() {
	}

	/** Quotes text for use in an XPath expression, including text that contains quote characters. */
	public static String literal(String text) {
		if (!text.contains("'")) {
			return "'" + text + "'";
		}
		if (!text.contains("\"")) {
			return "\"" + text + "\"";
		}
		return "concat('" + text.replace("'", "', \"'\", '") + "')";
	}

	/** The OrangeHRM form group (label plus its input) whose label reads exactly {@code label}. */
	public static String formGroupByLabel(String label) {
		// Match the whole class name: the label's own wrapper, oxd-input-group__label-wrapper, also contains "oxd-input-group"
		return "//label[normalize-space()=" + literal(label) + "]"
				+ "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-input-group ')][1]";
	}
}
