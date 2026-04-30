package com.katalon.utils

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import org.openqa.selenium.Dimension
import org.openqa.selenium.WebDriver
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions
import org.openqa.selenium.firefox.FirefoxDriver
import org.openqa.selenium.firefox.FirefoxOptions
import org.openqa.selenium.edge.EdgeDriver
import org.openqa.selenium.edge.EdgeOptions

/**
 * Manages browser lifecycle, configuration, and multi-browser support.
 */
class BrowserManager {

	private static final Map<String, String> BROWSER_DRIVERS = [
		'chrome' : 'webdriver.chrome.driver',
		'firefox': 'webdriver.gecko.driver',
		'edge'   : 'webdriver.edge.driver'
	]

	/**
	 * Open browser and navigate to the base URL from the execution profile.
	 */
	@Keyword
	static def openBrowser(String url = null) {
		String targetUrl = url ?: RunConfiguration.getExecutionProperties().get('url')
		if (targetUrl) {
			WebUI.openBrowser(targetUrl)
			WebUI.maximizeWindow()
			WebUI.waitForPageLoad(30)
		} else {
			WebUI.openBrowser('')
			WebUI.maximizeWindow()
		}
	}

	/**
	 * Close all browser windows and end the WebDriver session.
	 */
	@Keyword
	static def closeBrowser() {
		WebUI.closeBrowser()
	}

	/**
	 * Maximize the current browser window.
	 */
	@Keyword
	static def maximizeWindow() {
		WebUI.maximizeWindow()
	}

	/**
	 * Set the browser window to a specific resolution.
	 */
	@Keyword
	static def setWindowSize(int width, int height) {
		WebDriver driver = DriverFactory.getWebDriver()
		driver.manage().window().setSize(new Dimension(width, height))
	}

	/**
	 * Common responsive breakpoints for testing.
	 */
	@Keyword
	static def setMobileViewport() {
		setWindowSize(375, 812)
	}

	@Keyword
	static def setTabletViewport() {
		setWindowSize(768, 1024)
	}

	@Keyword
	static def setDesktopViewport() {
		maximizeWindow()
	}

	/**
	 * Delete all cookies in the current browser session.
	 */
	@Keyword
	static def deleteAllCookies() {
		WebUI.deleteAllCookies()
	}

	/**
	 * Navigate back in browser history.
	 */
	@Keyword
	static def navigateBack() {
		WebUI.back()
	}

	/**
	 * Navigate forward in browser history.
	 */
	@Keyword
	static def navigateForward() {
		WebUI.forward()
	}

	/**
	 * Get the current browser name from the execution profile.
	 */
	@Keyword
	static String getCurrentBrowserName() {
		return RunConfiguration.getDriverSystemProperties()?.get('browserType') ?: 'Unknown'
	}

	/**
	 * Create Chrome options with common configurations.
	 */
	static ChromeOptions createChromeOptions(boolean headless = false, Map<String, Object> prefs = [:]) {
		ChromeOptions options = new ChromeOptions()

		options.addArguments('--start-maximized')
		options.addArguments('--disable-notifications')
		options.addArguments('--disable-popup-blocking')
		options.addArguments('--disable-infobars')
		options.addArguments('--no-sandbox')
		options.addArguments('--disable-dev-shm-usage')

		if (headless) {
			options.addArguments('--headless=new')
		}

		if (prefs) {
			options.setExperimentalOption('prefs', prefs)
		}

		return options
	}

	/**
	 * Create Firefox options with common configurations.
	 */
	static FirefoxOptions createFirefoxOptions(boolean headless = false) {
		FirefoxOptions options = new FirefoxOptions()

		options.addPreference('dom.webnotifications.enabled', false)
		options.addPreference('dom.push.enabled', false)

		if (headless) {
			options.addArguments('--headless')
		}

		return options
	}

	/**
	 * Open a new tab and switch to it.
	 */
	@Keyword
	static def openNewTab(String url) {
		WebDriver driver = DriverFactory.getWebDriver()
		((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.open('${url}', '_blank');")
		def handles = driver.getWindowHandles().toList()
		driver.switchTo().window(handles.last())
	}

	/**
	 * Close the current tab and switch back to the first tab.
	 */
	@Keyword
	static def closeCurrentTab() {
		WebDriver driver = DriverFactory.getWebDriver()
		driver.close()
		def handles = driver.getWindowHandles().toList()
		if (handles.size() > 0) {
			driver.switchTo().window(handles.first())
		}
	}

	/**
	 * Get the count of currently open windows/tabs.
	 */
	@Keyword
	static int getWindowCount() {
		return DriverFactory.getWebDriver().getWindowHandles().size()
	}
}
