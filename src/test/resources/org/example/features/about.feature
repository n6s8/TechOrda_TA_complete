Feature: About Tab
  # Covers TC-ABT-001, TC-ABT-003
  # Tests: page load verification + contact CTA is present

  Background:
    Given I open the browser in headless mode
    When I navigate to "https://solutionshub.epam.com/about"

  Scenario: About page loads successfully
    Then the page should load with HTTP 200 status
    And the page title should contain "About"
    And there should be no critical JavaScript errors

  Scenario: About page contains meaningful content and a contact call-to-action
    Then the about page main content should be visible
    And the page body should contain meaningful text content
    And the page should contain a contact or call-to-action link
