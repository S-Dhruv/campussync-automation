package com.cognizant.testscripts;

import java.io.FileInputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.cognizant.base.BaseTest;
import com.cognizant.elementrepository.CreateListing;
import com.cognizant.elementrepository.DashboardPage;
import com.cognizant.elementrepository.ListingDetailPage;
import com.cognizant.elementrepository.LoginPage;
import com.cognizant.elementrepository.MyListings;
import com.cognizant.elementrepository.ProfilePage;
import com.cognizant.elementrepository.WishlistPage;

public class DashboardTest extends BaseTest {

	@DataProvider(name="loginDetails")
	public Object[][] getLoginDetails() throws IOException{
		FileInputStream fis = new FileInputStream("src/test/resources/TestData/LoginDetails.xlsx");
		Workbook workbook = new XSSFWorkbook(fis);
		Sheet loginSheet = workbook.getSheetAt(0);

		int rowCount = loginSheet.getPhysicalNumberOfRows();
		int colCount = loginSheet.getRow(0).getPhysicalNumberOfCells();

		Object[][] loginDetails = new Object[rowCount-1][colCount];

		for(int r = 1 ; r < rowCount ; r++) {
			Row i = loginSheet.getRow(r);
			for(int c = 0; c < colCount ; c++) {
				Cell cell = i.getCell(c);
				loginDetails[r-1][c] = cell.toString();
			}
		}
		workbook.close();
		fis.close();
		return loginDetails;
	}

	@Test(groups = {"Smoke"}, dataProvider="loginDetails")
	public void LoginToProfile(String email, String password) {
		DashboardPage dashboard = loginToDashboard(email,password);
		dashboard.clickBrowseRooms();

		ListingDetailPage listingDetailPage = dashboard.clickOnFirstRoom();
		Assert.assertTrue(driver.getCurrentUrl().contains("/listing"), "User should open a room detail page.");
		Assert.assertTrue(listingDetailPage.isListingDetailPageDisplayed(), "Listing detail page should be displayed.");

		String wishlistedPgName = listingDetailPage.getPgName();
		listingDetailPage.saveToWishlist();
		Assert.assertTrue(listingDetailPage.isAlreadySaved(), "Room should be added to wishlist.");

		CreateListing createListing = dashboard.openCreateListingPage();
		String createdPgName = createListing.createDefaultListing();

		MyListings myListings = new MyListings(driver);
		myListings.waitUntilLoaded();
		Assert.assertTrue(myListings.isListingDisplayed(createdPgName), "Created listing should be visible in My Listings.");

		WishlistPage wishlistPage = dashboard.openWishlistPage();
		Assert.assertTrue(wishlistPage.isWishlistPageDisplayed(), "Wishlist page should be displayed.");
		Assert.assertTrue(wishlistPage.isListingSaved(wishlistedPgName), "Wishlisted room should be visible in Wishlist.");

		ProfilePage profilePage = dashboard.openUserProfilePage();
		Assert.assertTrue(profilePage.isProfilePageDisplayed(), "Profile page should be displayed.");
	}

	@Test(groups = {"Regression"})
	public void smoke_dashboardRedirectsToLoginWhenUserIsNotLoggedIn() {
		driver.get(getBaseUrl() + "/dashboard");

		LoginPage loginPage = new LoginPage(driver);
		loginPage.waitForLoginPage();

		Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Dashboard should redirect to login page");
		Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed");
	}

	@Test(groups = {"Functional Testing"}, dataProvider = "loginDetails")
	public void functional_browseButtonNavigatesToBrowsePage(String email, String password) {
		DashboardPage dashboardPage = loginToDashboard(email,password);

		dashboardPage.clickBrowseRooms();

		dashboardPage.waitForUrlToContain("/browse");
		Assert.assertTrue(driver.getCurrentUrl().contains("/browse"), "Browse button should navigate to /browse");
	}

	@Test(groups = {"Functional Testing"}, dataProvider = "loginDetails")
	public void functional_createListingButtonNavigatesToCreateListingPage(String email, String password) {
		DashboardPage dashboardPage = loginToDashboard(email,password);

		dashboardPage.clickCreateListing();

		dashboardPage.waitForUrlToContain("/create-listing");
		Assert.assertTrue(driver.getCurrentUrl().contains("/create-listing"), "Create Listing button should navigate to /create-listing");
	}

	@Test(groups = {"Functional Testing"}, dataProvider = "loginDetails")
	public void functional_myListingsButtonNavigatesToMyListingsPage(String email, String password) {
		DashboardPage dashboardPage = loginToDashboard(email,password);

		dashboardPage.clickMyListings();

		dashboardPage.waitForUrlToContain("/my-listings");
		Assert.assertTrue(driver.getCurrentUrl().contains("/my-listings"), "My Listings button should navigate to /my-listings");
	}

	@Test(groups = {"Functional Testing"}, dataProvider = "loginDetails")
	public void functional_forumButtonNavigatesToForumPage(String email, String password) {
		DashboardPage dashboardPage = loginToDashboard(email,password);

		dashboardPage.clickForum();

		dashboardPage.waitForUrlToContain("/forum");
		Assert.assertTrue(driver.getCurrentUrl().contains("/forum"), "Forum button should navigate to /forum");
	}

	@Test(groups = {"UI Testing", "Functional Testing"}, dataProvider = "loginDetails")
	public void ui_quickActionButtonsAreVisibleAndClickable(String email, String password) {
		DashboardPage dashboardPage = loginToDashboard(email,password);

		Assert.assertTrue(dashboardPage.areQuickActionButtonsVisibleAndClickable(),
				"All dashboard quick action buttons should be visible and clickable");
	}

	@Test(groups = {"UI Testing"}, dataProvider = "loginDetails")
	public void ui_darkAndLightModeCanBeToggled(String email, String password) {
		DashboardPage dashboardPage = loginToDashboard(email,password);

		boolean beforeToggle = dashboardPage.isDarkModeEnabled();
		dashboardPage.clickThemeToggle();
		boolean afterToggle = dashboardPage.isDarkModeEnabled();

		Assert.assertNotEquals(afterToggle, beforeToggle, "Theme should change after clicking the theme toggle");

		dashboardPage.clickThemeToggle();
		boolean afterSecondToggle = dashboardPage.isDarkModeEnabled();
		Assert.assertEquals(afterSecondToggle, beforeToggle, "Theme should change back after clicking the theme toggle again");
	}

	private DashboardPage loginToDashboard(String email, String password) {
//		String email = PropertyFileReader.getProperty("validEmail");
//		String password = PropertyFileReader.getProperty("validPassword");

		if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
			throw new SkipException("Add valid email and password in LoginDetails.xlsx to run logged-in dashboard tests.");
		}

		driver.get(getBaseUrl() + "/login");
		LoginPage loginPage = new LoginPage(driver);
		loginPage.login(email, password);

		driver.get(getBaseUrl() + "/dashboard");
		DashboardPage dashboardPage = new DashboardPage(driver);
		dashboardPage.waitForDashboardPage();
		return dashboardPage;
	}
}
