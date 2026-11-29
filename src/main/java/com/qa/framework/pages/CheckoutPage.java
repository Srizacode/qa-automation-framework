package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;

/** SauceDemo checkout: step one (your info), step two (overview) and complete. */
public class CheckoutPage extends BasePage {

    private final By firstName      = By.id("first-name");
    private final By lastName       = By.id("last-name");
    private final By postalCode     = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By finishButton   = By.id("finish");
    private final By errorBox       = By.cssSelector("[data-test='error']");
    private final By totalLabel     = By.cssSelector(".summary_total_label");
    private final By completeHeader = By.cssSelector(".complete-header");

    @Step("Enter customer details: {first} {last}, {zip}")
    public CheckoutPage enterDetails(String first, String last, String zip) {
        type(firstName, first);
        type(lastName, last);
        type(postalCode, zip);
        click(continueButton);
        return this;
    }

    public String errorMessage() {
        return text(errorBox);
    }

    public String totalText() {
        return text(totalLabel);
    }

    @Step("Click Finish")
    public CheckoutPage finish() {
        click(finishButton);
        return this;
    }

    public String confirmationMessage() {
        return text(completeHeader);
    }
}
