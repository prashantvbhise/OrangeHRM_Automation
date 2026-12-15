package common;

import java.time.Duration;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BaseSeleniumPage {

	protected WebDriverWait wait; 

	public BaseSeleniumPage() {

		PageFactory.initElements(WebDriverFactory.getDriver(), this);
		// The OrangeHRM demo site is often slow to load its dashboard widgets, so 5 seconds was not enough
		wait = new WebDriverWait(WebDriverFactory.getDriver(),Duration.ofSeconds(20));
	}
	public void waitForUrlToContain(String fragment) {

		wait.until(ExpectedConditions.urlContains(fragment));

	}
	public void waitForUrlToNotContain(String fragment) {

		wait.until(ExpectedConditions.not(ExpectedConditions.urlContains(fragment)));

	}
	public void waitForElementToAppear(WebElement abc) {

		//wait = new WebDriverWait(WebDriverFactory.getDriver(), Duration.ofSeconds(5));
		wait.until(ExpectedConditions.visibilityOf(abc));

	}
	public void waitForElementToDisappear(WebElement abc) {

		//WebDriverWait wait = new WebDriverWait(WebDriverFactory.getDriver(), Duration.ofSeconds(5));
		wait.until(ExpectedConditions.invisibilityOf(abc));

	}

}
