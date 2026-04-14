@Course
Feature: Course Endpoints

  # Get all courses

  Scenario: Should return all courses
    When I send a GET request to the all courses endpoint
    Then the response status code should be 200
    And the response body should be a list

  # Create course

  Scenario: Should create a new course
    Given an instructor is registered and logged in
    When I create a course with valid details
    Then the response status code should be 201
    And the response should contain "message" equal to "Course added successfully"
    And the response should contain "newCourse._id" that is not null
    And the response should contain "newCourse.title" equal to "Automated Test Course"
    And the response should contain "newCourse.instructor" equal to the instructor username
    And the response should contain "newCourse.totalCapacity" equal to 25
    And the response should contain "newCourse.availableSlots" equal to 25

  Scenario: Create course fails when fields are missing
    Given an instructor is registered and logged in
    When I create a course with only a title
    Then the response status code should be 400
    And the response should contain "error" that is not null

  Scenario: Create course fails when start date is after end date
    Given an instructor is registered and logged in
    When I create a course with start date after end date
    Then the response status code should be 400
    And the response should contain "error" containing "startDate must be before endDate"

  Scenario: Create course fails with duplicate course code
    Given an instructor is registered and logged in
    And a course exists for the current instructor
    When I create another course with the same course code
    Then the response status code should be 400
    And the response should contain "error" containing "Course code already exists"

  Scenario Outline: Create course returns <status_code> with <auth_type>
    When <action_step>
    Then the response status code should be <status_code>

    Examples:
      | auth_type         | status_code | action_step                              |
      | no authentication | 401         | I create a course without authentication |
      | invalid token     | 403         | I create a course with an invalid token  |

  # Search

  Scenario: Should find course by title
    Given an instructor is registered and logged in
    And a course exists with title "Automated Test Course"
    When I search for courses by title "Automated Test Course"
    Then the response status code should be 200
    And the response body should not be empty
    And the first result should have title containing "Automated Test Course"
    And the first result should have "courseCode" that is not null
    And the first result should have "instructor" that is not null
    And the first result should have "category" that is not null

  Scenario: Should find courses by instructor
    Given an instructor is registered and logged in
    And a course exists for the current instructor
    When I search for courses by the instructor username
    Then the response status code should be 200
    And the response body should not be empty
    And all results should have the instructor username

  Scenario Outline: Search returns empty for no match by <search_type>
    When <action_step>
    Then the response status code should be 200
    And the response body should be an empty list

    Examples:
      | search_type | action_step                                                     |
      | title       | I search for courses by title "ZZZZZ_NONEXISTENT_COURSE"       |
      | instructor  | I search for courses by instructor "nonexistent_instructor_xyz" |

  # Check availability

  Scenario: Should return course availability
    Given an instructor is registered and logged in
    And a course exists with capacity 25
    When I check availability for the current course code
    Then the response status code should be 200
    And the availability should show the correct course code
    And the response should contain "title" equal to "Automated Test Course"
    And the response should contain "availableSlots" equal to 25

  Scenario: Availability returns 404 for nonexistent course
    When I check availability for course code "NONEXISTENT_CODE_XYZ"
    Then the response status code should be 404
    And the response should contain "error" equal to "Course not found"

  # Update course

  Scenario: Should update course details
    Given an instructor is registered and logged in
    And a course exists for the current instructor
    When I update the course with new details
    Then the response status code should be 200
    And the response should contain "message" equal to "Course updated successfully"
    And the course title should be updated to "Updated Test Course"

  # Delete course

  Scenario: Should delete course successfully
    Given an instructor is registered and logged in
    And a course exists for the current instructor
    When I delete the course
    Then the response status code should be 200
    And the response should contain "message" equal to "Course deleted successfully"
    And the course should no longer be available

  # Update/Delete - Auth & error scenarios

  Scenario Outline: <operation> returns 401 without token
    Given an instructor is registered and logged in
    And a course exists for the current instructor
    When <action_step>
    Then the response status code should be 401

    Examples:
      | operation | action_step                                |
      | Update    | I update the course without authentication |
      | Delete    | I delete the course without authentication |

  Scenario Outline: <operation> returns 403 for different instructor
    Given an instructor is registered and logged in
    And a course exists for the current instructor
    And another instructor is registered and logged in
    When <action_step>
    Then the response status code should be 403

    Examples:
      | operation | action_step                                     |
      | Update    | the other instructor tries to update the course |
      | Delete    | the other instructor tries to delete the course |

  Scenario Outline: <operation> returns 404 for nonexistent course
    Given an instructor is registered and logged in
    When <action_step>
    Then the response status code should be 404

    Examples:
      | operation | action_step                   |
      | Update    | I update a nonexistent course |
      | Delete    | I delete a nonexistent course |
