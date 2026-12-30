Feature: User Registration
  As a visitor
  I want to create an account
  So that I can use the parking system

  Scenario: Register with valid information
    Given the visitor provides name "Sara Ali", email "sara@just.edu.jo", age 25 and password "Sara1234"
    When the registration request is submitted
    Then the system creates a customer account
    And the message "Registration successful" is shown

  Scenario: Reject an age below 18
    Given the visitor provides a valid name and email and age 17
    When the registration request is submitted
    Then no account is created
    And the message "Age must be between 18 and 90" is shown

  Scenario: Reject a short name
    Given the visitor provides the name "Al"
    When the registration request is submitted
    Then no account is created
    And the message "Full name must be 3-40 characters" is shown

  Scenario: Reject an email that is already used
    Given an account with email "sara@just.edu.jo" exists
    When a visitor registers with the same email
    Then no account is created
    And the message "Email already registered" is shown
