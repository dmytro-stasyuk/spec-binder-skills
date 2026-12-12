package com.example.hotel;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator(RateCard.standardRates());

    @Test
    public void eachNightIsPricedAtTheRateOfItsSeason() {
        Stay acrossTheStartOfHighSeason = new Stay(LocalDate.of(2027, 6, 30), 2);

        assertEquals(new BigDecimal("360.00"), calculator.price(RoomType.DELUXE, acrossTheStartOfHighSeason));
    }

    @Test
    public void aStayOfSevenNightsGetsTenPercentOff() {
        Stay week = new Stay(LocalDate.of(2027, 2, 1), 7);

        assertEquals(new BigDecimal("1575.00"), calculator.price(RoomType.SUITE, week));
    }

    @Test
    public void aStayOfSixNightsPaysTheFullPrice() {
        Stay sixNights = new Stay(LocalDate.of(2027, 2, 1), 6);

        assertEquals(new BigDecimal("600.00"), calculator.price(RoomType.STANDARD, sixNights));
    }
}
