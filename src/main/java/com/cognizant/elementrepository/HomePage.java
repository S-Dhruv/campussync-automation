package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {
	private WebDriver driver;
	private WebDriverWait wait;

	@FindBy(css = ".brand-lg")
	private WebElement logo;

	@FindBy(xpath = "//h1[normalize-space()='Find a safe place to stay, with people you trust.']")
	private WebElement heroHeading;

	@FindBy(xpath = "//*[contains(normalize-space(),'ID-verified')]")
	private WebElement idVerifiedBadge;

	@FindBy(id = "landing-signin-btn")
	private WebElement headerSignInButton;

	@FindBy(id = "landing-getstarted-nav-btn")
	private WebElement getStartedButton;

	public HomePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	public boolean isHomePageLoaded() {
		return isLogoDisplayed() || (driver.getTitle() != null && !driver.getTitle().trim().isEmpty());
	}

	public boolean isLogoDisplayed() {
		return wait.until(ExpectedConditions.visibilityOf(logo)).isDisplayed();
	}

	public boolean isHeroSectionDisplayed() {
		return wait.until(ExpectedConditions.visibilityOf(heroHeading)).isDisplayed()
				&& wait.until(ExpectedConditions.visibilityOf(idVerifiedBadge)).isDisplayed();
	}

	public void clickSignIn() {
		wait.until(ExpectedConditions.elementToBeClickable(headerSignInButton)).click();
	}

	public LoginPage openLoginPage() {
		clickSignIn();
		return new LoginPage(driver);
	}

	public void clickGetStarted() {
		wait.until(ExpectedConditions.elementToBeClickable(getStartedButton)).click();
	}
}
