package com.example.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record Cancellation(Booking booking, LocalDate cancelledOn, BigDecimal fee) {

    private static final DateTimeFormatter LETTER_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    public String confirmationLetter() {
        String charge = fee.signum() == 0
                ? "You will not be charged."
                : "As you cancelled less than %d days before check-in, the first night is charged: %s euros."
                        .formatted(BookingService.FREE_CANCELLATION_DAYS, fee.stripTrailingZeros().toPlainString());
        return """
                Dear %s,

                Your booking %s for room %d, from %s to %s, has been cancelled.
                %s""".formatted(
                booking.guest(),
                booking.reference(),
                booking.room().number(),
                LETTER_DATE.format(booking.stay().checkIn()),
                LETTER_DATE.format(booking.stay().checkOut()),
                charge);
    }
}
