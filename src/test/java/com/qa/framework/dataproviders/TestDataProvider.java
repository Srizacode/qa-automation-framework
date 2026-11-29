package com.qa.framework.dataproviders;

import com.qa.framework.api.models.Booking;
import com.qa.framework.api.models.BookingTestData;
import com.qa.framework.utils.ExcelReader;
import com.qa.framework.utils.JsonDataReader;
import org.testng.annotations.DataProvider;

import java.util.List;

/** DATA LAYER - feeds rows of test data into tests (one test run per row). */
public class TestDataProvider {

    /** Excel: testdata/login_data.xlsx, sheet "Login" */
    @DataProvider(name = "loginData")
    public static Object[][] loginData() {
        return ExcelReader.readSheet("testdata/login_data.xlsx", "Login");
    }

    /** Excel: testdata/login_data.xlsx, sheet "Checkout" */
    @DataProvider(name = "checkoutData")
    public static Object[][] checkoutData() {
        return ExcelReader.readSheet("testdata/login_data.xlsx", "Checkout");
    }

    /** JSON: testdata/booking_data.json */
    @DataProvider(name = "bookingData")
    public static Object[][] bookingData() {
        List<Booking> list = JsonDataReader.read("testdata/booking_data.json", BookingTestData.class).getBookings();
        Object[][] data = new Object[list.size()][1];
        for (int i = 0; i < list.size(); i++) {
            data[i][0] = list.get(i);
        }
        return data;
    }
}
