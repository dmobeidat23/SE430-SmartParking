Feature: Create Reservation
  As a customer
  I want to reserve a spot in advance
  So that I can be sure of a place

  Scenario: Create a valid reservation
    Given a free spot and a start time 60 minutes from now
    When the customer reserves 120 minutes and pays the price
    Then a reservation with status CONFIRMED is saved
    And the message starts with "Reservation created"

  Scenario: Reject a start that is too soon
    Given a start time 14 minutes from now
    When the customer tries to reserve
    Then no reservation is saved
    And the message "Start must be 15 minutes to 7 days ahead" is shown

  Scenario: Reject a start more than 7 days ahead
    Given a start time 10081 minutes from now
    When the customer tries to reserve
    Then no reservation is saved
    And the message "Start must be 15 minutes to 7 days ahead" is shown

  Scenario: Reject a taken spot
    Given a spot that is already booked for the period
    When the customer tries to reserve it
    Then no reservation is saved
    And the message "Spot is not available" is shown
