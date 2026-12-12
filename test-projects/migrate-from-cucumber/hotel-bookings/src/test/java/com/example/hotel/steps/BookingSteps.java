package com.example.hotel.steps;

import com.example.hotel.Booking;
import com.example.hotel.BookingRefusedException;
import com.example.hotel.BookingStatus;
import com.example.hotel.Stay;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class BookingSteps {

    private final BookingContext context;

    public BookingSteps(BookingContext context) {
        this.context = context;
    }

    @Given("these bookings:")
    public void theseBookings(List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            context.hotel().addBooking(new Booking(
                    row.get("reference"),
                    row.get("guest"),
                    context.hotel().room(Integer.parseInt(row.get("room"))),
                    new Stay(LocalDate.parse(row.get("check-in")), Integer.parseInt(row.get("nights"))),
                    Integer.parseInt(row.get("guests"))));
        }
    }

    @Given("{string} has booked room {int} from {string} for {int} nights")
    public void hasBookedRoom(String guest, int roomNumber, String checkIn, int nights) {
        context.bookingService().book(guest, roomNumber, new Stay(LocalDate.parse(checkIn), nights), 1);
    }

    @When("{string} books room {int} from {string} for {int} nights")
    public void booksRoom(String guest, int roomNumber, String checkIn, int nights) {
        tryToBook(guest, roomNumber, 1, checkIn, nights);
    }

    @When("{string} books room {int} for {int} guests from {string} for {int} nights")
    public void booksRoomForGuests(String guest, int roomNumber, int guests, String checkIn, int nights) {
        tryToBook(guest, roomNumber, guests, checkIn, nights);
    }

    @Then("the booking is confirmed")
    public void theBookingIsConfirmed() {
        BookingRefusedException refusal = context.lastRefusal();
        assertNull("The booking was refused: " + (refusal == null ? "" : refusal.getMessage()), refusal);
        assertEquals(BookingStatus.CONFIRMED, context.lastBooking().status());
    }

    @Then("the stay ends on {string}")
    public void theStayEndsOn(String checkOut) {
        assertEquals(LocalDate.parse(checkOut), context.lastBooking().stay().checkOut());
    }

    @Then("the booking is refused because {string}")
    public void theBookingIsRefusedBecause(String reason) {
        assertNotNull("The booking was confirmed", context.lastRefusal());
        assertEquals(reason, context.lastRefusal().getMessage());
    }

    @When("booking {string} is cancelled on {string}")
    public void bookingIsCancelledOn(String reference, String date) {
        context.bookingCancelled(context.bookingService().cancel(reference, LocalDate.parse(date)));
    }

    @Then("the guest is charged {int} euros")
    public void theGuestIsCharged(int euros) {
        assertEquals(BigDecimal.valueOf(euros).setScale(2), context.lastCancellation().fee());
    }

    @Then("the guest is sent this confirmation:")
    public void theGuestIsSentThisConfirmation(String letter) {
        assertEquals(letter, context.lastCancellation().confirmationLetter());
    }

    private void tryToBook(String guest, int roomNumber, int guests, String checkIn, int nights) {
        try {
            context.bookingMade(context.bookingService()
                    .book(guest, roomNumber, new Stay(LocalDate.parse(checkIn), nights), guests));
        } catch (BookingRefusedException refusal) {
            context.bookingRefused(refusal);
        }
    }
}
