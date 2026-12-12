@loans
Feature: Borrowing books

  As a library member
  I want to borrow books at the loan desk
  So that I can read them at home

  Background:
    Given the catalog holds these books:
      | title       | author         | genre           | rating |
      | Dune        | Frank Herbert  | science-fiction | 4.6    |
      | Neuromancer | William Gibson | science-fiction | 4.2    |
      | The Hobbit  | J.R.R. Tolkien | fantasy         | 4.8    |

  Rule: A loan is due back two weeks after the book is borrowed

    @smoke
    Scenario: Borrowing the only copy of a book
      Given Sam is a standard member
      When the member borrows 'Dune'
      Then the loan of 'Dune' is due in 14 days
      And 0 copies of 'Dune' are available

    Scenario: Borrowing one of several copies
      Given the library has 2 copies of 'Neuromancer'
      And Sam is a standard member
      When the member borrows 'Neuromancer'
      Then 1 copy of 'Neuromancer' is available

    Scenario: Nobody can borrow a book whose copies are all out
      Given Alex is a standard member
      And Alex has borrowed 'The Hobbit'
      And Sam is a standard member
      When the member borrows 'The Hobbit'
      Then the loan is refused because "no copy of The Hobbit is available"

  Rule: Members can borrow up to the loan limit of their membership tier

    Scenario Outline: Borrowing within the loan limit
      Given Sam is a <tier> member
      And the member has <on loan> books on loan
      When the member borrows 'Dune'
      Then the loan of 'Dune' is active

      @smoke
      Examples: Current membership tiers
        | tier     | on loan |
        | standard | 2       |
        | student  | 4       |
        | premium  | 9       |

      @wip
      Examples: Family membership, not offered yet
        | tier   | on loan |
        | family | 11      |

    Scenario: A member with one book on loan borrows another
      Given Sam is a standard member
      And the member has 1 book on loan
      When the member borrows 'The Hobbit'
      Then Sam is borrowing 2 books

    Scenario: A member at the loan limit is turned away
      Given Sam is a standard member
      And the member has 3 books on loan
      When the member borrows 'Dune'
      Then the loan is refused because "the loan limit of 3 books is reached"
      And Sam is borrowing 3 books
