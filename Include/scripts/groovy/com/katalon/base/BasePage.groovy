package com.katalon.base

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.TestObjectFactory.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory

import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.interactions.Actions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.Select
import org.openqa.selenium.support.ui.WebDriverWait

import java.time.Duration

/**
 * BasePage provides reusable methods for interacting with web elements.
 * All page classes should extend this class to inherit common functionality.
 */
class BasePage {

	private static final int DEFAULT_TIMEOUT = 30
	private static final int SHORT_TIMEOUT = 10
	private static final int LONG_TIMEOUT = 60
	private static final int POLLING_INTERVAL = 500

	// ---------------------------------------------------------------------------
	// Driver helpers
	// ---------------------------------------------------------------------------

	protected WebDriver getDriver() {
		return DriverFactory.getWebDriver()
	}

	protected JavascriptExecutor getJsExecutor() {
		return (JavascriptExecutor) getDriver()
	}

	protected WebDriverWait getWait(int timeoutSeconds = DEFAULT_TIMEOUT) {
		return new WebDriverWait(getDriver(), Duration.ofSeconds(timeoutSeconds))
	}

	// ---------------------------------------------------------------------------
	// Navigation
	// ---------------------------------------------------------------------------

	@Keyword
	def navigateToUrl(String url) {
		WebUI.navigateToUrl(url)
		WebUI.waitForPageLoad(DEFAULT_TIMEOUT)
	}

	@Keyword
	def refreshPage() {
		getDriver().navigate().refresh()
		WebUI.waitForPageLoad(DEFAULT_TIMEOUT)
	}

	@Keyword
	String getCurrentUrl() {
		return getDriver().getCurrentUrl()
	}

	@Keyword
	String getPageTitle() {
		return getDriver().getTitle()
	}

	// ---------------------------------------------------------------------------
	// Click actions
	// ---------------------------------------------------------------------------

	@Keyword
	def click(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementClickable(testObject, timeout)
		WebUI.click(testObject)
	}

	@Keyword
	def doubleClick(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementClickable(testObject, timeout)
		WebUI.doubleClick(testObject)
	}

	@Keyword
	def rightClick(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementClickable(testObject, timeout)
		WebUI.rightClick(testObject)
	}

	@Keyword
	def clickByJs(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
		WebElement element = WebUI.findWebElement(testObject, timeout)
		getJsExecutor().executeScript("arguments[0].click();", element)
	}

	@Keyword
	def clickWithRetry(TestObject testObject, int maxRetries = 3, int timeout = DEFAULT_TIMEOUT) {
		int attempts = 0
		while (attempts < maxRetries) {
			try {
				WebUI.waitForElementClickable(testObject, timeout)
				WebUI.click(testObject)
				return
			} catch (Exception e) {
				attempts++
				if (attempts >= maxRetries) {
					throw e
				}
				Thread.sleep(POLLING_INTERVAL)
			}
		}
	}

	// ---------------------------------------------------------------------------
	// Text input
	// ---------------------------------------------------------------------------

	@Keyword
	def setText(TestObject testObject, String text, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.setText(testObject, text)
	}

	@Keyword
	def clearAndType(TestObject testObject, String text, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.clearText(testObject)
		WebUI.setText(testObject, text)
	}

	@Keyword
	def setEncryptedText(TestObject testObject, String encryptedText, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.setEncryptedText(testObject, encryptedText)
	}

	@Keyword
	def typeByJs(TestObject testObject, String text, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
		WebElement element = WebUI.findWebElement(testObject, timeout)
		getJsExecutor().executeScript("arguments[0].value = arguments[1];", element, text)
	}

	@Keyword
	def pressKey(TestObject testObject, Keys key, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.sendKeys(testObject, key)
	}

	// ---------------------------------------------------------------------------
	// Dropdown / Select
	// ---------------------------------------------------------------------------

	@Keyword
	def selectByVisibleText(TestObject testObject, String text, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.selectOptionByValue(testObject, text, false)
	}

	@Keyword
	def selectByIndex(TestObject testObject, int index, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.selectOptionByIndex(testObject, index)
	}

	@Keyword
	def selectByValue(TestObject testObject, String value, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.selectOptionByValue(testObject, value, true)
	}

	// ---------------------------------------------------------------------------
	// Checkbox & Radio
	// ---------------------------------------------------------------------------

