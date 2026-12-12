package com.example.library.steps;

import com.example.library.catalog.Book;
import com.example.library.catalog.Catalog;
import com.example.library.loans.Loan;
import com.example.library.loans.LoanDesk;
import com.example.library.loans.LoanRefusedException;
import com.example.library.loans.LoanStatus;
import com.example.library.loans.RenewalRefusedException;
import com.example.library.loans.RenewalRequest;
import com.example.library.members.Member;
import com.example.library.support.LibraryWorld;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoanStepDefinitions {

    private final LibraryWorld world;
    private final LoanDesk desk;
    private final Catalog catalog;
    private RenewalRequest renewal;

    public LoanStepDefinitions(LibraryWorld world, LoanDesk desk, Catalog catalog) {
        this.world = world;
        this.desk = desk;
        this.catalog = catalog;
    }

    @Given("the member has {int} book(s) on loan")
    public void theMemberHasBooksOnLoan(int books) {
        String cardNumber = world.member().cardNumber();
        for (int i = 1; i <= books; i++) {
            String title = "Earlier loan " + i;
            catalog.add(new Book(title, "Various", "general", 3.0));
            desk.checkOut(cardNumber, title, world.today().minusDays(3));
        }
    }

    @Given("{word} has borrowed {string}")
    public void hasBorrowed(String name, String title) {
        borrow(world.member(name), title);
        if (world.lastRefusal() != null) {
            throw new IllegalStateException("Could not set up the loan: " + world.lastRefusal().getMessage());
        }
    }

    @When("the member borrows {string}")
    public void theMemberBorrows(String title) {
        borrow(world.member(), title);
    }

    @Given("{word} has returned {string}")
    public void hasReturned(String name, String title) {
        desk.returnBook(world.member(name).cardNumber(), title, world.today());
    }

    @Given("the loan of {string} falls/fell due {relativeDate}")
    public void theLoanFallsDue(String title, LocalDate dueDate) {
        desk.changeDueDate(loanOf(title), dueDate);
    }

    @Given("the loan of {string} has been renewed {int} time(s)")
    public void theLoanHasBeenRenewed(String title, int times) {
        for (int i = 0; i < times; i++) {
            desk.approve(desk.requestRenewal(loanOf(title), world.today()));
        }
    }

    @When("the member asks to renew {string}")
    public void theMemberAsksToRenew(String title) {
        try {
            renewal = desk.requestRenewal(loanOf(title), world.today());
        } catch (RenewalRefusedException e) {
            world.refused(e);
        }
    }

    @When("^the librarian (approves|rejects) the renewal$")
    public void theLibrarianDecidesOnTheRenewal(String decision) {
        assertNotNull(renewal, "No renewal is waiting for a decision");
        if (decision.equals("approves")) {
            desk.approve(renewal);
        } else {
            desk.reject(renewal);
        }
    }

    @When("the member renews {string} in the mobile app")
    public void theMemberRenewsInTheMobileApp(String title) {
        throw new PendingException("Renewing in the mobile app is not built yet");
    }

    @Then("the loan of {string} is {loanStatus}")
    public void theLoanIs(String title, LoanStatus status) {
        assertEquals(status, loanOf(title).statusOn(world.today()));
    }

    @Then("the loan of {string} is due {relativeDate}")
    public void theLoanIsDue(String title, LocalDate dueDate) {
        assertEquals(dueDate, loanOf(title).dueOn());
    }

    @Then("{word} is borrowing {int} book(s)")
    public void isBorrowing(String name, int books) {
        assertEquals(books, desk.activeLoansOf(world.member(name).cardNumber()).size());
    }

    @Then("the loan/renewal/registration is refused because {string}")
    public void isRefusedBecause(String reason) {
        assertNotNull(world.lastRefusal(), "Nothing was refused");
        assertEquals(reason, world.lastRefusal().getMessage());
    }

    @Then("the member has no overdue loans")
    public void theMemberHasNoOverdueLoans() {
        assertTrue(desk.activeLoansOf(world.member().cardNumber()).stream()
                .noneMatch(loan -> loan.statusOn(world.today()) == LoanStatus.OVERDUE));
    }

    private void borrow(Member member, String title) {
        try {
            desk.checkOut(member.cardNumber(), title, world.today());
        } catch (LoanRefusedException e) {
            world.refused(e);
        }
    }

    private Loan loanOf(String title) {
        return desk.latestLoan(world.member().cardNumber(), title);
    }
}
