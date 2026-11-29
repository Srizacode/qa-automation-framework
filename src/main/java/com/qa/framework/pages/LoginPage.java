package com.qa.framework.pages;

import com.qa.framework.config.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** SauceDemo login page. */
public class LoginPage extends BasePage {

    private final By username    = By.id("user-name");
    private final By password    = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorBox    = By.cssSelector("[data-test='error']");

    @Step("Open login page")
    public LoginPage open() {
        driver.get(ConfigReader.get("ui.baseUrl"));
        return this;
    }

    @Step("Log in as '{user}'")
    public void loginAs(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
    }

    @Step("Log in successfully as '{user}'")
    public InventoryPage loginSuccessfully(String user, String pass) {
        loginAs(user, pass);
        return new InventoryPage();
    }

    public String errorMessage() {
        return text(errorBox);
    }

    public boolean isErrorShown() {
        return isDisplayed(errorBox);
    }

    public boolean isLoaded() {
        return isDisplayed(loginButton);
    }
}
