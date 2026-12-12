Feature: Book a room
  As a guest planning a trip
  I want to book a room for the nights of my stay
  So that I know I have a bed when I arrive

  Background:
    Given the hotel has these rooms:
      | number | type     | sleeps |
      | 101    | Standard | 2      |
      | 102    | Standard | 2      |
      | 201    | Deluxe   | 3      |
      | 301    | Suite    | 4      |

  Rule: A room can be booked only when it is free for every night of the stay

    Scenario: Book a room that is free
      When "Alice Martin" books room 201 from "2027-03-10" for 3 nights
      Then the booking is confirmed
      And the stay ends on "2027-03-13"

    Scenario: A room taken for one of the nights cannot be booked
      Given "Bob Stone" has booked room 201 from "2027-03-10" for 4 nights
      When "Alice Martin" books room 201 from "2027-03-12" for 2 nights
      Then the booking is refused because "room 201 is taken on 2027-03-12"

    Scenario: A stay can start on the day the previous guest leaves
      Given "Bob Stone" has booked room 201 from "2027-03-10" for 2 nights
      When "Alice Martin" books room 201 from "2027-03-12" for 2 nights
      Then the booking is confirmed

    Scenario: Only the rooms free for the whole stay are offered
      Given "Bob Stone" has booked room 101 from "2027-03-08" for 3 nights
      When a guest looks for a room from "2027-03-10" for 2 nights
      Then these rooms are offered:
        | number | type     |
        | 102    | Standard |
        | 201    | Deluxe   |
        | 301    | Suite    |

  Rule: A room must sleep every guest of the booking

    Scenario: A room is booked for as many guests as it sleeps
      When "Alice Martin" books room 101 for 2 guests from "2027-03-10" for 3 nights
      Then the booking is confirmed

    Scenario: A room is not booked for more guests than it sleeps
      When "Alice Martin" books room 101 for 3 guests from "2027-03-10" for 3 nights
      Then the booking is refused because "room 101 sleeps 2 guests, not 3"
