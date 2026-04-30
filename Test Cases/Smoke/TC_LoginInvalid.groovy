import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.keywords.LoginKeywords
import com.katalon.keywords.NavigationKeywords
import com.katalon.keywords.ValidationKeywords
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * TC_LoginInvalid: Verify login failure with invalid credentials.
 *
 * Preconditions:
 *   - Application is accessible
 *
 * Steps:
 *   1. Navigate to the login page
 *   2. Enter invalid username and password
 *   3. Click the Login button
 *   4. Verify error message is displayed
 *   5. Verify user remains on the login page
 */

LoginKeywords loginKeywords = new LoginKeywords()
NavigationKeywords navigationKeywords = new NavigationKeywords()
ValidationKeywords validationKeywords = new ValidationKeywords()

// Step 1: Navigate to login page
LoggerUtils.step(1, 'Navigate to the login page')
navigationKeywords.navigateToLoginPage()

// Step 2: Verify login page is displayed
LoggerUtils.step(2, 'Verify login page is displayed')
assert loginKeywords.verifyLoginPageDisplayed() : 'Login page is not displayed'

// Step 3: Attempt login with invalid credentials
LoggerUtils.step(3, 'Enter invalid credentials and click Login')
try {
	loginKeywords.login('invalid_user', 'invalid_password')
} catch (Exception e) {
	LoggerUtils.info('Login failed as expected with invalid credentials')
}

// Step 4: Verify error message is displayed
LoggerUtils.step(4, 'Verify error message is displayed')
assert loginKeywords.verifyLoginFailure() : 'Error message is not displayed for invalid login'

// Step 5: Verify user is still on login page
LoggerUtils.step(5, 'Verify user remains on login page')
assert validationKeywords.verifyUrlContainsPath('/login') : 'User should remain on login page'

LoggerUtils.markPassed('TC_LoginInvalid completed successfully')
