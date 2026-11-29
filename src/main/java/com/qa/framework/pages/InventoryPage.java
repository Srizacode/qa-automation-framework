package com.qa.framework.pages;

import com.qa.framework.utils.WaitUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/** SauceDemo "Products" page shown after login. */
public class InventoryPage extends BasePage {

    private final By title        = By.cssSelector(".title");
    private final By items        = By.cssSelector(".inventory_item");
    private final By itemNames    = By.cssSelector(".inventory_item_name");
    private final By itemPrices   = By.cssSelector(".inventory_item_price");
    private final By sortDropdown = By.cssSelector(".product_sort_container");
    private final By cartBadge    = By.cssSelector(".shopping_cart_badge");
    private final By cartLink     = By.cssSelector(".shopping_cart_link");
    private final By menuButton   = By.id("react-burger-menu-btn");
    private final By logoutLink   = By.id("logout_sidebar_link");

    public String getTitle() {
        return text(title);
    }

    public boolean isLoaded() {
        return WaitUtils.urlContains(driver, "inventory") && "Products".equals(getTitle());
    }

    public int productCount() {
        return WaitUtils.allVisible(driver, items).size();
    }

    /** "Sauce Labs Backpack" -> button id add-to-cart-sauce-labs-backpack */
    @Step("Add '{productName}' to cart")
    public InventoryPage addToCart(String productName) {
        click(By.id("add-to-cart-" + toSlug(productName)));
        return this;
    }

    @Step("Remove '{productName}' from cart")
    public InventoryPage removeFromCart(String productName) {
        click(By.id("remove-" + toSlug(productName)));
        return this;
    }

    public int cartCount() {
        List<WebElement> badge = driver.findElements(cartBadge);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText().trim());
    }

    @Step("Sort products by '{visibleText}'")
    public InventoryPage sortBy(String visibleText) {
        new Select(WaitUtils.visible(driver, sortDropdown)).selectByVisibleText(visibleText);
        return this;
    }

    public List<String> productNames() {
        return WaitUtils.allVisible(driver, itemNames).stream()
                .map(WebElement::getText).collect(Collectors.toList());
    }

    public List<Double> productPrices() {
        return WaitUtils.allVisible(driver, itemPrices).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "").trim()))
                .collect(Collectors.toList());
    }

    @Step("Open cart")
    public CartPage openCart() {
        click(cartLink);
        return new CartPage();
    }

    @Step("Log out")
    public LoginPage logout() {
        click(menuButton);
        click(logoutLink);
        return new LoginPage();
    }

    private static String toSlug(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
