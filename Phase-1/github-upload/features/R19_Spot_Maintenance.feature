Feature: Spot Maintenance
  As an administrator
  I want to schedule maintenance for a spot
  So that I keep it out of use while repaired

  Scenario: Schedule a valid period
    Given a spot with no reservation in the next 8 hours
    When the administrator schedules 8 hours of maintenance
    Then the spot is unavailable until the period ends
    And the end time is shown

  Scenario: Reject a period outside the range
    Given a signed-in administrator
    When 73 hours of maintenance are requested
    Then nothing is scheduled
    And the message "Maintenance must be 1-72 hours" is shown

  Scenario: Reject a reserved spot
    Given a spot reserved during the period
    When the administrator schedules maintenance
    Then nothing is scheduled
    And the message "Spot has a reservation in this period" is shown
