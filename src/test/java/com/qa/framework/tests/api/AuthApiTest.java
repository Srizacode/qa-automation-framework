package com.qa.framework.tests.api;

import com.qa.framework.base.BaseApiTest;
import com.qa.framework.config.ConfigReader;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("API Regression")
@Feature("Authentication")
public class AuthApiTest extends BaseApiTest {

    @Test(groups = {"smoke", "regression", "api"})
    @Description("Valid credentials return a token")
    public void validCredentialsReturnToken() {
        Response r = authClient.createToken(ConfigReader.get("api.username"), ConfigReader.get("api.password"));
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertFalse(r.jsonPath().getString("token").isBlank(), "Token should not be blank");
    }

    @Test(groups = {"regression", "api"})
    @Description("Wrong credentials return 'Bad credentials' and no token")
    public void invalidCredentialsRejected() {
        Response r = authClient.createToken("wrong", "wrong");
        Assert.assertEquals(r.jsonPath().getString("reason"), "Bad credentials");
        Assert.assertNull(r.jsonPath().getString("token"));
    }
}
