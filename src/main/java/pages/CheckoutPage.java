package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the Checkout flow (Step One: info, Step Two: overview, Complete).
 */
public class CheckoutPage extends BasePage {

    // Step One - customer info form
    private final By firstNameField = By.id("first-name");
    private final By lastNameField = By.id("last-name");
    private final By postalCodeField = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By errorMessage = By.cssSelector("h3[data-test='error']");

    // Step Two - overview
    private final By finishButton = By.id("finish");
    private final By totalLabel = By.className("summary_total_label");

    // Complete
    private final By completeHeader = By.className("complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void fillCustomerInfo(String firstName, String lastName, String postalCode) {
        type(firstNameField, firstName);
        type(lastNameField, lastName);
        type(postalCodeField, postalCode);
        // Final check right before submitting: re-verify all three fields
        // still hold their values (a later field's typing can sometimes
        // wipe an earlier one), and refill any that got reset.
        ensureFieldValue(firstNameField, firstName);
        ensureFieldValue(lastNameField, lastName);
        ensureFieldValue(postalCodeField, postalCode);
    }

    private void ensureFieldValue(By locator, String expected) {
        WebElement el = driver.findElement(locator);
        String actual = el.getAttribute("value");
        if (actual == null || !actual.equals(expected)) {
            el.clear();
            el.sendKeys(expected);
        }
    }

    public void clickContinue() {
        click(continueButton);
    }

    /**
     * Call this only when a successful checkout (valid info) is expected to
     * navigate to the order overview page. Retries the click once if the
     * page doesn't navigate the first time. Not used in the missing-info
     * error scenario, where the page intentionally stays on step one.
     */
    public void clickContinueAndWaitForOverview() {
        try {
            clickAndWaitForUrl(continueButton, "checkout-step-two");
        } catch (org.openqa.selenium.TimeoutException stillStuck) {
            // Diagnostic: print whatever the page is actually showing so we
            // know definitively why navigation didn't happen, instead of guessing.
            System.out.println("=== DEBUG: checkout-step-two navigation failed ===");
            System.out.println("Current URL: " + driver.getCurrentUrl());
            if (isDisplayed(errorMessage)) {
                System.out.println("Validation error shown on page: " + getText(errorMessage));
            } else {
                System.out.println("No validation error visible on page.");
            }
            System.out.println("Page title element text: " +
                    (isDisplayed(By.className("title")) ? getText(By.className("title")) : "N/A"));
            System.out.println("=== END DEBUG ===");
            throw stillStuck;
        }
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getTotal() {
        return getText(totalLabel);
    }

    public void clickFinish() {
        click(finishButton);
    }

    public String getCompleteMessage() {
        return getText(completeHeader);
    }
}
