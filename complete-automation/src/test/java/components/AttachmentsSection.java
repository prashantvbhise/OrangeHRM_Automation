package components;

import java.nio.file.Path;
import java.util.List;

import org.openqa.selenium.By;

import base.UiActions;
import utils.WaitUtils;
import utils.XPathUtil;

/** The Attachments section at the bottom of every tab of an employee's record. Files must be 1 MB or less. */
public class AttachmentsSection extends UiActions {

	public static final String COL_FILE_NAME = "File Name";
	public static final String COL_DESCRIPTION = "Description";

	private static final String SECTION = "Attachments";
	private static final String FORM_TITLE = "Add Attachment";
	private static final By FILE_INPUT = By.xpath("//h6[normalize-space()='" + FORM_TITLE + "']/following::input[@type='file'][1]");
	private static final By COMMENT = By.xpath("//h6[normalize-space()='" + FORM_TITLE + "']/following::textarea[1]");

	private final OxdTable table = OxdTable.inSection(SECTION);

	/** Uploads a file with a comment and returns the confirmation message, e.g. "Successfully Saved". */
	public String upload(Path file, String comment) {
		click(XPathUtil.sectionHeaderButton(SECTION));
		WaitUtils.waitForVisible(XPathUtil.heading(FORM_TITLE));
		// The real file input is hidden behind a styled "Browse" box, but it still accepts a path
		driver().findElement(FILE_INPUT).sendKeys(file.toString());
		type(COMMENT, comment);
		click(XPathUtil.submitUnder(FORM_TITLE));
		String message = new Toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		return message;
	}

	public int getRecordCount() {
		return table.getRecordCount();
	}

	public List<String> getFileNames() {
		return table.getColumnValues(COL_FILE_NAME);
	}

	public List<String> getDescriptions() {
		return table.getColumnValues(COL_DESCRIPTION);
	}
}
