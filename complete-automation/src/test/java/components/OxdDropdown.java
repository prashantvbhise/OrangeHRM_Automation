package components;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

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

	private final String label;
	private final By trigger;
	private final By selectedText;

	public OxdDropdown(String label) {
		this.label = label;
		String group = XPathUtil.formGroupByLabel(label);
		this.trigger = By.xpath(group + "//div[contains(@class,'oxd-select-text')]");
		this.selectedText = By.xpath(group + "//div[contains(@class,'oxd-select-text-input')]");
	}

	public OxdDropdown select(String visibleText) {
		open();
		click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()=" + XPathUtil.literal(visibleText) + "]"));
		WaitUtils.waitForInvisible(LISTBOX);
		return this;
	}

	/** The text shown in the box, e.g. "-- Select --" when nothing is chosen. */
	public String getSelected() {
		return text(selectedText);
	}

	/** All option texts, including the "-- Select --" placeholder. */
	public List<String> getOptions() {
		open();
		List<String> options = texts(OPTIONS);
		driver().switchTo().activeElement().sendKeys(Keys.ESCAPE);
		WaitUtils.waitForInvisible(LISTBOX);
		return options;
	}

	private void open() {
		click(trigger);
		WaitUtils.waitForVisible(OPTIONS);
	}

	@Override
	public String toString() {
		return "Dropdown '" + label + "'";
	}
}
