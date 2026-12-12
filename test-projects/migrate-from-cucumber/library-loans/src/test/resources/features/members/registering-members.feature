@members
Feature: Registering members

  As a visitor
  I want to register for a library card
  So that I can borrow books

  Rule: Visitors register by sending their profile from the website

    Scenario: Registering as a student
      When a visitor registers with this profile:
        """json
        {
          "name": "Ada Lovelace",
          "email": "ada@example.com",
          "tier": "student"
        }
        """
      Then the library card shows:
        | card number | C-0001       |
        | name        | Ada Lovelace |
        | tier        | student      |
        | loan limit  | 5            |

    Scenario: A profile without a valid email address is turned away
      When a visitor registers with this profile:
        """json
        {
          "name": "Charles Babbage",
          "email": "charles at example dot com",
          "tier": "standard"
        }
        """
      Then the registration is refused because "the email address is not valid"

  Rule: The card shows a middle name as its initial

    Scenario Outline: Printing the member's name on the card
      When a visitor registers as "<first name>" "<middle name>" "<last name>"
      Then the name on the card is "<name on card>"

      Examples:
        | first name | middle name | last name | name on card    |
        | Ada        | King        | Lovelace  | Ada K. Lovelace |
        | Alan       |             | Turing    | Alan Turing     |
        | Grace      | Brewster    | Hopper    | Grace B. Hopper |
