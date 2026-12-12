package com.example.hotel.steps;

import com.example.hotel.Availability;
import com.example.hotel.Booking;
import com.example.hotel.BookingRefusedException;
import com.example.hotel.BookingService;
import com.example.hotel.Cancellation;
import com.example.hotel.Hotel;
import com.example.hotel.PriceCalculator;
import com.example.hotel.RateCard;
import com.example.hotel.Room;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/** The state of one scenario, shared by the step classes through PicoContainer. */
public class BookingContext {

    private Hotel hotel;
    private RateCard rateCard;
    private PriceCalculator priceCalculator;
    private BookingService bookingService;

    private Booking lastBooking;
    private BookingRefusedException lastRefusal;
    private Cancellation lastCancellation;
    private List<Room> offeredRooms;
    private BigDecimal quotedPrice;

    public void openHotel() {
        hotel = new Hotel();
        rateCard = RateCard.standardRates();
        priceCalculator = new PriceCalculator(rateCard);
        bookingService = new BookingService(hotel, priceCalculator);
    }

    public Hotel hotel() {
        return hotel;
    }

    public RateCard rateCard() {
        return rateCard;
    }

    public PriceCalculator priceCalculator() {
        return priceCalculator;
    }

    public BookingService bookingService() {
        return bookingService;
    }

    public Availability availability() {
        return new Availability(hotel);
    }

    public Booking lastBooking() {
        return lastBooking;
    }

    public void bookingMade(Booking booking) {
        lastBooking = booking;
        lastRefusal = null;
    }

    public BookingRefusedException lastRefusal() {
        return lastRefusal;
    }

    public void bookingRefused(BookingRefusedException refusal) {
        lastBooking = null;
        lastRefusal = refusal;
    }

    public Cancellation lastCancellation() {
        return lastCancellation;
    }

    public void bookingCancelled(Cancellation cancellation) {
        lastCancellation = cancellation;
    }

    public List<Room> offeredRooms() {
        return offeredRooms;
    }

    public void roomsOffered(List<Room> rooms) {
        offeredRooms = rooms;
    }

    public BigDecimal quotedPrice() {
        return quotedPrice;
    }

    public void priceQuoted(BigDecimal price) {
        quotedPrice = price;
    }

    public String describeBookings() {
        if (hotel == null || hotel.bookings().isEmpty()) {
            return "(no bookings)";
        }
        return hotel.bookings().stream().map(Booking::toString).collect(Collectors.joining("\n"));
    }
}
