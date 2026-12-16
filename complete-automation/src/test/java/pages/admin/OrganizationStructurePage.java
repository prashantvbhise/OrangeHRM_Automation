package pages.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;

import base.BasePage;
import components.ConfirmDialog;
import utils.WaitUtils;
import utils.XPathUtil;

/**
 * Admin > Organization > Structure (/admin/viewCompanyStructure): the tree of organization units. Units are changed
 * in edit mode, where each card has delete, edit and add-sub-unit buttons. A card reads "Unit Id: Name", or just the
 * name if the unit has no id: see {@link #label}.
 */
public class OrganizationStructurePage extends BasePage {

	private static final By TITLE = By.xpath("//h6[normalize-space()='Organization Structure']");
	private static final By EDIT_SWITCH = By.cssSelector("div.oxd-switch-wrapper span.oxd-switch-input");
	private static final By ADD_TOP_LEVEL = By.cssSelector("button.org-structure-add");
	private static final By DIALOG = By.cssSelector("div.orangehrm-dialog-modal");
	private static final By DIALOG_SAVE = By.cssSelector("div.orangehrm-dialog-modal button[type='submit']");
	private static final String NAME = "div[contains(@class,'org-name')]";

	public OrganizationStructurePage waitUntilLoaded() {
		WaitUtils.waitForUrlToContain("/admin/viewCompanyStructure");
		WaitUtils.waitForVisible(TITLE);
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.waitForVisible(By.xpath("//" + NAME));
		return this;
	}

	/** What a unit's card shows. */
	public static String label(String unitId, String name) {
		return unitId == null || unitId.isEmpty() ? name : unitId + ": " + name;
	}

	/** Turns on edit mode, if it is off. */
	public OrganizationStructurePage edit() {
		if (!isDisplayed(ADD_TOP_LEVEL)) {
			click(EDIT_SWITCH);
			WaitUtils.waitForVisible(ADD_TOP_LEVEL);
		}
		return this;
	}

	/** Adds a unit at the top of the tree, under the organization itself. Needs edit mode. */
	public OrganizationStructurePage addUnit(String unitId, String name) {
		click(ADD_TOP_LEVEL);
		saveDialog(unitId, name);
		waitForCard(label(unitId, name));
		return this;
	}

	/** Adds a unit under the unit whose card reads {@code parentLabel}. Needs edit mode. */
	public OrganizationStructurePage addSubUnit(String parentLabel, String unitId, String name) {
		click(cardAction(parentLabel, "bi-plus"));
		saveDialog(unitId, name);
		// A collapsed branch doesn't show its units at all
		expand(parentLabel);
		waitForCard(label(unitId, name));
		return this;
	}

	public boolean isListed(String label) {
		return !driver().findElements(card(label)).isEmpty();
	}

	/** The labels of the units directly under {@code parentLabel}, opening its branch first. */
	public List<String> getSubUnits(String parentLabel) {
		expand(parentLabel);
		By children = By.xpath(node(parentLabel) + "/ul[contains(@class,'oxd-tree-node-child')]/li"
				+ "/div[contains(@class,'oxd-tree-node-wrapper')]//" + NAME);
		return WaitUtils.getWait().ignoring(StaleElementReferenceException.class)
				.until(d -> d.findElements(children).stream()
						.map(e -> e.getAttribute("textContent").trim().replaceAll("\\s+", " ")).toList());
	}

	/** Deletes the unit, and any units under it. Needs edit mode. Returns the message, e.g. "Successfully Deleted". */
	public String delete(String label) {
		click(cardAction(label, "bi-trash"));
		new ConfirmDialog().confirm();
		String message = toast().waitForSuccess();
		WaitUtils.waitForLoadersToDisappear();
		WaitUtils.getWait().until(d -> d.findElements(card(label)).isEmpty());
		return message;
	}

	public void deleteIfPresent(String label) {
		if (isListed(label)) {
			edit().delete(label);
		}
	}

	private void saveDialog(String unitId, String name) {
		WaitUtils.waitForVisible(DIALOG);
		type(XPathUtil.inputByLabel("Unit Id"), unitId);
		type(XPathUtil.inputByLabel("Name"), name);
		click(DIALOG_SAVE);
		toast().waitForSuccess();
		WaitUtils.waitForInvisible(DIALOG);
		WaitUtils.waitForLoadersToDisappear();
	}

	private void waitForCard(String label) {
		WaitUtils.getWait().until(d -> !d.findElements(card(label)).isEmpty());
	}

	/** Opens the branch of the unit {@code label} if it has units under it and is closed. */
	private void expand(String label) {
		By toggle = By.xpath(node(label) + "/div[contains(@class,'oxd-tree-node-wrapper')]//span[contains(@class,'oxd-tree-node-toggle')]//button");
		By open = By.xpath(node(label) + "[contains(@class,'--open')]");
		WaitUtils.getWait().until(d -> !d.findElements(toggle).isEmpty());
		if (driver().findElements(open).isEmpty()) {
			click(toggle);
			WaitUtils.waitForVisible(open);
		}
	}

	/** The tree node (li) of the unit whose own card reads {@code label}. */
	private static String node(String label) {
		return "//li[contains(@class,'oxd-tree-node')][./div[contains(@class,'oxd-tree-node-wrapper')]//" + NAME
				+ "[normalize-space()=" + XPathUtil.literal(label) + "]]";
	}

	private static By card(String label) {
		return By.xpath("//div[contains(@class,'org-structure-card')][./" + NAME + "[normalize-space()=" + XPathUtil.literal(label) + "]]");
	}

	private static By cardAction(String label, String icon) {
		return By.xpath("//div[contains(@class,'org-structure-card')][./" + NAME + "[normalize-space()=" + XPathUtil.literal(label) + "]]"
				+ "//button[.//i[contains(@class,'" + icon + "')]]");
	}
}
