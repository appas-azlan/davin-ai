package com.katalon.utils

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration

/**
 * Manages environment-aware configuration for the test framework.
 * Reads configuration from properties files and execution profiles.
 */
class ConfigManager {

	private static Properties config = new Properties()
	private static boolean initialized = false

	/**
	 * Initialize the configuration manager by loading the config file.
	 */
	@Keyword
	static void initialize() {
		if (!initialized) {
			loadConfig()
			initialized = true
		}
	}

	/**
	 * Load configuration from the default config file.
	 */
	static void loadConfig(String configFileName = 'config.properties') {
		String configPath = RunConfiguration.getProjectDir() + "/Include/config/${configFileName}"
		File configFile = new File(configPath)

		if (configFile.exists()) {
			configFile.withInputStream { config.load(it) }
			LoggerUtils.info("Configuration loaded from: ${configPath}")
		} else {
			LoggerUtils.warn("Config file not found: ${configPath}. Using defaults.")
		}
	}

	/**
	 * Get a configuration value by key, with optional default.
	 */
	@Keyword
	static String getProperty(String key, String defaultValue = null) {
		initialize()
		return config.getProperty(key, defaultValue)
	}

	/**
	 * Get a configuration value as an integer.
	 */
	@Keyword
	static int getIntProperty(String key, int defaultValue = 0) {
		String value = getProperty(key)
		return value ? Integer.parseInt(value) : defaultValue
	}

	/**
	 * Get a configuration value as a boolean.
	 */
	@Keyword
	static boolean getBooleanProperty(String key, boolean defaultValue = false) {
		String value = getProperty(key)
		return value ? Boolean.parseBoolean(value) : defaultValue
	}

	/**
	 * Get the base URL for the application under test.
	 */
	@Keyword
	static String getBaseUrl() {
		String profileUrl = RunConfiguration.getExecutionProperties().get('url')
		return profileUrl ?: getProperty('base.url', 'http://localhost')
	}

	/**
	 * Get the default timeout in seconds.
	 */
	@Keyword
	static int getDefaultTimeout() {
		return getIntProperty('default.timeout', 30)
	}

	/**
	 * Get the implicit wait timeout in seconds.
	 */
	@Keyword
	static int getImplicitWait() {
		return getIntProperty('implicit.wait', 10)
	}

	/**
	 * Get the page load timeout in seconds.
	 */
	@Keyword
	static int getPageLoadTimeout() {
		return getIntProperty('pageload.timeout', 60)
	}

	/**
	 * Check if screenshots on failure are enabled.
	 */
	@Keyword
	static boolean isScreenshotOnFailure() {
		return getBooleanProperty('screenshot.on.failure', true)
	}

	/**
	 * Get the current environment name.
	 */
	@Keyword
	static String getEnvironment() {
		return getProperty('environment', 'staging')
	}

	/**
	 * Get the browser to use for testing.
	 */
	@Keyword
	static String getBrowser() {
		return getProperty('browser', 'chrome')
	}

	/**
	 * Check if headless mode is enabled.
	 */
	@Keyword
	static boolean isHeadless() {
		return getBooleanProperty('headless', false)
	}

	/**
	 * Get a credential value (e.g., test user credentials).
	 * Credentials should be stored in a separate secured config or env vars.
	 */
	@Keyword
	static String getCredential(String key) {
		String envValue = System.getenv(key.toUpperCase().replace('.', '_'))
		return envValue ?: getProperty(key)
	}

	/**
	 * Print all loaded configuration (for debugging).
	 */
	@Keyword
	static void printConfig() {
		initialize()
		LoggerUtils.info("=== Current Configuration ===")
		config.each { key, value ->
			if (key.toString().toLowerCase().contains('password') || key.toString().toLowerCase().contains('secret')) {
				LoggerUtils.info("${key} = ****")
			} else {
				LoggerUtils.info("${key} = ${value}")
			}
		}
		LoggerUtils.info("=============================")
	}
}
