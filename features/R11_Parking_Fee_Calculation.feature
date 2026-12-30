Feature: Parking Fee Calculation
  As a customer
  I want to be charged by started hour
  So that I can know the price

  Scenario: Charge one hour for 60 minutes
    Given an hourly rate of 1.00 JOD
    When the fee for 60 minutes is calculated
    Then the fee is 1.00 JOD
    And the fee has two decimal places

  Scenario: Charge two hours for 61 minutes
    Given an hourly rate of 1.00 JOD
    When the fee for 61 minutes is calculated
    Then the fee is 2.00 JOD
    And the started hour is charged in full

  Scenario: Reject invalid minutes
    Given an hourly rate of 1.00 JOD
    When the fee for 0 minutes is calculated
    Then no fee is produced
    And the message "Minutes must be 1-1440" is shown

  Scenario: Reject a missing or zero rate
    Given an hourly rate of 0 JOD
    When the fee is calculated
    Then no fee is produced
    And the message "Hourly rate must be positive" is shown
