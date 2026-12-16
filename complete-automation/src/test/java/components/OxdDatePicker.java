package components;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import base.UiActions;
import config.ConfigReader;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * A date input, found by its label, e.g. new OxdDatePicker("From Date").setDate(LocalDate.now()).
 * Types the date in the format set by date.format in config.properties, instead of clicking through the calendar.
 */
public class OxdDatePicker extends UiActions {

	private static final By CALENDAR = By.cssSelector("div.oxd-calendar-wrapper");

	private final By input;
	private final By label;

	public OxdDatePicker(String label) {
		this.input = By.xpath(XPathUtil.formGroupByLabel(label) + "//input");
		this.label = By.xpath(XPathUtil.formGroupByLabel(label) + "//label");
	}

	public static DateTimeFormatter format() {
		return DateTimeFormatter.ofPattern(ConfigReader.get("date.format"));
	}

	public OxdDatePicker setDate(LocalDate date) {
		WebElement field = WaitUtils.waitForVisible(input);
		clearField(field);
		field.sendKeys(date.format(format()));
		// Typing opens the calendar pop-up. Clicking the field's own label closes it and keeps the typed date;
		// the label is always clickable, even inside a dialog, where an overlay covers the rest of the page
		click(label);
		WaitUtils.waitForInvisible(CALENDAR);
		return this;
	}

	public String getValue() {
		return WaitUtils.waitForVisible(input).getDomProperty("value");
	}
}
