package com.example.hotel;

import java.time.LocalDate;
import java.time.Month;

/** High season runs from 1 July to 31 August; the rest of the year is low season. */
public enum Season {
    LOW,
    HIGH;

    public static Season of(LocalDate night) {
        Month month = night.getMonth();
        return month == Month.JULY || month == Month.AUGUST ? HIGH : LOW;
    }
}
