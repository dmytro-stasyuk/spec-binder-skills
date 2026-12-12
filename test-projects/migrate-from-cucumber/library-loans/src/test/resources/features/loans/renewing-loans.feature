@loans
Feature: Renewing loans

  As a library member
  I want to keep a book for longer than two weeks
  So that I can finish reading it

  A librarian approves or rejects each renewal. A renewal adds two weeks to the due date.

  Background:
    Given the catalog holds these books:
      | title | author        | genre           | rating |
      | Dune  | Frank Herbert | science-fiction | 4.6    |
    And Sam is a standard member
    And Sam has borrowed 'Dune'

  Scenario: The librarian approves a renewal
    Given the loan of 'Dune' falls due tomorrow
    When the member asks to renew 'Dune'
    And the librarian approves the renewal
    Then the loan of 'Dune' is due in 15 days

  Scenario: The librarian rejects a renewal
    Given the loan of 'Dune' falls due tomorrow
    When the member asks to renew 'Dune'
    And the librarian rejects the renewal
    Then the loan of 'Dune' is due tomorrow

  Scenario: An overdue loan cannot be renewed
    Given the loan of 'Dune' fell due 3 days ago
    When the member asks to renew 'Dune'
    Then the renewal is refused because "overdue loans cannot be renewed"
    And the loan of 'Dune' is overdue

  Scenario: A returned book cannot be renewed
    Given Sam has returned 'Dune'
    When the member asks to renew 'Dune'
    Then the renewal is refused because "the book has already been returned"
    And the loan of 'Dune' is returned

  Scenario: A loan can be renewed twice at most
    Given the loan of 'Dune' has been renewed 2 times
    When the member asks to renew 'Dune'
    Then the renewal is refused because "a loan can only be renewed 2 times"

  Scenario: Renewing from the mobile app
    When the member renews 'Dune' in the mobile app
    Then the loan of 'Dune' is due in 28 days
