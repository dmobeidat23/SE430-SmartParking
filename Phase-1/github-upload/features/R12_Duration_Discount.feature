Feature: Duration Discount
  As a customer
  I want to receive a discount for long stays
  So that I can pay less

  Scenario: No discount below 5 hours
    Given a fee of 10.00 JOD
    When the stay is 4 hours
    Then the price is 10.00 JOD
    And no discount is applied

  Scenario: Ten percent from 5 hours
    Given a fee of 10.00 JOD
    When the stay is 5 hours
    Then the price is 9.00 JOD
    And a 10% discount is applied

  Scenario: Twenty percent from 10 hours
    Given a fee of 10.00 JOD
    When the stay is 10 hours
    Then the price is 8.00 JOD
    And a 20% discount is applied

  Scenario: Reject invalid hours
    Given a fee of 10.00 JOD
    When the stay is 25 hours
    Then no price is produced
    And the message "Hours must be 1-24" is shown
