package com.example.hotel.steps;

import com.example.hotel.RoomType;
import com.example.hotel.Stay;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class PricingSteps {

    private final BookingContext context;

    public PricingSteps(BookingContext context) {
        this.context = context;
    }

    @Given("these nightly rates in euros:")
    public void theseNightlyRatesInEuros(List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            context.rateCard().setRates(
                    RoomType.named(row.get("room type")),
                    new BigDecimal(row.get("low season")),
                    new BigDecimal(row.get("high season")));
        }
    }

    @When("a guest asks the price of a {string} room from {string} for {int} nights")
    public void aGuestAsksThePrice(String roomType, String checkIn, int nights) {
        context.priceQuoted(context.priceCalculator()
                .price(RoomType.named(roomType), new Stay(LocalDate.parse(checkIn), nights)));
    }

    @Then("the stay costs {int} euros")
    public void theStayCosts(int euros) {
        assertEquals(BigDecimal.valueOf(euros).setScale(2), context.quotedPrice());
    }
}
