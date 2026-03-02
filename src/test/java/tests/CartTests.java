package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExtentReportManager;

public class CartTests extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndNavigate() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.navigateTo(ConfigReader.getBaseUrl());
        inventoryPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );
    }

    @Test(priority = 1, description = "Verify empty cart is displayed correctly")
    public void testViewEmptyCart() {
        ExtentReportManager.createTest("TC_CART_001 - View Empty Cart", "Verify cart shows empty state when no items added");

        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page should be displayed");
        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should be empty");
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Cart item count should be 0");

        logPass("Empty cart displayed correctly");
    }

    @Test(priority = 2, description = "Verify added item appears in cart")
    public void testAddItemAndViewCart() {
        ExtentReportManager.createTest("TC_CART_002 - Add Item and View Cart", "Verify product added from inventory appears in cart");

        String productName = "Sauce Labs Backpack";
        inventoryPage.addItemToCartByName(productName);
        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertTrue(cartPage.isItemInCart(productName),
                productName + " should be in cart");
        Assert.assertEquals(cartPage.getCartItemCount(), 1,
                "Cart should have 1 item");

        logPass("Item correctly appears in cart: " + productName);
    }

    @Test(priority = 3, description = "Verify item can be removed from cart")
    public void testRemoveItemFromCart() {
        ExtentReportManager.createTest("TC_CART_003 - Remove Item from Cart", "Verify item can be removed from shopping cart");

        String productName = "Sauce Labs Backpack";
        inventoryPage.addItemToCartByName(productName);
        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertTrue(cartPage.isItemInCart(productName), "Item should be in cart");

        cartPage.removeItem(productName);

        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should be empty after removal");

        logPass("Item successfully removed from cart");
    }

    // ========================================================
    // TC_CART_004: Multiple Items in Cart
    // ========================================================
    @Test(priority = 4, description = "Verify multiple items appear correctly in cart")
    public void testMultipleItemsInCart() {
        ExtentReportManager.createTest("TC_CART_004 - Multiple Items",
                "Verify multiple products appear correctly in cart");

        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
        inventoryPage.addItemToCartByName("Sauce Labs Fleece Jacket");

        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertEquals(cartPage.getCartItemCount(), 2, "Should have 2 items");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Backpack"), "Backpack should be in cart");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Fleece Jacket"), "Jacket should be in cart");
        Assert.assertTrue(cartPage.getCartTotal() > 0, "Total should be greater than 0");

        logPass("Multiple items correctly displayed in cart");
    }

    // ========================================================
    // TC_CART_005: Continue Shopping from Cart
    // ========================================================
    @Test(priority = 5, description = "Verify Continue Shopping returns to inventory")
    public void testContinueShoppingFromCart() {
        ExtentReportManager.createTest("TC_CART_005 - Continue Shopping",
                "Verify Continue Shopping button returns to inventory page");

        CartPage cartPage = inventoryPage.goToCart();
        InventoryPage backToInventory = cartPage.continueShopping();

        Assert.assertTrue(backToInventory.isInventoryPageDisplayed(),
                "Should be back on inventory page");

        logPass("Continue Shopping correctly navigates back to inventory");
    }
}
