package com.qa.framework.tests.ui;

import com.qa.framework.base.BaseUITest;
import com.qa.framework.pages.CartPage;
import com.qa.framework.pages.InventoryPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("UI Regression")
@Feature("Shopping cart")
public class CartTest extends BaseUITest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @Test(groups = {"smoke", "regression", "ui"})
    @Description("Adding two products updates the cart badge and cart contents")
    public void addProductsToCart() {
        InventoryPage page = loginAsStandardUser().addToCart(BACKPACK).addToCart(BIKE_LIGHT);
        Assert.assertEquals(page.cartCount(), 2, "Cart badge count");

        CartPage cart = page.openCart();
        Assert.assertTrue(cart.itemNames().contains(BACKPACK));
        Assert.assertTrue(cart.itemNames().contains(BIKE_LIGHT));
    }

    @Test(groups = {"regression", "ui"})
    @Description("Removing a product decreases the cart badge")
    public void removeProductFromCart() {
        InventoryPage page = loginAsStandardUser().addToCart(BACKPACK).addToCart(BIKE_LIGHT);
        page.removeFromCart(BACKPACK);
        Assert.assertEquals(page.cartCount(), 1, "Cart badge count after removal");
    }
}
