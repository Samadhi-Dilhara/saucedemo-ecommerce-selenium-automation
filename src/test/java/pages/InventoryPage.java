package pages;

import base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.stream.Collectors;

/**
 * InventoryPage - Page Object for Products/Inventory page
 * URL: https://www.saucedemo.com/inventory.html
 */
public class InventoryPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(InventoryPage.class);

    // ==================== Web Elements ====================

    @FindBy(css = ".inventory_item")
    private List<WebElement> productItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> productNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> productPrices;

    @FindBy(css = ".btn_primary.btn_inventory, .btn_secondary.btn_inventory")
    private List<WebElement> addToCartButtons;

    @FindBy(css = "[data-test='product-sort-container']")
    private WebElement sortDropdown;

    @FindBy(css = ".shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(css = ".title")
    private WebElement pageTitle;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement hamburgerMenu;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    @FindBy(id = "reset_sidebar_link")
    private WebElement resetAppStateLink;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> itemLinks;

    // ==================== Constructor ====================

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    // ==================== Actions ====================

    /**
     * Add item to cart by product name
     */
    public InventoryPage addItemToCartByName(String productName) {
        for (WebElement item : productItems) {
            String name = item.findElement(org.openqa.selenium.By.cssSelector(".inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                WebElement addBtn = item.findElement(org.openqa.selenium.By.cssSelector("button"));
                click(addBtn);
                logger.info("Added to cart: {}", productName);
                return this;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    /**
     * Add item to cart by index (0-based)
     */
    public InventoryPage addItemToCartByIndex(int index) {
        if (index >= addToCartButtons.size()) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds");
        }
        click(addToCartButtons.get(index));
        logger.info("Added item at index {} to cart", index);
        return this;
    }

    /**
     * Remove item from cart by name
     */
    public InventoryPage removeItemFromCartByName(String productName) {
        for (WebElement item : productItems) {
            String name = item.findElement(
                    org.openqa.selenium.By.cssSelector(".inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                WebElement removeBtn = item.findElement(
                        org.openqa.selenium.By.cssSelector("button"));
                click(removeBtn);
                logger.info("Removed from cart: {}", productName);
                return this;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    public InventoryPage sortProducts(String sortOption) {
        selectByVisibleText(sortDropdown, sortOption);
        logger.info("Sorted products by: {}", sortOption);
        return this;
    }

    public ProductDetailPage openProductByName(String productName) {
        for (WebElement nameEl : productNames) {
            if (nameEl.getText().equalsIgnoreCase(productName)) {
                click(nameEl);
                logger.info("Opened product: {}", productName);
                return new ProductDetailPage(driver);
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    /**
     * Navigate to cart
     */
    public CartPage goToCart() {
        click(cartIcon);
        logger.info("Navigated to cart");
        return new CartPage(driver);
    }

    /**
     * Logout via hamburger menu
     */
    public LoginPage logout() {
        waitHelper.waitForClickable(hamburgerMenu);
        click(hamburgerMenu);
        waitHelper.waitForClickable(logoutLink);
        click(logoutLink);
        logger.info("Logged out");
        return new LoginPage(driver);
    }

    /**
     * Reset app state
     */
    public InventoryPage resetAppState() {
        click(hamburgerMenu);
        waitHelper.waitForClickable(resetAppStateLink);
        click(resetAppStateLink);
        // Close the menu
        click(hamburgerMenu);
        logger.info("App state reset");
        return this;
    }

    // ==================== Verifications ====================

    public boolean isInventoryPageDisplayed() {
        try {
            return isDisplayed(pageTitle) && pageTitle.getText().equals("Products");
        } catch (Exception e) {
            return false;
        }
    }

    public int getProductCount() {
        return productItems.size();
    }

    public int getCartItemCount() {
        try {
            return Integer.parseInt(cartBadge.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isCartBadgeDisplayed() {
        return isDisplayed(cartBadge);
    }

    public List<String> getAllProductNames() {
        return productNames.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<Double> getAllProductPrices() {
        return productPrices.stream()
                .map(el -> Double.parseDouble(el.getText().replace("$", "")))
                .collect(Collectors.toList());
    }

    public String getPageTitleText() {
        return getText(pageTitle);
    }
}
