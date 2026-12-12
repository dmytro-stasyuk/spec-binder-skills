package com.example.library.steps;

import com.example.library.fines.FineCalculator;
import com.example.library.fines.FineLedger;
import com.example.library.fines.FineTariff;
import com.example.library.fines.NotAuthorisedException;
import com.example.library.loans.LoanDesk;
import com.example.library.loans.ReturnReceipt;
import com.example.library.members.Member;
import com.example.library.support.LibraryWorld;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class FineSteps {

    private final LibraryWorld world;
    private final LoanDesk desk;
    private final FineLedger ledger;
    private FineCalculator fines;

    public FineSteps(LibraryWorld world, LoanDesk desk, FineLedger ledger) {
        this.world = world;
        this.desk = desk;
        this.ledger = ledger;
    }

    @Before
    public void useTheStandardTariff() {
        fines = new FineCalculator(FineTariff.standard());
    }

    @When("the member returns {string} {int} day(s) late")
    public void theMemberReturnsLate(String title, int daysLate) {
        returnLate(title, daysLate);
    }

    @Given("the member returned {string} {int} day(s) late")
    public void theMemberReturnedLate(String title, int daysLate) {
        returnLate(title, daysLate);
    }

    @Given("the member returned these books late:")
    public void theMemberReturnedTheseBooksLate(DataTable books) {
        for (Map<String, String> book : books.asMaps()) {
            returnLate(book.get("title"), Integer.parseInt(book.get("days late")));
        }
    }

    @When("the librarian waives the member's fines")
    public void theLibrarianWaivesTheFines() {
        try {
            ledger.waiveAll(world.member().cardNumber(), world.staffOnDuty());
        } catch (NotAuthorisedException e) {
            world.refused(e);
        }
    }

    @Then("the member owes {bigdecimal} in fines")
    public void theMemberOwes(BigDecimal amount) {
        assertEquals(amount, ledger.outstanding(world.member().cardNumber()));
    }

    @Then("the waiver is refused")
    public void theWaiverIsRefused() {
        assertInstanceOf(NotAuthorisedException.class, world.lastRefusal());
    }

    /** Lends the book so that it falls due {@code daysLate} days ago, takes it back today and charges the fine. */
    private void returnLate(String title, int daysLate) {
        Member member = world.member();
        desk.checkOut(member.cardNumber(), title, world.today().minusDays(LoanDesk.LOAN_PERIOD_DAYS + daysLate));
        ReturnReceipt receipt = desk.returnBook(member.cardNumber(), title, world.today());
        ledger.charge(member.cardNumber(), fines.fineFor(receipt.daysLate(), member.tier()),
                title + " returned " + receipt.daysLate() + " days late");
    }
}
