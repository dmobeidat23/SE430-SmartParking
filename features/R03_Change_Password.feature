Feature: Change Password
  As a signed-in user
  I want to change my password
  So that I keep my account safe

  Scenario: Change to a valid password
    Given the current password is "Old12345"
    When the user submits the new password "New12345"
    Then the password is replaced
    And the message "Password changed" is shown

  Scenario: Reject a wrong current password
    Given a signed-in user
    When the user submits an incorrect current password
    Then the password is not changed
    And the message "Current password is incorrect" is shown

  Scenario: Reject a password of 7 characters
    Given a signed-in user
    When the user submits the new password "abcde12"
    Then the password is not changed
    And the message "Password must be 8-20 characters" is shown

  Scenario: Reject a password without a digit
    Given a signed-in user
    When the user submits the new password "abcdefgh"
    Then the password is not changed
    And the message "Password must contain a letter and a digit" is shown

  Scenario: Reject the same password
    Given the current password is "Old12345"
    When the user submits "Old12345" as the new password
    Then the password is not changed
    And the message "New password must differ from the current one" is shown
