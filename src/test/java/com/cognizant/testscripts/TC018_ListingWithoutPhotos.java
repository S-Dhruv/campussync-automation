package com.cognizant.testscripts;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.cognizant.base.BaseClass;
import com.cognizant.elementrepository.CreateListing;
import com.cognizant.elementrepository.MyListings;

public class TC018_ListingWithoutPhotos extends BaseClass {

	@Test(groups = {"Positive Testing", "Functional Testing"})
	public void TC018_Listing_Without_Photos() {
		CreateListing createListing = openCreateListingPage();
		String uniquePgName = fillMandatoryEmployeeDetails(createListing, "Test PG No Photo", "8000");

		MyListings myListings = publishAndWaitForMyListings(createListing);

		Assert.assertTrue(myListings.isListingDisplayed(uniquePgName),
				"Listing without photos should be created and displayed in My Listings.");
	}

	private CreateListing openCreateListingPage() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		if (!driver.getCurrentUrl().contains("/create-listing")) {
			WebElement createListingLink = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("nav-create-listing-link")));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", createListingLink);
		}

		CreateListing createListing = new CreateListing(driver);
		createListing.waitUntilLoaded();
		return createListing;
	}

	private String fillMandatoryEmployeeDetails(CreateListing createListing, String pgName, String rent) {
		String uniquePgName = pgName + " " + System.currentTimeMillis();

		createListing.clearAndType(createListing.getPgNameTextField(), uniquePgName);
		createListing.clearAndType(createListing.getLocalityAndLandmarkTextField(), "Near Navalur");

		createListing.selectByVisibleText(createListing.getCityDropdown(), "Chennai");
		createListing.selectByVisibleText(createListing.getOfficeAreaDropdown(), "Siruseri");
		createListing.selectByVisibleText(createListing.getSharingTypeDropdown(), "Double (2 beds)");
		createListing.selectByVisibleText(createListing.getVacantBedsDropdown(), "1 of 2");
		createListing.selectByVisibleText(createListing.getPgTypeDropdown(), "Co-Living PG (anyone)");

		createListing.clearAndType(createListing.getRentTextField(), rent);

		createListing.selectByIndex(createListing.getFoodRatingDropdown(), 4);
		createListing.selectByIndex(createListing.getServiceRatingDropdown(), 4);

		createListing.clearAndType(createListing.getFoodReviewTextArea(), "Very good.");
		createListing.clearAndType(createListing.getServiceReviewTextArea(), "Very good.");

		return uniquePgName;
	}

	private MyListings publishAndWaitForMyListings(CreateListing createListing) {
		createListing.publishListing();

		if (driver.getCurrentUrl().contains("/create-listing")) {
			String createError = createListing.getCreateErrorText();
			if (!createError.trim().isEmpty()) {
				System.out.println("Create error: " + createError);
			}
		}

		new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.urlContains("/my-listings"));

		MyListings myListings = new MyListings(driver);
		myListings.waitUntilLoaded();
		return myListings;
	}
}

