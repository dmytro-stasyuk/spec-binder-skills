package com.example.hotel;

import java.util.Objects;

public record Room(int number, RoomType type, int sleeps) {

    public Room {
        Objects.requireNonNull(type, "type");
        if (sleeps < 1) {
            throw new IllegalArgumentException("A room sleeps at least one guest");
        }
    }
}
