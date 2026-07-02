package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * BasePage holds common WebDriver actions and explicit waits
 * that every page object can reuse. Keeps page classes clean.
 */
public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        // Explicit wait, 10 seconds - avoids flaky tests from timing issues
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitForClickable(locator);
        // Re-fetch the element right before clicking (rather than reusing
        // the reference from the wait above) to minimize the chance of
        // clicking a node that got swapped out by a page re-render.
        WebElement element = driver.findElement(locator);
        // Native Selenium .click() can intermittently fail to register on
        // React-rendered buttons in Chrome's new headless mode. Dispatching
        // a real DOM click via JS is more reliable for these buttons.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", element);
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        // Verify the value actually stuck. On pages reached via client-side
        // routing, a field can be reset by a re-render right after we type
        // into it. If that happened, retry once against a fresh element.
        String actual = element.getAttribute("value");
        if (actual == null || !actual.equals(text)) {
            WebElement freshElement = driver.findElement(locator);
            freshElement.clear();
            freshElement.sendKeys(text);
        }
        // Brief settle pause after every field. Typing fields back-to-back
        // with zero gap (as Selenium does) can outrun this site's internal
        // re-render cycle and cause an EARLIER field to reset when a LATER
        // one is typed. This gives each field time to fully commit first.
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Waits until the browser URL contains the given fragment.
     * Use this after any click that triggers page navigation, to avoid
     * race conditions where the next assertion runs before the page changes.
     */
    protected void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /**
     * Clicks the given element and waits for navigation to a URL containing
     * urlFragment. If the click doesn't trigger navigation the first time
     * (occasional flake on some buttons in headless Chrome), retries once
     * with a second click before giving up.
     */
    protected void clickAndWaitForUrl(By locator, String urlFragment) {
        click(locator);
        try {
            waitForUrlContains(urlFragment);
        } catch (org.openqa.selenium.TimeoutException firstAttemptFailed) {
            // First click didn't register navigation - retry once.
            click(locator);
            waitForUrlContains(urlFragment);
        }
    }
}
