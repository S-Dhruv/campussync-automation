package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProfilePage {

	private WebDriver driver;
	private WebDriverWait wait;

	public ProfilePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[normalize-space()='My Profile']")
	private WebElement profileHeading;

	@FindBy(id = "profile-card")
	private WebElement profileCard;

	@FindBy(id = "profile-phone-view")
	private WebElement phoneNumberView;

	@FindBy(id = "profile-phone-edit-btn")
	private WebElement phoneEditButton;

	@FindBy(id = "profile-phone-input")
	private WebElement phoneInput;

	@FindBy(id = "profile-phone-save-btn")
	private WebElement phoneSaveButton;

	@FindBy(id = "profile-phone-cancel-btn")
	private WebElement phoneCancelButton;

	@FindBy(id = "profile-phone-error")
	private WebElement phoneError;

	@FindBy(id = "profile-delete-btn")
	private WebElement deleteMyAccountButton;

	@FindBy(id = "profile-delete-confirm-btn")
	private WebElement confirmDeleteButton;

	@FindBy(id = "profile-delete-cancel-btn")
	private WebElement cancelDeleteButton;

	public void waitUntilLoaded() {
		wait.until(ExpectedConditions.urlContains("/profile"));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-card")));
		PageFactory.initElements(driver, this);
	}

	public boolean isProfilePageDisplayed() {
		return profileHeading.isDisplayed() && profileCard.isDisplayed();
	}

	public WebElement getPhoneEditButton() {
		return phoneEditButton;
	}

	public WebElement getPhoneInput() {
		return phoneInput;
	}

	public WebElement getPhoneSaveButton() {
		return phoneSaveButton;
	}

	public WebElement getDeleteMyAccountButton() {
		return deleteMyAccountButton;
	}

	public String getDisplayedPhoneNumber() {
		return phoneNumberView.getText().replace("Edit", "").trim();
	}

	public void clickEditPhoneNumber() {
		wait.until(ExpectedConditions.elementToBeClickable(phoneEditButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", phoneEditButton);
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-phone-input")));
		PageFactory.initElements(driver, this);
	}

	public void enterInvalidPhoneNumber(String phoneNumber) {
		clearAndType(phoneInput, phoneNumber);
	}

	public void savePhoneNumber() {
		wait.until(ExpectedConditions.elementToBeClickable(phoneSaveButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", phoneSaveButton);
	}

	public String getPhoneErrorText() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-phone-error")));
		return phoneError.getText();
	}

	public void cancelPhoneEdit() {
		wait.until(ExpectedConditions.elementToBeClickable(phoneCancelButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", phoneCancelButton);
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-phone-view")));
		PageFactory.initElements(driver, this);
	}

	public void clickDeleteMyAccount() {
		wait.until(ExpectedConditions.elementToBeClickable(deleteMyAccountButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteMyAccountButton);
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-delete-confirm-btn")));
		PageFactory.initElements(driver, this);
	}

	public boolean isDeleteConfirmationDisplayed() {
		return confirmDeleteButton.isDisplayed() && cancelDeleteButton.isDisplayed();
	}

	public void cancelDeleteAccount() {
		wait.until(ExpectedConditions.elementToBeClickable(cancelDeleteButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", cancelDeleteButton);
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("profile-delete-confirm-btn")));
		PageFactory.initElements(driver, this);
	}

	public boolean isDeleteConfirmationClosed() {
		return driver.findElements(By.id("profile-delete-confirm-btn")).isEmpty();
	}

	public LoginPage confirmAndDeleteAccount() {
		wait.until(ExpectedConditions.elementToBeClickable(confirmDeleteButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirmDeleteButton);
		wait.until(ExpectedConditions.urlContains("/login"));
		return new LoginPage(driver);
	}

	public void clearAndType(WebElement element, String value) {
		scrollToElement(element);
		wait.until(ExpectedConditions.elementToBeClickable(element));
		try {
			element.click();
			element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
			element.sendKeys(Keys.BACK_SPACE);
			element.sendKeys(value);
			wait.until(driver -> value.equals(element.getAttribute("value")));
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript(
					"const element = arguments[0];" +
					"const value = arguments[1];" +
					"const setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;" +
					"setter.call(element, value);" +
					"element.dispatchEvent(new InputEvent('input', { bubbles: true, inputType: 'insertText', data: value }));" +
					"element.dispatchEvent(new Event('change', { bubbles: true }));" +
					"element.dispatchEvent(new Event('blur', { bubbles: true }));",
					element,
					value);
			wait.until(driver -> value.equals(element.getAttribute("value")));
		}
	}

	private void scrollToElement(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});",
				element
		);
	}
}

