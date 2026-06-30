package com.cognizant.testscripts;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.cognizant.base.BaseTest;
import com.cognizant.elementrepository.HomePage;

public class VerifyLandingPageTest extends BaseTest {

	@Test(groups = {"Smoke"})
	public void verifyTC001_LandingPageUI() {
		driver.get(getBaseUrl() + "/");
		HomePage homePage = new HomePage(driver);

		Assert.assertTrue(homePage.isLogoDisplayed(), "CampusSync logo should be visible on the landing page");
		Assert.assertTrue(homePage.isHeroSectionDisplayed(), "Landing page hero section and trust badge should be visible");
	}
}