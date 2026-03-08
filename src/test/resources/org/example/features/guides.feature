Feature: Guides Tab
  # Covers TC-GUI-001, TC-GUI-009

  Scenario: Guides page loads successfully
    Given I open the browser in headless mode
    When I navigate to "https://solutionshub.epam.com/guides"
    Then the page should load with HTTP 200 status
    And the page title should contain "Guides"
    And there should be no critical JavaScript errors

  Scenario: Nonsense search keyword does not crash the page
    Given I open the browser in headless mode
    When I navigate to "https://solutionshub.epam.com/guides?search=xyznonexistent99"
    Then the page should load with HTTP 200 status
    And there should be no critical JavaScript errors