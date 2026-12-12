package com.example.library.catalog;

/** One line of the availability report: how many copies of a book are on the shelf and on loan. */
public record AvailabilityLine(String title, int available, int onLoan) {
}
