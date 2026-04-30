package com.katalon.listeners

import com.kms.katalon.core.annotation.AfterTestCase
import com.kms.katalon.core.annotation.AfterTestSuite
import com.kms.katalon.core.annotation.BeforeTestCase
import com.kms.katalon.core.annotation.BeforeTestSuite
import com.kms.katalon.core.context.TestCaseContext
import com.kms.katalon.core.context.TestSuiteContext

import com.katalon.utils.BrowserManager
import com.katalon.utils.ConfigManager
import com.katalon.utils.LoggerUtils
import com.katalon.utils.ReportUtils

/**
 * Test listener providing hooks for test lifecycle events.
 * Handles setup, teardown, logging, and reporting.
 */
class TestListener {

	/**
	 * Runs before each test suite. Initializes configuration and logging.
	 */
	@BeforeTestSuite
	def beforeTestSuite(TestSuiteContext testSuiteContext) {
		LoggerUtils.initialize(testSuiteContext.getTestSuiteId())
		ConfigManager.initialize()

		LoggerUtils.info("====================================================")
		LoggerUtils.info("TEST SUITE STARTED: ${testSuiteContext.getTestSuiteId()}")
		LoggerUtils.info("Environment: ${ConfigManager.getEnvironment()}")
		LoggerUtils.info("Browser: ${ConfigManager.getBrowser()}")
		LoggerUtils.info("Base URL: ${ConfigManager.getBaseUrl()}")
		LoggerUtils.info("====================================================")

		ReportUtils.resetSummary()
	}

	/**
	 * Runs before each test case. Opens browser and logs test start.
	 */
	@BeforeTestCase
	def beforeTestCase(TestCaseContext testCaseContext) {
		String testName = testCaseContext.getTestCaseId()
		LoggerUtils.testStart(testName)
		ReportUtils.startTest(testName)

		BrowserManager.openBrowser()
		LoggerUtils.info("Browser opened for test: ${testName}")
	}

	/**
	 * Runs after each test case. Captures screenshots on failure and closes browser.
	 */
	@AfterTestCase
	def afterTestCase(TestCaseContext testCaseContext) {
		String testName = testCaseContext.getTestCaseId()
		String status = testCaseContext.getTestCaseStatus()

		if (status == 'FAILED') {
			LoggerUtils.error("Test FAILED: ${testName}")

			if (ConfigManager.isScreenshotOnFailure()) {
				String screenshotPath = ReportUtils.captureFailureScreenshot(testName)
				LoggerUtils.info("Failure screenshot saved: ${screenshotPath}")
			}

			ReportUtils.endTest(testName, 'FAILED')
		} else if (status == 'ERROR') {
			LoggerUtils.error("Test ERROR: ${testName}")
			ReportUtils.captureFailureScreenshot(testName)
			ReportUtils.endTest(testName, 'FAILED')
		} else {
			LoggerUtils.info("Test PASSED: ${testName}")
			ReportUtils.endTest(testName, 'PASSED')
		}

		try {
			BrowserManager.closeBrowser()
			LoggerUtils.info("Browser closed for test: ${testName}")
		} catch (Exception e) {
			LoggerUtils.warn("Failed to close browser: ${e.getMessage()}")
		}

		LoggerUtils.testEnd(testName, status)
	}

	/**
	 * Runs after each test suite. Generates final report.
	 */
	@AfterTestSuite
	def afterTestSuite(TestSuiteContext testSuiteContext) {
		String suiteId = testSuiteContext.getTestSuiteId()

		Map<String, Integer> summary = ReportUtils.getTestSummary()
		LoggerUtils.info("====================================================")
		LoggerUtils.info("TEST SUITE COMPLETED: ${suiteId}")
		LoggerUtils.info("Total: ${summary.total} | Passed: ${summary.passed} | Failed: ${summary.failed} | Skipped: ${summary.skipped}")
		LoggerUtils.info("====================================================")

		ReportUtils.saveHtmlReport(suiteId)
		LoggerUtils.info("Custom HTML report generated for suite: ${suiteId}")
	}
}
