package com.example.hotel;

public class BookingRefusedException extends RuntimeException {

    public BookingRefusedException(String reason) {
        super(reason);
    }
}
