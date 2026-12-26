Feature: Book a visit for a pet
  Background:
    Given I open the new visit form for pet "Leo" of owner "George" "Franklin"

  Scenario: BDD-VS01 - Book a visit for tomorrow
    When I book a visit 1 days from today described as "Annual checkup"
    Then the visit is saved with the submitted details

  Scenario Outline: <case> - Reject <reason>
    When I book a visit <days> days from today described as "<description>"
    Then the visit form rejects "<field>" with code "<code>" without adding a visit

    Examples:
      | case     | reason               | days | description    | field       | code                   |
      | BDD-VS02 | a visit today        | 0    | Annual checkup | date        | typeMismatch.visitDate |
      | BDD-VS03 | a visit in the past  | -1   | Annual checkup | date        | typeMismatch.visitDate |
      | BDD-VS04 | an empty description | 1    |                | description | NotBlank               |
