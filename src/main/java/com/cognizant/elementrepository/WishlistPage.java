package com.cognizant.elementrepository;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.cognizant.base.BasePage;

public class WishlistPage extends BasePage {
	private final By wishlistIdentifier = By.id("wishlist-grid");
	private final By listingCards = By.cssSelector("[id^='wishlist-card-']");
	private final By listingImage = By.cssSelector(".photo");
	private final By bedVacancyBadge = By.cssSelector(".vac-pill");
	private final By filledHeartIcon = By.cssSelector("[id^='wishlist-remove-btn-']");
	private final By pgNameText = By.cssSelector("[id^='wishlist-name-']");
	private final By locationText = By.cssSelector(".loc");
	private final By priceText = By.cssSelector(".rent");
	private final By availabilityBadge = By.cssSelector(".badge");
	private final By viewDetailsButton = By.cssSelector("[id^='wishlist-view-btn-']");
	private final By listingBody = By.cssSelector(".body");
	private final By emptyWishlist = By.id("wishlist-empty");
	private String lastRemovedCardId;
	private int cardCountBeforeRemove;

	public WishlistPage(WebDriver driver) {
		super(driver);
	}

	public boolean isWishlistPageDisplayed() {
		return isElementDisplayed(wishlistIdentifier) || getCurrentUrl().toLowerCase().contains("wishlist");
	}

	public boolean hasSavedListing() {
		try {
			wait.until(driver -> !driver.findElements(listingCards).isEmpty()
					|| !driver.findElements(emptyWishlist).isEmpty());
		} catch (Exception e) {
			return false;
		}
		return !driver.findElements(listingCards).isEmpty();
	}

	public boolean isListingSaved(String listingName) {
		try {
			String xpath = "//*[starts-with(@id,'wishlist-card-')][.//*[normalize-space()='" + listingName + "']]";
			return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath))).isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	public boolean areFirstListingCardComponentsDisplayed() {
		WebElement card = getFirstListingCard();
		return hasVisibleChild(card, listingImage)
				&& hasVisibleChild(card, bedVacancyBadge)
				&& hasVisibleChild(card, filledHeartIcon)
				&& hasVisibleChild(card, pgNameText)
				&& hasVisibleChild(card, locationText)
				&& hasVisibleChild(card, priceText)
				&& hasVisibleChild(card, availabilityBadge)
				&& hasVisibleChild(card, viewDetailsButton);
	}

	public String getFirstListingName() {
		return getFirstListingCard().findElement(pgNameText).getText().trim();
	}

	public void removeFirstListingFromWishlist() {
		WebElement card = getFirstListingCard();
		lastRemovedCardId = card.getAttribute("id");
		cardCountBeforeRemove = driver.findElements(listingCards).size();
		clickWithJavaScript(card.findElement(filledHeartIcon));
	}

	public ListingDetailPage openFirstListingDetails() {
		WebElement card = getFirstListingCard();
		String cardId = card.getAttribute("id");
		WebElement clickTarget = findClickableDetailTarget(card);
		clickWithJavaScript(clickTarget);
		wait.until(driver -> driver.getCurrentUrl().toLowerCase().contains("/listing/")
				|| !driver.findElements(By.id("detail-container")).isEmpty()
				|| isCardStaleOrGone(cardId));
		return new ListingDetailPage(driver);
	}

	public boolean waitUntilListingIsRemoved(String listingName) {
		try {
			wait.until(driver -> wasLastRemovedCardRemoved() || !isListingDisplayed(listingName));
			return wasLastRemovedCardRemoved() || !isListingDisplayed(listingName);
		} catch (Exception e) {
			return false;
		}
	}

	private boolean isListingDisplayed(String listingName) {
		try {
			By listing = By.xpath("//*[contains(@id, 'wishlist-card-') and contains(., '" + listingName + "')]");
			return driver.findElement(listing).isDisplayed();
		} catch (NoSuchElementException | StaleElementReferenceException e) {
			return false;
		}
	}

	private WebElement getFirstListingCard() {
		return waitForVisibility(listingCards);
	}

	private boolean hasVisibleChild(WebElement parent, By childLocator) {
		try {
			return parent.findElement(childLocator).isDisplayed();
		} catch (NoSuchElementException e) {
			return false;
		}
	}

	private WebElement findClickableDetailTarget(WebElement card) {
		try {
			return card.findElement(listingBody);
		} catch (NoSuchElementException e) {
			return card.findElement(viewDetailsButton);
		}
	}

	private void clickWithJavaScript(WebElement element) {
		wait.until(ExpectedConditions.elementToBeClickable(element));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
	}

	private boolean wasLastRemovedCardRemoved() {
		if (lastRemovedCardId == null || lastRemovedCardId.isEmpty()) {
			return false;
		}
		return isCardStaleOrGone(lastRemovedCardId)
				|| driver.findElements(listingCards).size() < cardCountBeforeRemove
				|| isElementDisplayed(emptyWishlist);
	}

	private boolean isCardStaleOrGone(String cardId) {
		if (cardId == null || cardId.isEmpty()) {
			return false;
		}
		try {
			return driver.findElements(By.id(cardId)).isEmpty()
					|| !driver.findElement(By.id(cardId)).isDisplayed();
		} catch (NoSuchElementException | StaleElementReferenceException e) {
			return true;
		}
	}
}