	@Keyword
	def checkCheckbox(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		if (!WebUI.verifyElementChecked(testObject, timeout, FailureHandling.OPTIONAL)) {
			WebUI.check(testObject)
		}
	}

	@Keyword
	def uncheckCheckbox(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		if (WebUI.verifyElementChecked(testObject, timeout, FailureHandling.OPTIONAL)) {
			WebUI.uncheck(testObject)
		}
	}

	// ---------------------------------------------------------------------------
	// Element state verification
	// ---------------------------------------------------------------------------

	@Keyword
	boolean isElementVisible(TestObject testObject, int timeout = SHORT_TIMEOUT) {
		return WebUI.verifyElementVisible(testObject, FailureHandling.OPTIONAL)
	}

	@Keyword
	boolean isElementPresent(TestObject testObject, int timeout = SHORT_TIMEOUT) {
		return WebUI.verifyElementPresent(testObject, timeout, FailureHandling.OPTIONAL)
	}

	@Keyword
	boolean isElementClickable(TestObject testObject, int timeout = SHORT_TIMEOUT) {
		return WebUI.verifyElementClickable(testObject, FailureHandling.OPTIONAL)
	}

	@Keyword
	boolean isElementNotPresent(TestObject testObject, int timeout = SHORT_TIMEOUT) {
		return WebUI.verifyElementNotPresent(testObject, timeout, FailureHandling.OPTIONAL)
	}

	@Keyword
	boolean isElementChecked(TestObject testObject, int timeout = SHORT_TIMEOUT) {
		return WebUI.verifyElementChecked(testObject, timeout, FailureHandling.OPTIONAL)
	}

	// ---------------------------------------------------------------------------
	// Get element properties
	// ---------------------------------------------------------------------------

	@Keyword
	String getElementText(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		return WebUI.getText(testObject)
	}

	@Keyword
	String getElementAttribute(TestObject testObject, String attributeName, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
		return WebUI.getAttribute(testObject, attributeName)
	}

	@Keyword
	String getElementCssValue(TestObject testObject, String cssProperty, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
		return WebUI.getCSSValue(testObject, cssProperty)
	}

	@Keyword
	int getElementCount(TestObject testObject) {
		try {
			WebElement element = WebUI.findWebElement(testObject, SHORT_TIMEOUT)
			return element != null ? 1 : 0
		} catch (Exception e) {
			return 0
		}
	}

	// ---------------------------------------------------------------------------
	// Wait utilities
	// ---------------------------------------------------------------------------

	@Keyword
	def waitForElementVisible(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
	}

	@Keyword
	def waitForElementNotVisible(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementNotVisible(testObject, timeout)
	}

	@Keyword
	def waitForElementPresent(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
	}

	@Keyword
	def waitForElementClickable(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementClickable(testObject, timeout)
	}

	@Keyword
	def waitForPageLoad(int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForPageLoad(timeout)
	}

	@Keyword
	def waitForAjaxComplete(int timeout = DEFAULT_TIMEOUT) {
		getWait(timeout).until({ WebDriver d ->
			getJsExecutor().executeScript("return jQuery.active == 0")
		})
	}

	@Keyword
	def waitForDocumentReady(int timeout = DEFAULT_TIMEOUT) {
		getWait(timeout).until({ WebDriver d ->
			getJsExecutor().executeScript("return document.readyState") == "complete"
		})
	}

	// ---------------------------------------------------------------------------
	// Mouse actions
	// ---------------------------------------------------------------------------

	@Keyword
	def hoverOverElement(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		WebUI.mouseOver(testObject)
	}

	@Keyword
	def dragAndDrop(TestObject source, TestObject target, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(source, timeout)
		WebUI.waitForElementVisible(target, timeout)
		WebUI.dragAndDropToObject(source, target)
	}

	// ---------------------------------------------------------------------------
	// Scrolling
	// ---------------------------------------------------------------------------

	@Keyword
	def scrollToElement(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
		WebUI.scrollToElement(testObject, timeout)
	}

	@Keyword
	def scrollToTop() {
		getJsExecutor().executeScript("window.scrollTo(0, 0);")
	}

	@Keyword
	def scrollToBottom() {
		getJsExecutor().executeScript("window.scrollTo(0, document.body.scrollHeight);")
	}

	@Keyword
	def scrollByPixels(int x, int y) {
		getJsExecutor().executeScript("window.scrollBy(${x}, ${y});")
	}

