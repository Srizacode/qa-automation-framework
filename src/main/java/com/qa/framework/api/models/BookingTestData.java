package com.qa.framework.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Shape of src/test/resources/testdata/booking_data.json */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingTestData {

    private List<Booking> bookings;

    public List<Booking> getBookings() { return bookings; }
    public void setBookings(List<Booking> bookings) { this.bookings = bookings; }
}
