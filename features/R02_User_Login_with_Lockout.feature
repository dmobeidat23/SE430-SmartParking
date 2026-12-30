Feature: User Login with Lockout
  As a registered user
  I want to sign in
  So that I can reach my account

  Scenario: Sign in with the correct password
    Given a registered user whose account is not locked
    When the user submits the correct email and password
    Then the message "Login successful" is produced
    And the failed attempt counter is reset to 0

  Scenario: Lock the account on the third failure
    Given a user with 2 failed attempts
    When the user submits a wrong password
    Then the message "Account locked for 15 minutes" is shown
    And the failed attempt counter is 3

  Scenario: Refuse sign in while locked
    Given an account locked 14 minutes ago
    When the user submits the correct password
    Then access is refused
    And the message "Account is locked" is shown

  Scenario: Allow sign in after the lock ends
    Given an account locked 15 minutes ago
    When the user submits the correct password
    Then the user is signed in
    And the failed attempt counter is reset to 0
