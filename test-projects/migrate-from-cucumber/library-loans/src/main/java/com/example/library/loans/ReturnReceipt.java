package com.example.library.loans;

import java.time.LocalDate;

/** Given to a member who brings a book back. */
public record ReturnReceipt(Loan loan, LocalDate returnedOn, long daysLate) {
}
