Feature: Extend Reservation
  As a customer
  I want to extend my reservation
  So that I can stay longer

  Scenario: Extend an active reservation
    Given a CONFIRMED reservation of 120 minutes and a free spot afterwards
    When the customer adds 60 minutes
    Then the duration becomes 180 minutes
    And any extra price is charged

  Scenario: Reject a very short extension
    Given an active reservation
    When the customer adds 29 minutes
    Then the duration is unchanged
    And the message "Extension must be 30-720 minutes" is shown

  Scenario: Reject a total above one day
    Given an active reservation of 1411 minutes
    When the customer adds 30 minutes
    Then the duration is unchanged
    And the message "Total duration cannot exceed 1440 minutes" is shown

  Scenario: Reject extending a cancelled reservation
    Given a CANCELLED reservation
    When the customer tries to extend it
    Then the reservation is unchanged
    And the message "Only an active reservation can be extended" is shown
