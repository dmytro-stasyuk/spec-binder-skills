package com.example.hotel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The hotel's rooms and the bookings made for them. */
public class Hotel {

    private final Map<Integer, Room> rooms = new LinkedHashMap<>();
    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    public void addRoom(Room room) {
        if (rooms.putIfAbsent(room.number(), room) != null) {
            throw new IllegalArgumentException("Room " + room.number() + " already exists");
        }
    }

    public Room room(int number) {
        Room room = rooms.get(number);
        if (room == null) {
            throw new IllegalArgumentException("The hotel has no room " + number);
        }
        return room;
    }

    public List<Room> rooms() {
        return List.copyOf(rooms.values());
    }

    public void addBooking(Booking booking) {
        if (bookings.putIfAbsent(booking.reference(), booking) != null) {
            throw new IllegalArgumentException("Booking " + booking.reference() + " already exists");
        }
    }

    public Optional<Booking> booking(String reference) {
        return Optional.ofNullable(bookings.get(reference));
    }

    public List<Booking> bookings() {
        return List.copyOf(bookings.values());
    }

    public List<Booking> activeBookingsOf(Room room) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.isActive() && booking.room().number() == room.number()) {
                result.add(booking);
            }
        }
        return result;
    }
}
