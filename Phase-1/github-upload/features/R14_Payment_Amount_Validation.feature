Feature: Payment Amount Validation
  As a customer
  I want to have my payment checked
  So that I can pay correctly

  Scenario: Accept a payment and return change
    Given an amount due of 10.00 JOD
    When the customer pays 20.00 JOD
    Then the payment is accepted
    And the change is 10.00 JOD

  Scenario: Reject an insufficient payment
    Given an amount due of 10.00 JOD
    When the customer pays 9.99 JOD
    Then the payment is rejected
    And the message "Insufficient payment" is shown

  Scenario: Reject a payment above the maximum
    Given an amount due of 10.00 JOD
    When the customer pays 500.01 JOD
    Then the payment is rejected
    And the message "Maximum payment is 500.00 JOD" is shown

  Scenario: Reject three decimal places
    Given an amount due of 10.00 JOD
    When the customer pays 10.005 JOD
    Then the payment is rejected
    And the message "Use at most two decimal places" is shown
