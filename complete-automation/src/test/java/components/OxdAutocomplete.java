package components;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import base.UiActions;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * A "Type for hints..." field, such as Employee Name: type part of a value, wait for the
 * suggestions, then pick one. Found by its label, e.g. new OxdAutocomplete("Employee Name").
 */
public class OxdAutocomplete extends UiActions {

	private static final By OPTIONS = By.cssSelector("div[role='listbox'] div[role='option']");
	private static final By LISTBOX = By.cssSelector("div[role='listbox']");

	private final String label;
	private final By input;

	public OxdAutocomplete(String label) {
		this(label, XPathUtil.formGroupByLabel(label));
	}

	private OxdAutocomplete(String name, String containerXpath) {
		this.label = name;
		this.input = By.xpath(containerXpath + "//input");
	}

	/** An autocomplete without a usable label, e.g. in a table row. {@code name} is only for messages. */
	public static OxdAutocomplete inside(String containerXpath, String name) {
		return new OxdAutocomplete(name, containerXpath);
	}

	/** Types {@code partialText} and picks the first suggestion. Returns the suggestion's text. */
	public String selectFirstMatch(String partialText) {
		String chosen = waitForSuggestions(partialText).get(0);
		clickOption(chosen);
		return chosen;
	}

	/** Types {@code partialText} and picks the suggestion that reads exactly {@code fullText}. */
	public void select(String partialText, String fullText) {
		waitForSuggestions(partialText);
		clickOption(fullText);
	}

	public String getValue() {
		return WaitUtils.waitForVisible(input).getDomProperty("value");
	}

	/** Types {@code partialText} and returns the suggestions' texts once they have loaded. */
	private List<String> waitForSuggestions(String partialText) {
		type(input, partialText);
		// The list first shows "Searching....", then the matches or "No Records Found". It re-renders
		// while results arrive, so read texts inside the wait, where a stale element just means "poll again"
		return WaitUtils.getWait()
				.ignoring(StaleElementReferenceException.class)
				.until(d -> {
					List<String> options = d.findElements(OPTIONS).stream()
							.map(WebElement::getText).map(String::trim)
							.collect(Collectors.toList());
					if (options.isEmpty() || options.get(0).isEmpty() || options.get(0).startsWith("Searching")) {
						return null;
					}
					if (options.get(0).equals("No Records Found")) {
						throw new IllegalStateException(this + " has no suggestion for '" + partialText + "'");
					}
					return options;
				});
	}

	private void clickOption(String text) {
		click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()=" + XPathUtil.literal(text) + "]"));
		WaitUtils.waitForInvisible(LISTBOX);
	}

	@Override
	public String toString() {
		return "Autocomplete '" + label + "'";
	}
}
