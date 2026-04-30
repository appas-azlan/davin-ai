package com.katalon.utils

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.logging.KeywordLogger
import com.kms.katalon.core.util.KeywordUtil

import java.text.SimpleDateFormat

/**
 * Centralized logging utility providing structured logging with file and console output.
 */
class LoggerUtils {

	private static final KeywordLogger logger = new KeywordLogger()
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat('yyyy-MM-dd HH:mm:ss.SSS')
	private static File logFile
	private static boolean initialized = false

	/**
	 * Initialize the logger with a log file in the Reports directory.
	 */
	static void initialize(String testName = 'TestExecution') {
		if (!initialized) {
			String logDir = RunConfiguration.getProjectDir() + '/Logs'
			new File(logDir).mkdirs()
			String timestamp = new SimpleDateFormat('yyyyMMdd_HHmmss').format(new Date())
			logFile = new File("${logDir}/${testName}_${timestamp}.log")
			logFile.createNewFile()
			initialized = true
			info("Logger initialized for: ${testName}")
		}
	}

	/**
	 * Log an INFO level message.
	 */
	@Keyword
	static void info(String message) {
		String formattedMsg = formatMessage('INFO', message)
		logger.logInfo(message)
		writeToFile(formattedMsg)
	}

	/**
	 * Log a DEBUG level message.
	 */
	@Keyword
	static void debug(String message) {
		String formattedMsg = formatMessage('DEBUG', message)
		logger.logDebug(message)
		writeToFile(formattedMsg)
	}

	/**
	 * Log a WARNING level message.
	 */
	@Keyword
	static void warn(String message) {
		String formattedMsg = formatMessage('WARN', message)
		logger.logWarning(message)
		writeToFile(formattedMsg)
	}

	/**
	 * Log an ERROR level message.
	 */
	@Keyword
	static void error(String message) {
		String formattedMsg = formatMessage('ERROR', message)
		logger.logError(message)
		writeToFile(formattedMsg)
	}

	/**
	 * Log an ERROR level message with exception details.
	 */
	@Keyword
	static void error(String message, Throwable throwable) {
		String formattedMsg = formatMessage('ERROR', "${message}\n${getStackTrace(throwable)}")
		logger.logError(message)
		writeToFile(formattedMsg)
	}

	/**
	 * Log a test step with step number for traceability.
	 */
	@Keyword
	static void step(int stepNumber, String description) {
		String message = "STEP ${stepNumber}: ${description}"
		info(message)
	}

	/**
	 * Log a test case start marker.
	 */
	@Keyword
	static void testStart(String testName) {
		String separator = '=' * 80
		info(separator)
		info("TEST START: ${testName}")
		info("Timestamp: ${DATE_FORMAT.format(new Date())}")
		info(separator)
	}

	/**
	 * Log a test case end marker with result.
	 */
	@Keyword
	static void testEnd(String testName, String result) {
		String separator = '=' * 80
		info(separator)
		info("TEST END: ${testName} | Result: ${result}")
		info("Timestamp: ${DATE_FORMAT.format(new Date())}")
		info(separator)
	}

	/**
	 * Mark a test as failed with a message and optional exception.
	 */
	@Keyword
	static void markFailed(String message, Throwable throwable = null) {
		if (throwable) {
			error(message, throwable)
		} else {
			error(message)
		}
		KeywordUtil.markFailed(message)
	}

	/**
	 * Mark a test as passed with a message.
	 */
	@Keyword
	static void markPassed(String message) {
		info("PASSED: ${message}")
		KeywordUtil.markPassed(message)
	}

	/**
	 * Log a separator line for readability.
	 */
	@Keyword
	static void separator(String label = '') {
		String line = label ? "--- ${label} ---" : '-' * 60
		info(line)
	}

	// ---------------------------------------------------------------------------
	// Private helpers
	// ---------------------------------------------------------------------------

	private static String formatMessage(String level, String message) {
		String timestamp = DATE_FORMAT.format(new Date())
		String threadName = Thread.currentThread().getName()
		return "[${timestamp}] [${level}] [${threadName}] ${message}"
	}

	private static void writeToFile(String message) {
		if (logFile != null) {
			try {
				logFile.append(message + '\n')
			} catch (Exception ignored) {}
		}
	}

	private static String getStackTrace(Throwable throwable) {
		StringWriter sw = new StringWriter()
		throwable.printStackTrace(new PrintWriter(sw))
		return sw.toString()
	}
}
