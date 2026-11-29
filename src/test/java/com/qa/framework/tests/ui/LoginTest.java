package com.qa.framework.tests.ui;

import com.qa.framework.base.BaseUITest;
import com.qa.framework.config.ConfigReader;
import com.qa.framework.dataproviders.TestDataProvider;
import com.qa.framework.pages.InventoryPage;
import com.qa.framework.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("UI Regression")
@Feature("Login")
public class LoginTest extends BaseUITest {

    @Test(groups = {"smoke", "regression", "ui"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("A valid user can log in and lands on the Products page")
    public void validUserCanLogin() {
        InventoryPage inventory = loginAsStandardUser();
        Assert.assertTrue(inventory.isLoaded(), "Products page did not load after login");
    }

    @Test(groups = {"regression", "ui"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Locked-out user sees the correct error message")
    public void lockedOutUserIsBlocked() {
        LoginPage login = new LoginPage().open();
        login.loginAs("locked_out_user", ConfigReader.get("ui.password"));
        Assert.assertTrue(login.errorMessage().contains("locked out"),
                "Unexpected error: " + login.errorMessage());
    }

    @Test(groups = {"regression", "ui"},
          dataProvider = "loginData", dataProviderClass = TestDataProvider.class)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Data-driven login: every row in login_data.xlsx (sheet Login) is one test run")
    public void loginDataDriven(String username, String password, String expected, String expectedMessage) {
        LoginPage login = new LoginPage().open();
        login.loginAs(username, password);

        if ("success".equalsIgnoreCase(expected)) {
            Assert.assertTrue(new InventoryPage().isLoaded(), "Login should succeed for " + username);
        } else {
            Assert.assertTrue(login.isErrorShown(), "Error should be shown for " + username);
            Assert.assertTrue(login.errorMessage().contains(expectedMessage),
                    "Expected '" + expectedMessage + "' but got '" + login.errorMessage() + "'");
        }
    }

    @Test(groups = {"regression", "ui"})
    @Severity(SeverityLevel.NORMAL)
    @Description("User can log out and returns to the login page")
    public void userCanLogout() {
        LoginPage login = loginAsStandardUser().logout();
        Assert.assertTrue(login.isLoaded(), "Login page not shown after logout");
    }
}
