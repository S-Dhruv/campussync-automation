package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RegisterPage {
	private WebDriverWait wait;

	@FindBy(id = "signup-role-employee")
	private WebElement currentEmployeeTile;

	@FindBy(id = "signup-role-candidate")
	private WebElement newJoineeTile;

	@FindBy(id = "signup-step1-continue-btn")
	private WebElement continueButton;

	@FindBy(id = "signup-cognizant-id")
	private WebElement employeeIdField;

	@FindBy(id = "signup-verify-btn")
	private WebElement verifyIdButton;

	@FindBy(name = "name")
	private WebElement fullNameField;

	@FindBy(name = "email")
	private WebElement emailField;

	@FindBy(name = "phone")
	private WebElement phoneField;

	@FindBy(xpath = "//label[contains(@class,'gender-radio')][.//span[normalize-space()='Male']]")
	private WebElement maleGenderRadio;

	@FindBy(name = "pwd")
	private WebElement passwordField;

	@FindBy(name = "cpwd")
	private WebElement confirmPasswordField;

	@FindBy(id = "signup-submit-btn")
	private WebElement createAccountButton;

	@FindBy(id = "signup-error")
	private WebElement signupErrorMessage;

	public RegisterPage(WebDriver driver) {
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	public void completeStep1(String role) {
		if ("New Joinee".equalsIgnoreCase(role)) {
			wait.until(ExpectedConditions.elementToBeClickable(newJoineeTile)).click();
		} else {
			wait.until(ExpectedConditions.elementToBeClickable(currentEmployeeTile)).click();
		}
		wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
		wait.until(ExpectedConditions.visibilityOf(employeeIdField));
	}

	public void completeStep2(String employeeId) {
		wait.until(ExpectedConditions.visibilityOf(employeeIdField)).sendKeys(employeeId);
		wait.until(ExpectedConditions.elementToBeClickable(verifyIdButton)).click();
		wait.until(ExpectedConditions.visibilityOf(fullNameField));
	}

	public void fillStep3Details(String name, String email, String phone, String password, String confirmPassword) {
		wait.until(ExpectedConditions.visibilityOf(fullNameField)).sendKeys(name);
		emailField.sendKeys(email);
		phoneField.sendKeys(phone);
		wait.until(ExpectedConditions.elementToBeClickable(maleGenderRadio)).click();
		passwordField.sendKeys(password);
		confirmPasswordField.sendKeys(confirmPassword);
	}

	public void clickCreateAccount() {
		wait.until(ExpectedConditions.elementToBeClickable(createAccountButton)).click();
	}

	public boolean isPasswordLengthErrorDisplayed() {
		try {
			WebElement error = wait.until(ExpectedConditions.visibilityOf(signupErrorMessage));
			return error.isDisplayed() && error.getText().contains("Password must be at least 7 characters");
		} catch (Exception e) {
			return false;
		}
	}
}
