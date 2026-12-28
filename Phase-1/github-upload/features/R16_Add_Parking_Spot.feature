Feature: Add Parking Spot
  As an administrator
  I want to add a parking spot
  So that I can increase the available places

  Scenario: Add a valid spot
    Given an administrator and floor 2 that is not full
    When spot number 7 is added to floor 2
    Then the spot "F2-07" is saved
    And the spot can be reserved

  Scenario: Reject a floor outside the range
    Given a signed-in administrator
    When a spot is added to floor 6
    Then no spot is saved
    And the message "Floor must be 1-5" is shown

  Scenario: Reject a duplicate spot
    Given spot "F1-01" exists
    When the administrator adds it again
    Then no spot is saved
    And the message "Spot already exists" is shown

  Scenario: Reject a spot on a full floor
    Given a floor whose spots equal its capacity
    When the administrator adds a spot
    Then no spot is saved
    And the message "Floor is full" is shown

  Scenario: Refuse a customer
    Given a signed-in customer
    When the customer tries to add a spot
    Then no spot is saved
    And the message "Administrator permission required" is shown
