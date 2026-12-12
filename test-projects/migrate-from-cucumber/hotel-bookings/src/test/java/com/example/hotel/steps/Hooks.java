package com.example.hotel.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private final BookingContext context;

    public Hooks(BookingContext context) {
        this.context = context;
    }

    @Before
    public void openTheHotel() {
        context.openHotel();
    }

    @After
    public void logTheBookingsOfAFailedScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("Bookings at the end of the scenario:\n" + context.describeBookings());
        }
    }
}
