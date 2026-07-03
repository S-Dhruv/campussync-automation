package com.cognizant.testscripts;

import java.time.Duration;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.cognizant.base.BaseTest;
import com.cognizant.elementrepository.HomePage;
import com.cognizant.elementrepository.RegisterPage;
import com.cognizant.util.ExcelUtil;

public class UserRegistrationTest extends BaseTest {

	@Test(groups = {"Regression"})
	public void verifyTC004_And_TC005_RegistrationWorkflow() {
		driver.get(getBaseUrl() + "/");

		HomePage homePage = new HomePage(driver);
		RegisterPage registerPage = new RegisterPage(driver);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		homePage.clickGetStarted();
		Assert.assertTrue(wait.until(ExpectedConditions.urlContains("/signup")),
				"Get Started should route the user to /signup");

		String excelPath = "src/test/resources/TestData/AuthTestData.xlsx";
		String sheet = "RegistrationData";
		String roleSelection = ExcelUtil.getCellData(excelPath, sheet, 3, 0);
		String employeeId = ExcelUtil.getCellData(excelPath, sheet, 3, 1);
		String name = ExcelUtil.getCellData(excelPath, sheet, 3, 2);
		String email = ExcelUtil.getCellData(excelPath, sheet, 3, 3);
		String phone = ExcelUtil.getCellData(excelPath, sheet, 3, 4);
		String shortPassword = ExcelUtil.getCellData(excelPath, sheet, 3, 5);

		registerPage.completeStep1(roleSelection);
		registerPage.completeStep2(employeeId);
		registerPage.fillStep3Details(name, email, phone, shortPassword, shortPassword);
		registerPage.clickCreateAccount();

		Assert.assertFalse(registerPage.isPasswordLengthErrorDisplayed(),
				"Password validation should not contradict the 6-character inline rule");
	}
}