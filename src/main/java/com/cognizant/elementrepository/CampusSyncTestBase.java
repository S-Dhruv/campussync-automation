package com.cognizant.elementrepository;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;

import com.cognizant.base.BaseTest;
import com.cognizant.util.TestDataReader;

public class CampusSyncTestBase extends BaseTest {
	protected TestDataReader testDataReader;

	@BeforeMethod(alwaysRun = true)
	public void loadCampusSyncTestData() {
		testDataReader = new TestDataReader("src/test/resources/TestData/campussync-testdata.properties");
	}

	protected CompanyDirectoryPage loginAsSuperAdminAndOpenCompanyDirectory() {
		driver.get(getBaseUrl() + "/");
		HomePage homePage = new HomePage(driver);
		Assert.assertTrue(homePage.isHomePageLoaded(), "Home page should be displayed by default.");

		LoginPage loginPage = homePage.openLoginPage();
		Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed.");

		loginPage.login(testDataReader.getValue("superAdmin.username"), testDataReader.getValue("superAdmin.password"));

		SuperAdminPage superAdminPage = new SuperAdminPage(driver);
		Assert.assertTrue(superAdminPage.isSuperAdminPageDisplayed(),
				"Super Admin should be logged in successfully.");

		CompanyDirectoryPage companyDirectoryPage = superAdminPage.openCompanyDirectoryPage();
		Assert.assertTrue(companyDirectoryPage.isCompanyDirectoryPageDisplayed(),
				"Company Directory page should be displayed.");

		return companyDirectoryPage;
	}

	protected WishlistPage loginAsUserAndOpenWishlist() {
		driver.get(getBaseUrl() + "/");
		HomePage homePage = new HomePage(driver);
		Assert.assertTrue(homePage.isHomePageLoaded(), "Home page should be displayed by default.");

		LoginPage loginPage = homePage.openLoginPage();
		Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed.");

		loginPage.login(testDataReader.getValue("user.username"), testDataReader.getValue("user.password"));

		DashboardPage dashboardPage = new DashboardPage(driver);
		Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
				"User should be logged in successfully and redirected to Dashboard page.");

		WishlistPage wishlistPage = dashboardPage.openWishlistPage();
		Assert.assertTrue(wishlistPage.isWishlistPageDisplayed(), "Wishlist page should be displayed.");

		return wishlistPage;
	}
}
