@Enrolment
Feature: Enrolment Endpoints

  # Auth failures (enrol, active, history share same setup)

  Scenario Outline: <action_name> returns <status_code> <description>
    Given a student and a course exist
    When <action_step>
    Then the response status code should be <status_code>

    Examples:
      | action_name       | description        | status_code | action_step                                        |
      | Enrol             | without token      | 401         | I enrol without authentication                     |
      | Enrol             | with invalid token | 403         | I enrol with an invalid token                      |
      | Active enrolments | without token      | 401         | I request active enrolments without authentication |
      | Active enrolments | with bad token     | 403         | I request active enrolments with an invalid token  |
      | Enrolment history | without token      | 401         | I request enrolment history without authentication |
      | Enrolment history | with bad token     | 403         | I request enrolment history with an invalid token  |

  # Drop auth failures (need enrolled student)

  Scenario Outline: Drop returns <status_code> <description>
    Given a student is enrolled in a course
    When <action_step>
    Then the response status code should be <status_code>

    Examples:
      | description        | status_code | action_step                              |
      | without token      | 401         | I drop the course without authentication |
      | with bad token     | 403         | I drop the course with an invalid token  |

  # Nonexistent resource errors

  Scenario: Enrol returns 404 for nonexistent course
    Given a student is registered and logged in
    When I enrol in a nonexistent course
    Then the response status code should be 404
    And the response should contain "error" that is not null

  Scenario Outline: <action_name> returns 404 for nonexistent user
    Given a student is registered and logged in
    When <action_step>
    Then the response status code should be 404
    And the response should contain "error" equal to "User does not exist"

    Examples:
      | action_name       | action_step                                                 |
      | Active enrolments | I request active enrolments for user "nonexistent_user_xyz" |
      | Enrolment history | I request enrolment history for user "nonexistent_user_xyz" |

  # Enrol - Functional

  Scenario: Student can enrol in a course, slots decrease
    Given a student and a course exist with capacity 5
    When the student enrols in the course
    Then the response status code should be 201
    And the response should contain "message" containing "Enrolled successfully"
    And the available slots should be 4

  Scenario: Cannot enrol in the same course twice
    Given a student is enrolled in a course
    When the student enrols in the course
    Then the response status code should be 400
    And the response should contain "error" containing "Already enrolled"

  # Active enrolments

  Scenario: Should return active enrolments
    Given a student is enrolled in a course
    When I request active enrolments for the student
    Then the response status code should be 200
    And the active enrolments should contain the course with status "active"

  # Drop - Functional

  Scenario: Student drops course, slots restored
    Given a student is enrolled in a course with capacity 5
    When the student drops the course
    Then the response status code should be 200
    And the response should contain "message" containing "dropped successfully"
    And the available slots should be 5

  Scenario: Drop returns 404 when no active enrolment
    Given a student has enrolled and dropped a course
    When the student drops the course
    Then the response status code should be 404
    And the response should contain "error" that is not null

  # History

  Scenario: History shows dropped enrolment record
    Given a student has enrolled and dropped a course
    When I request enrolment history for the student
    Then the response status code should be 200
    And the history should show the course with status "dropped"
    And the history should show the student username
