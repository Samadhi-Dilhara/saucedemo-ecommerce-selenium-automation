package tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.ConfigReader;
import utils.DriverManager;
import utils.ExtentReportManager;
import utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);


    @BeforeSuite(alwaysRun = true)
    public void initReport() {
        ExtentReportManager.getExtentReports();
        logger.info("=== Test Suite Started ===");
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        ExtentReportManager.flushReports();
        logger.info("=== Test Suite Finished ===");
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(String browser) {
        String resolvedBrowser = System.getProperty("browser", browser);
        DriverManager.initDriver(resolvedBrowser);
        logger.info("--- Test Started ---");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();

        if (result.getStatus() == ITestResult.FAILURE) {
            logger.error("Test FAILED: {}", result.getName());

            if (test != null) {
                String screenshotBase64 = ScreenshotUtil.takeScreenshotAsBase64(getDriver());
                test.fail("Test Failed: " + result.getThrowable().getMessage());
                test.addScreenCaptureFromBase64String(screenshotBase64, "Failure Screenshot");
            }

            // Also save screenshot to file
            ScreenshotUtil.takeScreenshot(getDriver(), result.getName());

        } else if (result.getStatus() == ITestResult.SKIP) {
            logger.warn("Test SKIPPED: {}", result.getName());
            if (test != null) test.log(Status.SKIP, "Test Skipped: " + result.getThrowable());

        } else {
            logger.info("Test PASSED: {}", result.getName());
            if (test != null) test.pass("Test Passed Successfully");
        }

        DriverManager.quitDriver();
        logger.info("--- Test Finished ---");
    }

    // ==================== Helper Methods ====================

    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    protected void logInfo(String message) {
        logger.info(message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.info(message);
    }

    protected void logPass(String message) {
        logger.info("PASS: {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.pass(message);
    }
}
