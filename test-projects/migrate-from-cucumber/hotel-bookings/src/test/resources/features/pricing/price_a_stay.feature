Feature: Price a stay
  As a guest choosing a room
  I want to know what my stay will cost before I book
  So that I can choose a room I can afford

  High season runs from 1 July to 31 August. The rest of the year is low season.

  Background:
    Given these nightly rates in euros:
      | room type | low season | high season |
      | Standard  | 100        | 130         |
      | Deluxe    | 160        | 200         |
      | Suite     | 250        | 320         |

  Rule: Each night costs the rate of the season it falls in

    Scenario: A stay in low season
      When a guest asks the price of a "Standard" room from "2027-03-10" for 3 nights
      Then the stay costs 300 euros

    Scenario: A stay in high season
      When a guest asks the price of a "Deluxe" room from "2027-07-10" for 2 nights
      Then the stay costs 400 euros

    Scenario: A stay that runs into high season
      When a guest asks the price of a "Standard" room from "2027-06-29" for 4 nights
      Then the stay costs 460 euros

  Rule: Stays of 7 nights or more get 10% off

    Scenario Outline: The discount starts on a stay of 7 nights
      When a guest asks the price of a "<room type>" room from "2027-03-01" for <nights> nights
      Then the stay costs <price> euros

      Examples:
        | room type | nights | price |
        | Standard  | 6      | 600   |
        | Standard  | 7      | 630   |
        | Suite     | 10     | 2250  |

    Scenario: The discount is given in high season too
      When a guest asks the price of a "Deluxe" room from "2027-07-20" for 7 nights
      Then the stay costs 1260 euros
