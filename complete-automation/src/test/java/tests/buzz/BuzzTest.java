package tests.buzz;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.Test;

import data.Employee;
import data.TestDataFactory;
import pages.buzz.BuzzPage;
import pages.buzz.BuzzPage.Comment;
import pages.buzz.BuzzPage.Stats;
import tests.pim.PimTestBase;
import utils.TestDataUtil;

/**
 * Buzz: posting, commenting, liking and sharing. Every post has unique text, found among everyone else's posts on the
 * shared demo site, and is deleted after the test by whoever posted it. The admin's display name on the demo site
 * keeps changing, so names are only checked for a test employee.
 */
public class BuzzTest extends PimTestBase {

	@Test(groups = { "regression", "buzz" }, description = "A post can be commented on, edited and deleted")
	public void postCanBeEditedAndDeleted() {
		String text = TestDataUtil.uniqueName("Post");
		String edited = text + " (edited)";
		String comment = TestDataUtil.uniqueName("Comment");
		BuzzPage buzz = loginPage().loginAsAdmin().openBuzz();
		deletePostsAfterTest(null, text, edited);

		buzz.createPost(text);
		assertEquals(buzz.getStats(text), new Stats(0, 0, 0));

		buzz.addComment(text, comment);
		assertEquals(buzz.getStats(text).comments(), 1);
		buzz.deleteComment(text, comment);
		assertEquals(buzz.getComments(text), List.of());
		assertEquals(buzz.getStats(text).comments(), 0);

		buzz.editPost(text, edited);
		assertTrue(buzz.isPostListed(edited), "The post should show its new text");
		assertFalse(buzz.isPostListed(text), "The old text should be gone");

		buzz.deletePost(edited);
		assertFalse(buzz.isPostListed(edited), "The post should be gone after deleting it");
	}

	@Test(groups = { "regression", "buzz" }, description = "A colleague likes and comments on a post, and the poster sees both")
	public void colleagueLikesAndComments() {
		Employee colleague = TestDataFactory.newEmployeeWithLogin();
		BuzzPage adminBuzz = addAsAdmin(colleague).sideMenu().openBuzz();
		String text = TestDataUtil.uniqueName("Post");
		String comment = TestDataUtil.uniqueName("Comment");
		deletePostsAfterTest(null, text);
		adminBuzz.createPost(text);

		BuzzPage buzz = switchUser(colleague.getUsername(), colleague.getPassword()).openBuzz();
		buzz.toggleLike(text).addComment(text, comment);

		buzz = freshAdminSession().openBuzz();
		assertEquals(buzz.getStats(text), new Stats(1, 1, 0));
		assertEquals(buzz.getComments(text), List.of(new Comment(colleague.getFirstAndLastName(), comment)));
	}

	@Test(groups = { "regression", "buzz" }, description = "A colleague shares a post with a note, shown above the original")
	public void postIsShared() {
		Employee colleague = TestDataFactory.newEmployeeWithLogin();
		BuzzPage adminBuzz = addAsAdmin(colleague).sideMenu().openBuzz();
		String text = TestDataUtil.uniqueName("Post");
		String note = TestDataUtil.uniqueName("Share");
		deletePostsAfterTest(null, text);
		adminBuzz.createPost(text);

		BuzzPage buzz = switchUser(colleague.getUsername(), colleague.getPassword()).openBuzz();
		deletePostsAfterTest(colleague, note);
		buzz.sharePost(text, note);

		assertEquals(buzz.getAuthor(note), colleague.getFirstAndLastName());
		assertEquals(buzz.getSharedPostText(note), text);
		assertEquals(buzz.getStats(text).shares(), 1, "The original should count the share");
	}

	/** Deletes the posts with these texts after the test, signed in as their author: the employee, or the admin if null. */
	private void deletePostsAfterTest(Employee author, String... texts) {
		cleanUpAfterTest("delete Buzz posts " + List.of(texts), () -> {
			BuzzPage buzz = author == null ? freshAdminSession().openBuzz()
					: switchUser(author.getUsername(), author.getPassword()).openBuzz();
			for (String text : texts) {
				buzz.deletePostIfPresent(text);
			}
		});
	}
}
