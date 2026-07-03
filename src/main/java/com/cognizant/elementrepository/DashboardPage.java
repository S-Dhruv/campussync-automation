package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DashboardPage {
	private WebDriver driver;
	private WebDriverWait wait;

	@FindBy(xpath = "//*[@id='dashboard-greeting']")
	private WebElement dashboardGreeting;

	@FindBy(xpath = "//*[@id='dashboard-stats']")
	private WebElement dashboardStats;

	@FindBy(xpath = "//*[@id='dashboard-actions']")
	private WebElement dashboardActions;

	@FindBy(xpath = "//*[@id='dashboard-browse-btn']")
	private WebElement browseRoomsButton;

	@FindBy(xpath = "//*[@id='dashboard-create-listing-btn']")
	private WebElement createListingButton;

	@FindBy(xpath = "//*[@id='dashboard-my-listings-btn']")
	private WebElement myListingsButton;

	@FindBy(xpath = "//*[@id='dashboard-forum-btn']")
	private WebElement forumButton;

	@FindBy(xpath = "//*[@id='nav-theme-toggle-btn']")
	private WebElement themeToggleButton;

	@FindBy(xpath = "//*[@id='nav-wishlist-link']")
	private WebElement wishlistLink;

	@FindBy(xpath = "//*[@id='nav-create-listing-link']")
	private WebElement createListingLink;

	@FindBy(xpath = "//*[@id='nav-avatar']")
	private WebElement profileIcon;

	@FindBy(xpath = "//*[@id='nav-profile-btn']")
	private WebElement profileButton;

	@FindBy(xpath = "//*[@id='nav-logout-btn']")
	private WebElement logoutButton;

	@FindBy(xpath = "(//*[starts-with(@id,'browse-card-')])[1]")
	private WebElement firstBrowseRoomCard;

	public DashboardPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	public ListingDetailPage clickOnFirstRoom() {
		wait.until(ExpectedConditions.urlContains("/browse"));
		wait.until(ExpectedConditions.visibilityOf(firstBrowseRoomCard));
		clickElement(firstBrowseRoomCard);
		wait.until(ExpectedConditions.urlContains("/listing"));
		return new ListingDetailPage(driver);
	}

	public void waitForDashboardPage() {
		try {
			wait.until(ExpectedConditions.urlContains("/dashboard"));
			wait.until(ExpectedConditions.elementToBeClickable(browseRoomsButton));
			wait.until(ExpectedConditions.elementToBeClickable(createListingButton));
			wait.until(ExpectedConditions.elementToBeClickable(myListingsButton));
			wait.until(ExpectedConditions.elementToBeClickable(forumButton));
		} catch (TimeoutException e) {
			throw new AssertionError("Dashboard did not load. Current URL: " + driver.getCurrentUrl()
					+ ", title: " + driver.getTitle(), e);
		}
	}

	public boolean areQuickActionButtonsVisibleAndClickable() {
		waitForDashboardPage();
		return isVisibleAndClickable(browseRoomsButton)
				&& isVisibleAndClickable(createListingButton)
				&& isVisibleAndClickable(myListingsButton)
				&& isVisibleAndClickable(forumButton);
	}

	public void clickBrowseRooms() {
		clickButtonAndWaitForUrl(browseRoomsButton, "/browse");
	}

	public CreateListing openCreateListingPage() {
		try {
			clickButtonAndWaitForUrl(createListingButton, "/create-listing");
		} catch (Exception e) {
			clickButtonAndWaitForUrl(createListingLink, "/create-listing");
		}
		CreateListing createListing = new CreateListing(driver);
		createListing.waitUntilLoaded();
		return createListing;
	}

	public void clickCreateListing() {
		clickButtonAndWaitForUrl(createListingButton, "/create-listing");
	}

	public void clickMyListings() {
		clickButtonAndWaitForUrl(myListingsButton, "/my-listings");
	}

	public void clickForum() {
		clickButtonAndWaitForUrl(forumButton, "/forum");
	}

	public void clickThemeToggle() {
		boolean beforeToggle = isDarkModeEnabled();
		WebElement button = wait.until(ExpectedConditions.elementToBeClickable(themeToggleButton));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", button);
		button.click();
		try {
			waitForThemeToChange(beforeToggle);
		} catch (TimeoutException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
			waitForThemeToChange(beforeToggle);
		}
	}

	public boolean isDarkModeEnabled() {
		String bodyClass = driver.findElement(By.tagName("body")).getAttribute("class");
		return bodyClass != null && bodyClass.contains("dark");
	}

	public boolean isDashboardDisplayed() {
		try {
			return wait.until(ExpectedConditions.visibilityOf(dashboardGreeting)).isDisplayed();
		} catch (Exception e) {
			return driver.getCurrentUrl().contains("/dashboard");
		}
	}

	public WishlistPage openWishlistPage() {
		try {
			WebElement link = wait.until(ExpectedConditions.elementToBeClickable(wishlistLink));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", link);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
			wait.until(ExpectedConditions.urlContains("/wishlist"));
		} catch (Exception e) {
			driver.get(getBaseUrl() + "/wishlist");
			wait.until(ExpectedConditions.urlContains("/wishlist"));
		}
		return new WishlistPage(driver);
	}

	public ForumPage openForumPage() {
		try {
			WebElement navForumLink = wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-forum-link")));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", navForumLink);
			wait.until(ExpectedConditions.urlContains("/forum"));
		} catch (Exception e) {
			driver.get(getBaseUrl() + "/forum");
		}
		ForumPage forumPage = new ForumPage(driver);
		forumPage.waitUntilLoaded();
		return forumPage;
	}

	public ProfilePage openUserProfilePage() {
		try {
			wait.until(ExpectedConditions.elementToBeClickable(profileIcon));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", profileIcon);
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nav-user-menu")));
			wait.until(ExpectedConditions.elementToBeClickable(profileButton));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", profileButton);
			wait.until(ExpectedConditions.urlContains("/profile"));
		} catch (Exception e) {
			driver.get(getBaseUrl() + "/profile");
		}
		ProfilePage profilePage = new ProfilePage(driver);
		profilePage.waitUntilLoaded();
		return profilePage;
	}

	public void logout() {
		try {
			wait.until(ExpectedConditions.elementToBeClickable(profileIcon));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", profileIcon);
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nav-user-menu")));
			wait.until(ExpectedConditions.elementToBeClickable(logoutButton));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", logoutButton);
		} catch (Exception e) {
			((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
			driver.get(getBaseUrl() + "/login");
		}
		wait.until(ExpectedConditions.urlContains("/login"));
	}

	public void waitForUrlToContain(String path) {
		wait.until(ExpectedConditions.urlContains(path));
	}

	private boolean isVisibleAndClickable(WebElement element) {
		return element.isDisplayed() && element.isEnabled();
	}

	private void clickButtonAndWaitForUrl(WebElement element, String path) {
		WebElement button = wait.until(ExpectedConditions.elementToBeClickable(element));
		clickElement(button);
		try {
			wait.until(ExpectedConditions.urlContains(path));
		} catch (TimeoutException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
			wait.until(ExpectedConditions.urlContains(path));
		}
	}

	private void clickElement(WebElement element) {
		WebElement clickable = wait.until(ExpectedConditions.elementToBeClickable(element));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", clickable);
		clickable.click();
	}

	private void waitForThemeToChange(boolean beforeToggle) {
		wait.until(driver -> isDarkModeEnabled() != beforeToggle);
	}

	private String getBaseUrl() {
		String currentUrl = driver.getCurrentUrl();
		int pathStart = currentUrl.indexOf("/", currentUrl.indexOf("//") + 2);
		return pathStart > 0 ? currentUrl.substring(0, pathStart) : currentUrl;
	}
}
