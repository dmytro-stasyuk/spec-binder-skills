@fines
Feature: Overdue fines

  As the library
  I want members to pay a small fine when they bring a book back late
  So that books come back in time for the next reader

  Background:
    Given the catalog holds these books:
      | title       | author         | genre           | rating |
      | Dune        | Frank Herbert  | science-fiction | 4.6    |
      | Neuromancer | William Gibson | science-fiction | 4.2    |
      | The Hobbit  | J.R.R. Tolkien | fantasy         | 4.8    |

  Rule: A fine starts after two days of grace, at 0.25 a day

    Scenario Outline: Returning a book late
      Given Sam is a standard member
      When the member returns 'Dune' <days late> days late
      Then the member owes <fine> in fines

      Examples:
        | days late | fine |
        | 2         | 0.00 |
        | 3         | 0.25 |
        | 10        | 2.00 |

    Scenario: Returning a book one day late is free
      Given Sam is a standard member
      When the member returns 'Neuromancer' 1 day late
      Then the member owes 0.00 in fines

    Scenario: Returning several books late
      Given Sam is a standard member
      And the member returned these books late:
        | title       | days late |
        | Dune        | 4         |
        | Neuromancer | 12        |
      Then the member owes 3.00 in fines

  Rule: The fine for one book never exceeds 10.00

    Scenario: A book returned months late
      Given Sam is a standard member
      When the member returns 'The Hobbit' 90 days late
      Then the member owes 10.00 in fines

  Rule: Students pay half the fine, rounded to the nearest cent

    Scenario: A student returns a book a week late
      Given Sam is a student member
      When the member returns 'Dune' 7 days late
      Then the member owes 0.63 in fines

  Rule: Only an administrator can waive a fine

    Background:
      Given Sam is a standard member
      And the member returned 'Dune' 8 days late

    @admin
    Scenario: The head librarian waives a fine
      When the librarian waives the member's fines
      Then the member owes 0.00 in fines

    Scenario: Front-desk staff cannot waive a fine
      When the librarian waives the member's fines
      Then the waiver is refused
      And the member owes 1.50 in fines
