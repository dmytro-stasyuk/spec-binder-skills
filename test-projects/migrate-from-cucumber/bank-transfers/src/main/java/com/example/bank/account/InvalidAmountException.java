package com.example.bank.account;

/** An amount that is zero or negative where a positive one is needed. */
public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
