package com.example.library.members;

/** Thrown when a visitor cannot be registered; the message says why. */
public class RegistrationRefusedException extends RuntimeException {

    public RegistrationRefusedException(String reason) {
        super(reason);
    }
}
