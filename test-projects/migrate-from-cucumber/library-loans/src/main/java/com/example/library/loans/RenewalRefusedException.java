package com.example.library.loans;

/** Thrown when a loan cannot be renewed; the message says why. */
public class RenewalRefusedException extends RuntimeException {

    public RenewalRefusedException(String reason) {
        super(reason);
    }
}
