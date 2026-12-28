Feature: Spot Availability
  As a customer
  I want to know whether a spot is free for a period
  So that I avoid double booking

  Scenario: A period that starts when another ends is free
    Given a spot booked from 09:00 to 10:00
    When availability is checked from 10:00 to 11:00
    Then the spot is reported free
    And the message "Spot is available" is produced

  Scenario: An overlapping period is refused
    Given a spot booked from 09:00 to 10:00
    When availability is checked from 09:59 to 11:00
    Then the spot is reported taken
    And the message "Spot is not available" is produced

  Scenario: A spot under maintenance is refused
    Given a spot under maintenance
    When availability is checked from 10:00 to 11:00
    Then the spot is not offered
    And the message "Spot is under maintenance" is produced

  Scenario: An invalid period is refused
    Given a free spot
    When the end time is not after the start time
    Then the request is rejected
    And the message "End time must be after start time" is produced
