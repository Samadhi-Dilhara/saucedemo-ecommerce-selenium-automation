package pages;

import base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * CheckoutPage - Handles both checkout step one (info) and step two (overview)
 * and the final order confirmation
 */
public class CheckoutPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(CheckoutPage.class);

    // ---- Step One: Customer Info ----
    @FindBy(id = "first-name")
    private WebElement firstNameInput;

    @FindBy(id = "last-name")
    private WebElement lastNameInput;

    @FindBy(id = "postal-code")
    private WebElement postalCodeInput;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // ---- Step Two: Overview ----
    @FindBy(css = ".summary_total_label")
    private WebElement totalLabel;

    @FindBy(css = ".summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(css = ".summary_tax_label")
    private WebElement taxLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    // ---- Confirmation ----
    @FindBy(css = ".complete-header")
    private WebElement confirmationHeader;

    @FindBy(css = ".complete-text")
    private WebElement confirmationText;

    @FindBy(id = "back-to-products")
    private WebElement backToProductsButton;

    @FindBy(css = ".title")
    private WebElement pageTitle;

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // ==================== Step One Actions ====================

    public CheckoutPage enterFirstName(String firstName) {
        type(firstNameInput, firstName);
        return this;
    }

    public CheckoutPage enterLastName(String lastName) {
        type(lastNameInput, lastName);
        return this;
    }

    public CheckoutPage enterPostalCode(String postalCode) {
        type(postalCodeInput, postalCode);
        return this;
    }

    public CheckoutPage fillShippingInfo(String firstName, String lastName, String postalCode) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        logger.info("Filled shipping info: {} {} {}", firstName, lastName, postalCode);
        return this;
    }

    public CheckoutPage clickContinue() {
        click(continueButton);
        logger.info("Clicked Continue");
        return this;
    }

    public CartPage clickCancel() {
        click(cancelButton);
        logger.info("Clicked Cancel");
        return new CartPage(driver);
    }

    // ==================== Step Two Actions ====================

    public CheckoutPage clickFinish() {
        click(finishButton);
        logger.info("Clicked Finish - Order placed!");
        return this;
    }

    // ==================== Confirmation Actions ====================

    public InventoryPage backToProducts() {
        click(backToProductsButton);
        return new InventoryPage(driver);
    }

    // ==================== Verifications ====================

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public String getOrderTotal() {
        return getText(totalLabel);
    }

    public String getSubtotal() {
        return getText(subtotalLabel);
    }

    public String getTax() {
        return getText(taxLabel);
    }

    public boolean isOrderConfirmed() {
        try {
            return isDisplayed(confirmationHeader) &&
                   getText(confirmationHeader).contains("Thank you for your order");
        } catch (Exception e) {
            return false;
        }
    }

    public String getConfirmationHeader() {
        return getText(confirmationHeader);
    }

    public String getConfirmationText() {
        return getText(confirmationText);
    }

    public String getPageTitleText() {
        return getText(pageTitle);
    }
}
