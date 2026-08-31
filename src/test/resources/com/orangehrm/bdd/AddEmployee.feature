Feature: PIM - Add Employee and verify in Employee List

  As an HR Admin
  I want to add a new employee through PIM
  So that I can confirm the employee record was correctly created and is
  searchable by both name and Employee Id, without relying on row position
  or a static Employee Id (the list re-sorts and the Id is auto-generated)

  Background:
    Given I am logged in to OrangeHRM as the Admin user

  @pim @addEmployee @regression
  Scenario: Newly added employee is findable by name and by Employee Id
    Given I navigate to the Add Employee form
    When I add a new employee with a unique name
    Then the employee should be created with a valid Employee Id

    When I search the Employee List by the employee's full name
    Then exactly one employee record should be returned
    And the Employee Id shown should match the Employee Id captured at creation

    When I search the Employee List by the captured Employee Id
    Then exactly one employee record should be returned
    And the Employee Id shown should match the Employee Id captured at creation
