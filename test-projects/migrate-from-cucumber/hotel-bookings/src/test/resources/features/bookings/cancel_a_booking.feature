Feature: Cancel a booking
  As a guest whose plans have changed
  I want to cancel my booking
  So that the room is freed and I pay no more than the cancellation policy says

  A booking cancelled 7 days or more before check-in is cancelled free of charge.
  Cancelled any later, the first night of the stay is charged.

  Background:
    Given the hotel has these rooms:
      | number | type     | sleeps |
      | 101    | Standard | 2      |
      | 201    | Deluxe   | 3      |
    And these bookings:
      | reference | guest        | room | check-in   | nights | guests |
      | BK-1001   | Alice Martin | 101  | 2027-05-03 | 3      | 2      |
      | BK-1002   | Bob Stone    | 201  | 2027-08-14 | 2      | 1      |

  Scenario: Cancelling a week or more before check-in is free
    When booking "BK-1001" is cancelled on "2027-04-26"
    Then the guest is charged 0 euros

  Scenario: Cancelling less than a week before check-in costs the first night
    When booking "BK-1001" is cancelled on "2027-04-30"
    Then the guest is charged 100 euros

  Scenario: The first night is charged at the rate of its season
    When booking "BK-1002" is cancelled on "2027-08-10"
    Then the guest is charged 200 euros

  Scenario: A cancelled room can be booked again
    When booking "BK-1001" is cancelled on "2027-04-20"
    And "Carol White" books room 101 from "2027-05-03" for 2 nights
    Then the booking is confirmed

  Scenario: The guest is sent a confirmation of the cancellation
    When booking "BK-1001" is cancelled on "2027-04-30"
    Then the guest is sent this confirmation:
      """
      Dear Alice Martin,

      Your booking BK-1001 for room 101, from 3 May 2027 to 6 May 2027, has been cancelled.
      As you cancelled less than 7 days before check-in, the first night is charged: 100 euros.
      """

  @manual
  Scenario: The front desk sees a cancellation made on the day of arrival
    Given a guest is due to arrive today
    When the guest phones the front desk to cancel the booking
    Then the room shows as free on the front desk's room plan
