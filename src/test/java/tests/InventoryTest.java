package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;

import java.util.List;


public class InventoryTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod
    public void loginFirst() {
       
        LoginPage loginPage = new LoginPage(driver);
        loginPage.goTo();
        loginPage.login("standard_user", "secret_sauce");
        inventoryPage = new InventoryPage(driver);
    }

    @Test(description = "Inventory page should display all 6 products")
    public void testProductCount() {
        Assert.assertEquals(inventoryPage.getItemCount(), 6,
                "Expected 6 products listed on inventory page");
    }

    @Test(description = "Adding a product to cart should update the cart badge count")
    public void testAddToCart() {
        inventoryPage.addBackpackToCart();
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), "1",
                "Expected cart badge to show 1 item after adding backpack");
    }

    @Test(description = "Sorting products Name (Z to A) should reorder the product list")
    public void testSortProductsZtoA() {
        List<String> beforeSort = inventoryPage.getAllProductNames();
        inventoryPage.selectSortOption("Name (Z to A)");
        List<String> afterSort = inventoryPage.getAllProductNames();

        Assert.assertNotEquals(beforeSort, afterSort, "Product order should change after sorting");
        List<String> expectedSorted = beforeSort.stream().sorted(java.util.Comparator.reverseOrder()).toList();
        Assert.assertEquals(afterSort, expectedSorted, "Products should be sorted Z to A");
    }

    @Test(description = "Hamburger menu should allow user to log out successfully")
    public void testLogout() {
        inventoryPage.logout();
        Assert.assertTrue(driver.getCurrentUrl().equals("https://www.saucedemo.com/"),
                "Expected to be redirected to login page after logout");
    }
}
