package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;


public class CheckoutTest extends BaseTest {

    @BeforeMethod
    public void loginAddItemAndGoToCart() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();
    }

    @Test(description = "Completing checkout with valid info should show order confirmation",
          enabled = false)

    public void testSuccessfulCheckout() {
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInfo("Abhishek", "Kumar", "12345");
        checkoutPage.clickContinueAndWaitForOverview();

        Assert.assertTrue(checkoutPage.getTotal().contains("Total"),
                "Expected total price summary on checkout overview page");

        checkoutPage.clickFinish();
        Assert.assertEquals(checkoutPage.getCompleteMessage(), "Thank you for your order!",
                "Expected order confirmation message after checkout");
    }

    @Test(description = "Checkout should block progress and show error when required fields are empty")
    public void testCheckoutMissingInfo() {
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInfo("", "", "");
        checkoutPage.clickContinue();

        Assert.assertTrue(checkoutPage.isErrorDisplayed(),
                "Expected validation error when checkout info fields are left empty");
    }
}
