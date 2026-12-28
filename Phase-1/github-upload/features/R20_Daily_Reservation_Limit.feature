Feature: Daily Reservation Limit
  As the parking operator
  I want to limit reservations per user per day
  So that I share spots fairly

  Scenario: Allow the third reservation of the day
    Given a customer with 2 reservations created today
    When the customer makes another reservation
    Then the reservation is allowed
    And 0 reservations remain for today

  Scenario: Reject the fourth reservation of the day
    Given a customer with 3 reservations created today
    When the customer makes another reservation
    Then no reservation is saved
    And the message "Daily reservation limit reached (3)" is shown
