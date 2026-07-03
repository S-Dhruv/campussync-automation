package com.cognizant.testscripts;

import java.time.Duration;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.cognizant.base.BaseTest;
import com.cognizant.elementrepository.HomePage;
import com.cognizant.elementrepository.LoginPage;
import com.cognizant.util.ExcelUtil;
import com.cognizant.util.PropertyFileReader;

public class UserLoginTest extends BaseTest {

	@Test(groups = {"Smoke"})
	public void verifyTC002_ValidLoginWorkflow() {
		driver.get(getBaseUrl() + "/");

		HomePage homePage = new HomePage(driver);
		LoginPage loginPage = new LoginPage(driver);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		homePage.clickSignIn();
		
		String validEmail = PropertyFileReader.getProperty("validEmail");
		String validPassword = PropertyFileReader.getProperty("validPassword");
		if (validEmail == null || validEmail.trim().isEmpty()
				|| validPassword == null || validPassword.trim().isEmpty()) {
			throw new SkipException("Add validEmail and validPassword in config.properties to run positive login flow.");
		}

		loginPage.login(validEmail, validPassword);
		Assert.assertTrue(wait.until(ExpectedConditions.urlContains("/dashboard")),
				"Valid credentials should route the user to /dashboard");
	}

	@Test(groups = {"Smoke"})
	public void verifyTC003_InvalidLoginWorkflow() {
		driver.get(getBaseUrl() + "/");

		HomePage homePage = new HomePage(driver);
		LoginPage loginPage = new LoginPage(driver);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		homePage.clickSignIn();
		Assert.assertTrue(wait.until(ExpectedConditions.urlContains("/login")),
				"Sign In should route the user to /login");

		String excelPath = "src/test/resources/TestData/AuthTestData.xlsx";
		String invalidEmail = ExcelUtil.getCellData(excelPath, "LoginData", 1, 0);
		String invalidPassword = ExcelUtil.getCellData(excelPath, "LoginData", 1, 1);

		loginPage.submitInvalidLogin(invalidEmail, invalidPassword);
		Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
				"Invalid email or password");
	}
}
