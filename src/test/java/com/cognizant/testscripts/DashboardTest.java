package com.cognizant.testscripts;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.cognizant.base.BaseTest;
import com.cognizant.elementrepository.DashboardPage;
import com.cognizant.elementrepository.LoginPage;
import com.cognizant.util.PropertyFileReader;

public class DashboardTest extends BaseTest {

	@Test(groups = {"Regression"})
	public void smoke_dashboardRedirectsToLoginWhenUserIsNotLoggedIn() {
		driver.get(getBaseUrl() + "/dashboard");

		LoginPage loginPage = new LoginPage(driver);
		loginPage.waitForLoginPage();

		Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Dashboard should redirect to login page");
		Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed");
	}

	@Test(groups = {"Functional Testing"})
	public void functional_browseButtonNavigatesToBrowsePage() {
		DashboardPage dashboardPage = loginToDashboard();

		dashboardPage.clickBrowseRooms();

		dashboardPage.waitForUrlToContain("/browse");
		Assert.assertTrue(driver.getCurrentUrl().contains("/browse"), "Browse button should navigate to /browse");
	}

	@Test(groups = {"Functional Testing"})
	public void functional_createListingButtonNavigatesToCreateListingPage() {
		DashboardPage dashboardPage = loginToDashboard();

		dashboardPage.clickCreateListing();

		dashboardPage.waitForUrlToContain("/create-listing");
		Assert.assertTrue(driver.getCurrentUrl().contains("/create-listing"), "Create Listing button should navigate to /create-listing");
	}

	@Test(groups = {"Functional Testing"})
	public void functional_myListingsButtonNavigatesToMyListingsPage() {
		DashboardPage dashboardPage = loginToDashboard();

		dashboardPage.clickMyListings();

		dashboardPage.waitForUrlToContain("/my-listings");
		Assert.assertTrue(driver.getCurrentUrl().contains("/my-listings"), "My Listings button should navigate to /my-listings");
	}

	@Test(groups = {"Functional Testing"})
	public void functional_forumButtonNavigatesToForumPage() {
		DashboardPage dashboardPage = loginToDashboard();

		dashboardPage.clickForum();

		dashboardPage.waitForUrlToContain("/forum");
		Assert.assertTrue(driver.getCurrentUrl().contains("/forum"), "Forum button should navigate to /forum");
	}

	@Test(groups = {"UI Testing", "Functional Testing"})
	public void ui_quickActionButtonsAreVisibleAndClickable() {
		DashboardPage dashboardPage = loginToDashboard();

		Assert.assertTrue(dashboardPage.areQuickActionButtonsVisibleAndClickable(),
				"All dashboard quick action buttons should be visible and clickable");
	}

	@Test(groups = {"UI Testing"})
	public void ui_darkAndLightModeCanBeToggled() {
		DashboardPage dashboardPage = loginToDashboard();

		boolean beforeToggle = dashboardPage.isDarkModeEnabled();
		dashboardPage.clickThemeToggle();
		boolean afterToggle = dashboardPage.isDarkModeEnabled();

		Assert.assertNotEquals(afterToggle, beforeToggle, "Theme should change after clicking the theme toggle");

		dashboardPage.clickThemeToggle();
		boolean afterSecondToggle = dashboardPage.isDarkModeEnabled();
		Assert.assertEquals(afterSecondToggle, beforeToggle, "Theme should change back after clicking the theme toggle again");
	}

	private DashboardPage loginToDashboard() {
		String email = PropertyFileReader.getProperty("validEmail");
		String password = PropertyFileReader.getProperty("validPassword");

		if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
			throw new SkipException("Add validEmail and validPassword in config.properties to run logged-in dashboard tests.");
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