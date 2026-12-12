Feature: Transfers between accounts
  As an account holder
  I want to send money from my account to someone else's
  So that I can pay people without handling cash

  Background:
    Given the following accounts:
      | account | holder | currency | balance |
      | A-100   | Alice  | EUR      | 2000.00 |
      | B-200   | Bob    | EUR      | 300.00  |

  Rule: A transfer moves the amount from the sender's account to the receiver's

    @smoke
    Scenario: The money leaves one account and reaches the other
      When "Alice" transfers 150.00 to "Bob"
      Then the transfer is accepted
      And the balance of "Alice" is 1850.00
      And the balance of "Bob" is 450.00

    Scenario: A transfer cannot be larger than the balance
      When "Bob" transfers 300.01 to "Alice"
      Then the transfer is refused with "Insufficient funds in account B-200"
      And the balance of "Bob" is 300.00

    Scenario: The whole balance can be sent
      When "Bob" transfers 300.00 to "Alice"
      Then the transfer is accepted
      And the balance of "Bob" is 0.00

  Rule: An account cannot send more in one day than its daily limit

    Background:
      Given the daily transfer limit of "Alice" is 1000.00

    Scenario Outline: What is left of the daily limit can still be sent
      Given "Alice" has already sent <already sent> to "Bob" today
      When "Alice" transfers <amount> to "Bob"
      Then the transfer is accepted
      And the balance of "Alice" is <balance>

      Examples:
        | already sent | amount | balance |
        | 200.00       | 800.00 | 1000.00 |
        | 600.00       | 400.00 | 1000.00 |
        | 999.99       | 0.01   | 1000.00 |

    @smoke
    Scenario: A transfer over what is left of the limit is refused
      Given "Alice" has already sent 600.00 to "Bob" today
      When "Alice" transfers 400.01 to "Bob"
      Then the transfer is refused with "Daily limit of 1000.00 EUR exceeded: 400.00 EUR left today"
      And the balance of "Alice" is 1400.00

    @smoke @slow
    Scenario: Many small transfers add up to the limit
      When "Alice" makes 100 transfers of 10.00 to "Bob"
      Then the balance of "Alice" is 1000.00
      When "Alice" transfers 0.01 to "Bob"
      Then the transfer is refused with "Daily limit of 1000.00 EUR exceeded: 0.00 EUR left today"
