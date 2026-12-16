package utils;

import org.openqa.selenium.By;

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

	/** The text input whose label reads exactly {@code label}. */
	public static By inputByLabel(String label) {
		return By.xpath(formGroupByLabel(label) + "//input");
	}

	/** The text area whose label reads exactly {@code label}. */
	public static By textareaByLabel(String label) {
		return By.xpath(formGroupByLabel(label) + "//textarea");
	}

	/** A radio button's label in the group labelled {@code groupLabel}, e.g. radioOption("Repeats Annually", "No"). */
	public static By radioOption(String groupLabel, String option) {
		return By.xpath(formGroupByLabel(groupLabel) + "//div[contains(@class,'oxd-radio-wrapper')]//label[normalize-space()=" + literal(option) + "]");
	}

	/** The h6 heading that reads exactly {@code heading}, e.g. a form title such as "Add Dependent". */
	public static By heading(String heading) {
		return By.xpath("//h6[normalize-space()=" + literal(heading) + "]");
	}

	/** The Save (submit) button of the form under the heading {@code formTitle}. */
	public static By submitUnder(String formTitle) {
		return By.xpath("(//h6[normalize-space()=" + literal(formTitle) + "]/following::button[@type='submit'])[1]");
	}

	/** The button in a section's header, e.g. the "+ Add" next to "Assigned Supervisors". */
	public static By sectionHeaderButton(String sectionHeading) {
		return By.xpath("//div[contains(@class,'orangehrm-action-header')][h6[normalize-space()=" + literal(sectionHeading) + "]]//button");
	}
}
