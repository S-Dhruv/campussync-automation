package com.cognizant.base;

import java.lang.reflect.Method;
import java.util.Arrays;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.cognizant.elementrepository.DashboardPage;
import com.cognizant.elementrepository.LoginPage;
import com.cognizant.util.PropertyFileReader;

public class BaseClass extends BaseTest {
	protected LoginPage loginPage;
	protected DashboardPage dashboardPage;

	@BeforeMethod(alwaysRun = true)
	public void loginToApplication(Method method) {
		String usernameKey = "username";
		String passwordKey = "password";
		Test testAnnotation = method.getAnnotation(Test.class);
		if (testAnnotation != null && Arrays.asList(testAnnotation.groups()).contains("candidate")) {
			usernameKey = "candidateUsername";
			passwordKey = "candidatePassword";
		}

		String username = getPropertyWithFallback(usernameKey, "validEmail");
		String password = getPropertyWithFallback(passwordKey, "validPassword");
		if (isBlank(username) || isBlank(password)) {
			throw new SkipException("Credentials are missing for keys: " + usernameKey + " / " + passwordKey);
		}

		driver.get(getBaseUrl() + "/login");
		loginPage = new LoginPage(driver);
		loginPage.login(username, password);

		dashboardPage = new DashboardPage(driver);
		Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
				"User should be logged in successfully and redirected to Dashboard page.");
	}

	private String getPropertyWithFallback(String primaryKey, String fallbackKey) {
		String value = PropertyFileReader.getProperty(primaryKey);
		if (value == null || value.trim().isEmpty()) {
			value = PropertyFileReader.getProperty(fallbackKey);
		}
		return value;
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
