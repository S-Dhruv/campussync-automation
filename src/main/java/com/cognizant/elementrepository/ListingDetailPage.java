package com.cognizant.elementrepository;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.cognizant.base.BasePage;

public class ListingDetailPage extends BasePage {
	private final By detailPageIdentifier = By.id("detail-container");
	private final By pgNameText = By.id("detail-pg-name");
	private final By locationText = By.cssSelector("#detail-info .chips .badge");
	private final By rentText = By.id("detail-rent");
	private final By sharingTypeText = By.cssSelector("#detail-info .chips .badge.amber");
	private final By vacancyDetailsText = By.id("detail-vacancy");
	private final By providerContactText = By.id("detail-contact");
	private final By wishlistButton = By.id("detail-wishlist-btn");

	public ListingDetailPage(WebDriver driver) {
		super(driver);
	}

	public boolean isListingDetailPageDisplayed() {
		try {
			wait.until(ExpectedConditions.or(
					ExpectedConditions.urlContains("/listing/"),
					ExpectedConditions.visibilityOfElementLocated(detailPageIdentifier)));
			return isElementDisplayed(detailPageIdentifier) || getCurrentUrl().toLowerCase().contains("/listing/");
		} catch (Exception e) {
			return false;
		}
	}

	public boolean areListingDetailsDisplayed() {
		try {
			wait.until(driver -> isElementDisplayed(pgNameText)
					&& isElementDisplayed(locationText)
					&& isElementDisplayed(rentText)
					&& isElementDisplayed(sharingTypeText)
					&& isElementDisplayed(vacancyDetailsText)
					&& isElementDisplayed(providerContactText));
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public String getPgName() {
		return waitForVisibility(pgNameText).getText().trim();
	}

	public void saveToWishlist() {
		wait.until(ExpectedConditions.elementToBeClickable(wishlistButton));
		if (isAlreadySaved()) {
			return;
		}
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});",
				driver.findElement(wishlistButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(wishlistButton));
		wait.until(driver -> isAlreadySaved());
	}

	public boolean isAlreadySaved() {
		String title = driver.findElement(wishlistButton).getAttribute("title");
		String className = driver.findElement(wishlistButton).getAttribute("class");
		return (title != null && title.toLowerCase().contains("remove"))
				|| (className != null && className.contains("saved"));
	}
}
