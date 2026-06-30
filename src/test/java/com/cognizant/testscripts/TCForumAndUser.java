package com.cognizant.testscripts;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.cognizant.base.BaseClass;
import com.cognizant.elementrepository.ForumPage;
import com.cognizant.elementrepository.LoginPage;
import com.cognizant.elementrepository.ProfilePage;
import com.cognizant.util.PropertyFileReader;

public class TCForumAndUser extends BaseClass {

	@DataProvider(name = "invalidPhoneNumbers")
	public Object[][] invalidPhoneNumbers() {
		return new Object[][] {
				{"abcde12345", "non-numeric phone number"},
				{"12345", "less than 10 digits"},
				{"12345678901", "more than 10 digits"}
		};
	}

	@Test(
			priority = 1,
			groups = {"Positive Testing", "Functional Testing"})
	public void TC_F01_Verify_Posting_Question_With_Valid_Input() {
		ForumPage forumPage = dashboardPage.openForumPage();
		Assert.assertTrue(forumPage.isForumPageDisplayed(),
				"Forum page should be displayed after clicking Forum link.");

		String questionTitle = "Automation Valid Question " + System.currentTimeMillis();
		String questionBody = "Can anyone suggest safe transport options near the office?";

		forumPage.clickAskQuestionButton();
		forumPage.postQuestion(questionTitle, "General", questionBody);

		Assert.assertTrue(forumPage.isQuestionDisplayed(questionTitle),
				"Posted question should be displayed in the forum list.");
	}

	@Test(
			priority = 2,
			groups = {"Negative Testing", "Functional Testing", "Invalid input testing(Invalid or blank fields)"})
	public void TC_F04_Verify_Answering_Question_With_Blank_Invalid_Input() {
		ForumPage forumPage = dashboardPage.openForumPage();
		Assert.assertTrue(forumPage.isForumPageDisplayed(),
				"Forum page should be displayed after clicking Forum link.");

		forumPage.ensureOneQuestionIsPresent();
		int beforeReplyCount = forumPage.getFirstQuestionReplyCount();

		forumPage.postBlankReplyToFirstQuestion();
		int afterReplyCount = forumPage.getFirstQuestionReplyCount();

		Assert.assertEquals(afterReplyCount, beforeReplyCount,
				"Blank or invalid answer should not be posted.");
	}

	@Test(
			priority = 3,
			groups = {"Positive Testing", "Functional Testing", "UI Testing"})
	public void TC_F05_Verify_Filtering_Questions_By_Category_Chips() {
		ForumPage forumPage = dashboardPage.openForumPage();
		Assert.assertTrue(forumPage.isForumPageDisplayed(),
				"Forum page should be displayed after clicking Forum link.");

		for (String category : new String[] {"CITIES", "PG", "TRANSPORT"}) {
			forumPage.filterByCategory(category);
			Assert.assertTrue(forumPage.isFilteredListDisplayed(category),
					"Filtered list should display only " + category + " questions or a valid empty category message.");
		}
	}

	@Test(
			priority = 4,
			groups = {"Regression", "Positive Testing", "Functional Testing"})
	public void TC_F06_Verify_Posting_And_Answering_After_Forum_Filter_Feature() {
		ForumPage forumPage = dashboardPage.openForumPage();
		Assert.assertTrue(forumPage.isForumPageDisplayed(),
				"Forum page should be displayed after clicking Forum link.");

		forumPage.filterByCategory("GENERAL");

		String questionTitle = "Automation Filtered Question " + System.currentTimeMillis();
		String questionBody = "Does posting still work after applying the forum category filter?";
		forumPage.clickAskQuestionButton();
		forumPage.postQuestion(questionTitle, "General", questionBody);

		Assert.assertTrue(forumPage.isQuestionDisplayed(questionTitle),
				"Question should be posted successfully after applying filter.");

		int beforeReplyCount = forumPage.getReplyCountForQuestion(questionTitle);
		forumPage.replyToQuestion(questionTitle, "Automation valid response " + System.currentTimeMillis());
		int afterReplyCount = forumPage.getReplyCountForQuestion(questionTitle);

		Assert.assertTrue(afterReplyCount >= beforeReplyCount + 1,
				"Reply count should increase after posting a valid answer.");
	}

	@Test(
			priority = 5,
			groups = {"Functional Testing", "Destructive Testing"})
	public void TC_UP01_Verify_Account_Deletion_Workflow() {
		ProfilePage profilePage = dashboardPage.openUserProfilePage();
		Assert.assertTrue(profilePage.isProfilePageDisplayed(),
				"User Profile page should be displayed with user details.");

		profilePage.clickDeleteMyAccount();
		Assert.assertTrue(profilePage.isDeleteConfirmationDisplayed(),
				"Confirmation message should be displayed after clicking Delete my account.");

		String runDestructiveProfileTests = PropertyFileReader.getProperty("runDestructiveProfileTests");
		if (Boolean.parseBoolean(runDestructiveProfileTests)) {
			LoginPage loginPage = profilePage.confirmAndDeleteAccount();
			Assert.assertTrue(loginPage.isLoginPageDisplayed(),
					"Login page should be displayed after account deletion.");
			dashboardPage = null;
		} else {
			profilePage.cancelDeleteAccount();
			Assert.assertTrue(profilePage.isDeleteConfirmationClosed(),
					"Delete confirmation should be closed after cancelling account deletion.");
			Assert.assertTrue(profilePage.isProfilePageDisplayed(),
					"Profile page should remain displayed when account deletion is cancelled.");
		}
	}

	@Test(
			priority = 6,
			dataProvider = "invalidPhoneNumbers",
			groups = {"Boundary Value Testing", "Negative Testing", "Functional Testing", "Invalid input testing(Invalid or blank fields)"})
	public void TC_UP03_Verify_Phone_Number_Update_With_Invalid_Input(String invalidPhoneNumber, String scenario) {
		ProfilePage profilePage = dashboardPage.openUserProfilePage();
		Assert.assertTrue(profilePage.isProfilePageDisplayed(),
				"User Profile page should be displayed with user details.");

		String oldPhoneNumber = profilePage.getDisplayedPhoneNumber();

		profilePage.clickEditPhoneNumber();
		profilePage.enterInvalidPhoneNumber(invalidPhoneNumber);
		profilePage.savePhoneNumber();

		SoftAssert softAssert = new SoftAssert();
		softAssert.assertTrue(
				profilePage.getPhoneErrorText().contains("Phone number must be exactly 10 digits"),
				"Validation message should be displayed for " + scenario);

		profilePage.cancelPhoneEdit();
		softAssert.assertEquals(profilePage.getDisplayedPhoneNumber(), oldPhoneNumber,
				"Phone number should not be updated for " + scenario);
		softAssert.assertAll();
	}

	@Test(
			priority = 7,
			groups = {"Positive Testing", "Functional Testing"})
	public void TC_UP04_Verify_Safe_Logout_From_Profile_Dropdown() {
		ProfilePage profilePage = dashboardPage.openUserProfilePage();
		Assert.assertTrue(profilePage.isProfilePageDisplayed(),
				"User Profile page should be displayed with user details.");

		dashboardPage.logout();
		LoginPage loginPage = new LoginPage(driver);
		Assert.assertTrue(loginPage.isLoginPageDisplayed(),
				"User should be logged out and Login page should be displayed.");
		dashboardPage = null;
	}
}

