package com.qa.framework.base;

import com.qa.framework.api.AuthClient;
import com.qa.framework.api.BookingClient;
import com.qa.framework.api.models.Booking;
import com.qa.framework.api.models.BookingDates;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;

/** TEST LAYER - every API test class extends this. */
public abstract class BaseApiTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected BookingClient bookingClient;
    protected AuthClient authClient;

    @BeforeClass(alwaysRun = true)
    public void setUpClients() {
        bookingClient = new BookingClient();
        authClient = new AuthClient();
    }

    protected Booking sampleBooking() {
        return new Booking("Test", "User", 150, true,
                new BookingDates("2027-01-10", "2027-01-15"), "Breakfast");
    }
}
