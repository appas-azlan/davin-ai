package com.katalon.utils

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import java.text.SimpleDateFormat

/**
 * Custom reporting utility that enhances Katalon's built-in reports
 * with screenshots, step tracking, and execution metrics.
 */
class ReportUtils {

	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat('yyyy-MM-dd HH:mm:ss')
	private static List<Map<String, Object>> testSteps = Collections.synchronizedList([])
	private static long testStartTime
	private static Map<String, Integer> testSummary = Collections.synchronizedMap([
		'passed' : 0,
		'failed' : 0,
		'skipped': 0,
		'total'  : 0
	])

	/**
	 * Start tracking a test execution.
	 */
	@Keyword
	static void startTest(String testName) {
		testStartTime = System.currentTimeMillis()
		testSteps.clear()
		LoggerUtils.testStart(testName)
		addStep('Test Initialization', 'PASSED', "Started test: ${testName}")
	}

	/**
	 * End test tracking and generate a summary.
	 */
	@Keyword
	static void endTest(String testName, String status) {
		long duration = System.currentTimeMillis() - testStartTime
		addStep('Test Completion', status.toUpperCase(), "Duration: ${formatDuration(duration)}")
		LoggerUtils.testEnd(testName, status)

		testSummary['total']++
		switch (status.toUpperCase()) {
			case 'PASSED':
				testSummary['passed']++
				break
			case 'FAILED':
				testSummary['failed']++
				break
			default:
				testSummary['skipped']++
				break
		}
	}

	/**
	 * Add a step record to the test report.
	 */
	@Keyword
	static void addStep(String stepName, String status, String details = '') {
		testSteps.add([
			'timestamp': DATE_FORMAT.format(new Date()),
			'step'     : stepName,
			'status'   : status,
			'details'  : details
		])
		LoggerUtils.info("[${status}] ${stepName}: ${details}")
	}

	/**
	 * Capture a screenshot and attach it to the report.
	 */
	@Keyword
	static String captureScreenshot(String screenshotName = null) {
		String reportDir = RunConfiguration.getReportFolder()
		String screenshotDir = "${reportDir}/screenshots"
		new File(screenshotDir).mkdirs()

		String name = screenshotName ?: "screenshot_${System.currentTimeMillis()}"
		String path = "${screenshotDir}/${name}.png"

		try {
			WebUI.takeScreenshot(path)
			LoggerUtils.info("Screenshot captured: ${path}")
			return path
		} catch (Exception e) {
			LoggerUtils.error("Failed to capture screenshot: ${e.getMessage()}")
			return null
		}
	}

	/**
	 * Capture a screenshot on test failure.
	 */
	@Keyword
	static String captureFailureScreenshot(String testName) {
		String safeName = testName.replaceAll('[^a-zA-Z0-9_-]', '_')
		return captureScreenshot("FAILURE_${safeName}_${System.currentTimeMillis()}")
	}

	/**
	 * Get the current test execution summary.
	 */
	@Keyword
	static Map<String, Integer> getTestSummary() {
		return new HashMap<>(testSummary)
	}

	/**
	 * Get the list of recorded test steps.
	 */
	@Keyword
	static List<Map<String, Object>> getTestSteps() {
		return new ArrayList<>(testSteps)
	}

	/**
	 * Generate an HTML report fragment for the current test.
	 */
	@Keyword
	static String generateHtmlReport(String testName) {
		StringBuilder html = new StringBuilder()
		html.append("<div class='test-report'>")
		html.append("<h2>Test Report: ${testName}</h2>")
		html.append("<p>Executed at: ${DATE_FORMAT.format(new Date())}</p>")
		html.append("<table border='1' cellpadding='5' cellspacing='0'>")
		html.append("<tr><th>Timestamp</th><th>Step</th><th>Status</th><th>Details</th></tr>")

		testSteps.each { step ->
			String statusColor = step.status == 'PASSED' ? 'green' : (step.status == 'FAILED' ? 'red' : 'orange')
			html.append("<tr>")
			html.append("<td>${step.timestamp}</td>")
			html.append("<td>${step.step}</td>")
			html.append("<td style='color:${statusColor};font-weight:bold;'>${step.status}</td>")
			html.append("<td>${step.details}</td>")
			html.append("</tr>")
		}

		html.append("</table>")
		html.append("<br/><p><strong>Summary:</strong> ")
		html.append("Passed: ${testSummary.passed} | Failed: ${testSummary.failed} | Skipped: ${testSummary.skipped} | Total: ${testSummary.total}")
		html.append("</p></div>")

		return html.toString()
	}

	/**
	 * Write the HTML report to a file.
	 */
	@Keyword
	static void saveHtmlReport(String testName) {
		String reportDir = RunConfiguration.getProjectDir() + '/Reports'
		new File(reportDir).mkdirs()
		String timestamp = new SimpleDateFormat('yyyyMMdd_HHmmss').format(new Date())
		String filePath = "${reportDir}/CustomReport_${testName}_${timestamp}.html"

		String htmlContent = """
		<!DOCTYPE html>
		<html>
		<head>
			<title>Test Report - ${testName}</title>
			<style>
				body { font-family: Arial, sans-serif; margin: 20px; }
				table { border-collapse: collapse; width: 100%; }
				th { background-color: #4CAF50; color: white; }
				td, th { padding: 8px; text-align: left; }
				tr:nth-child(even) { background-color: #f2f2f2; }
			</style>
		</head>
		<body>
			${generateHtmlReport(testName)}
		</body>
		</html>
		"""

		new File(filePath).text = htmlContent
		LoggerUtils.info("HTML report saved: ${filePath}")
	}

	/**
	 * Reset the summary counters (useful between test suites).
	 */
	@Keyword
	static void resetSummary() {
		testSummary.passed = 0
		testSummary.failed = 0
		testSummary.skipped = 0
		testSummary.total = 0
		testSteps.clear()
	}

	// ---------------------------------------------------------------------------
	// Private helpers
	// ---------------------------------------------------------------------------

	private static String formatDuration(long millis) {
		long seconds = millis / 1000
		long minutes = seconds / 60
		seconds = seconds % 60
		return "${minutes}m ${seconds}s"
	}
}
