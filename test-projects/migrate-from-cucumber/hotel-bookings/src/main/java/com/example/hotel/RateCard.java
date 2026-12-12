package com.example.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

/** The nightly rate of each room type, in euros, in low and in high season. */
public class RateCard {

    private final Map<RoomType, BigDecimal> lowSeason = new EnumMap<>(RoomType.class);
    private final Map<RoomType, BigDecimal> highSeason = new EnumMap<>(RoomType.class);

    public static RateCard standardRates() {
        RateCard rates = new RateCard();
        rates.setRates(RoomType.STANDARD, new BigDecimal("100"), new BigDecimal("130"));
        rates.setRates(RoomType.DELUXE, new BigDecimal("160"), new BigDecimal("200"));
        rates.setRates(RoomType.SUITE, new BigDecimal("250"), new BigDecimal("320"));
        return rates;
    }

    public void setRates(RoomType type, BigDecimal lowSeasonRate, BigDecimal highSeasonRate) {
        lowSeason.put(type, lowSeasonRate);
        highSeason.put(type, highSeasonRate);
    }

    public BigDecimal nightlyRate(RoomType type, LocalDate night) {
        Map<RoomType, BigDecimal> rates = Season.of(night) == Season.HIGH ? highSeason : lowSeason;
        BigDecimal rate = rates.get(type);
        if (rate == null) {
            throw new IllegalStateException("No rate for a " + type.displayName() + " room on " + night);
        }
        return rate;
    }
}
