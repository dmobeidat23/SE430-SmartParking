Feature: Floor Capacity
  As an administrator
  I want to set the capacity of a floor
  So that I can control how many spots it holds

  Scenario: Set a valid capacity
    Given a floor with 10 spots
    When the administrator sets the capacity to 20
    Then the capacity is saved
    And the message "Capacity updated" is shown

  Scenario: Reject a capacity below the existing spots
    Given a floor with 10 spots
    When the administrator sets the capacity to 9
    Then the capacity is unchanged
    And the message "Capacity is below the number of existing spots" is shown

  Scenario: Reject a capacity outside the range
    Given a signed-in administrator
    When the capacity 51 is submitted
    Then the capacity is unchanged
    And the message "Capacity must be 1-50" is shown
