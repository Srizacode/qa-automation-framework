package com.qa.framework.driver;

import com.qa.framework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * CORE / EXECUTION LAYER - creates the right browser.
 *  run.mode=local  -> opens a browser on this PC (Selenium Manager fetches the driver)
 *  run.mode=grid   -> sends the test to Selenium Grid running in Docker
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() { }

    public static WebDriver createDriver(String browser) {
        String mode = ConfigReader.get("run.mode").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        MutableCapabilities options = buildOptions(browser.toLowerCase(), headless);

        WebDriver driver;
        if ("grid".equals(mode)) {
            String gridUrl = ConfigReader.get("grid.url");
            LOG.info("Starting {} on Selenium Grid at {}", browser, gridUrl);
            try {
                driver = new RemoteWebDriver(new URL(gridUrl), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Bad grid.url: " + gridUrl, e);
            }
        } else {
            LOG.info("Starting local {} (headless={})", browser, headless);
            switch (browser.toLowerCase()) {
                case "firefox": driver = new FirefoxDriver((FirefoxOptions) options); break;
                case "edge":    driver = new EdgeDriver((EdgeOptions) options); break;
                default:        driver = new ChromeDriver((ChromeOptions) options); break;
            }
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("page.load.timeout")));
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }

    private static MutableCapabilities buildOptions(String browser, boolean headless) {
        switch (browser) {
            case "firefox": {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                o.addArguments("--width=1920", "--height=1080");
                return o;
            }
            case "edge": {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1920,1080");
                return o;
            }
            default: {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage",
                        "--disable-notifications", "--disable-features=PasswordLeakDetection");
                // Stop Chrome's "change your password" pop-up from blocking SauceDemo tests
                Map<String, Object> prefs = new HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                prefs.put("profile.password_manager_leak_detection", false);
                o.setExperimentalOption("prefs", prefs);
                return o;
            }
        }
    }
}
