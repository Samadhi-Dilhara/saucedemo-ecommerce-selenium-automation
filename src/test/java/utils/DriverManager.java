package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class DriverManager {

    private static final Logger logger =
            LogManager.getLogger(DriverManager.class);

    // Thread-safe driver storage (Parallel execution support)
    private static final ThreadLocal<WebDriver> driverThreadLocal =
            new ThreadLocal<>();

    private DriverManager() {}

    // ======================================================
    // Initialize Driver
    // ======================================================
    public static void initDriver(String browser) {

        WebDriver driver;
        boolean headless =
                Boolean.parseBoolean(System.getProperty("headless", "false"));

        logger.info("Initializing {} browser (headless={})",
                browser, headless);

        switch (browser.toLowerCase()) {

            // ================= FIREFOX =================
            case "firefox":

                WebDriverManager.firefoxdriver().setup();

                FirefoxOptions firefoxOptions = new FirefoxOptions();

                if (headless) {
                    firefoxOptions.addArguments("--headless");
                }

                driver = new FirefoxDriver(firefoxOptions);
                break;

            // ================= CHROME =================
            case "chrome":
            default:

                WebDriverManager.chromedriver().setup();

                ChromeOptions chromeOptions = new ChromeOptions();

                // --------------------------------------
                // Disable Password Manager & Leak Popup
                // --------------------------------------
                Map<String, Object> prefs = new HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                prefs.put("profile.password_manager_leak_detection", false);

                chromeOptions.setExperimentalOption("prefs", prefs);

                chromeOptions.addArguments(
                        "--disable-features=PasswordLeakDetection");

                // --------------------------------------
                // Stability Options
                // --------------------------------------
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-infobars");
                chromeOptions.addArguments("--disable-extensions");
                chromeOptions.addArguments("--disable-gpu");
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--remote-allow-origins=*");

                // --------------------------------------
                // Headless Mode
                // --------------------------------------
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                }

                driver = new ChromeDriver(chromeOptions);
                break;
        }

        driver.manage().window().maximize();

        driverThreadLocal.set(driver);

        logger.info("Driver initialized successfully");
    }

    // ======================================================
    // Get Driver
    // ======================================================
    public static WebDriver getDriver() {

        if (driverThreadLocal.get() == null) {
            throw new RuntimeException(
                    "Driver not initialized! Call initDriver() first.");
        }

        return driverThreadLocal.get();
    }

    // ======================================================
    // Quit Driver
    // ======================================================
    public static void quitDriver() {

        WebDriver driver = driverThreadLocal.get();

        if (driver != null) {
            try {
                driver.quit();
                logger.info("Driver quit successfully");
            } catch (Exception e) {
                logger.error("Error quitting driver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}