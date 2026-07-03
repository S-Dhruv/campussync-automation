package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
	private WebDriver driver;
	private WebDriverWait wait;

	@FindBy(id = "login-email")
	private WebElement emailTextbox;

	@FindBy(id = "login-password")
	private WebElement passwordTextbox;

	@FindBy(id = "login-submit-btn")
	private WebElement signInButton;

	@FindBy(id = "login-error")
	private WebElement loginErrorMessage;

	public LoginPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	public void waitForLoginPage() {
		wait.until(ExpectedConditions.visibilityOf(emailTextbox));
		wait.until(ExpectedConditions.visibilityOf(passwordTextbox));
	}

	public boolean isLoginPageDisplayed() {
		waitForLoginPage();
		return emailTextbox.isDisplayed() && passwordTextbox.isDisplayed() && signInButton.isDisplayed();
	}

	public void login(String email, String password) {
		enterCredentialsAndSubmit(email, password);
		waitForSuccessfulLogin();
	}

	public void submitInvalidLogin(String email, String password) {
		enterCredentialsAndSubmit(email, password);
	}

	private void enterCredentialsAndSubmit(String email, String password) {
		waitForLoginPage();
		emailTextbox.clear();
		passwordTextbox.clear();
		emailTextbox.sendKeys(email);
		passwordTextbox.sendKeys(password);
		signInButton.click();
	}

	public boolean isErrorMessageDisplayed() {
		try {
			WebElement error = wait.until(ExpectedConditions.visibilityOf(loginErrorMessage));
			return error.isDisplayed() && !error.getText().trim().isEmpty();
		} catch (Exception e) {
			return false;
		}
	}

	private void waitForSuccessfulLogin() {
		try {
			wait.until(driver -> {
				boolean navbarVisible = !driver.findElements(By.id("app-navbar")).isEmpty()
						&& driver.findElement(By.id("app-navbar")).isDisplayed();
				boolean movedAwayFromLogin = !driver.getCurrentUrl().contains("/login");
				return navbarVisible || movedAwayFromLogin;
			});
		} catch (TimeoutException e) {
			String errorText = getVisibleLoginErrorText();
			if (!errorText.isEmpty()) {
				throw new AssertionError("Login failed: " + errorText);
			}
			throw e;
		}
	}

	private String getVisibleLoginErrorText() {
		for (WebElement error : driver.findElements(By.id("login-error"))) {
			if (error.isDisplayed()) {
				return error.getText().trim();
			}
		}
		return "";
	}
}
