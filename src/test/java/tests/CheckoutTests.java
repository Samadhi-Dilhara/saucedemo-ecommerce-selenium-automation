package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExtentReportManager;

/**
 * CheckoutTests - End-to-end checkout flow tests
 *
 * Test Coverage:
 * 1. Complete checkout with valid information
 * 2. Checkout validation - empty first name
 * 3. Checkout validation - empty last name
 * 4. Checkout validation - empty postal code
 * 5. Cancel checkout returns to cart
 * 6. Verify order total in checkout overview
 */
public class CheckoutTests extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndAddItem() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.navigateTo(ConfigReader.getBaseUrl());
        inventoryPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );
        // Add an item to cart for checkout tests
        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
    }

    // ========================================================
    // TC_CHK_001: Complete Successful Checkout
    // ========================================================
    @Test(priority = 1, description = "Verify complete end-to-end checkout flow")
    public void testCompleteCheckout() {
        ExtentReportManager.createTest("TC_CHK_001 - Complete Checkout",
                "Verify full checkout flow from cart to order confirmation");

        logInfo("Step 1: Navigate to cart");
        CartPage cartPage = inventoryPage.goToCart();
        Assert.assertFalse(cartPage.isCartEmpty(), "Cart should have items");

        logInfo("Step 2: Proceed to checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        Assert.assertEquals(checkoutPage.getPageTitleText(), "Checkout: Your Information",
                "Should be on checkout info page");

        logInfo("Step 3: Fill customer information");
        checkoutPage.fillShippingInfo("John", "Doe", "12345");
        checkoutPage.clickContinue();

        logInfo("Step 4: Verify checkout overview");
        Assert.assertEquals(checkoutPage.getPageTitleText(), "Checkout: Overview",
                "Should be on checkout overview page");
        Assert.assertNotNull(checkoutPage.getOrderTotal(), "Order total should be displayed");

        logInfo("Step 5: Complete the order");
        checkoutPage.clickFinish();

        logInfo("Step 6: Verify confirmation");
        Assert.assertTrue(checkoutPage.isOrderConfirmed(),
                "Order confirmation should be displayed");
        Assert.assertEquals(checkoutPage.getConfirmationHeader(), "Thank you for your order!",
                "Confirmation header should match");

        logPass("Complete checkout flow successful - Order placed!");
    }

    // ========================================================
    // TC_CHK_002: Checkout Validation - Empty First Name
    // ========================================================
    @Test(priority = 2, description = "Verify error when first name is missing")
    public void testCheckoutValidationEmptyFirstName() {
        ExtentReportManager.createTest("TC_CHK_002 - Empty First Name Validation",
                "Verify error when first name is not provided");

        CartPage cartPage = inventoryPage.goToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        checkoutPage.fillShippingInfo("", "Doe", "12345");
        checkoutPage.clickContinue();

        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorMessage().contains("First Name is required"),
                "Error should mention First Name");

        logPass("Validation error correctly shown for empty first name");
    }

    // ========================================================
    // TC_CHK_003: Checkout Validation - Empty Last Name
    // ========================================================
    @Test(priority = 3, description = "Verify error when last name is missing")
    public void testCheckoutValidationEmptyLastName() {
        ExtentReportManager.createTest("TC_CHK_003 - Empty Last Name Validation",
                "Verify error when last name is not provided");

        CartPage cartPage = inventoryPage.goToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        checkoutPage.fillShippingInfo("John", "", "12345");
        checkoutPage.clickContinue();

        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorMessage().contains("Last Name is required"),
                "Error should mention Last Name");

        logPass("Validation error correctly shown for empty last name");
    }

    // ========================================================
    // TC_CHK_004: Checkout Validation - Empty Postal Code
    // ========================================================
    @Test(priority = 4, description = "Verify error when postal code is missing")
    public void testCheckoutValidationEmptyPostalCode() {
        ExtentReportManager.createTest("TC_CHK_004 - Empty Postal Code Validation",
                "Verify error when postal code is not provided");

        CartPage cartPage = inventoryPage.goToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        checkoutPage.fillShippingInfo("John", "Doe", "");
        checkoutPage.clickContinue();

        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorMessage().contains("Postal Code is required"),
                "Error should mention Postal Code");

        logPass("Validation error correctly shown for empty postal code");
    }

    // ========================================================
    // TC_CHK_005: Cancel Checkout Returns to Cart
    // ========================================================
    @Test(priority = 5, description = "Verify cancel checkout returns to cart")
    public void testCancelCheckoutReturnsToCart() {
        ExtentReportManager.createTest("TC_CHK_005 - Cancel Checkout",
                "Verify Cancel button on checkout returns user to cart");

        CartPage cartPage = inventoryPage.goToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        CartPage returnedCart = checkoutPage.clickCancel();

        Assert.assertTrue(returnedCart.isCartPageDisplayed(),
                "Should return to cart page after canceling checkout");

        logPass("Cancel correctly returns user to cart page");
    }

    // ========================================================
    // TC_CHK_006: Verify Price Summary in Checkout
    // ========================================================
    @Test(priority = 6, description = "Verify price breakdown is shown in checkout overview")
    public void testCheckoutPriceSummary() {
        ExtentReportManager.createTest("TC_CHK_006 - Price Summary",
                "Verify subtotal, tax, and total are displayed in checkout overview");

        CartPage cartPage = inventoryPage.goToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        checkoutPage.fillShippingInfo("Jane", "Smith", "90210");
        checkoutPage.clickContinue();

        String subtotal = checkoutPage.getSubtotal();
        String tax = checkoutPage.getTax();
        String total = checkoutPage.getOrderTotal();

        Assert.assertNotNull(subtotal, "Subtotal should be displayed");
        Assert.assertNotNull(tax, "Tax should be displayed");
        Assert.assertNotNull(total, "Total should be displayed");

        logInfo("Subtotal: " + subtotal);
        logInfo("Tax: " + tax);
        logInfo("Total: " + total);

        logPass("Price summary correctly displayed in checkout overview");
    }
}
