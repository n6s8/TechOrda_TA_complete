Feature: Assets Tab
  # Covers TC-ASS-001, TC-ASS-005
  # Tests: page load verification + card click opens detail page

  Background:
    Given I open the browser in headless mode
    When I navigate to "https://solutionshub.epam.com/assets"

  Scenario: Assets page loads successfully
    Then the page should load with HTTP 200 status
    And the page title should contain "Assets"
    And there should be no critical JavaScript errors

  Scenario: Clicking an asset card opens the detail page
    Then at least one asset card should be displayed
    When I click the first visible card
    Then the detail page should be loaded with content
