@Status
Feature: Status Endpoint

  Scenario: Server health check returns 200
    When I send a GET request to the status endpoint
    Then the response status code should be 200
    And the response should contain "status" equal to "Server is running"
