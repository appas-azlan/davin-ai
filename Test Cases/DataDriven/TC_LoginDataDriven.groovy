import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData

import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.katalon.keywords.LoginKeywords
import com.katalon.keywords.NavigationKeywords
import com.katalon.keywords.ValidationKeywords
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * TC_LoginDataDriven: Data-driven login test using external test data.
 *
 * Test Data Source: Test Data/LoginTestData
 *
 * This test iterates over rows in the test data file, performing
 * login attempts with each set of credentials and verifying the expected result.
 *
 * Columns: username, password, expected_result
 */

LoginKeywords loginKeywords = new LoginKeywords()
NavigationKeywords navigationKeywords = new NavigationKeywords()
ValidationKeywords validationKeywords = new ValidationKeywords()

// Load test data
TestData loginData = findTestData('Test Data/LoginTestData')
int rowCount = loginData.getRowNumbers()

LoggerUtils.info("Data-driven login test: ${rowCount} test data rows found")

for (int row = 1; row <= rowCount; row++) {
	String username = loginData.getValue('username', row)
	String password = loginData.getValue('password', row)
	String expectedResult = loginData.getValue('expected_result', row)

	LoggerUtils.separator("Data Row ${row}")
	LoggerUtils.info("Testing login - User: ${username}, Expected: ${expectedResult}")
	ReportUtils.addStep("Data Row ${row}", 'IN_PROGRESS', "User: ${username}")

	// Navigate to login page
	navigationKeywords.navigateToLoginPage()

	// Attempt login
	try {
		loginKeywords.login(username, password)

		if (expectedResult.equalsIgnoreCase('success')) {
			assert loginKeywords.verifyLoginSuccess() : "Expected successful login for user: ${username}"
			LoggerUtils.info("Row ${row}: Login succeeded as expected")
			ReportUtils.addStep("Data Row ${row}", 'PASSED', "Login succeeded for: ${username}")

			// Logout for the next iteration
			loginKeywords.logout()
		} else {
			LoggerUtils.error("Row ${row}: Login should have failed for user: ${username}")
			ReportUtils.addStep("Data Row ${row}", 'FAILED', "Login should have failed for: ${username}")
		}
	} catch (Exception e) {
		if (expectedResult.equalsIgnoreCase('failure')) {
			assert loginKeywords.verifyLoginFailure() : "Expected error message for user: ${username}"
			LoggerUtils.info("Row ${row}: Login failed as expected for user: ${username}")
			ReportUtils.addStep("Data Row ${row}", 'PASSED', "Login correctly failed for: ${username}")
		} else {
			LoggerUtils.error("Row ${row}: Unexpected login failure for user: ${username}", e)
			ReportUtils.addStep("Data Row ${row}", 'FAILED', "Unexpected failure: ${e.getMessage()}")
			throw e
		}
	}
}

LoggerUtils.markPassed("TC_LoginDataDriven completed: ${rowCount} data rows tested")
