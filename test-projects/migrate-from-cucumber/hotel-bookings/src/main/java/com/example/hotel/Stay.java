package com.example.hotel;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** The nights a guest spends at the hotel, from the check-in date to the morning of check-out. */
public record Stay(LocalDate checkIn, int nights) {

    public Stay {
        Objects.requireNonNull(checkIn, "checkIn");
        if (nights < 1) {
            throw new IllegalArgumentException("A stay lasts at least one night");
        }
    }

    public LocalDate checkOut() {
        return checkIn.plusDays(nights);
    }

    /** The date of each night of the stay. */
    public List<LocalDate> nightDates() {
        return checkIn.datesUntil(checkOut()).toList();
    }

    public boolean includesNightOf(LocalDate date) {
        return !date.isBefore(checkIn) && date.isBefore(checkOut());
    }
}
