package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;


public class CartTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod
    public void loginAndAddItem() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("standard_user", "secret_sauce");
        inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();
    }

    @Test(description = "Cart page should reflect item added from inventory page")
    public void testCartShowsAddedItem() {
        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Expected 1 item in cart");
    }

    @Test(description = "Removing item from cart should empty the cart")
    public void testRemoveItemFromCart() {
        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.removeBackpack();
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Expected 0 items in cart after removal");
    }

    @Test(description = "Continue Shopping button should navigate back to inventory page")
    public void testContinueShopping() {
        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.continueShopping();
        Assert.assertEquals(inventoryPage.getPageTitle(), "Products",
                "Expected to return to Products page");
    }
}
