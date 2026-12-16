package pages.directory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import base.BasePage;
import components.OxdAutocomplete;
import components.OxdDropdown;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Directory (/directory/viewDirectory): employees as cards, filtered by name, job title and location. Clicking a
 * card shows it again in a side panel. Cards load as the page scrolls, so only the first ones are read.
 */
public class DirectoryPage extends BasePage {

	/** What a card shows: the name, the job title (empty if none) and the other details shown, such as the location. */
	public record Card(String name, String jobTitle, List<String> details) {
	}

	private static final By TITLE = By.xpath("//h5[normalize-space()='Directory']");
	private static final By SEARCH = By.xpath("//button[normalize-space()='Search']");
	private static final By RESET = By.xpath("//button[normalize-space()='Reset']");
	private static final By RECORD_COUNT = By.xpath("//span[contains(normalize-space(),'Found')]");
	private static final By CARDS = By.cssSelector("div.orangehrm-corporate-directory div.orangehrm-directory-card");
	private static final By SIDE_CARD = By.cssSelector("div.orangehrm-corporate-directory-sidebar div.orangehrm-directory-card");
	private static final Pattern COUNT = Pattern.compile("\\((\\d+)\\)");

	public DirectoryPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/directory/viewDirectory");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		return this;
	}

	/** Picks the employee whose name contains {@code uniqueNamePart} in the name filter. Call search() after. */
	public DirectoryPage filterByName(String uniqueNamePart) {
		new OxdAutocomplete("Employee Name").selectFirstMatch(uniqueNamePart);
		return this;
	}

	public DirectoryPage filterByJobTitle(String jobTitle) {
		new OxdDropdown("Job Title").select(jobTitle);
		return this;
	}

	public DirectoryPage filterByLocation(String location) {
		new OxdDropdown("Location").select(location);
		return this;
	}

	public DirectoryPage search() {
		click(SEARCH);
		WaitUtils.waitForReload();
		return this;
	}

	/** Clears the filters and shows everyone again. */
	public DirectoryPage reset() {
		click(RESET);
		WaitUtils.waitForReload();
		return this;
	}

	/** The number in "(n) Records Found"; 0 for "No Records Found". */
	public int getRecordCount() {
		WaitUtils.waitForLoadersToDisappear();
		Matcher matcher = COUNT.matcher(text(RECORD_COUNT));
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
	}

	/** The cards loaded so far. */
	public List<Card> getCards() {
		WaitUtils.waitForLoadersToDisappear();
		return WaitUtils.getWait().ignoring(org.openqa.selenium.StaleElementReferenceException.class)
				.until(d -> d.findElements(CARDS).stream().map(DirectoryPage::read).toList());
	}

	/** Clicks the card of the employee called {@code name} and returns what the side panel then shows. */
	public Card openCard(String name) {
		click(By.xpath("//div[contains(@class,'orangehrm-corporate-directory')]//div[contains(@class,'orangehrm-directory-card')]"
				+ "[.//p[contains(@class,'orangehrm-directory-card-header')][normalize-space()=" + XPathUtil.literal(name) + "]]"));
		return read(WaitUtils.waitForVisible(SIDE_CARD));
	}

	private static Card read(WebElement card) {
		String name = card.findElement(By.cssSelector("p.orangehrm-directory-card-header")).getText().trim().replaceAll("\\s+", " ");
		List<WebElement> subtitle = card.findElements(By.cssSelector("p.orangehrm-directory-card-subtitle"));
		String jobTitle = subtitle.isEmpty() ? "" : subtitle.get(0).getText().trim();
		List<String> details = card.findElements(By.cssSelector("p.orangehrm-directory-card-description")).stream()
				.filter(WebElement::isDisplayed).map(p -> p.getText().trim()).filter(t -> !t.isEmpty()).toList();
		return new Card(name, jobTitle, details);
	}
}
