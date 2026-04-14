@UserJourney @E2E
Feature: End-to-End User Journey

  Scenario: Complete course enrollment lifecycle
    # Step 1 - Instructor registers and logs in
    Given an instructor is registered and logged in

    # Step 2 - Instructor creates a new course
    When I create a course with title "Journey Course" and capacity 5
    Then the response status code should be 201
    And the response should contain "message" equal to "Course added successfully"
    And the response should contain "newCourse.courseCode" equal to the course code

    # Step 3 - Course is searchable by instructor
    When I search for courses by the instructor username
    Then the response status code should be 200
    And the response body should not be empty
    And all results should have the instructor username

    # Step 4 - Course shows correct availability
    When I check availability for the current course code
    Then the response status code should be 200
    And the availability should show the correct course code
    And the response should contain "availableSlots" equal to 5

    # Step 5 - Student registers and logs in
    Given a student is registered and logged in

    # Step 6 - Student enrols in the course
    When the student enrols in the course
    Then the response status code should be 201
    And the response should contain "message" containing "Enrolled successfully"

    # Step 7 - Available slots decreased by 1
    When I check availability for the current course code
    Then the response status code should be 200
    And the response should contain "availableSlots" equal to 4

    # Step 8 - Student has an active enrolment
    When I request active enrolments for the student
    Then the response status code should be 200
    And the active enrolments should contain the course with status "active"

    # Step 9 - Student drops the course
    When the student drops the course
    Then the response status code should be 200
    And the response should contain "message" containing "dropped successfully"

    # Step 10 - History shows dropped status
    When I request enrolment history for the student
    Then the response status code should be 200
    And the history should show the course with status "dropped"

    # Step 11 - Slots restored after dropping
    When I check availability for the current course code
    Then the response status code should be 200
    And the response should contain "availableSlots" equal to 5

    # Step 12 - Instructor deletes the course
    When I delete the course
    Then the response status code should be 200
    And the response should contain "message" equal to "Course deleted successfully"
