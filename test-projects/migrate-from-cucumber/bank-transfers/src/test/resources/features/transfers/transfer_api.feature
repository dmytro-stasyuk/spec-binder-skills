Feature: Transfer API
  As the bank's mobile app
  I want to make transfers through the REST API
  So that customers can send money from their phones

  Background:
    Given the following accounts:
      | account | holder | currency | balance |
      | A-100   | Alice  | EUR      | 2000.00 |
      | B-200   | Bob    | EUR      | 300.00  |
      | C-300   | Chen   | USD      | 0.00    |

  @smoke
  Scenario: A valid transfer request is carried out
    When the client posts this transfer request:
      """json
      {
        "fromAccount": "A-100",
        "toAccount": "B-200",
        "amount": 125.50
      }
      """
    Then the API responds with status 201
    And the response body matches:
      """json
      {
        "fromAccount": "A-100",
        "toAccount": "B-200",
        "amount": 125.50,
        "currency": "EUR",
        "status": "COMPLETED"
      }
      """
    And the balance of "Bob" is 425.50

  Scenario: A request without an amount is rejected
    When the client posts this transfer request:
      """json
      {
        "fromAccount": "A-100",
        "toAccount": "B-200"
      }
      """
    Then the API responds with status 400
    And the balance of "Alice" is 2000.00

  Scenario: A transfer over the daily limit is refused
    Given the daily transfer limit of "Alice" is 1000.00
    When the client posts this transfer request:
      """json
      {
        "fromAccount": "A-100",
        "toAccount": "B-200",
        "amount": 1500.00
      }
      """
    Then the API responds with status 422
    And the response body matches:
      """json
      {
        "error": "DAILY_LIMIT_EXCEEDED",
        "message": "Daily transfer limit of 1000.00 EUR exceeded"
      }
      """

  @fx
  Scenario: A transfer into another currency reports the converted amount
    Given the exchange rate from "EUR" to "USD" is 1.0850
    When the client posts this transfer request:
      """json
      {
        "fromAccount": "A-100",
        "toAccount": "C-300",
        "amount": 100.00
      }
      """
    Then the API responds with status 201
    And the response body matches:
      """json
      {
        "amount": 100.00,
        "currency": "EUR",
        "convertedAmount": 108.50,
        "receiverCurrency": "USD"
      }
      """

  Scenario: The transfers of an account can be listed
    Given "Alice" has already sent 50.00 to "Bob" today
    And "Alice" has already sent 70.00 to "Bob" today
    When the client requests the transfers of account "A-100"
    Then the API responds with status 200
    And the response lists 2 transfers
