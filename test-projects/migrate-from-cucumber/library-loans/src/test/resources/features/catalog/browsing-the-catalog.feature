@catalog
Feature: Browsing the catalog

  As a library member
  I want to look through the catalog from home
  So that I know which books to ask for at the desk

  Background:
    Given the catalog holds these books:
      | title                | author            | genre           | rating |
      | Dune                 | Frank Herbert     | science-fiction | 4.6    |
      | Dune Messiah         | Frank Herbert     | science-fiction | 4.1    |
      | Neuromancer          | William Gibson    | science-fiction | 4.2    |
      | The Hobbit           | J.R.R. Tolkien    | fantasy         | 4.8    |
      | A Wizard of Earthsea | Ursula K. Le Guin | fantasy         | 4.3    |

  Scenario: Searching by title
    When the member searches for 'Dune'
    Then the results are, in order:
      | Dune         |
      | Dune Messiah |

  Scenario: Searching by author
    When the member searches for "William Gibson"
    Then the results are, in order:
      | Neuromancer |

  Scenario: Browsing one shelf
    When the member browses the fantasy shelf
    Then the results are, in order:
      | A Wizard of Earthsea |
      | The Hobbit           |

  Scenario: Only the best-rated books
    When the member looks for books rated at least 4.5
    Then the results are, in order:
      | Dune       |
      | The Hobbit |

  # Ranking by rating was taken off the search page. Kept until the product owner decides whether it comes back.
  @ignore
  Scenario: Search results are ranked by rating
    When the member searches for 'Dune'
    Then the results are, in order:
      | Dune         |
      | Dune Messiah |
      | Neuromancer  |

  Scenario: The availability report counts copies on the shelf and on loan
    Given the library has 3 copies of 'Dune'
    And Sam is a standard member
    When the member borrows 'Dune'
    Then the availability report reads:
      | title                | available | on loan |
      | A Wizard of Earthsea | 1         | 0       |
      | Dune                 | 2         | 1       |
      | Dune Messiah         | 1         | 0       |
      | Neuromancer          | 1         | 0       |
      | The Hobbit           | 1         | 0       |

  @smoke
  Scenario: Librarians download the catalog as a spreadsheet
    When the librarian exports the catalog
    Then the export starts with the line "title,author,genre,rating,copies"
    And the export lists 5 books
