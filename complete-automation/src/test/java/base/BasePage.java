package base;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.support.PageFactory;

import components.HeaderBar;
import components.SideMenu;
import components.Toast;
import components.TopNavTabs;

/**
 * Parent of every page object. Pages expose actions and return data or the next page;
 * assertions belong in the tests.
 */
public abstract class BasePage extends UiActions {

	private static final By FIELD_ERRORS = By.cssSelector("span.oxd-input-field-error-message");

	protected BasePage() {
		PageFactory.initElements(driver(), this);
	}

	public HeaderBar header() {
		return new HeaderBar();
	}

	public SideMenu sideMenu() {
		return new SideMenu();
	}

	public TopNavTabs topNav() {
		return new TopNavTabs();
	}

	public Toast toast() {
		return new Toast();
	}

	/** Validation messages under form fields, such as "Required". Empty when the form is valid. */
	public List<String> getFieldErrors() {
		return texts(FIELD_ERRORS);
	}
}
