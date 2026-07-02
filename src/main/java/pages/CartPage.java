package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the Cart page.
 */
public class CartPage extends BasePage {

    private final By cartItems = By.className("cart_item");
    private final By checkoutButton = By.id("checkout");
    private final By continueShoppingButton = By.id("continue-shopping");
    private final By removeBackpackButton = By.id("remove-sauce-labs-backpack");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }

    public void clickCheckout() {
        click(checkoutButton);
        // Wait for navigation to complete before returning, so the next
        // page action (e.g. filling checkout form) doesn't run too early.
        waitForUrlContains("checkout-step-one");
        // Brief settle time: this page is reached via client-side routing,
        // and its form can finish mounting a moment after the URL updates.
        // Typing too early risks the fields being reset/replaced mid-render.
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void removeBackpack() {
        click(removeBackpackButton);
    }

    public void continueShopping() {
        click(continueShoppingButton);
        waitForUrlContains("inventory.html");
    }
}
