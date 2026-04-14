@Login
Feature: Login Endpoints

  Scenario Outline: <role> can log in with valid credentials
    Given a "<role>" account exists
    When I log in as "<role>" with valid credentials
    Then the response status code should be 200
    And the response should contain "token" that is not null

    Examples:
      | role       |
      | instructor |
      | student    |

  Scenario Outline: <role> login fails with wrong password
    Given a "<role>" account exists
    When I log in as "<role>" with password "wrongpassword"
    Then the response status code should be 401
    And the response should contain "error" equal to "Invalid credentials"

    Examples:
      | role       |
      | instructor |
      | student    |

  Scenario Outline: <role> login fails with nonexistent user
    When I log in as "<role>" with username "<username>" and password "password123"
    Then the response status code should be 401
    And the response should contain "error" equal to "Invalid credentials"

    Examples:
      | role       | username               |
      | instructor | nonexistent_instructor |
      | student    | nonexistent_student    |
