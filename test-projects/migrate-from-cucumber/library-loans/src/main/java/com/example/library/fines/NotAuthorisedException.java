package com.example.library.fines;

/** Thrown when a member of staff tries something their role does not allow. */
public class NotAuthorisedException extends RuntimeException {

    public NotAuthorisedException(String reason) {
        super(reason);
    }
}
