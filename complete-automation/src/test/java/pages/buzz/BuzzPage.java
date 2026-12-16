package pages.buzz;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import base.BasePage;
import components.ConfirmDialog;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Buzz (/buzz/viewBuzz): the company newsfeed. A post is found by its text, so tests should post unique text. The feed
 * shows the newest posts first and loads more as the page scrolls; only the posts loaded so far are searched.
 */
public class BuzzPage extends BasePage {

	/** The counts under a post. */
	public record Stats(int likes, int comments, int shares) {
	}

	/** A comment under a post. */
	public record Comment(String author, String text) {
	}

	private static final By NEW_POST_INPUT = By.cssSelector("div.orangehrm-buzz-create-post textarea.oxd-buzz-post-input");
	private static final By NEW_POST_BUTTON = By.xpath("//div[contains(@class,'orangehrm-buzz-create-post')]//button[normalize-space()='Post']");
	private static final By FEED_LOADER = By.cssSelector(".orangehrm-buzz-newsfeed-loader");
	private static final By FEED_ITEMS = By.cssSelector("div.orangehrm-buzz-newsfeed-posts > div");
	private static final By DIALOG = By.cssSelector("div.orangehrm-dialog-modal");
	private static final By DIALOG_INPUT = By.cssSelector("div.orangehrm-dialog-modal textarea.oxd-buzz-post-input");
	private static final By DIALOG_SUBMIT = By.cssSelector("div.orangehrm-dialog-modal button[type='submit']");
	private static final Pattern LIKES = Pattern.compile("(\\d+) Likes?");
	private static final Pattern COMMENTS = Pattern.compile("(\\d+) Comments?");
	private static final Pattern SHARES = Pattern.compile("(\\d+) Shares?");

