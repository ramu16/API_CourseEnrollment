package com.courseenrollment.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnrolmentSteps {

    private final TestContext context;

    public EnrolmentSteps(TestContext context) {
        this.context = context;
    }

    // ---- Helpers ----

    private void setupInstructorAndCourse(int capacity) {
        String instructor = context.registerInstructor("Enrol", "Inst" + context.getRunId());
        context.setInstructorUsername(instructor);
        context.setInstructorToken(context.loginInstructor(instructor));

        String code = "ENROL" + context.getRunId();
        context.setCourseCode(code);
        context.setCourseTotalCapacity(capacity);

        String body = String.format("""
                {
                    "title": "Enrolment Test Course %s",
                    "instructor": "%s",
                    "courseCode": "%s",
                    "category": "Enrolment Testing",
                    "totalCapacity": %d,
                    "startDate": "2026-05-01",
                    "endDate": "2026-09-01"
                }
                """, code, instructor, code, capacity);

        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body(body)
                .when().post(TestContext.COURSES));

        context.setCourseId(resp.jsonPath().getString("newCourse._id"));
    }

    private void setupStudent() {
        String student = context.registerStudent("enrolstudent_" + context.getRunId());
        context.setStudentUsername(student);
        context.setStudentToken(context.loginStudent(student));
    }

    private void enrolStudentInCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_ENROL));
        assertThat(resp.statusCode(), equalTo(201));
    }

    private void dropStudentFromCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_DROP));
        assertThat(resp.statusCode(), equalTo(200));
    }

    // ---- Given steps ----

    @Given("a student and a course exist")
    public void aStudentAndACourseExist() {
        setupInstructorAndCourse(5);
        setupStudent();
    }

    @Given("a student and a course exist with capacity {int}")
    public void aStudentAndACourseExistWithCapacity(int capacity) {
        setupInstructorAndCourse(capacity);
        setupStudent();
    }

    @Given("a student is enrolled in a course")
    public void aStudentIsEnrolledInACourse() {
        setupInstructorAndCourse(5);
        setupStudent();
        enrolStudentInCourse();
    }

    @Given("a student is enrolled in a course with capacity {int}")
    public void aStudentIsEnrolledInACourseWithCapacity(int capacity) {
        setupInstructorAndCourse(capacity);
        setupStudent();
        enrolStudentInCourse();
    }

    @Given("a student has enrolled and dropped a course")
    public void aStudentHasEnrolledAndDroppedACourse() {
        setupInstructorAndCourse(5);
        setupStudent();
        enrolStudentInCourse();
        dropStudentFromCourse();
    }

    // ---- When steps: Enrol ----

    @When("the student enrols in the course")
    public void theStudentEnrolsInTheCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_ENROL));
        context.setLastResponse(resp);
    }

    @When("I enrol without authentication")
    public void iEnrolWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_ENROL));
        context.setLastResponse(resp);
    }

    @When("I enrol with an invalid token")
    public void iEnrolWithAnInvalidToken() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest("invalidtoken123")
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_ENROL));
        context.setLastResponse(resp);
    }

    @When("I enrol in a nonexistent course")
    public void iEnrolInANonexistentCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"NONEXISTENT_XYZ\"}",
                        context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_ENROL));
        context.setLastResponse(resp);
    }

    // ---- When steps: Active ----

    @When("I request active enrolments for the student")
    public void iRequestActiveEnrolmentsForTheStudent() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\"}", context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_ACTIVE));
        context.setLastResponse(resp);
    }

    @When("I request active enrolments without authentication")
    public void iRequestActiveEnrolmentsWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\"}", context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_ACTIVE));
        context.setLastResponse(resp);
    }

    @When("I request active enrolments with an invalid token")
    public void iRequestActiveEnrolmentsWithAnInvalidToken() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest("invalidtoken123")
                .body(String.format("{\"username\": \"%s\"}", context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_ACTIVE));
        context.setLastResponse(resp);
    }

    @When("I request active enrolments for user {string}")
    public void iRequestActiveEnrolmentsForUser(String username) {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\"}", username))
                .when().post(TestContext.ENROLMENTS_ACTIVE));
        context.setLastResponse(resp);
    }

    // ---- When steps: Drop ----

    @When("the student drops the course")
    public void theStudentDropsTheCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_DROP));
        context.setLastResponse(resp);
    }

    @When("I drop the course without authentication")
    public void iDropTheCourseWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_DROP));
        context.setLastResponse(resp);
    }

    @When("I drop the course with an invalid token")
    public void iDropTheCourseWithAnInvalidToken() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest("invalidtoken123")
                .body(String.format("{\"username\": \"%s\", \"courseCode\": \"%s\"}",
                        context.getStudentUsername(), context.getCourseCode()))
                .when().post(TestContext.ENROLMENTS_DROP));
        context.setLastResponse(resp);
    }

    // ---- When steps: History ----

    @When("I request enrolment history for the student")
    public void iRequestEnrolmentHistoryForTheStudent() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\"}", context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_HISTORY));
        context.setLastResponse(resp);
    }

    @When("I request enrolment history without authentication")
    public void iRequestEnrolmentHistoryWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\"}", context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_HISTORY));
        context.setLastResponse(resp);
    }

    @When("I request enrolment history with an invalid token")
    public void iRequestEnrolmentHistoryWithAnInvalidToken() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest("invalidtoken123")
                .body(String.format("{\"username\": \"%s\"}", context.getStudentUsername()))
                .when().post(TestContext.ENROLMENTS_HISTORY));
        context.setLastResponse(resp);
    }

    @When("I request enrolment history for user {string}")
    public void iRequestEnrolmentHistoryForUser(String username) {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getStudentToken())
                .body(String.format("{\"username\": \"%s\"}", username))
                .when().post(TestContext.ENROLMENTS_HISTORY));
        context.setLastResponse(resp);
    }

    // ---- Then steps: Enrolment-specific assertions ----

    @Then("the active enrolments should contain the course with status {string}")
    public void theActiveEnrolmentsShouldContainTheCourseWithStatus(String status) {
        String courseCode = context.getCourseCode();
        String actual = context.getLastResponse().jsonPath()
                .getString("find { it.courseCode == '" + courseCode + "' }.status");
        assertThat(actual, equalTo(status));
    }

    @Then("the history should show the course with status {string}")
    public void theHistoryShouldShowTheCourseWithStatus(String status) {
        String courseCode = context.getCourseCode();
        String actual = context.getLastResponse().jsonPath()
                .getString("find { it.courseCode == '" + courseCode + "' }.status");
        assertThat(actual, equalTo(status));
    }

    @Then("the history should show the student username")
    public void theHistoryShouldShowTheStudentUsername() {
        String courseCode = context.getCourseCode();
        String actual = context.getLastResponse().jsonPath()
                .getString("find { it.courseCode == '" + courseCode + "' }.username");
        assertThat(actual, equalTo(context.getStudentUsername()));
    }
}
