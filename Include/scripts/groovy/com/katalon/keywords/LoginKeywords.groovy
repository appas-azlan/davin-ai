package com.katalon.keywords

import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.base.BasePage
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * Custom keywords for login and authentication operations.
 */
class LoginKeywords extends BasePage {

	/**
	 * Perform login with provided credentials.
	 */
	@Keyword
	def login(String username, String password) {
		LoggerUtils.info("Attempting login with user: ${username}")
		ReportUtils.addStep('Login', 'IN_PROGRESS', "Logging in as: ${username}")

		try {
			clearAndType(findTestObject('Object Repository/Pages/LoginPage/input_Username'), username)
			clearAndType(findTestObject('Object Repository/Pages/LoginPage/input_Password'), password)
			click(findTestObject('Object Repository/Pages/LoginPage/btn_Login'))

			waitForPageLoad()
			LoggerUtils.info("Login action completed for user: ${username}")
			ReportUtils.addStep('Login', 'PASSED', "Successfully logged in as: ${username}")
		} catch (Exception e) {
			LoggerUtils.error("Login failed for user: ${username}", e)
			ReportUtils.addStep('Login', 'FAILED', "Login failed: ${e.getMessage()}")
			ReportUtils.captureFailureScreenshot('Login')
			throw e
		}
	}

	/**
	 * Perform login using credentials from the configuration.
	 */
	@Keyword
	def loginWithConfigCredentials() {
		String username = ConfigManager.getCredential('test.username')
		String password = ConfigManager.getCredential('test.password')

		if (!username || !password) {
			throw new RuntimeException('Test credentials not configured. Set test.username and test.password in config.')
		}

		login(username, password)
	}

	/**
	 * Perform logout.
	 */
	@Keyword
	def logout() {
		LoggerUtils.info("Performing logout")
		ReportUtils.addStep('Logout', 'IN_PROGRESS', 'Logging out')

		try {
			click(findTestObject('Object Repository/Pages/HomePage/btn_UserProfile'))
			click(findTestObject('Object Repository/Pages/HomePage/link_Logout'))
			waitForPageLoad()

			LoggerUtils.info("Logout completed successfully")
			ReportUtils.addStep('Logout', 'PASSED', 'Successfully logged out')
		} catch (Exception e) {
			LoggerUtils.error("Logout failed", e)
			ReportUtils.addStep('Logout', 'FAILED', "Logout failed: ${e.getMessage()}")
			throw e
		}
	}

	/**
	 * Verify that the login page is displayed.
	 */
	@Keyword
	boolean verifyLoginPageDisplayed() {
		LoggerUtils.info("Verifying login page is displayed")
		boolean usernameVisible = isElementVisible(findTestObject('Object Repository/Pages/LoginPage/input_Username'))
		boolean passwordVisible = isElementVisible(findTestObject('Object Repository/Pages/LoginPage/input_Password'))
		boolean loginBtnVisible = isElementVisible(findTestObject('Object Repository/Pages/LoginPage/btn_Login'))

		boolean isDisplayed = usernameVisible && passwordVisible && loginBtnVisible
		LoggerUtils.info("Login page displayed: ${isDisplayed}")
		return isDisplayed
	}

	/**
	 * Verify successful login by checking the welcome message.
	 */
	@Keyword
	boolean verifyLoginSuccess() {
		LoggerUtils.info("Verifying login success")
		return isElementVisible(findTestObject('Object Repository/Pages/HomePage/txt_WelcomeMessage'))
	}

	/**
	 * Verify login failure by checking the error message.
	 */
	@Keyword
	boolean verifyLoginFailure() {
		LoggerUtils.info("Verifying login failure message")
		return isElementVisible(findTestObject('Object Repository/Pages/LoginPage/msg_ErrorMessage'))
	}

	/**
	 * Get the login error message text.
	 */
	@Keyword
	String getLoginErrorMessage() {
		if (isElementVisible(findTestObject('Object Repository/Pages/LoginPage/msg_ErrorMessage'))) {
			return getElementText(findTestObject('Object Repository/Pages/LoginPage/msg_ErrorMessage'))
		}
		return ''
	}

	/**
	 * Navigate to the Forgot Password page.
	 */
	@Keyword
	def navigateToForgotPassword() {
		LoggerUtils.info("Navigating to Forgot Password page")
		click(findTestObject('Object Repository/Pages/LoginPage/link_ForgotPassword'))
		waitForPageLoad()
	}
}
