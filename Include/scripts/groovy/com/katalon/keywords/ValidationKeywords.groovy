package com.katalon.keywords

import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.base.BasePage
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * Custom keywords for data validation and UI verification operations.
 */
class ValidationKeywords extends BasePage {

	/**
	 * Verify that an element contains the expected text.
	 */
	@Keyword
	boolean verifyElementContainsText(TestObject testObject, String expectedText) {
		String actualText = getElementText(testObject)
		boolean contains = actualText.contains(expectedText)
		LoggerUtils.info("Text verification - Expected: '${expectedText}', Actual: '${actualText}', Contains: ${contains}")
		ReportUtils.addStep('Verify Text', contains ? 'PASSED' : 'FAILED',
			"Expected '${expectedText}' in '${actualText}'")
		return contains
	}

	/**
	 * Verify that an element text exactly matches.
	 */
	@Keyword
	boolean verifyElementExactText(TestObject testObject, String expectedText) {
		String actualText = getElementText(testObject)
		boolean matches = actualText.trim() == expectedText.trim()
		LoggerUtils.info("Exact text verification - Expected: '${expectedText}', Actual: '${actualText}', Match: ${matches}")
		ReportUtils.addStep('Verify Exact Text', matches ? 'PASSED' : 'FAILED',
			"Expected '${expectedText}', Got '${actualText}'")
		return matches
	}

	/**
	 * Verify that a page title matches the expected value.
	 */
	@Keyword
	boolean verifyPageTitleEquals(String expectedTitle) {
		String actualTitle = getPageTitle()
		boolean matches = actualTitle == expectedTitle
		LoggerUtils.info("Title verification - Expected: '${expectedTitle}', Actual: '${actualTitle}', Match: ${matches}")
		ReportUtils.addStep('Verify Page Title', matches ? 'PASSED' : 'FAILED',
			"Expected title '${expectedTitle}', Got '${actualTitle}'")
		return matches
	}

	/**
	 * Verify that a page title contains the expected substring.
	 */
	@Keyword
	boolean verifyPageTitleContains(String expectedSubstring) {
		String actualTitle = getPageTitle()
		boolean contains = actualTitle.contains(expectedSubstring)
		LoggerUtils.info("Title contains verification - Expected substring: '${expectedSubstring}', Title: '${actualTitle}'")
		return contains
	}

	/**
	 * Verify that the current URL contains a specific path or query.
	 */
	@Keyword
	boolean verifyUrlContainsPath(String expectedPath) {
		String currentUrl = getCurrentUrl()
		boolean contains = currentUrl.contains(expectedPath)
		LoggerUtils.info("URL verification - Expected path: '${expectedPath}', URL: '${currentUrl}', Contains: ${contains}")
		ReportUtils.addStep('Verify URL', contains ? 'PASSED' : 'FAILED',
			"Expected '${expectedPath}' in URL '${currentUrl}'")
		return contains
	}

	/**
	 * Verify a list of elements are visible on the page.
	 */
	@Keyword
	boolean verifyAllElementsVisible(List<TestObject> testObjects) {
		boolean allVisible = true
		testObjects.eachWithIndex { testObject, index ->
			boolean visible = isElementVisible(testObject)
			if (!visible) {
				LoggerUtils.warn("Element at index ${index} is not visible")
				allVisible = false
			}
		}
		ReportUtils.addStep('Verify All Elements Visible', allVisible ? 'PASSED' : 'FAILED',
			"Checked ${testObjects.size()} elements")
		return allVisible
	}

	/**
	 * Verify that a table has the expected number of rows.
	 */
	@Keyword
	boolean verifyTableRowCount(TestObject tableObject, int expectedCount) {
		try {
			WebUI.waitForElementPresent(tableObject, 30)
			String rowCountScript = """
				var table = arguments[0];
				var tbody = table.querySelector('tbody');
				return tbody ? tbody.querySelectorAll('tr').length : table.querySelectorAll('tr').length - 1;
			"""
			org.openqa.selenium.WebElement tableElement = WebUI.findWebElement(tableObject, 30)
			int actualCount = (int) getJsExecutor().executeScript(rowCountScript, tableElement)

			boolean matches = actualCount == expectedCount
			LoggerUtils.info("Table row count - Expected: ${expectedCount}, Actual: ${actualCount}")
			ReportUtils.addStep('Verify Table Row Count', matches ? 'PASSED' : 'FAILED',
				"Expected ${expectedCount} rows, Got ${actualCount}")
			return matches
		} catch (Exception e) {
			LoggerUtils.error("Failed to verify table row count", e)
			return false
		}
	}

	/**
	 * Verify input field value matches expected.
	 */
	@Keyword
	boolean verifyInputValue(TestObject testObject, String expectedValue) {
		String actualValue = getElementAttribute(testObject, 'value')
		boolean matches = actualValue == expectedValue
		LoggerUtils.info("Input value verification - Expected: '${expectedValue}', Actual: '${actualValue}'")
		ReportUtils.addStep('Verify Input Value', matches ? 'PASSED' : 'FAILED',
			"Expected '${expectedValue}', Got '${actualValue}'")
		return matches
	}

	/**
	 * Verify that an element has a specific CSS class.
	 */
	@Keyword
	boolean verifyElementHasClass(TestObject testObject, String className) {
		String classes = getElementAttribute(testObject, 'class')
		boolean hasClass = classes?.contains(className) ?: false
		LoggerUtils.info("CSS class verification - Looking for '${className}' in '${classes}'")
		return hasClass
	}

	/**
	 * Verify a toast/notification message text.
	 */
	@Keyword
	boolean verifyNotificationMessage(String expectedMessage) {
		TestObject notification = findTestObject('Object Repository/Pages/CommonElements/toast_Notification')
		if (isElementVisible(notification)) {
			String actualMessage = getElementText(notification)
			boolean matches = actualMessage.contains(expectedMessage)
			LoggerUtils.info("Notification verification - Expected: '${expectedMessage}', Actual: '${actualMessage}'")
			ReportUtils.addStep('Verify Notification', matches ? 'PASSED' : 'FAILED',
				"Expected '${expectedMessage}', Got '${actualMessage}'")
			return matches
		}
		LoggerUtils.warn("No notification found on page")
		return false
	}

	/**
	 * Verify element is enabled/disabled.
	 */
	@Keyword
	boolean verifyElementEnabled(TestObject testObject, boolean shouldBeEnabled) {
		String disabled = getElementAttribute(testObject, 'disabled')
		boolean isEnabled = disabled == null || disabled == 'false'
		boolean matches = isEnabled == shouldBeEnabled
		LoggerUtils.info("Element enabled verification - Should be enabled: ${shouldBeEnabled}, Is enabled: ${isEnabled}")
		return matches
	}

	/**
	 * Compare two values and log the result.
	 */
	@Keyword
	boolean assertEqual(Object actual, Object expected, String description = '') {
		boolean matches = actual == expected
		String msg = description ?: "Value comparison"
		LoggerUtils.info("${msg} - Expected: '${expected}', Actual: '${actual}', Match: ${matches}")
		ReportUtils.addStep(msg, matches ? 'PASSED' : 'FAILED',
			"Expected: '${expected}', Actual: '${actual}'")
		if (!matches) {
			WebUI.verifyEqual(actual, expected)
		}
		return matches
	}
}
