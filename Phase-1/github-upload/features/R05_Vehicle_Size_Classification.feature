Feature: Vehicle Size Classification
  As a customer
  I want to have my vehicle classified by height
  So that I can get a spot that fits it

  Scenario: Classify a compact vehicle
    Given a vehicle height of 160 cm
    When the vehicle is classified
    Then the size is COMPACT
    And only compact spots are offered for it

  Scenario: Classify a standard vehicle
    Given a vehicle height of 161 cm
    When the vehicle is classified
    Then the size is STANDARD
    And only standard spots are offered for it

  Scenario: Classify a large vehicle
    Given a vehicle height of 201 cm
    When the vehicle is classified
    Then the size is LARGE
    And only large spots are offered for it

  Scenario: Reject a height outside the range
    Given a vehicle height of 251 cm
    When the vehicle is classified
    Then the vehicle is rejected
    And the message "Vehicle height must be between 100 and 250 cm" is shown
