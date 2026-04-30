import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.util.KeywordUtil

import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * TC_LoginValidation: Validate login functionality on demoblaze.com
 * using existing Object Repository test objects.
 *
 * Test Objects Used:
 *   - Pages/LoginPage/link_NavLogin      → //a[@id='login2']
 *   - Pages/LoginPage/modal_LoginDialog  → //div[@id='logInModal']
 *   - Pages/LoginPage/input_Username     → //input[@id='loginusername']
 *   - Pages/LoginPage/input_Password     → //input[@id='loginpassword']
 *   - Pages/LoginPage/btn_Login          → //div[@id='logInModal']//button[contains(@onclick,'logIn()')]
 *   - Pages/HomePage/txt_WelcomeMessage  → //a[@id='nameofuser']
 *   - Pages/HomePage/link_Logout         → //a[@id='logout2']
 *
 * Credentials: appas-azlan / 123456
 */

// ---- Test Data ----
String baseUrl = 'https://www.demoblaze.com'
String username = 'appas-azlan'
String password = '123456'

// ---- Initialize ----
LoggerUtils.initialize('TC_LoginValidation')
ReportUtils.startTest('TC_LoginValidation')

try {
	// Step 1: Open demoblaze.com
	LoggerUtils.step(1, "Navigate to ${baseUrl}")
	WebUI.openBrowser(baseUrl)
	WebUI.maximizeWindow()
	WebUI.waitForPageLoad(30)
	ReportUtils.addStep('Open Browser', 'PASSED', "Navigated to ${baseUrl}")

	// Step 2: Verify the Log in link is present in navbar
	LoggerUtils.step(2, 'Verify Log in link is visible in navbar')
	WebUI.verifyElementPresent(findTestObject('Pages/LoginPage/link_NavLogin'), 10)
	WebUI.verifyElementVisible(findTestObject('Pages/LoginPage/link_NavLogin'))
	ReportUtils.addStep('Verify Login Link', 'PASSED', 'Log in link is present and visible')

	// Step 3: Click Log in to open the login modal
	LoggerUtils.step(3, 'Click Log in link to open login modal')
	WebUI.click(findTestObject('Pages/LoginPage/link_NavLogin'))
	ReportUtils.addStep('Click Login Link', 'PASSED', 'Clicked Log in nav link')

	// Step 4: Wait for the login modal to appear
	LoggerUtils.step(4, 'Wait for login modal to be displayed')
	WebUI.waitForElementVisible(findTestObject('Pages/LoginPage/modal_LoginDialog'), 15)
	WebUI.verifyElementVisible(findTestObject('Pages/LoginPage/modal_LoginDialog'))
	ReportUtils.addStep('Login Modal Visible', 'PASSED', 'Login modal is displayed')

	// Step 5: Verify username and password fields are present
	LoggerUtils.step(5, 'Verify username and password input fields are present')
	WebUI.verifyElementPresent(findTestObject('Pages/LoginPage/input_Username'), 10)
	WebUI.verifyElementPresent(findTestObject('Pages/LoginPage/input_Password'), 10)
	ReportUtils.addStep('Verify Input Fields', 'PASSED', 'Username and Password fields are present')

	// Step 6: Enter username
	LoggerUtils.step(6, "Enter username: ${username}")
	WebUI.clearText(findTestObject('Pages/LoginPage/input_Username'))
	WebUI.setText(findTestObject('Pages/LoginPage/input_Username'), username)
	ReportUtils.addStep('Enter Username', 'PASSED', "Typed username: ${username}")

	// Step 7: Enter password
	LoggerUtils.step(7, 'Enter password')
	WebUI.clearText(findTestObject('Pages/LoginPage/input_Password'))
	WebUI.setText(findTestObject('Pages/LoginPage/input_Password'), password)
	ReportUtils.addStep('Enter Password', 'PASSED', 'Typed password')

	// Step 8: Click the Log in button
	LoggerUtils.step(8, 'Click the Log in button')
	WebUI.click(findTestObject('Pages/LoginPage/btn_Login'))
	ReportUtils.addStep('Click Login Button', 'PASSED', 'Clicked Log in button')

	// Step 9: Wait for login to complete and verify welcome message
	LoggerUtils.step(9, 'Verify welcome message appears after login')
	WebUI.waitForElementVisible(findTestObject('Pages/HomePage/txt_WelcomeMessage'), 15)
	String welcomeText = WebUI.getText(findTestObject('Pages/HomePage/txt_WelcomeMessage'))

	if (welcomeText.contains('Welcome') && welcomeText.contains(username)) {
		LoggerUtils.info("Login successful - Welcome message: ${welcomeText}")
		ReportUtils.addStep('Verify Welcome Message', 'PASSED', "Welcome text: ${welcomeText}")
	} else {
		KeywordUtil.markFailed("Expected welcome message to contain 'Welcome ${username}', got: ${welcomeText}")
	}

	// Step 10: Verify Log out link is visible (confirms authenticated state)
	LoggerUtils.step(10, 'Verify Log out link is visible')
	WebUI.verifyElementVisible(findTestObject('Pages/HomePage/link_Logout'))
	ReportUtils.addStep('Verify Logout Link', 'PASSED', 'Log out link is visible - user is authenticated')

	// Step 11: Verify Log in link is hidden (should not be visible when logged in)
	LoggerUtils.step(11, 'Verify Log in link is hidden after login')
	WebUI.verifyElementNotVisible(findTestObject('Pages/LoginPage/link_NavLogin'))
	ReportUtils.addStep('Verify Login Hidden', 'PASSED', 'Log in link is hidden after successful login')

	// Step 12: Perform logout
	LoggerUtils.step(12, 'Click Log out to end session')
	WebUI.click(findTestObject('Pages/HomePage/link_Logout'))
	WebUI.waitForPageLoad(15)
	ReportUtils.addStep('Click Logout', 'PASSED', 'Clicked Log out link')

	// Step 13: Verify user is logged out - Log in link visible again
	LoggerUtils.step(13, 'Verify Log in link is visible again after logout')
	WebUI.waitForElementVisible(findTestObject('Pages/LoginPage/link_NavLogin'), 15)
	WebUI.verifyElementVisible(findTestObject('Pages/LoginPage/link_NavLogin'))
	ReportUtils.addStep('Verify Logout Success', 'PASSED', 'Log in link is visible again - user is logged out')

	// Mark test as passed
	LoggerUtils.markPassed('TC_LoginValidation completed successfully')
	ReportUtils.endTest('TC_LoginValidation', 'PASSED')

} catch (Exception e) {
	LoggerUtils.markFailed("TC_LoginValidation failed: ${e.message}")
	ReportUtils.captureFailureScreenshot('TC_LoginValidation')
	ReportUtils.endTest('TC_LoginValidation', 'FAILED')
	KeywordUtil.markFailed("Login validation failed: ${e.message}")
} finally {
	WebUI.closeBrowser()
}
