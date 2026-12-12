package com.example.library.loans;

import com.example.library.catalog.Catalog;
import com.example.library.catalog.NoCopyAvailableException;
import com.example.library.members.Member;
import com.example.library.members.MemberRegistry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/** Lends books to members, takes them back and renews loans. */
public class LoanDesk {

    public static final int LOAN_PERIOD_DAYS = 14;
    public static final int RENEWAL_DAYS = 14;
    public static final int MAX_RENEWALS = 2;

    private final Catalog catalog;
    private final MemberRegistry members;
    private final List<Loan> loans = new ArrayList<>();

    public LoanDesk(Catalog catalog, MemberRegistry members) {
        this.catalog = catalog;
        this.members = members;
    }

    /**
     * Lends a copy of the book to the member.
     *
     * @throws LoanRefusedException when the member is at their loan limit or no copy is on the shelf
     */
    public Loan checkOut(String cardNumber, String title, LocalDate on) {
        Member member = members.get(cardNumber);
        catalog.book(title);
        int limit = member.tier().loanLimit();
        if (activeLoansOf(cardNumber).size() >= limit) {
            throw new LoanRefusedException("the loan limit of " + limit + " books is reached");
        }
        try {
            catalog.lendCopy(title);
        } catch (NoCopyAvailableException e) {
            throw new LoanRefusedException(e.getMessage());
        }
        Loan loan = new Loan(cardNumber, title, on, on.plusDays(LOAN_PERIOD_DAYS));
        loans.add(loan);
        return loan;
    }

    public ReturnReceipt returnBook(String cardNumber, String title, LocalDate on) {
        Loan loan = activeLoansOf(cardNumber).stream()
                .filter(candidate -> candidate.title().equalsIgnoreCase(title))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(cardNumber + " has no loan of " + title));
        loan.markReturned(on);
        catalog.returnCopy(title);
        return new ReturnReceipt(loan, on, loan.daysLateOn(on));
    }

    public RenewalRequest requestRenewal(Loan loan, LocalDate on) {
        if (loan.isReturned()) {
            throw new RenewalRefusedException("the book has already been returned");
        }
        if (loan.statusOn(on) == LoanStatus.OVERDUE) {
            throw new RenewalRefusedException("overdue loans cannot be renewed");
        }
        if (loan.renewals() >= MAX_RENEWALS) {
            throw new RenewalRefusedException("a loan can only be renewed " + MAX_RENEWALS + " times");
        }
        return new RenewalRequest(loan);
    }

    public void approve(RenewalRequest request) {
        request.decide(RenewalRequest.Decision.APPROVED);
        request.loan().renew(RENEWAL_DAYS);
    }

    public void reject(RenewalRequest request) {
        request.decide(RenewalRequest.Decision.REJECTED);
    }

    /** Lets a librarian move a due date, for instance when the library was closed on it. */
    public void changeDueDate(Loan loan, LocalDate newDueDate) {
        loan.changeDueDate(newDueDate);
    }

    /** The member's most recent loan of the book, returned or not. */
    public Loan latestLoan(String cardNumber, String title) {
        return loans.stream()
                .filter(loan -> loan.cardNumber().equals(cardNumber) && loan.title().equalsIgnoreCase(title))
                .max(Comparator.comparing(Loan::borrowedOn))
                .orElseThrow(() -> new NoSuchElementException(cardNumber + " never borrowed " + title));
    }

    public List<Loan> activeLoansOf(String cardNumber) {
        return loans.stream()
                .filter(loan -> loan.cardNumber().equals(cardNumber) && !loan.isReturned())
                .toList();
    }

    public List<Loan> allLoans() {
        return List.copyOf(loans);
    }
}
