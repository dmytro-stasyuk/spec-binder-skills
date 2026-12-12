package com.example.library.catalog;

/** Thrown when a copy of a book is asked for while every copy is out on loan. */
public class NoCopyAvailableException extends RuntimeException {

    public NoCopyAvailableException(String title) {
        super("no copy of " + title + " is available");
    }
}
