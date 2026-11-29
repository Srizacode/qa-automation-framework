package com.qa.framework.base;

import com.qa.framework.config.ConfigReader;
import com.qa.framework.driver.DriverFactory;
import com.qa.framework.driver.DriverManager;
import com.qa.framework.pages.InventoryPage;
import com.qa.framework.pages.LoginPage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * TEST LAYER - every UI test class extends this.
 * Opens a fresh browser before each test and closes it after.
 */
public abstract class BaseUITest {

    protected final Logger log = LogManager.getLogger(getClass());

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void startBrowser(@Optional("") String suiteBrowser) {
        // priority: -Dbrowser=... > testng.xml <parameter> > config.properties
        String browser = System.getProperty("browser");
        if (browser == null || browser.isBlank()) {
            browser = suiteBrowser.isBlank() ? ConfigReader.get("browser") : suiteBrowser;
        }
        DriverManager.setDriver(DriverFactory.createDriver(browser));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quitDriver();
    }

    /** Shortcut used by most tests: open site and log in as the standard user. */
    protected InventoryPage loginAsStandardUser() {
        return new LoginPage().open()
                .loginSuccessfully(ConfigReader.get("ui.username"), ConfigReader.get("ui.password"));
    }
}
