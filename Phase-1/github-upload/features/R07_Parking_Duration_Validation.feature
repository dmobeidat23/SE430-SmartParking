Feature: Parking Duration Validation
  As a customer
  I want to have the duration checked
  So that I can book only allowed periods

  Scenario: Accept the shortest duration
    Given a customer choosing a duration
    When the duration is 30 minutes
    Then the duration is accepted
    And the message "Duration accepted" is produced

  Scenario: Reject a duration below the minimum
    Given a customer choosing a duration
    When the duration is 29 minutes
    Then the duration is rejected
    And the message "Duration must be 30-1440 minutes" is shown

  Scenario: Reject a duration above the maximum
    Given a customer choosing a duration
    When the duration is 1441 minutes
    Then the duration is rejected
    And the message "Duration must be 30-1440 minutes" is shown
