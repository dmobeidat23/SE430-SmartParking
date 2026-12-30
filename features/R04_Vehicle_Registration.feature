Feature: Vehicle Registration
  As a customer
  I want to register my vehicle
  So that I can reserve parking for it

  Scenario: Register a valid vehicle
    Given a customer who owns fewer than 5 vehicles
    When the customer submits plate "12-34567" and model year 2020
    Then the vehicle is saved
    And the message starts with "Vehicle registered"

  Scenario: Reject a badly formed plate
    Given a signed-in customer
    When the customer submits plate "AB-CDEF"
    Then the vehicle is not saved
    And the message "Plate must look like 12-34567" is shown

  Scenario: Reject a model year before 1980
    Given a signed-in customer
    When the customer submits model year 1979
    Then the vehicle is not saved
    And the message "Model year must be between 1980 and 2027" is shown

  Scenario: Reject a sixth vehicle
    Given a customer who owns 5 vehicles
    When the customer submits another vehicle
    Then the vehicle is not saved
    And the message "Vehicle limit reached (5)" is shown

  Scenario: Reject a duplicate plate
    Given plate "12-34567" is already registered
    When a customer submits the same plate
    Then the vehicle is not saved
    And the message "Plate already registered" is shown
