package components;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import base.UiActions;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * An OrangeHRM select box (not a native &lt;select&gt;, so Selenium's Select class can't be used),
 * found by its label, e.g. new OxdDropdown("User Role").select("Admin").
 * Also works for multi-select boxes such as "Show Leave with Status": each select adds one chip.
 */
public class OxdDropdown extends UiActions {

	private static final By LISTBOX = By.cssSelector("div[role='listbox']");
	private static final By OPTIONS = By.cssSelector("div[role='listbox'] div[role='option']");
	private static final String PLACEHOLDER = "-- Select --";
	// Shown as the only "option" while options are loading, or when there are none
	private static final String NO_RECORDS = "No Records Found";

	private final String label;
	private final By trigger;
	private final By selectedText;

	public OxdDropdown(String label) {
		this(label, XPathUtil.formGroupByLabel(label));
	}

	/** A drop-down without a usable label, e.g. in a table row. {@code name} is only for messages. */
	public static OxdDropdown inside(String containerXpath, String name) {
		return new OxdDropdown(name, containerXpath);
	}

	private OxdDropdown(String name, String group) {
		this.label = name;
		this.trigger = By.xpath(group + "//div[contains(@class,'oxd-select-text')]");
		this.selectedText = By.xpath(group + "//div[contains(@class,'oxd-select-text-input')]");
	}

	public OxdDropdown select(String visibleText) {
		open();
		click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()=" + XPathUtil.literal(visibleText) + "]"));
		WaitUtils.waitForInvisible(LISTBOX);
		return this;
	}

	/**
	 * Picks the first real option (not the "-- Select --" placeholder) and returns its text.
	 * For lists whose contents vary, such as job titles on the shared demo site.
	 */
	public String selectFirstOption() {
		open();
		// Options can arrive after the list opens, e.g. a project's activities once the project is chosen
		String first;
		try {
			first = WaitUtils.getWait().ignoring(StaleElementReferenceException.class)
					.until(d -> texts(OPTIONS).stream().filter(o -> !o.isEmpty() && !o.equals(PLACEHOLDER) && !o.equals(NO_RECORDS)).findFirst().orElse(null));
		} catch (TimeoutException e) {
			throw new IllegalStateException(this + " has no options to choose from", e);
		}
		click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()=" + XPathUtil.literal(first) + "]"));
		WaitUtils.waitForInvisible(LISTBOX);
		return first;
	}

	/** The text shown in the box, e.g. "-- Select --" when nothing is chosen. */
	public String getSelected() {
		return text(selectedText);
	}

	/** All option texts, including the "-- Select --" placeholder. */
	public List<String> getOptions() {
		open();
		// Options can arrive after the list opens, showing "No Records Found" until then: give them a moment
		try {
			new WebDriverWait(driver(), Duration.ofSeconds(5)).ignoring(StaleElementReferenceException.class)
					.until(d -> texts(OPTIONS).stream().anyMatch(o -> !o.isEmpty() && !o.equals(PLACEHOLDER) && !o.equals(NO_RECORDS)));
		} catch (TimeoutException e) {
			// The list really has no options
		}
		List<String> options = texts(OPTIONS);
		driver().switchTo().activeElement().sendKeys(Keys.ESCAPE);
		WaitUtils.waitForInvisible(LISTBOX);
		return options;
	}

	private void open() {
		click(trigger);
		// After a list has been closed with Escape the box can ignore the next click, so click again if needed
		try {
			new WebDriverWait(driver(), Duration.ofSeconds(3)).until(ExpectedConditions.visibilityOfElementLocated(OPTIONS));
		} catch (TimeoutException e) {
			click(trigger);
			WaitUtils.waitForVisible(OPTIONS);
		}
	}

	@Override
	public String toString() {
		return "Dropdown '" + label + "'";
	}
}
