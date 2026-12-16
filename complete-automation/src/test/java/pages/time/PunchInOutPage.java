package pages.time;

import org.openqa.selenium.By;

import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Time > Attendance > Punch In/Out: /attendance/punchIn while the employee is out, /attendance/punchOut
 * while they are in. Date and time are filled in with the current ones.
 */
public class PunchInOutPage extends TimeBasePage {

	private static final By NOTE = XPathUtil.textareaByLabel("Note");
	private static final By SUBMIT = By.xpath("//form//button[@type='submit']");
	private static final By PUNCHED_IN_TIME = By.xpath(XPathUtil.formGroupByLabel("Punched in time") + "//p");

	/** Waits for whichever form the employee should see now. */
	public PunchInOutPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/attendance/punch");
		WaitUtils.waitForVisible(SUBMIT);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	public boolean isPunchedIn() {
		return getCurrentUrl().contains("/attendance/punchOut");
	}

	public PunchInOutPage punchIn(String note) {
		return submit(note, "/attendance/punchOut", "Punched in time");
	}

	public PunchInOutPage punchOut(String note) {
		return submit(note, "/attendance/punchIn", "Punch In");
	}

	/** When the employee punched in, e.g. "2026-16-12 - 09:24 AM (GMT +05:30)". Only while punched in. */
	public String getPunchedInTime() {
		return text(PUNCHED_IN_TIME);
	}

	private PunchInOutPage submit(String note, String nextUrl, String nextFormMarker) {
		type(NOTE, note);
		click(SUBMIT);
		toast().waitForSuccess();
		WaitUtils.waitForUrlToContain(nextUrl);
		// The next form is drawn in place of this one: wait until it is there and has loaded
		WaitUtils.waitForVisible(By.xpath("//label[normalize-space()=" + XPathUtil.literal(nextFormMarker) + "] | //h6[normalize-space()="
				+ XPathUtil.literal(nextFormMarker) + "]"));
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}
}
