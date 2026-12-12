@fx
Feature: Transfers to accounts in another currency
  As an account holder
  I want to send money to an account held in another currency
  So that I can pay people abroad

  Background:
    Given the following accounts:
      | account | holder | currency | balance |
      | A-100   | Alice  | EUR      | 2000.00 |
      | C-300   | Chen   | USD      | 0.00    |

  Rule: The receiver gets the amount converted at the current exchange rate

    Background:
      Given the exchange rate from "EUR" to "USD" is 1.0850

    @smoke
    Scenario: The amount is converted into the receiver's currency
      When "Alice" transfers 200.00 to "Chen"
      Then the transfer is accepted
      And the balance of "Alice" is 1800.00
      And the balance of "Chen" is 217.00

    Scenario: The converted amount is rounded to the cent
      When "Alice" transfers 33.33 to "Chen"
      Then the balance of "Chen" is 36.16

    Scenario: The rate is looked up for every transfer
      When "Alice" transfers 10.00 to "Chen"
      And "Alice" transfers 20.00 to "Chen"
      Then the exchange rate service was asked 2 times for "EUR" to "USD"

  Rule: The daily limit is counted in the sender's currency

    Scenario: A transfer up to the limit is converted in full
      Given the daily transfer limit of "Alice" is 500.00
      And the exchange rate from "EUR" to "USD" is 1.0850
      When "Alice" transfers 500.00 to "Chen"
      Then the transfer is accepted
      And the balance of "Chen" is 542.50

  Rule: No foreign-currency transfer is made without an exchange rate

    Scenario: The transfer is refused when no rate is available
      Given no exchange rate is available from "EUR" to "USD"
      When "Alice" transfers 200.00 to "Chen"
      Then the transfer is refused with "No exchange rate available from EUR to USD"
      And the balance of "Alice" is 2000.00
      And the balance of "Chen" is 0.00
