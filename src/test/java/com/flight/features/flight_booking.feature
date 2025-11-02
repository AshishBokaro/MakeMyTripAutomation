
Feature: Flight Date Selection on MakeMyTrip

  Scenario Outline: Search for flights from <fromCity> to <toCity> for departure date <day> <monthYear>
    Given I am on the MakeMyTrip homepage
    When I enter "<fromCity>" as the from city
    And I enter "<toCity>" as the to city
    And I select "<day>" "<monthYear>" as the departure date
    Then the selected departure date should be displayed

    Examples:
      | fromCity  | toCity | day | monthYear       |
      | Hyderabad | Mumbai | 25  | November 2025   |


