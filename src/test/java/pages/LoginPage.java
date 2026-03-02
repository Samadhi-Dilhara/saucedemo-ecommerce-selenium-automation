package pages;

import base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(LoginPage.class);

    @FindBy(id = "user-name")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    @FindBy(css = ".login_credentials")
    private WebElement credentialsInfo;


    public LoginPage(WebDriver driver) {
        super(driver);
    }
    public LoginPage navigateTo(String url) {
        driver.get(url);
        logger.info("Navigated to: {}", url);
        return this;
    }
    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        logger.info("Entered username: {}", username);
        return this;
    }
    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        logger.info("Entered password");
        return this;
    }
    public InventoryPage clickLogin() {
        click(loginButton);
        logger.info("Clicked login button");
        return new InventoryPage(driver);
    }
    public InventoryPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLogin();
    }
    public LoginPage loginExpectFailure(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        click(loginButton);
        return this;
    }
    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginLogo);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isUsernameFieldEmpty() {
        return usernameInput.getAttribute("value").isEmpty();
    }

    public boolean isPasswordFieldEmpty() {
        return passwordInput.getAttribute("value").isEmpty();
    }
}
