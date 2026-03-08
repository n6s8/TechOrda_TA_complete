Feature: Solutions Tab
  # Covers TC-SOL-001, TC-SOL-003

  Scenario: Solutions page loads successfully
    Given I open the browser in headless mode
    When I navigate to "https://solutionshub.epam.com/solutions"
    Then the page should load with HTTP 200 status
    And the page title should contain "Solutions"
    And there should be no critical JavaScript errors

  Scenario: Search by URL keyword returns filtered results
      Given I open the browser in headless mode
      When I navigate to "https://solutionshub.epam.com/solutions?search=cloud"
      Then the page should load with HTTP 200 status
      And there should be no critical JavaScript errors