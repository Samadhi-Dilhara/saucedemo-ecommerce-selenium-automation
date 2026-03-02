package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExtentReportManager;
public class LoginTests extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void navigateToLoginPage() {
        loginPage = new LoginPage(getDriver());
        loginPage.navigateTo(ConfigReader.getBaseUrl());
    }

    @Test(priority = 1, description = "Verify successful login with valid credentials")
    public void testSuccessfulLogin() {
        ExtentReportManager.createTest("TC_LOGIN_001 - Successful Login", "Verify user can login with valid credentials");

        logInfo("Attempting login with valid credentials");

        InventoryPage inventoryPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );

        Assert.assertTrue(inventoryPage.isInventoryPageDisplayed(), "Inventory page should be displayed after successful login");

        logPass("Successfully logged in and landed on Products page");
    }

    @Test(priority = 2, description = "Verify error message with invalid username")
    public void testLoginWithInvalidUsername() {
        ExtentReportManager.createTest("TC_LOGIN_002 - Invalid Username", "Verify error is shown for invalid username");

        logInfo("Attempting login with invalid username");

        loginPage.loginExpectFailure("invalid_user_123", ConfigReader.getValidPassword());

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"), "Error message should mention username/password mismatch");

        logPass("Error message correctly displayed for invalid username");
    }

    @Test(priority = 3, description = "Verify error message with invalid password")
    public void testLoginWithInvalidPassword() {
        ExtentReportManager.createTest("TC_LOGIN_003 - Invalid Password", "Verify error is shown for invalid password");

        logInfo("Attempting login with invalid password");

        loginPage.loginExpectFailure(ConfigReader.getValidUsername(), "wrong_password_123");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"), "Error message should mention username/password mismatch");

        logPass("Error message correctly displayed for invalid password");
    }

    @Test(priority = 4, description = "Verify error message with empty credentials")
    public void testLoginWithEmptyCredentials() {
        ExtentReportManager.createTest("TC_LOGIN_004 - Empty Credentials", "Verify error is shown when credentials are empty");

        logInfo("Attempting login with empty credentials");

        loginPage.loginExpectFailure("", "");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username is required"), "Error message should say Username is required");

        logPass("Error message correctly displayed for empty credentials");
    }

    @Test(priority = 5, description = "Verify locked out user cannot login")
    public void testLockedOutUserCannotLogin() {
        ExtentReportManager.createTest("TC_LOGIN_005 - Locked Out User", "Verify locked_out_user cannot access the application");

        logInfo("Attempting login with locked_out_user");

        loginPage.loginExpectFailure(
                ConfigReader.getLockedUsername(),
                ConfigReader.getValidPassword()
        );

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed for locked user");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Sorry, this user has been locked out"), "Error message should indicate user is locked out");

        logPass("Locked out user correctly prevented from logging in");
    }

    @Test(priority = 6, description = "Verify user can logout successfully")
    public void testSuccessfulLogout() {
        ExtentReportManager.createTest("TC_LOGIN_006 - Successful Logout", "Verify user can logout and is redirected to login page");

        logInfo("Logging in first");

        InventoryPage inventoryPage = loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );

        Assert.assertTrue(inventoryPage.isInventoryPageDisplayed(), "Should be on inventory page");

        logInfo("Logging out");
        LoginPage loggedOutPage = inventoryPage.logout();

        Assert.assertTrue(loggedOutPage.isLoginPageDisplayed(),
                "Should be redirected to login page after logout");

        logPass("Successfully logged out and redirected to login page");
    }
}
