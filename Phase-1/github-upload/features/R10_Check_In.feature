Feature: Check In
  As a customer
  I want to check in when I arrive
  So that I can start using my spot

  Scenario: Check in inside the window
    Given a CONFIRMED reservation
    When the customer checks in 15 minutes before the start
    Then the status becomes CHECKED_IN
    And the message "Checked in" is shown

  Scenario: Reject an early check in
    Given a CONFIRMED reservation
    When the customer checks in 16 minutes before the start
    Then the status stays CONFIRMED
    And the message "Too early to check in" is shown

  Scenario: Reject a late check in
    Given a CONFIRMED reservation
    When the customer checks in 31 minutes after the start
    Then the status stays CONFIRMED
    And the message "Check-in window has closed" is shown
