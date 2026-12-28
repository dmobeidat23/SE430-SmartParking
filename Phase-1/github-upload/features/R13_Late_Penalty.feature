Feature: Late Penalty
  As the parking operator
  I want to charge customers who leave late
  So that I keep spots available

  Scenario: No penalty inside the grace period
    Given a reservation that has ended
    When the customer leaves 15 minutes late
    Then the penalty is 0.00 JOD
    And the reservation is completed

  Scenario: Flat penalty up to one hour
    Given a reservation that has ended
    When the customer leaves 16 minutes late
    Then the penalty is 2.00 JOD
    And the reservation is completed

  Scenario: Extra charge after one hour
    Given a reservation that has ended
    When the customer leaves 61 minutes late
    Then the penalty is 3.50 JOD
    And each further started hour adds 1.50 JOD

  Scenario: Reject negative minutes
    Given the penalty calculator
    When the late minutes are -1
    Then no penalty is produced
    And the message "Late minutes cannot be negative" is shown
