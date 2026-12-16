package pages.time;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;

import base.BasePage;

/** Parent of the Time module's pages, which all show the Time menu. */
public abstract class TimeBasePage extends BasePage {

	public TimeMenu timeMenu() {
		return new TimeMenu();
	}

	/**
	 * The 1-based column of a timesheet table whose header ends with {@code text}: a day such as "14 Mon"
	 * (found by day name, so any week start works) or "Total".
	 */
	protected int timesheetColumn(By headers, String text) {
		List<String> all = texts(headers);
		for (int i = 0; i < all.size(); i++) {
			if (all.get(i).endsWith(text)) {
				return i + 1;
			}
		}
		throw new IllegalArgumentException("No column '" + text + "'. Columns are " + all);
	}

	protected static String dayName(DayOfWeek day) {
		return day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
	}
}
