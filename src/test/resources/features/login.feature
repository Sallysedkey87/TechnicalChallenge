Feature: Login to OrangeHRM

  Scenario Outline: Create employee and save employee ID
    Given Open OrangeHRM website
    And Navigate to Login page
    When Enter Username
    And Enter Password
    And Click Login button
    Then Verify user is redirected to Dashboard
    And Validate Dashboard page is displayed successfully
    And Navigate to PIM tab
    And Click Add Employee button
    Then Verify Add Employee page is displayed
    And Enter First name "<firstName>", middle name "<middleName>", last name "<lastName>", employee ID "<employeeId>"
    And Click Save button
    And Save entered employee ID for search

    Examples:
      | firstName | middleName | lastName | employeeId |
      | Testing    | Ch Lead        | Voda     | 00000  |

  Scenario: Search by saved employee ID and validate one matching row
    Given Open OrangeHRM website
    And Navigate to Login page
    When Enter Username
    And Enter Password
    And Click Login button
    Then Verify user is redirected to Dashboard
    And Validate Dashboard page is displayed successfully
    And Navigate to PIM tab
    And Go to Employee List page
    When Search by saved employee ID
    Then Verify only one employee record appears
    And Verify searched employee ID matches entered employee ID


