package com.example.hotel.steps;

import com.example.hotel.Room;
import com.example.hotel.RoomType;
import com.example.hotel.Stay;
import io.cucumber.java.DataTableType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class RoomSteps {

    private final BookingContext context;

    public RoomSteps(BookingContext context) {
        this.context = context;
    }

    @DataTableType
    public Room room(Map<String, String> row) {
        return new Room(
                Integer.parseInt(row.get("number")),
                RoomType.named(row.get("type")),
                Integer.parseInt(row.get("sleeps")));
    }

    @Given("the hotel has these rooms:")
    public void theHotelHasTheseRooms(List<Room> rooms) {
        rooms.forEach(context.hotel()::addRoom);
    }

    @Given("room {int} is closed for repairs from {string} for {int} nights")
    public void roomIsClosedForRepairs(int roomNumber, String from, int nights) {
        Room room = context.hotel().room(roomNumber);
        context.bookingService().book("Maintenance", roomNumber, new Stay(LocalDate.parse(from), nights), room.sleeps());
    }

    @When("a guest looks for a room from {string} for {int} nights")
    public void aGuestLooksForARoom(String checkIn, int nights) {
        context.roomsOffered(context.availability().freeRooms(new Stay(LocalDate.parse(checkIn), nights)));
    }

    @Then("these rooms are offered:")
    public void theseRoomsAreOffered(List<Map<String, String>> expected) {
        List<Map<String, String>> offered = context.offeredRooms().stream()
                .map(room -> Map.of(
                        "number", String.valueOf(room.number()),
                        "type", room.type().displayName()))
                .toList();
        assertEquals(expected, offered);
    }
}
