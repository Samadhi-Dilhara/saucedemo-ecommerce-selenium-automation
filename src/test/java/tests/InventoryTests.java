package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;
import pages.ProductDetailPage;
import utils.ConfigReader;
import utils.ExtentReportManager;

import java.util.List;

public class InventoryTests extends BaseTest {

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

    @Test(priority = 1, description = "Verify inventory page displays products")
    public void testInventoryPageLoads() {
        ExtentReportManager.createTest("TC_INV_001 - Inventory Page Loads", "Verify products are displayed on the inventory page");

        Assert.assertTrue(inventoryPage.isInventoryPageDisplayed(), "Inventory page should be displayed");
        Assert.assertEquals(inventoryPage.getProductCount(), 6, "Should display 6 products");

        logPass("Inventory page loaded with 6 products");
    }

    @Test(priority = 2, description = "Verify products can be sorted A to Z")
    public void testSortProductsAtoZ() {
        ExtentReportManager.createTest("TC_INV_002 - Sort A to Z", "Verify products are sorted alphabetically A-Z");

        inventoryPage.sortProducts("Name (A to Z)");

        List<String> names = inventoryPage.getAllProductNames();
        for (int i = 0; i < names.size() - 1; i++) {
            Assert.assertTrue(names.get(i).compareToIgnoreCase(names.get(i + 1)) <= 0,
                    "Products should be in A-Z order. Got: " + names.get(i) + " before " + names.get(i + 1)
            );
        }

        logPass("Products correctly sorted A to Z");
    }

    @Test(priority = 3, description = "Verify products can be sorted Z to A")
    public void testSortProductsZtoA() {
        ExtentReportManager.createTest("TC_INV_003 - Sort Z to A", "Verify products are sorted alphabetically Z-A");

        inventoryPage.sortProducts("Name (Z to A)");

        List<String> names = inventoryPage.getAllProductNames();
        for (int i = 0; i < names.size() - 1; i++) {
            Assert.assertTrue(
                    names.get(i).compareToIgnoreCase(names.get(i + 1)) >= 0,
                    "Products should be in Z-A order"
            );
        }

        logPass("Products correctly sorted Z to A");
    }

    @Test(priority = 4, description = "Verify products sorted by price low to high")
    public void testSortByPriceLowToHigh() {
        ExtentReportManager.createTest("TC_INV_004 - Sort Price Low to High", "Verify products are sorted by ascending price");

        inventoryPage.sortProducts("Price (low to high)");

        List<Double> prices = inventoryPage.getAllProductPrices();
        for (int i = 0; i < prices.size() - 1; i++) {
            Assert.assertTrue(
                    prices.get(i) <= prices.get(i + 1),
                    "Prices should be in ascending order. Got: " + prices.get(i) + " before " + prices.get(i + 1)
            );
        }
        logPass("Products correctly sorted by price low to high");
    }

    @Test(priority = 5, description = "Verify products sorted by price high to low")
    public void testSortByPriceHighToLow() {
        ExtentReportManager.createTest("TC_INV_005 - Sort Price High to Low", "Verify products are sorted by descending price");

        inventoryPage.sortProducts("Price (high to low)");

        List<Double> prices = inventoryPage.getAllProductPrices();
        for (int i = 0; i < prices.size() - 1; i++) {
            Assert.assertTrue(
                    prices.get(i) >= prices.get(i + 1),
                    "Prices should be in descending order"
            );
        }

        logPass("Products correctly sorted by price high to low");
    }

    @Test(priority = 6, description = "Verify clicking product opens detail page")
    public void testOpenProductDetail() {
        ExtentReportManager.createTest("TC_INV_006 - Open Product Detail", "Verify clicking a product name opens its detail page");

        String targetProduct = "Sauce Labs Backpack";
        logInfo("Opening product detail for: " + targetProduct);

        ProductDetailPage detailPage = inventoryPage.openProductByName(targetProduct);

        Assert.assertEquals(detailPage.getProductName(), targetProduct,
                "Product detail page should show the correct product");
        Assert.assertTrue(detailPage.getProductPrice() > 0,
                "Product should have a price");
        Assert.assertTrue(detailPage.isAddToCartButtonDisplayed(),
                "Add to Cart button should be visible");

        logPass("Product detail page opened correctly for: " + targetProduct);
    }

    @Test(priority = 7, description = "Verify product can be added to cart from listing")
    public void testAddProductToCartFromListing() {
        ExtentReportManager.createTest("TC_INV_007 - Add Product from Listing", "Verify cart updates when adding product from inventory page");

        Assert.assertEquals(inventoryPage.getCartItemCount(), 0, "Cart should be empty initially");

        inventoryPage.addItemToCartByName("Sauce Labs Backpack");

        Assert.assertEquals(inventoryPage.getCartItemCount(), 1, "Cart should have 1 item");
        Assert.assertTrue(inventoryPage.isCartBadgeDisplayed(), "Cart badge should be visible");

        logPass("Product successfully added to cart, badge shows count 1");
    }

    @Test(priority = 8, description = "Verify multiple products can be added to cart")
    public void testAddMultipleProductsToCart() {
        ExtentReportManager.createTest("TC_INV_008 - Add Multiple Products", "Verify cart badge updates correctly when adding multiple products");

        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
        inventoryPage.addItemToCartByName("Sauce Labs Bike Light");
        inventoryPage.addItemToCartByName("Sauce Labs Bolt T-Shirt");

        Assert.assertEquals(inventoryPage.getCartItemCount(), 3, "Cart should have 3 items");

        logPass("3 products added to cart, badge shows correct count");
    }
}
