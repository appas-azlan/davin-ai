import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.keywords.LoginKeywords
import com.katalon.keywords.NavigationKeywords
import com.katalon.keywords.ValidationKeywords
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils

/**
 * TC_Logout: Verify successful logout after login.
 *
 * Preconditions:
 *   - Application is accessible
 *   - Valid test credentials are configured
 *
 * Steps:
 *   1. Navigate to the login page
 *   2. Login with valid credentials
 *   3. Verify successful login
 *   4. Perform logout
 *   5. Verify user is redirected to login page
 */

LoginKeywords loginKeywords = new LoginKeywords()
NavigationKeywords navigationKeywords = new NavigationKeywords()
ValidationKeywords validationKeywords = new ValidationKeywords()

// Step 1: Navigate to login page and login
LoggerUtils.step(1, 'Navigate to the login page')
navigationKeywords.navigateToLoginPage()

// Step 2: Login
LoggerUtils.step(2, 'Login with valid credentials')
String username = ConfigManager.getCredential('test.username')
String password = ConfigManager.getCredential('test.password')
loginKeywords.login(username, password)

// Step 3: Verify successful login
LoggerUtils.step(3, 'Verify successful login')
assert loginKeywords.verifyLoginSuccess() : 'Login was not successful'

// Step 4: Perform logout
LoggerUtils.step(4, 'Perform logout')
loginKeywords.logout()

// Step 5: Verify redirection to login page
LoggerUtils.step(5, 'Verify user is redirected to login page')
assert loginKeywords.verifyLoginPageDisplayed() : 'User was not redirected to login page after logout'

LoggerUtils.markPassed('TC_Logout completed successfully')
