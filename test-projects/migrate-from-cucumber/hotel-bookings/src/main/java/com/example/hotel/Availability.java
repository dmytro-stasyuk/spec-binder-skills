package com.example.hotel;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Which rooms are free on which nights. A cancelled booking no longer takes its room. */
public class Availability {

    private final Hotel hotel;

    public Availability(Hotel hotel) {
        this.hotel = hotel;
    }

    public boolean isFree(Room room, Stay stay) {
        return firstTakenNight(room, stay).isEmpty();
    }

    /** The first night of the stay on which the room is already booked, if any. */
    public Optional<LocalDate> firstTakenNight(Room room, Stay stay) {
        List<Booking> bookings = hotel.activeBookingsOf(room);
        return stay.nightDates().stream()
                .filter(night -> bookings.stream().anyMatch(booking -> booking.stay().includesNightOf(night)))
                .findFirst();
    }

    public List<Room> freeRooms(Stay stay) {
        return hotel.rooms().stream()
                .filter(room -> isFree(room, stay))
                .toList();
    }
}
