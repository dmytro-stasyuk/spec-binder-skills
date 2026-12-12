Feature: Account balances
  As an account holder
  I want my balance to go up with every deposit
  So that I always know how much money I have

  Background:
    Given the following accounts:
      | account | holder | currency | balance |
      | A-100   | Alice  | EUR      | 500.00  |

  @smoke
  Scenario: A deposit is added to the balance
    When 250.00 is deposited into the account of "Alice"
    Then the balance of "Alice" is 750.00

  Scenario: A deposit must be a positive amount
    When 0.00 is deposited into the account of "Alice"
    Then the deposit is refused with "A deposit must be a positive amount"
    And the balance of "Alice" is 500.00

  @smoke
  Scenario: The balance can be read through the API
    When the client requests the account "A-100"
    Then the API responds with status 200
    And the response body matches:
      """json
      {
        "account": "A-100",
        "holder": "Alice",
        "currency": "EUR",
        "balance": 500.00
      }
      """
