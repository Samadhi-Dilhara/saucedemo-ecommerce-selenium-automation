package pages;

import base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ProductDetailPage - Individual product page
 */
public class ProductDetailPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(ProductDetailPage.class);

    @FindBy(css = ".inventory_details_name")
    private WebElement productName;

    @FindBy(css = ".inventory_details_desc")
    private WebElement productDescription;

    @FindBy(css = ".inventory_details_price")
    private WebElement productPrice;

    @FindBy(css = ".inventory_details_img")
    private WebElement productImage;

    @FindBy(css = "button.btn_primary, button.btn_secondary")
    private WebElement addRemoveButton;

    @FindBy(css = "[data-test='back-to-products']")
    private WebElement backToProductsButton;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public ProductDetailPage addToCart() {
        click(addRemoveButton);
        logger.info("Clicked Add to Cart on product detail page");
        return this;
    }

    public ProductDetailPage removeFromCart() {
        click(addRemoveButton);
        logger.info("Clicked Remove from Cart on product detail page");
        return this;
    }

    public InventoryPage goBackToProducts() {
        click(backToProductsButton);
        logger.info("Navigated back to products");
        return new InventoryPage(driver);
    }

    public CartPage goToCart() {
        click(cartIcon);
        return new CartPage(driver);
    }

    public String getProductName() {
        return getText(productName);
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public double getProductPrice() {
        return Double.parseDouble(getText(productPrice).replace("$", ""));
    }

    public boolean isAddToCartButtonDisplayed() {
        return isDisplayed(addRemoveButton);
    }

    public String getAddRemoveButtonText() {
        return getText(addRemoveButton);
    }
}
