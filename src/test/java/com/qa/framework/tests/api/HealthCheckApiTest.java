package com.qa.framework.tests.api;

import com.qa.framework.base.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("API Regression")
@Feature("Health check")
public class HealthCheckApiTest extends BaseApiTest {

    @Test(groups = {"smoke", "regression", "api"})
    @Description("API is up: GET /ping returns 201")
    public void apiIsUp() {
        Response r = bookingClient.ping();
        Assert.assertEquals(r.statusCode(), 201, "Ping status");
    }

    @Test(groups = {"regression", "api"})
    @Description("GET /booking responds within the agreed time and returns a list")
    public void bookingListRespondsQuickly() {
        Response r = bookingClient.getAllBookingIds();
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertTrue(r.time() < 5000, "Response took " + r.time() + " ms");
        Assert.assertNotNull(r.jsonPath().getList("bookingid"));
    }
}
