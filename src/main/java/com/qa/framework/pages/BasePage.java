package com.qa.framework.pages;

import com.qa.framework.driver.DriverManager;
import com.qa.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * PAGE LAYER (Page Object Model) - common actions every page can use.
 * Each real page extends this and only stores its own locators + actions.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage() {
        this.driver = DriverManager.getDriver();
    }

    protected void click(By locator) {
        log.debug("Click {}", locator);
        WaitUtils.clickable(driver, locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Type '{}' into {}", text, locator);
        WebElement el = WaitUtils.visible(driver, locator);
        el.clear();
        el.sendKeys(text);
    }

    protected String text(By locator) {
        return WaitUtils.visible(driver, locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return WaitUtils.visible(driver, locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
