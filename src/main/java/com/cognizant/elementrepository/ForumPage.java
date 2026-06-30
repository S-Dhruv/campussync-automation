package com.cognizant.elementrepository;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ForumPage {

	private WebDriver driver;
	private WebDriverWait wait;

	public ForumPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[normalize-space()='Community Forum']")
	private WebElement forumHeading;

	@FindBy(id = "forum-ask-toggle-btn")
	private WebElement askQuestionButton;

	@FindBy(id = "forum-ask-card")
	private WebElement askQuestionCard;

	@FindBy(id = "forum-ask-title")
	private WebElement questionTitleTextField;

	@FindBy(id = "forum-ask-category")
	private WebElement categoryDropdown;

	@FindBy(id = "forum-ask-content")
	private WebElement questionTextArea;

	@FindBy(id = "forum-ask-submit-btn")
	private WebElement postQuestionButton;

	@FindBy(id = "forum-empty")
	private WebElement emptyForumMessage;

	public WebElement getAskQuestionButton() {
		return askQuestionButton;
	}

	public WebElement getQuestionTitleTextField() {
		return questionTitleTextField;
	}

	public WebElement getQuestionTextArea() {
		return questionTextArea;
	}

	public WebElement getPostQuestionButton() {
		return postQuestionButton;
	}

	public void waitUntilLoaded() {
		wait.until(ExpectedConditions.visibilityOf(forumHeading));
	}

	public boolean isForumPageDisplayed() {
		return forumHeading.isDisplayed();
	}

	public void clickAskQuestionButton() {
		if (driver.findElements(By.id("forum-ask-card")).isEmpty()) {
			WebElement button = wait.until(ExpectedConditions.elementToBeClickable(askQuestionButton));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", button);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
		}
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-ask-card")));
		PageFactory.initElements(driver, this);
	}

	public void clearAndType(WebElement element, String value) {
		scrollToElement(element);
		wait.until(ExpectedConditions.elementToBeClickable(element));
		try {
			element.click();
			element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
			element.sendKeys(Keys.BACK_SPACE);
			element.sendKeys(value);
			wait.until(driver -> value.equals(element.getAttribute("value")));
		} catch (Exception e) {
			setValueWithAngularEvents(element, value);
		}
	}

	public void selectCategory(String visibleText) {
		if (driver.findElements(By.id("forum-ask-category")).size() > 0) {
			new Select(categoryDropdown).selectByVisibleText(visibleText);
			dispatchFormEvents(categoryDropdown);
		}
	}

	public void postQuestion(String title, String category, String question) {
		if (driver.findElements(By.id("forum-ask-card")).size() == 0) {
			clickAskQuestionButton();
		}
		clearAndType(questionTitleTextField, title);
		selectCategory(category);
		clearAndType(questionTextArea, question);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", postQuestionButton);
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("forum-ask-card")));
		wait.until(ExpectedConditions.visibilityOfElementLocated(questionTitleXpath(title)));
	}

	public void filterByCategory(String categoryCode) {
		WebElement chip = wait.until(ExpectedConditions.elementToBeClickable(By.id("forum-chip-" + categoryCode)));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", chip);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", chip);
		wait.until(driver -> getChipClass(categoryCode).contains("active")
				|| isFilteredListDisplayed(categoryCode));
		wait.until(driver -> isFilteredListDisplayed(categoryCode));
	}

	public boolean isFilteredListDisplayed(String categoryCode) {
		if (driver.findElements(By.id("forum-empty")).size() > 0 && emptyForumMessage.isDisplayed()) {
			return emptyForumMessage.getText().contains("No questions");
		}
		List<WebElement> tags = driver.findElements(By.cssSelector(".card.post[id^='forum-post-'] .tag"));
		String expectedLabel = getCategoryLabel(categoryCode);
		return tags.size() > 0 && tags.stream().allMatch(tag -> tag.getText().trim().equalsIgnoreCase(expectedLabel));
	}

	public boolean isQuestionDisplayed(String title) {
		return driver.findElements(questionTitleXpath(title)).size() > 0;
	}

	public void ensureOneQuestionIsPresent() {
		if (driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).isEmpty()) {
			postQuestion("Automation Seed Question " + System.currentTimeMillis(), "General",
					"This question is created by automation so answer tests have data.");
		}
	}

	public void openFirstQuestionReplies() {
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector(".card.post[id^='forum-post-']"), 0));
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String postId = firstPost.getAttribute("id").replace("forum-post-", "");
		if (driver.findElements(By.id("forum-comments-" + postId)).size() == 0) {
			WebElement toggle = firstPost.findElement(By.cssSelector(".replies-toggle"));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", toggle);
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-comments-" + postId)));
		}
	}

	public int getFirstQuestionReplyCount() {
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector(".card.post[id^='forum-post-']"), 0));
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String replyText = firstPost.findElement(By.cssSelector(".replies-toggle")).getText();
		return extractReplyCount(replyText);
	}

	public int getReplyCountForQuestion(String title) {
		WebElement questionCard = getQuestionCardByTitle(title);
		String replyText = questionCard.findElement(By.cssSelector(".replies-toggle")).getText();
		return extractReplyCount(replyText);
	}

	public void replyToFirstQuestion(String answer) {
		openFirstQuestionReplies();
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String postId = firstPost.getAttribute("id").replace("forum-post-", "");
		WebElement replyInput = driver.findElement(By.id("forum-reply-input-" + postId));
		clearAndType(replyInput, answer);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(By.id("forum-reply-btn-" + postId)));
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("forum-comments-" + postId), answer));
	}

	public void replyToQuestion(String title, String answer) {
		WebElement questionCard = getQuestionCardByTitle(title);
		String postId = questionCard.getAttribute("id").replace("forum-post-", "");
		openQuestionReplies(postId);
		WebElement replyInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-reply-input-" + postId)));
		clearAndType(replyInput, answer);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(By.id("forum-reply-btn-" + postId)));
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("forum-comments-" + postId), answer));
	}

	public void postBlankReplyToFirstQuestion() {
		openFirstQuestionReplies();
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String postId = firstPost.getAttribute("id").replace("forum-post-", "");
		WebElement replyInput = driver.findElement(By.id("forum-reply-input-" + postId));
		clearAndType(replyInput, "   ");
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(By.id("forum-reply-btn-" + postId)));
	}

	public List<String> getVisibleCategoryTags() {
		return driver.findElements(By.cssSelector(".card.post[id^='forum-post-'] .tag"))
				.stream().map(WebElement::getText).collect(Collectors.toList());
	}

	private void scrollToElement(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});",
				element
		);
	}

	private void openQuestionReplies(String postId) {
		if (driver.findElements(By.id("forum-comments-" + postId)).isEmpty()) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();",
					driver.findElement(By.id("forum-replies-toggle-" + postId)));
		}
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-comments-" + postId)));
	}

	private void setValueWithAngularEvents(WebElement element, String value) {
		((JavascriptExecutor) driver).executeScript(
				"const element = arguments[0];" +
				"const value = arguments[1];" +
				"const prototype = element.tagName === 'TEXTAREA' ? HTMLTextAreaElement.prototype : HTMLInputElement.prototype;" +
				"const setter = Object.getOwnPropertyDescriptor(prototype, 'value').set;" +
				"setter.call(element, value);" +
				"element.dispatchEvent(new InputEvent('input', { bubbles: true, inputType: 'insertText', data: value }));" +
				"element.dispatchEvent(new Event('change', { bubbles: true }));" +
				"element.dispatchEvent(new Event('blur', { bubbles: true }));",
				element,
				value);
		wait.until(driver -> value.equals(element.getAttribute("value")));
	}

	private void dispatchFormEvents(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
				"arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
				"arguments[0].dispatchEvent(new Event('blur', { bubbles: true }));",
				element);
	}

	private String getChipClass(String categoryCode) {
		List<WebElement> chips = driver.findElements(By.id("forum-chip-" + categoryCode));
		return chips.isEmpty() ? "" : chips.get(0).getAttribute("class");
	}

	private WebElement getQuestionCardByTitle(String title) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(questionCardXpath(title)));
	}

	private int extractReplyCount(String replyText) {
		Matcher matcher = Pattern.compile("\\d+").matcher(replyText);
		return matcher.find() ? Integer.parseInt(matcher.group()) : 0;
	}

	private By questionTitleXpath(String title) {
		return By.xpath("//h3[contains(@class,'q-title') and normalize-space()=" + xpathLiteral(title) + "]");
	}

	private By questionCardXpath(String title) {
		return By.xpath("//div[contains(@class,'card') and contains(@class,'post') and starts-with(@id,'forum-post-')]" +
				"[.//h3[contains(@class,'q-title') and normalize-space()=" + xpathLiteral(title) + "]]");
	}

	private String xpathLiteral(String value) {
		if (!value.contains("'")) {
			return "'" + value + "'";
		}
		if (!value.contains("\"")) {
			return "\"" + value + "\"";
		}
		StringBuilder concat = new StringBuilder("concat(");
		String[] parts = value.split("'");
		for (int i = 0; i < parts.length; i++) {
			if (i > 0) {
				concat.append(", \"'\", ");
			}
			concat.append("'").append(parts[i]).append("'");
		}
		return concat.append(")").toString();
	}

	private String getCategoryLabel(String categoryCode) {
		if ("CITIES".equals(categoryCode)) {
			return "Cities";
		}
		if ("TRANSPORT".equals(categoryCode)) {
			return "Transport";
		}
		if ("PG".equals(categoryCode)) {
			return "PG / Housing";
		}
		return "General";
	}
}

