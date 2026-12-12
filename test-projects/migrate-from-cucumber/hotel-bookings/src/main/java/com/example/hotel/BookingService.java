package com.example.hotel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class BookingService {

    /** A booking cancelled at least this many days before check-in is cancelled free of charge. */
    public static final int FREE_CANCELLATION_DAYS = 7;

    private static final int FIRST_REFERENCE_NUMBER = 1001;

    private final Hotel hotel;
    private final Availability availability;
    private final PriceCalculator priceCalculator;

    public BookingService(Hotel hotel, PriceCalculator priceCalculator) {
        this.hotel = hotel;
        this.availability = new Availability(hotel);
        this.priceCalculator = priceCalculator;
    }

    public Booking book(String guest, int roomNumber, Stay stay, int guests) {
        Room room = hotel.room(roomNumber);
        if (guests > room.sleeps()) {
            throw new BookingRefusedException(
                    "room %d sleeps %d guests, not %d".formatted(room.number(), room.sleeps(), guests));
        }
        Optional<LocalDate> takenNight = availability.firstTakenNight(room, stay);
        if (takenNight.isPresent()) {
            throw new BookingRefusedException("room %d is taken on %s".formatted(room.number(), takenNight.get()));
        }
        Booking booking = new Booking(nextReference(), guest, room, stay, guests);
        hotel.addBooking(booking);
        return booking;
    }

    public Cancellation cancel(String reference, LocalDate cancelledOn) {
        Booking booking = hotel.booking(reference)
                .orElseThrow(() -> new IllegalArgumentException("No booking " + reference));
        if (!booking.isActive()) {
            throw new IllegalStateException("Booking " + reference + " is already cancelled");
        }
        booking.cancel();
        return new Cancellation(booking, cancelledOn, cancellationFee(booking, cancelledOn));
    }

    private BigDecimal cancellationFee(Booking booking, LocalDate cancelledOn) {
        long daysBeforeCheckIn = ChronoUnit.DAYS.between(cancelledOn, booking.stay().checkIn());
        if (daysBeforeCheckIn >= FREE_CANCELLATION_DAYS) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return priceCalculator.priceOfNight(booking.room().type(), booking.stay().checkIn());
    }

    private String nextReference() {
        int number = FIRST_REFERENCE_NUMBER;
        while (hotel.booking("BK-" + number).isPresent()) {
            number++;
        }
        return "BK-" + number;
    }
}
