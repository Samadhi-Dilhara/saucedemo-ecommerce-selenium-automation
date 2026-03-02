package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import utils.ConfigReader;
import utils.ExtentReportManager;

/**
 * E2EOrderTests - Full End-to-End test scenarios simulating real user journeys
 */
public class E2EOrderTests extends BaseTest {

    // ========================================================
    // TC_E2E_001: Full Shopping Journey
    // ========================================================
    @Test(priority = 1, description = "Complete user journey: login → browse → add to cart → checkout → confirm")
    public void testCompleteShoppingJourney() {
        ExtentReportManager.createTest("TC_E2E_001 - Complete Shopping Journey",
                "Full end-to-end test simulating a real user purchase flow");

        // Step 1: Login
        logInfo("[E2E] Step 1: Login to the application");
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.navigateTo(ConfigReader.getBaseUrl());
        InventoryPage inventoryPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );
        Assert.assertTrue(inventoryPage.isInventoryPageDisplayed(), "Should land on products page");
        logPass("[E2E] Login successful");

        // Step 2: Browse and select products
        logInfo("[E2E] Step 2: Browse products");
        Assert.assertEquals(inventoryPage.getProductCount(), 6, "Should see 6 products");

        // Step 3: Sort and view product detail
        logInfo("[E2E] Step 3: Sort by price and view a product");
        inventoryPage.sortProducts("Price (low to high)");
        ProductDetailPage detailPage = inventoryPage.openProductByName("Sauce Labs Onesie");
        Assert.assertTrue(detailPage.getProductPrice() > 0, "Product should have a price");

        // Step 4: Add to cart from detail page
        logInfo("[E2E] Step 4: Add product to cart from detail page");
        detailPage.addToCart();
        Assert.assertEquals(detailPage.getAddRemoveButtonText(), "Remove",
                "Button should change to Remove after adding");

        // Step 5: Go back and add another product
        logInfo("[E2E] Step 5: Go back and add another product");
        InventoryPage backToInventory = detailPage.goBackToProducts();
        backToInventory.addItemToCartByName("Sauce Labs Bolt T-Shirt");
        Assert.assertEquals(backToInventory.getCartItemCount(), 2, "Cart should have 2 items");

        // Step 6: View cart and verify items
        logInfo("[E2E] Step 6: View cart and verify items");
        CartPage cartPage = backToInventory.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 2, "Cart should have 2 items");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Onesie"), "Onesie should be in cart");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Bolt T-Shirt"), "T-Shirt should be in cart");

        // Step 7: Proceed to checkout
        logInfo("[E2E] Step 7: Proceed to checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        // Step 8: Enter checkout info
        logInfo("[E2E] Step 8: Fill checkout information");
        checkoutPage.fillShippingInfo("Alice", "Johnson", "54321");
        checkoutPage.clickContinue();

        // Step 9: Review order summary
        logInfo("[E2E] Step 9: Review order summary");
        String subtotal = checkoutPage.getSubtotal();
        String total = checkoutPage.getOrderTotal();
        Assert.assertNotNull(total, "Order total should be displayed");
        logInfo("Order subtotal: " + subtotal + " | Total: " + total);

        // Step 10: Place the order
        logInfo("[E2E] Step 10: Place the order");
        checkoutPage.clickFinish();

        // Step 11: Verify confirmation
        logInfo("[E2E] Step 11: Verify order confirmation");
        Assert.assertTrue(checkoutPage.isOrderConfirmed(), "Order confirmation should appear");
        Assert.assertEquals(checkoutPage.getConfirmationHeader(), "Thank you for your order!",
                "Confirmation header should be correct");

        logPass("[E2E] Complete shopping journey finished successfully!");
    }

    // ========================================================
    // TC_E2E_002: Multi-Product Add and Remove Journey
    // ========================================================
    @Test(priority = 2, description = "Add multiple products, remove one, then checkout")
    public void testAddRemoveAndCheckout() {
        ExtentReportManager.createTest("TC_E2E_002 - Add, Remove, Checkout",
                "Add multiple products, remove one, then complete checkout");

        // Login
        logInfo("[E2E] Login");
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.navigateTo(ConfigReader.getBaseUrl());
        InventoryPage inventoryPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );

        // Add 3 items
        logInfo("[E2E] Adding 3 items to cart");
        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
        inventoryPage.addItemToCartByName("Sauce Labs Bike Light");
        inventoryPage.addItemToCartByName("Sauce Labs Fleece Jacket");
        Assert.assertEquals(inventoryPage.getCartItemCount(), 3, "Should have 3 items");

        // Go to cart and remove one
        logInfo("[E2E] Removing one item from cart");
        CartPage cartPage = inventoryPage.goToCart();
        cartPage.removeItem("Sauce Labs Bike Light");
        Assert.assertEquals(cartPage.getCartItemCount(), 2, "Should have 2 items after removal");

        // Checkout
        logInfo("[E2E] Checking out");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage.fillShippingInfo("Bob", "Williams", "11111");
        checkoutPage.clickContinue();
        checkoutPage.clickFinish();

        Assert.assertTrue(checkoutPage.isOrderConfirmed(), "Order should be confirmed");

        logPass("[E2E] Add-Remove-Checkout journey completed successfully!");
    }
}
