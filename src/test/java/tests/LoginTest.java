package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;


public class LoginTest extends BaseTest {

    @Test(description = "Valid login should land user on the Products/Inventory page")
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(driver);
        Assert.assertEquals(inventoryPage.getPageTitle(), "Products",
                "Expected to land on Products page after valid login");
    }

    @Test(description = "Invalid password should show an error message and keep user on login page")
    public void testInvalidLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("standard_user", "wrong_password");

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error message for invalid credentials");
        Assert.assertTrue(loginPage.getErrorMessage().contains("do not match"),
                "Expected specific error text about username/password mismatch");
    }

    @Test(description = "Locked out user should be blocked with a clear error message")
    public void testLockedOutUser() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("locked_out_user", "secret_sauce");

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error message for locked out user");
        Assert.assertTrue(loginPage.getErrorMessage().contains("locked out"),
                "Expected error text to mention account is locked out");
    }

    @Test(description = "Empty username field should show required-field error")
    public void testEmptyUsername() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("", "secret_sauce");

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error message when username is blank");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username is required"),
                "Expected error text about missing username");
    }
}
