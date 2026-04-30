package com.katalon.utils

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testdata.TestDataFactory

import groovy.json.JsonSlurper

/**
 * Utility class for loading and managing test data from various sources
 * (CSV, Excel, JSON, and Katalon's built-in Test Data).
 */
class DataUtils {

	/**
	 * Load test data from a Katalon Test Data definition.
	 */
	@Keyword
	static TestData loadTestData(String testDataPath) {
		try {
			return TestDataFactory.findTestData(testDataPath)
		} catch (Exception e) {
			LoggerUtils.error("Failed to load test data: ${testDataPath}", e)
			throw e
		}
	}

	/**
	 * Get a specific cell value from Katalon Test Data.
	 */
	@Keyword
	static String getCellValue(String testDataPath, int rowIndex, String columnName) {
		TestData testData = loadTestData(testDataPath)
		return testData.getValue(columnName, rowIndex)
	}

	/**
	 * Get a specific cell value by column index from Katalon Test Data.
	 */
	@Keyword
	static String getCellValueByIndex(String testDataPath, int rowIndex, int columnIndex) {
		TestData testData = loadTestData(testDataPath)
		return testData.getValue(columnIndex, rowIndex)
	}

	/**
	 * Get the row count of a Katalon Test Data.
	 */
	@Keyword
	static int getRowCount(String testDataPath) {
		TestData testData = loadTestData(testDataPath)
		return testData.getRowNumbers()
	}

	/**
	 * Get all values from a specific column.
	 */
	@Keyword
	static List<String> getColumnValues(String testDataPath, String columnName) {
		TestData testData = loadTestData(testDataPath)
		List<String> values = []
		int rowCount = testData.getRowNumbers()

		for (int i = 1; i <= rowCount; i++) {
			values.add(testData.getValue(columnName, i))
		}
		return values
	}

	/**
	 * Load a JSON file and parse it.
	 */
	@Keyword
	static Object loadJsonFile(String filePath) {
		String projectDir = RunConfiguration.getProjectDir()
		String fullPath = filePath.startsWith('/') ? filePath : "${projectDir}/${filePath}"

		try {
			File file = new File(fullPath)
			JsonSlurper slurper = new JsonSlurper()
			return slurper.parse(file)
		} catch (Exception e) {
			LoggerUtils.error("Failed to load JSON file: ${fullPath}", e)
			throw e
		}
	}

	/**
	 * Load a CSV file and return rows as a list of maps.
	 */
	@Keyword
	static List<Map<String, String>> loadCsvFile(String filePath, String delimiter = ',') {
		String projectDir = RunConfiguration.getProjectDir()
		String fullPath = filePath.startsWith('/') ? filePath : "${projectDir}/${filePath}"
		List<Map<String, String>> rows = []

		try {
			File file = new File(fullPath)
			List<String> lines = file.readLines()

			if (lines.size() < 2) {
				LoggerUtils.warn("CSV file has no data rows: ${fullPath}")
				return rows
			}

			String[] headers = lines[0].split(delimiter)

			for (int i = 1; i < lines.size(); i++) {
				String[] values = lines[i].split(delimiter)
				Map<String, String> row = [:]
				for (int j = 0; j < headers.length && j < values.length; j++) {
					row[headers[j].trim()] = values[j].trim()
				}
				rows.add(row)
			}

			LoggerUtils.info("Loaded ${rows.size()} rows from CSV: ${fullPath}")
			return rows
		} catch (Exception e) {
			LoggerUtils.error("Failed to load CSV file: ${fullPath}", e)
			throw e
		}
	}

	/**
	 * Load a properties file and return as a map.
	 */
	@Keyword
	static Map<String, String> loadProperties(String filePath) {
		String projectDir = RunConfiguration.getProjectDir()
		String fullPath = filePath.startsWith('/') ? filePath : "${projectDir}/${filePath}"

		try {
			Properties props = new Properties()
			new File(fullPath).withInputStream { props.load(it) }
			return props.collectEntries { k, v -> [k.toString(), v.toString()] }
		} catch (Exception e) {
			LoggerUtils.error("Failed to load properties file: ${fullPath}", e)
			throw e
		}
	}

	/**
	 * Generate a random string for test data.
	 */
	@Keyword
	static String generateRandomString(int length = 10) {
		String chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
		Random random = new Random()
		return (1..length).collect { chars[random.nextInt(chars.length())] }.join()
	}

	/**
	 * Generate a random email address for test data.
	 */
	@Keyword
	static String generateRandomEmail(String domain = 'test.com') {
		return "user_${generateRandomString(8)}@${domain}"
	}

	/**
	 * Generate a unique timestamp-based identifier.
	 */
	@Keyword
	static String generateUniqueId(String prefix = 'TEST') {
		return "${prefix}_${System.currentTimeMillis()}"
	}
}
