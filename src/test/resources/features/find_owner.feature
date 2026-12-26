Feature: Find an owner by last name
  Background:
    Given I open the owner search form

  Scenario: BDD-TK01 - A single match opens the owner's details
    When I search for "Franklin"
    Then I am redirected to the details of "George" "Franklin"

  Scenario: BDD-TK02 - Multiple matches list only matching owners
    When I search for "Davis"
    Then the results contain only Betty Davis and Harold Davis

  Scenario: BDD-TK03 - No match returns to the search form
    When I search for "NonExisting123"
    Then the search form reports that the last name was not found
