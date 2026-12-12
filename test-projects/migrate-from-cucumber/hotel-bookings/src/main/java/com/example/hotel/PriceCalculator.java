package com.example.hotel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Prices a stay: each night at its season's rate, with a discount for long stays. */
public class PriceCalculator {

    public static final int LONG_STAY_NIGHTS = 7;
    public static final BigDecimal LONG_STAY_DISCOUNT = new BigDecimal("0.10");

    private final RateCard rates;

    public PriceCalculator(RateCard rates) {
        this.rates = rates;
    }

    public BigDecimal priceOfNight(RoomType type, LocalDate night) {
        return rates.nightlyRate(type, night).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal price(RoomType type, Stay stay) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal lowSeasonTotal = BigDecimal.ZERO;
        for (LocalDate night : stay.nightDates()) {
            BigDecimal rate = rates.nightlyRate(type, night);
            total = total.add(rate);
            if (Season.of(night) == Season.LOW) {
                lowSeasonTotal = lowSeasonTotal.add(rate);
            }
        }
        if (stay.nights() >= LONG_STAY_NIGHTS) {
            // The long-stay discount is given on low-season nights only.
            total = total.subtract(lowSeasonTotal.multiply(LONG_STAY_DISCOUNT));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
