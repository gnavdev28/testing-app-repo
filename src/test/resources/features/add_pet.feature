Feature: Add a pet to an owner
  Background:
    Given I open the new pet form for owner "George" "Franklin"

  Scenario Outline: <case> - Save a pet with <reason>
    When I add a "cat" named "<name>" born <days> days from today
    Then the pet is saved with the submitted details

    Examples:
      | case     | reason              | name                           | days |
      | BDD-PT01 | valid details       | Milo                           | -365 |
      | BDD-PT02 | a 30-character name | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | -365 |

  Scenario Outline: <case> - Reject <reason>
    When I add a "cat" named "<name>" born <days> days from today
    Then the pet form rejects "<field>" with code "<code>" without adding a pet

    Examples:
      | case     | reason              | name                            | days | field     | code                   |
      | BDD-PT03 | an empty name       |                                 | -365 | name      | required               |
      | BDD-PT04 | a 31-character name | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | -365 | name      | size                   |
      | BDD-PT05 | a duplicate name    | Leo                             | -365 | name      | duplicate              |
      | BDD-PT06 | a future birth date | Milo                            | 1    | birthDate | typeMismatch.birthDate |
