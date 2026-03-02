package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - Reads configuration from config.properties
 */
public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;

    static {
        loadProperties();
    }

    private static void loadProperties() {
        properties = new Properties();
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                logger.warn("config.properties not found, using defaults");
                return;
            }
            properties.load(input);
            logger.info("Configuration loaded successfully");
        } catch (IOException e) {
            logger.error("Failed to load config.properties: {}", e.getMessage());
        }
    }

    public static String getBaseUrl() {
        return properties.getProperty("base.url", "https://www.saucedemo.com");
    }

    public static String getBrowser() {
        return System.getProperty("browser",
                properties.getProperty("browser", "chrome"));
    }

    public static String getValidUsername() {
        return properties.getProperty("valid.username", "standard_user");
    }

    public static String getValidPassword() {
        return properties.getProperty("valid.password", "secret_sauce");
    }

    public static String getLockedUsername() {
        return properties.getProperty("locked.username", "locked_out_user");
    }

    public static String getProblemUsername() {
        return properties.getProperty("problem.username", "problem_user");
    }

    public static int getImplicitWait() {
        return Integer.parseInt(properties.getProperty("implicit.wait", "10"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(properties.getProperty("explicit.wait", "15"));
    }

    public static String getScreenshotPath() {
        return properties.getProperty("screenshot.path", "test-output/screenshots/");
    }

    public static String getReportPath() {
        return properties.getProperty("report.path", "test-output/reports/");
    }
}
