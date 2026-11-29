package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/** SauceDemo cart page. */
public class CartPage extends BasePage {

    private final By cartItemNames  = By.cssSelector(".cart_item .inventory_item_name");
    private final By checkoutButton = By.id("checkout");
    private final By continueShopping = By.id("continue-shopping");

    public List<String> itemNames() {
        return driver.findElements(cartItemNames).stream()
                .map(WebElement::getText).collect(Collectors.toList());
    }

    @Step("Click Checkout")
    public CheckoutPage checkout() {
        click(checkoutButton);
        return new CheckoutPage();
    }

    @Step("Continue shopping")
    public InventoryPage continueShopping() {
        click(continueShopping);
        return new InventoryPage();
    }
}
