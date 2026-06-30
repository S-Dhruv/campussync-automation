package com.cognizant.elementrepository;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.cognizant.base.BasePage;

public class ListingDetailPage extends BasePage {
	private final By detailPageIdentifier = By.id("detail-container");
	private final By pgNameText = By.id("detail-pg-name");
	private final By locationText = By.cssSelector("#detail-info .chips .badge");
	private final By rentText = By.id("detail-rent");
	private final By sharingTypeText = By.cssSelector("#detail-info .chips .badge.amber");
	private final By vacancyDetailsText = By.id("detail-vacancy");
	private final By providerContactText = By.id("detail-contact");

	public ListingDetailPage(WebDriver driver) {
		super(driver);
	}

	public boolean isListingDetailPageDisplayed() {
		try {
			wait.until(driver -> getCurrentUrl().toLowerCase().contains("/listing/")
					|| !driver.findElements(detailPageIdentifier).isEmpty());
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
}
