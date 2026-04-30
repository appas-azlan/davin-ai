import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.keywords.LoginKeywords
import com.katalon.keywords.NavigationKeywords
import com.katalon.keywords.ValidationKeywords
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * TC_LoginValid: Verify successful login with valid credentials.
 *
 * Preconditions:
 *   - Application is accessible
 *   - Valid test credentials are configured
 *
 * Steps:
 *   1. Navigate to the login page
 *   2. Enter valid username and password
 *   3. Click the Login button
 *   4. Verify successful login (welcome message displayed)
 *   5. Verify URL contains the expected path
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

// Step 3: Perform login with valid credentials
LoggerUtils.step(3, 'Enter valid credentials and click Login')
String username = ConfigManager.getCredential('test.username')
String password = ConfigManager.getCredential('test.password')
loginKeywords.login(username, password)

// Step 4: Verify successful login
LoggerUtils.step(4, 'Verify successful login')
assert loginKeywords.verifyLoginSuccess() : 'Login was not successful - welcome message not found'

// Step 5: Verify URL
LoggerUtils.step(5, 'Verify URL contains expected path after login')
assert validationKeywords.verifyUrlContainsPath('/home') || validationKeywords.verifyUrlContainsPath('/dashboard') : 'Unexpected URL after login'

LoggerUtils.markPassed('TC_LoginValid completed successfully')
