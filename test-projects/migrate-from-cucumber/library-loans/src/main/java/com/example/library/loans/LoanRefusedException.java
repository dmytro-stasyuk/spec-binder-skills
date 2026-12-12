package com.example.library.loans;

/** Thrown when the desk cannot lend a book; the message says why. */
public class LoanRefusedException extends RuntimeException {

    public LoanRefusedException(String reason) {
        super(reason);
    }
}
