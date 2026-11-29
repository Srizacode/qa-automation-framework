package com.qa.framework.tests.api;

import com.qa.framework.api.models.Booking;
import com.qa.framework.base.BaseApiTest;
import com.qa.framework.dataproviders.TestDataProvider;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/** Full CRUD on /booking. Each test creates its own booking, so tests can run in parallel. */
@Epic("API Regression")
@Feature("Booking CRUD")
public class BookingApiTest extends BaseApiTest {

    private int createAndGetId(Booking b) {
        Response r = bookingClient.createBooking(b);
        Assert.assertEquals(r.statusCode(), 200, "Create booking status");
        return r.jsonPath().getInt("bookingid");
    }

    @Test(groups = {"smoke", "regression", "api"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("POST /booking creates a booking and the response matches the JSON schema")
    public void createBooking() {
        Booking b = sampleBooking();
        Response r = bookingClient.createBooking(b);

        Assert.assertEquals(r.statusCode(), 200);
        r.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/create-booking-schema.json"));
        Assert.assertEquals(r.jsonPath().getString("booking.firstname"), b.getFirstname());
        Assert.assertEquals(r.jsonPath().getInt("booking.totalprice"), b.getTotalprice());
    }

    @Test(groups = {"regression", "api"})
    @Description("GET /booking/{id} returns what was created")
    public void getBookingById() {
        Booking b = sampleBooking();
        int id = createAndGetId(b);

        Booking fetched = bookingClient.getBooking(id).as(Booking.class);
        Assert.assertEquals(fetched.getLastname(), b.getLastname());
        Assert.assertEquals(fetched.getBookingdates().getCheckin(), b.getBookingdates().getCheckin());
    }

    @Test(groups = {"regression", "api"})
    @Description("PUT /booking/{id} with a token updates all fields")
    public void updateBooking() {
        int id = createAndGetId(sampleBooking());
        Booking updated = sampleBooking();
        updated.setFirstname("Updated");
        updated.setTotalprice(999);

        Response r = bookingClient.updateBooking(id, updated, authClient.getToken());
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertEquals(r.jsonPath().getString("firstname"), "Updated");
        Assert.assertEquals(r.jsonPath().getInt("totalprice"), 999);
    }

    @Test(groups = {"regression", "api"})
    @Description("PATCH /booking/{id} updates only the given field")
    public void partialUpdateBooking() {
        int id = createAndGetId(sampleBooking());
        Map<String, Object> patch = new HashMap<>();
        patch.put("additionalneeds", "Late checkout");

        Response r = bookingClient.partialUpdate(id, patch, authClient.getToken());
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertEquals(r.jsonPath().getString("additionalneeds"), "Late checkout");
        Assert.assertEquals(r.jsonPath().getString("firstname"), "Test", "Other fields must stay the same");
    }

    @Test(groups = {"regression", "api"})
    @Description("Update WITHOUT a valid token is refused (403)")
    public void updateWithoutTokenIsForbidden() {
        int id = createAndGetId(sampleBooking());
        Response r = bookingClient.updateBooking(id, sampleBooking(), "invalid-token");
        Assert.assertEquals(r.statusCode(), 403);
    }

    @Test(groups = {"regression", "api"})
    @Description("DELETE /booking/{id} removes it; a later GET returns 404")
    public void deleteBooking() {
        int id = createAndGetId(sampleBooking());
        Assert.assertEquals(bookingClient.deleteBooking(id, authClient.getToken()).statusCode(), 201);
        Assert.assertEquals(bookingClient.getBooking(id).statusCode(), 404);
    }

    @Test(groups = {"regression", "api"},
          dataProvider = "bookingData", dataProviderClass = TestDataProvider.class)
    @Description("Data-driven: create one booking per entry in booking_data.json")
    public void createBookingDataDriven(Booking b) {
        Response r = bookingClient.createBooking(b);
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertEquals(r.jsonPath().getString("booking.lastname"), b.getLastname());
        Assert.assertEquals(r.jsonPath().getBoolean("booking.depositpaid"), b.isDepositpaid());
    }
}
