package com.example.hotel;

import java.util.Objects;

public final class Booking {

    private final String reference;
    private final String guest;
    private final Room room;
    private final Stay stay;
    private final int guests;
    private BookingStatus status = BookingStatus.CONFIRMED;

    public Booking(String reference, String guest, Room room, Stay stay, int guests) {
        this.reference = Objects.requireNonNull(reference, "reference");
        this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.stay = Objects.requireNonNull(stay, "stay");
        this.guests = guests;
    }

    public String reference() {
        return reference;
    }

    public String guest() {
        return guest;
    }

    public Room room() {
        return room;
    }

    public Stay stay() {
        return stay;
    }

    public int guests() {
        return guests;
    }

    public BookingStatus status() {
        return status;
    }

    public boolean isActive() {
        return status == BookingStatus.CONFIRMED;
    }

    void cancel() {
        status = BookingStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "%s: %s, room %d, %s to %s, %d guest(s), %s".formatted(
                reference, guest, room.number(), stay.checkIn(), stay.checkOut(), guests, status);
    }
}