	public BuzzPage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/buzz/viewBuzz");
		WaitUtils.waitForVisible(NEW_POST_INPUT);
		waitForFeed();
		return this;
	}

	/** Posts {@code text} and waits until it is at the top of the feed. */
	public BuzzPage createPost(String text) {
		type(NEW_POST_INPUT, text);
		click(NEW_POST_BUTTON);
		toast().waitForSuccess();
		WaitUtils.waitForVisible(post(text));
		return this;
	}

	public boolean isPostListed(String text) {
		waitForFeed();
		return isDisplayed(post(text));
	}

	/** The name of who posted {@code text}, or shared a post with {@code text} as its note. */
	public String getAuthor(String text) {
		return text(within(text, "//p[contains(@class,'orangehrm-buzz-post-emp-name')]"));
	}

	public Stats getStats(String text) {
		String stats = text(within(text, "//div[contains(@class,'orangehrm-buzz-stats')]"));
		return new Stats(count(LIKES, stats), count(COMMENTS, stats), count(SHARES, stats));
	}

	/** Likes the post, or takes the like back if the signed-in user already likes it. */
	public BuzzPage toggleLike(String text) {
		int before = getStats(text).likes();
		click(within(text, "//*[name()='svg'][@id='heart-svg']"));
		WaitUtils.getWait().ignoring(StaleElementReferenceException.class).until(d -> getStats(text).likes() != before);
		return this;
	}

	public BuzzPage addComment(String text, String comment) {
		showComments(text);
		WebElement input = WaitUtils.waitForVisible(within(text, "//input[@placeholder='Write your comment...']"));
		type(input, comment);
		input.sendKeys(Keys.ENTER);
		WaitUtils.waitForVisible(comment(text, comment));
		return this;
	}

	/** The comments under the post, opening the comment section first if needed. */
	public List<Comment> getComments(String text) {
		int count = getStats(text).comments();
		showComments(text);
		// The comments load after the section opens: wait until as many are shown as the post counts
		return WaitUtils.getWait().ignoring(StaleElementReferenceException.class)
				.until(d -> {
					List<Comment> comments = d.findElements(within(text, "//div[contains(@class,'orangehrm-comment-wrapper')]")).stream()
							.map(c -> new Comment(
									c.findElement(By.cssSelector(".orangehrm-post-comment-employee")).getText().trim(),
									c.findElement(By.cssSelector(".orangehrm-post-comment-text")).getText().trim()))
							.toList();
					return comments.size() == count ? comments : null;
				});
	}

	public BuzzPage deleteComment(String text, String comment) {
		click(By.xpath(commentXpath(text, comment) + "//p[contains(@class,'orangehrm-post-comment-action')][normalize-space()='Delete']"));
		new ConfirmDialog().confirm();
		WaitUtils.waitForInvisible(comment(text, comment));
		return this;
	}

	/** Replaces the text of the post that reads {@code text}. */
	public BuzzPage editPost(String text, String newText) {
		openPostMenu(text, "Edit Post");
		WebElement input = WaitUtils.waitForVisible(DIALOG_INPUT);
		clearField(input);
		input.sendKeys(newText);
		click(DIALOG_SUBMIT);
		toast().waitForSuccess();
		WaitUtils.waitForInvisible(DIALOG);
		WaitUtils.waitForVisible(post(newText));
		return this;
	}

	/** Shares the post with a note; the share then appears at the top of the feed under {@code note}. */
	public BuzzPage sharePost(String text, String note) {
		click(within(text, "//i[contains(@class,'bi-share-fill')]"));
		type(DIALOG_INPUT, note);
		click(DIALOG_SUBMIT);
		toast().waitForSuccess();
		WaitUtils.waitForInvisible(DIALOG);
		WaitUtils.waitForVisible(post(note));
		return this;
	}

	/** The text of the original post inside the share whose note is {@code note}. */
	public String getSharedPostText(String note) {
		return text(within(note, "//p[contains(@class,'orangehrm-buzz-post-body-original-text')]"));
	}

	public BuzzPage deletePost(String text) {
		openPostMenu(text, "Delete Post");
		new ConfirmDialog().confirm();
		toast().waitForSuccess();
		WaitUtils.waitForInvisible(post(text));
		return this;
	}

	/** Deletes every loaded post that reads {@code text}; for clean-up. */
	public BuzzPage deletePostIfPresent(String text) {
		while (isPostListed(text)) {
			deletePost(text);
		}
		return this;
	}

	private void openPostMenu(String text, String item) {
		click(within(text, "//div[contains(@class,'orangehrm-buzz-post-header-config')]//button"));
		click(By.xpath("//li[contains(@class,'orangehrm-buzz-post-header-config-item')][normalize-space()=" + XPathUtil.literal(item) + "]"));
	}

	private void showComments(String text) {
		if (!isDisplayed(within(text, "//input[@placeholder='Write your comment...']"))) {
			click(within(text, "//i[contains(@class,'bi-chat-text-fill')]"));
			WaitUtils.waitForVisible(within(text, "//input[@placeholder='Write your comment...']"));
			WaitUtils.waitForLoadersToDisappear();
		}
	}

	private void waitForFeed() {
		WaitUtils.waitForInvisible(FEED_LOADER);
		WaitUtils.getWait().until(d -> !d.findElements(FEED_ITEMS).isEmpty());
	}

	/**
	 * The feed item (post, its counts and comments) whose own text is {@code text}. A share also shows the post it
	 * shares, so match the item's first post text, which is the post's own (or the share's note); newest first.
	 */
	private static String postXpath(String text) {
		return "(//div[contains(@class,'orangehrm-buzz-newsfeed-posts')]/div"
				+ "[normalize-space(.//p[contains(@class,'orangehrm-buzz-post-body-text')])=" + XPathUtil.literal(text) + "])[1]";
	}

	private static By post(String text) {
		return By.xpath(postXpath(text));
	}

	private static By within(String text, String xpath) {
		return By.xpath(postXpath(text) + xpath);
	}

	private static String commentXpath(String text, String comment) {
		return postXpath(text) + "//div[contains(@class,'orangehrm-comment-wrapper')]"
				+ "[.//*[contains(@class,'orangehrm-post-comment-text')][normalize-space()=" + XPathUtil.literal(comment) + "]]";
	}

	private static By comment(String text, String comment) {
		return By.xpath(commentXpath(text, comment));
	}

	private static int count(Pattern pattern, String stats) {
		Matcher matcher = pattern.matcher(stats);
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
	}
}
