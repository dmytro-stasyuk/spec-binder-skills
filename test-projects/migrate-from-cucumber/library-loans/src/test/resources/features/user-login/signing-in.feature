@portal
Feature: Signing in to the library portal

  As a member
  I want to sign in to the library portal with my card number and PIN
  So that I can see my loans from home

  Background:
    Given Sam is a standard member
    And the member has set the PIN 4321

  Scenario: Signing in with the right PIN
    When the member signs in with the PIN 4321
    Then the member sees the portal home page

  Scenario: Signing in with a wrong PIN
    When the member signs in with the PIN 1234
    Then the sign-in is rejected with "Card number or PIN is wrong"

  Scenario: Three wrong PINs in a row lock the account
    When the member signs in with the PIN 1234 3 times in a row
    And the member signs in with the PIN 4321
    Then the sign-in is rejected with "Your account is locked. Ask at the loan desk."

  Scenario: A card reported lost cannot be used to sign in
    Given the member has reported the card lost
    When the member signs in with the PIN 4321
    Then the sign-in is rejected with "This card was reported lost. Ask at the loan desk."
