package com.qa.framework.api;

import com.qa.framework.api.models.Booking;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/** Restful-Booker /booking endpoints (Create, Read, Update, Delete). */
public class BookingClient extends ApiClient {

    @Step("GET /ping (health check)")
    public Response ping() {
        return request().get("/ping");
    }

    @Step("GET /booking (all ids)")
    public Response getAllBookingIds() {
        return request().get("/booking");
    }

    @Step("GET /booking/{id}")
    public Response getBooking(int id) {
        return request().pathParam("id", id).get("/booking/{id}");
    }

    @Step("POST /booking")
    public Response createBooking(Booking booking) {
        return request().body(booking).post("/booking");
    }

    @Step("PUT /booking/{id}")
    public Response updateBooking(int id, Booking booking, String token) {
        return request().cookie("token", token).pathParam("id", id)
                .body(booking).put("/booking/{id}");
    }

    @Step("PATCH /booking/{id}")
    public Response partialUpdate(int id, Object partialBody, String token) {
        return request().cookie("token", token).pathParam("id", id)
                .body(partialBody).patch("/booking/{id}");
    }

    @Step("DELETE /booking/{id}")
    public Response deleteBooking(int id, String token) {
        return request().cookie("token", token).pathParam("id", id).delete("/booking/{id}");
    }
}
