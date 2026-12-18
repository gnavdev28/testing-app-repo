Feature: Register an owner
  Background:
    Given I open the new owner form

  Scenario: BDD-OW01 - Save an owner with a ten-digit telephone
    When I register "TestEP" "OwnerBVA" at "12 Le Loi" in "Ha Noi" with telephone "0912345678"
    Then the new owner's details match the saved registration

  Scenario Outline: <case> - Reject <reason>
    When I register "TestEP" "OwnerBVA" at "12 Le Loi" in "Ha Noi" with telephone "<telephone>"
    Then the form rejects the telephone without adding an owner

    Examples:
      | case     | reason         | telephone   |
      | BDD-OW02 | nine digits    | 091234567   |
      | BDD-OW03 | eleven digits  | 09123456789 |
      | BDD-OW04 | a non-digit    | 091234567a  |
