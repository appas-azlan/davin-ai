package com.katalon.keywords

import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.base.BasePage
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.WaitUtils

/**
 * Custom keywords for page navigation operations.
 */
class NavigationKeywords extends BasePage {

	/**
	 * Navigate to the application's login page.
	 */
	@Keyword
	def navigateToLoginPage() {
		String baseUrl = ConfigManager.getBaseUrl()
		LoggerUtils.info("Navigating to login page: ${baseUrl}/login")
		navigateToUrl("${baseUrl}/login")
	}

	/**
	 * Navigate to the application's home page.
	 */
	@Keyword
	def navigateToHomePage() {
		String baseUrl = ConfigManager.getBaseUrl()
		LoggerUtils.info("Navigating to home page: ${baseUrl}")
		navigateToUrl(baseUrl)
	}

	/**
	 * Navigate to the dashboard page.
	 */
	@Keyword
	def navigateToDashboard() {
		String baseUrl = ConfigManager.getBaseUrl()
		LoggerUtils.info("Navigating to dashboard: ${baseUrl}/dashboard")
		navigateToUrl("${baseUrl}/dashboard")
	}

	/**
	 * Navigate to a specific page by appending the path to the base URL.
	 */
	@Keyword
	def navigateToPage(String path) {
		String baseUrl = ConfigManager.getBaseUrl()
		String url = path.startsWith('http') ? path : "${baseUrl}/${path.replaceFirst('^/', '')}"
		LoggerUtils.info("Navigating to: ${url}")
		navigateToUrl(url)
	}

	/**
	 * Verify the current page URL contains the expected path.
	 */
	@Keyword
	boolean verifyCurrentPage(String expectedPath) {
		String currentUrl = getCurrentUrl()
		boolean matches = currentUrl.contains(expectedPath)
		LoggerUtils.info("URL verification - Expected: ${expectedPath}, Current: ${currentUrl}, Match: ${matches}")
		return matches
	}

	/**
	 * Wait for the loading spinner to disappear before proceeding.
	 */
	@Keyword
	def waitForPageReady(int timeout = 30) {
		LoggerUtils.info("Waiting for page to be ready")
		waitForPageLoad(timeout)

		try {
			if (isElementPresent(findTestObject('Object Repository/Pages/CommonElements/spinner_Loading'), 3)) {
				waitForElementNotVisible(findTestObject('Object Repository/Pages/CommonElements/spinner_Loading'), timeout)
			}
		} catch (Exception ignored) {}

		WaitUtils.waitForPageFullyLoaded(timeout)
		LoggerUtils.info("Page is ready")
	}

	/**
	 * Navigate using the main menu by clicking a menu item with the given text.
	 */
	@Keyword
	def navigateViaMenu(String menuItemText) {
		LoggerUtils.info("Navigating via menu: ${menuItemText}")
		WebUI.click(findTestObject('Object Repository/Pages/HomePage/nav_MainMenu'))
		// Use dynamic XPath to find the menu item by text
		String xpath = "//nav//a[contains(text(),'${menuItemText}')]"
		WebUI.click(new com.kms.katalon.core.testobject.TestObject().addProperty('xpath', com.kms.katalon.core.testobject.ConditionType.EQUALS, xpath))
		waitForPageLoad()
	}

	/**
	 * Navigate back and verify the page title.
	 */
	@Keyword
	def navigateBackAndVerify(String expectedTitle) {
		LoggerUtils.info("Navigating back, expecting title: ${expectedTitle}")
		getDriver().navigate().back()
		waitForPageLoad()
		verifyPageTitle(expectedTitle)
	}

	/**
	 * Search from the home page search box.
	 */
	@Keyword
	def searchFromHomePage(String searchQuery) {
		LoggerUtils.info("Searching for: ${searchQuery}")
		clearAndType(findTestObject('Object Repository/Pages/HomePage/input_SearchBox'), searchQuery)
		pressKey(findTestObject('Object Repository/Pages/HomePage/input_SearchBox'), org.openqa.selenium.Keys.ENTER)
		waitForPageLoad()
	}
}
