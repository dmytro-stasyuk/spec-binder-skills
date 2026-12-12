package com.example.hotel;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AvailabilityTest {

    private final Hotel hotel = new Hotel();
    private final Availability availability = new Availability(hotel);
    private Room room;

    @Before
    public void setUp() {
        room = new Room(101, RoomType.STANDARD, 2);
        hotel.addRoom(room);
        hotel.addBooking(new Booking("BK-1", "Bob Stone", room, new Stay(LocalDate.of(2027, 3, 10), 2), 1));
    }

    @Test
    public void aRoomBookedForOneOfTheNightsIsNotFree() {
        Stay stay = new Stay(LocalDate.of(2027, 3, 11), 3);

        assertFalse(availability.isFree(room, stay));
        assertEquals(LocalDate.of(2027, 3, 11), availability.firstTakenNight(room, stay).orElseThrow());
    }

    @Test
    public void aRoomIsFreeFromTheDayThePreviousGuestLeaves() {
        assertTrue(availability.isFree(room, new Stay(LocalDate.of(2027, 3, 12), 2)));
    }

    @Test
    public void aCancelledBookingFreesTheRoom() {
        BookingService bookings = new BookingService(hotel, new PriceCalculator(RateCard.standardRates()));
        bookings.cancel("BK-1", LocalDate.of(2027, 3, 1));

        assertTrue(availability.isFree(room, new Stay(LocalDate.of(2027, 3, 10), 2)));
    }
}
