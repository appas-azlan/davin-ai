import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils
import com.katalon.utils.WaitUtils

/**
 * TC_DemoblazeLogin: Validate login functionality on https://www.demoblaze.com
 *
 * XPath Reference (captured from live site):
 *   - Nav Login Link:      //a[@id='login2']
 *   - Login Modal:         //div[@id='logInModal']
 *   - Username Input:      //input[@id='loginusername']
 *   - Password Input:      //input[@id='loginpassword']
 *   - Log In Button:       //div[@id='logInModal']//button[contains(@onclick,'logIn()')]
 *   - Close Button:        //div[@id='logInModal']//button[contains(text(),'Close')]
 *   - Welcome Message:     //a[@id='nameofuser']
 *   - Logout Link:         //a[@id='logout2']
 *
 * Flow:
 *   1. Open demoblaze.com
 *   2. Click "Log in" in the navbar to open the login modal
 *   3. Wait for the modal to be visible
 *   4. Enter username and password
 *   5. Click the "Log in" button inside the modal
 *   6. Verify "Welcome <username>" appears in the navbar
 *   7. Verify the "Log out" link is visible
 *   8. Perform logout and verify user is logged out
 */

// ---- Configuration ----
String baseUrl = 'https://www.demoblaze.com'
String username = ConfigManager.getCredential('test.username') ?: 'devin_test_user'
String password = ConfigManager.getCredential('test.password') ?: 'Test@12345'

// ---- Step 1: Open the application ----
LoggerUtils.step(1, 'Navigate to demoblaze.com')
WebUI.openBrowser(baseUrl)
WebUI.maximizeWindow()
WebUI.waitForPageLoad(30)
ReportUtils.addStep('Open Browser', 'PASSED', "Navigated to ${baseUrl}")

// ---- Step 2: Click "Log in" in the navbar ----
LoggerUtils.step(2, 'Click the Log in link in navbar')
WebUI.waitForElementClickable(findTestObject('Object Repository/Pages/LoginPage/link_NavLogin'), 15)
WebUI.click(findTestObject('Object Repository/Pages/LoginPage/link_NavLogin'))
ReportUtils.addStep('Click Nav Login', 'PASSED', 'Clicked Log in link')

// ---- Step 3: Wait for login modal to appear ----
LoggerUtils.step(3, 'Wait for login modal to be visible')
WebUI.waitForElementVisible(findTestObject('Object Repository/Pages/LoginPage/modal_LoginDialog'), 15)
WebUI.waitForElementVisible(findTestObject('Object Repository/Pages/LoginPage/input_Username'), 10)
ReportUtils.addStep('Login Modal Visible', 'PASSED', 'Login modal is displayed')

// ---- Step 4: Enter credentials ----
LoggerUtils.step(4, "Enter username: ${username}")
WebUI.clearText(findTestObject('Object Repository/Pages/LoginPage/input_Username'))
WebUI.setText(findTestObject('Object Repository/Pages/LoginPage/input_Username'), username)

LoggerUtils.step(5, 'Enter password')
WebUI.clearText(findTestObject('Object Repository/Pages/LoginPage/input_Password'))
WebUI.setText(findTestObject('Object Repository/Pages/LoginPage/input_Password'), password)
ReportUtils.addStep('Enter Credentials', 'PASSED', "Entered username: ${username}")

// ---- Step 5: Click the "Log in" button ----
LoggerUtils.step(6, 'Click the Log in button')
WebUI.click(findTestObject('Object Repository/Pages/LoginPage/btn_Login'))
ReportUtils.addStep('Click Login Button', 'PASSED', 'Clicked Log in button')

// ---- Step 6: Verify successful login ----
LoggerUtils.step(7, 'Verify welcome message appears')
WebUI.waitForElementVisible(findTestObject('Object Repository/Pages/HomePage/txt_WelcomeMessage'), 15)
String welcomeText = WebUI.getText(findTestObject('Object Repository/Pages/HomePage/txt_WelcomeMessage'))
assert welcomeText.contains('Welcome') : "Expected 'Welcome' text, got: ${welcomeText}"
LoggerUtils.info("Welcome message verified: ${welcomeText}")
ReportUtils.addStep('Verify Welcome', 'PASSED', "Welcome text: ${welcomeText}")

// ---- Step 7: Verify logout link is visible ----
LoggerUtils.step(8, 'Verify Logout link is visible')
WebUI.verifyElementVisible(findTestObject('Object Repository/Pages/HomePage/link_Logout'))
ReportUtils.addStep('Verify Logout Link', 'PASSED', 'Logout link is visible')

// ---- Step 8: Perform logout ----
LoggerUtils.step(9, 'Click Logout')
WebUI.click(findTestObject('Object Repository/Pages/HomePage/link_Logout'))
WebUI.waitForPageLoad(15)

// ---- Step 9: Verify user is logged out ----
LoggerUtils.step(10, 'Verify user is logged out - Log in link visible again')
WebUI.waitForElementVisible(findTestObject('Object Repository/Pages/LoginPage/link_NavLogin'), 15)
ReportUtils.addStep('Verify Logout', 'PASSED', 'Log in link visible after logout')

LoggerUtils.markPassed('TC_DemoblazeLogin: Login and Logout validated successfully')
WebUI.closeBrowser()