	// ---------------------------------------------------------------------------
	// iframe handling
	// ---------------------------------------------------------------------------

	@Keyword
	def switchToIframe(TestObject iframeObject, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(iframeObject, timeout)
		WebUI.switchToFrame(iframeObject, timeout)
	}

	@Keyword
	def switchToDefaultContent() {
		WebUI.switchToDefaultContent()
	}

	// ---------------------------------------------------------------------------
	// Window / Tab handling
	// ---------------------------------------------------------------------------

	@Keyword
	def switchToWindow(String windowTitle, int timeout = DEFAULT_TIMEOUT) {
		WebUI.switchToWindowTitle(windowTitle)
	}

	@Keyword
	def switchToWindowByIndex(int index) {
		WebUI.switchToWindowIndex(index)
	}

	@Keyword
	def closeCurrentWindow() {
		getDriver().close()
	}

	@Keyword
	String getWindowHandle() {
		return getDriver().getWindowHandle()
	}

	@Keyword
	Set<String> getAllWindowHandles() {
		return getDriver().getWindowHandles()
	}

	// ---------------------------------------------------------------------------
	// Alert handling
	// ---------------------------------------------------------------------------

	@Keyword
	def acceptAlert(int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForAlert(timeout)
		WebUI.acceptAlert()
	}

	@Keyword
	def dismissAlert(int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForAlert(timeout)
		WebUI.dismissAlert()
	}

	@Keyword
	String getAlertText(int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForAlert(timeout)
		return WebUI.getAlertText()
	}

	@Keyword
	def setAlertText(String text, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForAlert(timeout)
		WebUI.setAlertText(text)
	}

	// ---------------------------------------------------------------------------
	// JavaScript execution
	// ---------------------------------------------------------------------------

	@Keyword
	Object executeJavaScript(String script, Object... args) {
		return getJsExecutor().executeScript(script, args)
	}

	@Keyword
	def highlightElement(TestObject testObject, int timeout = DEFAULT_TIMEOUT) {
		WebElement element = WebUI.findWebElement(testObject, timeout)
		getJsExecutor().executeScript(
			"arguments[0].style.border='3px solid red';", element)
	}

	// ---------------------------------------------------------------------------
	// Screenshot
	// ---------------------------------------------------------------------------

	@Keyword
	def takeScreenshot(String fileName = null) {
		String screenshotDir = RunConfiguration.getReportFolder() + '/screenshots'
		new File(screenshotDir).mkdirs()
		String name = fileName ?: "screenshot_${System.currentTimeMillis()}"
		String path = "${screenshotDir}/${name}.png"
		WebUI.takeScreenshot(path)
		return path
	}

	@Keyword
	def takeFullPageScreenshot(String fileName = null) {
		String screenshotDir = RunConfiguration.getReportFolder() + '/screenshots'
		new File(screenshotDir).mkdirs()
		String name = fileName ?: "fullpage_${System.currentTimeMillis()}"
		String path = "${screenshotDir}/${name}.png"
		WebUI.takeFullPageScreenshot(path)
		return path
	}

	// ---------------------------------------------------------------------------
	// Verification / Assertion helpers
	// ---------------------------------------------------------------------------

	@Keyword
	boolean verifyTextPresent(String text, boolean isRegex = false) {
		return WebUI.verifyTextPresent(text, isRegex, FailureHandling.OPTIONAL)
	}

	@Keyword
	def verifyElementText(TestObject testObject, String expectedText, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementVisible(testObject, timeout)
		String actualText = WebUI.getText(testObject)
		WebUI.verifyEqual(actualText, expectedText)
	}

	@Keyword
	def verifyElementAttributeValue(TestObject testObject, String attribute, String expectedValue, int timeout = DEFAULT_TIMEOUT) {
		WebUI.waitForElementPresent(testObject, timeout)
		WebUI.verifyElementAttributeValue(testObject, attribute, expectedValue, timeout)
	}

	@Keyword
	def verifyPageTitle(String expectedTitle) {
		String actualTitle = getDriver().getTitle()
		WebUI.verifyEqual(actualTitle, expectedTitle)
	}

	@Keyword
	def verifyUrlContains(String partialUrl) {
		String currentUrl = getDriver().getCurrentUrl()
		WebUI.verifyMatch(currentUrl, ".*${partialUrl}.*", true)
	}
}
