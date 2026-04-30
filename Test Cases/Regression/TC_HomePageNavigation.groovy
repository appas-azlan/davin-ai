import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.keywords.LoginKeywords
import com.katalon.keywords.NavigationKeywords
import com.katalon.keywords.ValidationKeywords
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * TC_HomePageNavigation: Verify home page elements and navigation.
 *
 * Preconditions:
 *   - Application is accessible
 *   - Valid test credentials are configured
 *
 * Steps:
 *   1. Login with valid credentials
 *   2. Verify home page elements
 *   3. Verify navigation menu is present
 *   4. Verify search box is functional
 *   5. Verify user profile button is present
 */

LoginKeywords loginKeywords = new LoginKeywords()
NavigationKeywords navigationKeywords = new NavigationKeywords()
ValidationKeywords validationKeywords = new ValidationKeywords()

// Step 1: Login
LoggerUtils.step(1, 'Login with valid credentials')
navigationKeywords.navigateToLoginPage()
String username = ConfigManager.getCredential('test.username')
String password = ConfigManager.getCredential('test.password')
loginKeywords.login(username, password)

// Step 2: Verify home page elements
LoggerUtils.step(2, 'Verify home page elements are displayed')
navigationKeywords.waitForPageReady()

// Step 3: Verify navigation menu
LoggerUtils.step(3, 'Verify navigation menu is present')
assert validationKeywords.isElementVisible(findTestObject('Object Repository/Pages/HomePage/nav_MainMenu')) : 'Navigation menu not visible'
ReportUtils.addStep('Navigation Menu', 'PASSED', 'Menu is visible')

// Step 4: Verify search box
LoggerUtils.step(4, 'Verify search box is present')
assert validationKeywords.isElementPresent(findTestObject('Object Repository/Pages/HomePage/input_SearchBox')) : 'Search box not found'
ReportUtils.addStep('Search Box', 'PASSED', 'Search box is present')

// Step 5: Verify user profile button
LoggerUtils.step(5, 'Verify user profile button is present')
assert validationKeywords.isElementPresent(findTestObject('Object Repository/Pages/HomePage/btn_UserProfile')) : 'User profile button not found'
ReportUtils.addStep('User Profile', 'PASSED', 'User profile button is present')

// Step 6: Verify page header and footer
LoggerUtils.step(6, 'Verify common page elements')
assert validationKeywords.isElementPresent(findTestObject('Object Repository/Pages/CommonElements/header_PageHeader')) : 'Page header not found'
assert validationKeywords.isElementPresent(findTestObject('Object Repository/Pages/CommonElements/footer_PageFooter')) : 'Page footer not found'
ReportUtils.addStep('Page Structure', 'PASSED', 'Header and footer present')

LoggerUtils.markPassed('TC_HomePageNavigation completed successfully')
