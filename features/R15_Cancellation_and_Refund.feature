Feature: Cancellation and Refund
  As a customer
  I want to cancel a reservation
  So that I can get money back

  Scenario: Full refund one day before
    Given a CONFIRMED reservation paid 20.00 JOD
    When the customer cancels 1440 minutes before the start
    Then the status becomes CANCELLED
    And the refund is 20.00 JOD

  Scenario: Half refund from two hours before
    Given a CONFIRMED reservation paid 20.00 JOD
    When the customer cancels 120 minutes before the start
    Then the status becomes CANCELLED
    And the refund is 10.00 JOD

  Scenario: No refund under two hours
    Given a CONFIRMED reservation paid 20.00 JOD
    When the customer cancels 119 minutes before the start
    Then the status becomes CANCELLED
    And the refund is 0.00 JOD

  Scenario: No cancellation after the start
    Given a CONFIRMED reservation
    When the customer cancels at the start time
    Then the reservation is unchanged
    And the message "Cannot cancel after the start time" is shown
