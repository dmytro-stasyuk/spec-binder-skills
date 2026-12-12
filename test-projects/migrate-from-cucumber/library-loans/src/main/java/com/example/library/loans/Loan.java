package com.example.library.loans;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One book lent to one member. */
public class Loan {

    private final String cardNumber;
    private final String title;
    private final LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;
    private int renewals;

    Loan(String cardNumber, String title, LocalDate borrowedOn, LocalDate dueOn) {
        this.cardNumber = cardNumber;
        this.title = title;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
    }

    public String cardNumber() {
        return cardNumber;
    }

    public String title() {
        return title;
    }

    public LocalDate borrowedOn() {
        return borrowedOn;
    }

    public LocalDate dueOn() {
        return dueOn;
    }

    public int renewals() {
        return renewals;
    }

    public boolean isReturned() {
        return returnedOn != null;
    }

    public LoanStatus statusOn(LocalDate day) {
        if (returnedOn != null) {
            return LoanStatus.RETURNED;
        }
        return day.isAfter(dueOn) ? LoanStatus.OVERDUE : LoanStatus.ACTIVE;
    }

    /** Days between the due date and the day the book came back; 0 when it came back in time. */
    public long daysLateOn(LocalDate returnDay) {
        return Math.max(0, ChronoUnit.DAYS.between(dueOn, returnDay));
    }

    void renew(int days) {
        dueOn = dueOn.plusDays(days);
        renewals++;
    }

    void changeDueDate(LocalDate newDueDate) {
        dueOn = newDueDate;
    }

    void markReturned(LocalDate day) {
        returnedOn = day;
    }

    @Override
    public String toString() {
        return title + " lent to " + cardNumber + " on " + borrowedOn + ", due " + dueOn
                + (returnedOn != null ? ", returned " + returnedOn : "")
                + (renewals > 0 ? ", renewed " + renewals + "x" : "");
    }
}
