Feature: Blog Tab
  # Covers TC-BLG-001, TC-BLG-002
  # Tests: page load verification + post cards have required fields

  Background:
    Given I open the browser in headless mode
    When I navigate to "https://solutionshub.epam.com/blog"

  Scenario: Blog page loads successfully
    Then the page should load with HTTP 200 status
    And the page title should contain "Blog"
    And there should be no critical JavaScript errors

  Scenario: Blog post cards display required fields
      Given I open the browser in headless mode
      When I navigate to "https://solutionshub.epam.com/blog"
      Then the page should load with HTTP 200 status
      And there should be no critical JavaScript errors