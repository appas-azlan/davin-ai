package com.katalon.utils

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.annotation.Keyword

import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedCondition
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.FluentWait
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration
import java.util.function.Function

/**
 * Utility class providing advanced wait mechanisms beyond Katalon's built-in waits.
 */
class WaitUtils {

	private static final int DEFAULT_TIMEOUT = 30
	private static final int DEFAULT_POLLING = 500

	/**
	 * Fluent wait with configurable polling interval.
	 */
	@Keyword
	static WebElement fluentWaitForElement(By locator, int timeoutSeconds = DEFAULT_TIMEOUT, int pollingMillis = DEFAULT_POLLING) {
		WebDriver driver = DriverFactory.getWebDriver()
		FluentWait<WebDriver> wait = new FluentWait<>(driver)
			.withTimeout(Duration.ofSeconds(timeoutSeconds))
			.pollingEvery(Duration.ofMillis(pollingMillis))
			.ignoring(org.openqa.selenium.NoSuchElementException.class)
			.ignoring(org.openqa.selenium.StaleElementReferenceException.class)

		return wait.until(ExpectedConditions.visibilityOfElementLocated(locator))
	}

	/**
	 * Wait until an element's text matches the expected value.
	 */
	@Keyword
	static boolean waitForElementTextToBe(TestObject testObject, String expectedText, int timeout = DEFAULT_TIMEOUT) {
		int elapsed = 0
		while (elapsed < timeout * 1000) {
			try {
				String actualText = WebUI.getText(testObject)
				if (actualText != null && actualText.trim() == expectedText.trim()) {
					return true
				}
			} catch (Exception ignored) {}
			Thread.sleep(DEFAULT_POLLING)
			elapsed += DEFAULT_POLLING
		}
		return false
	}

	/**
	 * Wait until an element's attribute matches the expected value.
	 */
	@Keyword
	static boolean waitForAttributeValue(TestObject testObject, String attribute, String expectedValue, int timeout = DEFAULT_TIMEOUT) {
		int elapsed = 0
		while (elapsed < timeout * 1000) {
			try {
				String actualValue = WebUI.getAttribute(testObject, attribute)
				if (actualValue != null && actualValue == expectedValue) {
					return true
				}
			} catch (Exception ignored) {}
			Thread.sleep(DEFAULT_POLLING)
			elapsed += DEFAULT_POLLING
		}
		return false
	}

	/**
	 * Wait until no AJAX requests are pending (jQuery).
	 */
	@Keyword
	static boolean waitForAjaxComplete(int timeout = DEFAULT_TIMEOUT) {
		WebDriver driver = DriverFactory.getWebDriver()
		JavascriptExecutor js = (JavascriptExecutor) driver
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

		try {
			return wait.until({ WebDriver d ->
				try {
					return js.executeScript("return typeof jQuery !== 'undefined' ? jQuery.active == 0 : true")
				} catch (Exception e) {
					return true
				}
			})
		} catch (Exception e) {
			return false
		}
	}

	/**
	 * Wait until Angular has finished rendering (Angular apps).
	 */
	@Keyword
	static boolean waitForAngularLoad(int timeout = DEFAULT_TIMEOUT) {
		WebDriver driver = DriverFactory.getWebDriver()
		JavascriptExecutor js = (JavascriptExecutor) driver
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

		try {
			return wait.until({ WebDriver d ->
				try {
					return js.executeScript(
						"return typeof angular !== 'undefined' ? angular.element(document).injector().get('\$http').pendingRequests.length === 0 : true")
				} catch (Exception e) {
					return true
				}
			})
		} catch (Exception e) {
			return false
		}
	}

	/**
	 * Wait until document.readyState is 'complete'.
	 */
	@Keyword
	static boolean waitForPageFullyLoaded(int timeout = DEFAULT_TIMEOUT) {
		WebDriver driver = DriverFactory.getWebDriver()
		JavascriptExecutor js = (JavascriptExecutor) driver
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

		return wait.until({ WebDriver d ->
			return js.executeScript("return document.readyState") == "complete"
		})
	}

	/**
	 * Wait for a specific number of elements to be present.
	 */
	@Keyword
	static boolean waitForElementCount(By locator, int expectedCount, int timeout = DEFAULT_TIMEOUT) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

		return wait.until(ExpectedConditions.numberOfElementsToBe(locator, expectedCount)) != null
	}

	/**
	 * Wait until a URL contains a specific substring.
	 */
	@Keyword
	static boolean waitForUrlContains(String urlFragment, int timeout = DEFAULT_TIMEOUT) {
		WebDriver driver = DriverFactory.getWebDriver()
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

		return wait.until(ExpectedConditions.urlContains(urlFragment))
	}

	/**
	 * Wait for an element to become stale (removed from DOM).
	 */
	@Keyword
	static boolean waitForElementStale(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		try {
			WebElement element = WebUI.findWebElement(testObject, 5)
			WebDriver driver = DriverFactory.getWebDriver()
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))
			return wait.until(ExpectedConditions.stalenessOf(element))
		} catch (Exception e) {
			return true
		}
	}

	/**
	 * Custom wait with a user-defined condition.
	 */
	@Keyword
	static boolean waitForCondition(Closure<Boolean> condition, int timeout = DEFAULT_TIMEOUT, int pollingMillis = DEFAULT_POLLING) {
		int elapsed = 0
		while (elapsed < timeout * 1000) {
			try {
				if (condition.call()) {
					return true
				}
			} catch (Exception ignored) {}
			Thread.sleep(pollingMillis)
			elapsed += pollingMillis
		}
		return false
	}
}
