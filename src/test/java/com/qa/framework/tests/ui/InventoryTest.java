package com.qa.framework.tests.ui;

import com.qa.framework.base.BaseUITest;
import com.qa.framework.pages.InventoryPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Epic("UI Regression")
@Feature("Product catalogue")
public class InventoryTest extends BaseUITest {

    @Test(groups = {"smoke", "regression", "ui"})
    @Description("Products page shows all 6 products")
    public void allProductsAreDisplayed() {
        Assert.assertEquals(loginAsStandardUser().productCount(), 6);
    }

    @Test(groups = {"regression", "ui"})
    @Description("Sort by price (low to high) orders prices ascending")
    public void sortByPriceLowToHigh() {
        InventoryPage page = loginAsStandardUser().sortBy("Price (low to high)");
        List<Double> actual = page.productPrices();
        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        Assert.assertEquals(actual, expected, "Prices are not sorted ascending");
    }

    @Test(groups = {"regression", "ui"})
    @Description("Sort by name (Z to A) orders names descending")
    public void sortByNameZtoA() {
        InventoryPage page = loginAsStandardUser().sortBy("Name (Z to A)");
        List<String> actual = page.productNames();
        List<String> expected = new ArrayList<>(actual);
        expected.sort(Collections.reverseOrder());
        Assert.assertEquals(actual, expected, "Names are not sorted Z to A");
    }
}
