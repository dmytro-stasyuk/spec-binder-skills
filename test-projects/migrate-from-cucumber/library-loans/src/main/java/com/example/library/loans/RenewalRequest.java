package com.example.library.loans;

/** A member's request to keep a book longer, waiting for a librarian to approve or reject it. */
public final class RenewalRequest {

    public enum Decision { PENDING, APPROVED, REJECTED }

    private final Loan loan;
    private Decision decision = Decision.PENDING;

    RenewalRequest(Loan loan) {
        this.loan = loan;
    }

    public Loan loan() {
        return loan;
    }

    public Decision decision() {
        return decision;
    }

    void decide(Decision decision) {
        if (this.decision != Decision.PENDING) {
            throw new IllegalStateException("The renewal of " + loan.title() + " was already " + this.decision);
        }
        this.decision = decision;
    }
}
