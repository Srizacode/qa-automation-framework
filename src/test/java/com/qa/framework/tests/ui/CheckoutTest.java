package com.qa.framework.tests.ui;

import com.qa.framework.base.BaseUITest;
import com.qa.framework.dataproviders.TestDataProvider;
import com.qa.framework.pages.CheckoutPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("UI Regression")
@Feature("Checkout")
public class CheckoutTest extends BaseUITest {

    @Test(groups = {"smoke", "regression", "ui"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("End-to-end purchase: login -> add item -> checkout -> order confirmed")
    public void endToEndPurchase() {
        CheckoutPage checkout = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .openCart()
                .checkout()
                .enterDetails("Test", "User", "700001");

        Assert.assertTrue(checkout.totalText().startsWith("Total:"), "Order total not shown");
        Assert.assertEquals(checkout.finish().confirmationMessage(), "Thank you for your order!");
    }

    @Test(groups = {"regression", "ui"},
          dataProvider = "checkoutData", dataProviderClass = TestDataProvider.class)
    @Description("Data-driven checkout form validation (sheet Checkout in login_data.xlsx)")
    public void checkoutFormValidation(String first, String last, String zip, String expectedError) {
        CheckoutPage checkout = loginAsStandardUser()
                .addToCart("Sauce Labs Onesie")
                .openCart()
                .checkout()
                .enterDetails(first, last, zip);
        Assert.assertTrue(checkout.errorMessage().contains(expectedError),
                "Expected '" + expectedError + "' but got '" + checkout.errorMessage() + "'");
    }
}
