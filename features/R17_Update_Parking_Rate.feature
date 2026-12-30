Feature: Update Parking Rate
  As an administrator
  I want to change an hourly rate
  So that I keep prices current

  Scenario: Update to a valid rate
    Given a signed-in administrator
    When the rate 2.50 JOD is submitted
    Then the rate is saved
    And the message "Rate updated" is shown

  Scenario: Reject a rate outside the range
    Given a signed-in administrator
    When the rate 10.01 JOD is submitted
    Then the rate is unchanged
    And the message "Rate must be 0.25-10.00 JOD" is shown

  Scenario: Refuse a customer
    Given a signed-in customer
    When the customer submits a rate
    Then the rate is unchanged
    And the message "Administrator permission required" is shown
