import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.keywords.LoginKeywords
import com.katalon.keywords.NavigationKeywords
import com.katalon.keywords.ValidationKeywords
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * TC_DashboardVerification: Verify dashboard page elements and functionality.
 *
 * Preconditions:
 *   - Application is accessible
 *   - Valid test credentials are configured
 *
 * Steps:
 *   1. Login with valid credentials
 *   2. Navigate to the dashboard page
 *   3. Verify dashboard URL
 *   4. Verify stats card widgets are visible
 *   5. Verify data table is present
 *   6. Verify filter dropdown is functional
 *   7. Verify export button is present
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
assert loginKeywords.verifyLoginSuccess() : 'Login failed'

// Step 2: Navigate to dashboard
LoggerUtils.step(2, 'Navigate to the dashboard page')
navigationKeywords.navigateToDashboard()

// Step 3: Verify dashboard URL
LoggerUtils.step(3, 'Verify dashboard URL')
assert validationKeywords.verifyUrlContainsPath('/dashboard') : 'Dashboard URL not correct'

// Step 4: Verify stats card widgets
LoggerUtils.step(4, 'Verify stats card widgets are visible')
assert validationKeywords.isElementVisible(findTestObject('Object Repository/Pages/DashboardPage/widget_StatsCard')) : 'Stats card not visible'
ReportUtils.addStep('Dashboard Widgets', 'PASSED', 'Stats cards are visible')

// Step 5: Verify data table
LoggerUtils.step(5, 'Verify data table is present')
assert validationKeywords.isElementPresent(findTestObject('Object Repository/Pages/DashboardPage/tbl_DataTable')) : 'Data table not found'
ReportUtils.addStep('Data Table', 'PASSED', 'Data table is present')

// Step 6: Verify filter dropdown
LoggerUtils.step(6, 'Verify filter dropdown is present')
assert validationKeywords.isElementPresent(findTestObject('Object Repository/Pages/DashboardPage/dropdown_Filter')) : 'Filter dropdown not found'
ReportUtils.addStep('Filter Dropdown', 'PASSED', 'Filter dropdown is present')

// Step 7: Verify export button
LoggerUtils.step(7, 'Verify export button is present and clickable')
assert validationKeywords.isElementClickable(findTestObject('Object Repository/Pages/DashboardPage/btn_ExportData')) : 'Export button not clickable'
ReportUtils.addStep('Export Button', 'PASSED', 'Export button is present and clickable')

LoggerUtils.markPassed('TC_DashboardVerification completed successfully')
