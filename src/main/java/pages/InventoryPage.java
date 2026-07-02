package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Page Object for the Products/Inventory page (post-login landing page).
 */
public class InventoryPage extends BasePage {

    private final By pageTitle = By.className("title");
    private final By inventoryItems = By.className("inventory_item");
    private final By sortDropdown = By.className("product_sort_container");
    private final By cartIcon = By.className("shopping_cart_link");
    private final By cartBadge = By.className("shopping_cart_badge");
    private final By addToCartBackpackBtn = By.id("add-to-cart-sauce-labs-backpack");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By productNames = By.className("inventory_item_name");
    private final By loginPageUsernameField = By.id("user-name");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getItemCount() {
        return driver.findElements(inventoryItems).size();
    }

    public void addBackpackToCart() {
        click(addToCartBackpackBtn);
    }

    public void goToCart() {
        click(cartIcon);
    }

    public String getCartBadgeCount() {
        return isDisplayed(cartBadge) ? getText(cartBadge) : "0";
    }

    public void selectSortOption(String visibleText) {
        org.openqa.selenium.support.ui.Select select =
                new org.openqa.selenium.support.ui.Select(waitForVisible(sortDropdown));
        select.selectByVisibleText(visibleText);
    }

    public List<String> getAllProductNames() {
        return driver.findElements(productNames).stream()
                .map(el -> el.getText())
                .toList();
    }

    public void openMenu() {
        click(menuButton);
    }

    public void logout() {
        openMenu();
        click(logoutLink);
        // Wait for the login page's username field to reappear -
        // guarantees logout navigation has actually finished.
        waitForVisible(loginPageUsernameField);
    }
}
