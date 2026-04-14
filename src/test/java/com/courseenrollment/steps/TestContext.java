package com.courseenrollment.steps;

import com.courseenrollment.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static io.restassured.RestAssured.given;

public class TestContext {

    // Constants
    private static final String BASE_URL = ConfigManager.getBaseUrl();
    static final String PASSWORD = ConfigManager.getPassword();
    private static final int MAX_RETRIES = 5;
    private static final long RETRY_DELAY_MS = 2000;

    // Endpoints
    static final String STATUS_ENDPOINT = "/status";
    static final String INSTRUCTOR_LOGIN = "/instructor/login";
    static final String INSTRUCTOR_REGISTER = "/instructor/register";
    static final String STUDENT_LOGIN = "/student/login";
    static final String STUDENT_REGISTER = "/student/register";
    static final String COURSES = "/courses";
    static final String COURSES_ALL = "/courses/all";
    static final String COURSES_TITLE = "/courses/title/";
    static final String COURSES_INSTRUCTOR = "/courses/instructor/";
    static final String COURSES_AVAILABILITY = "/courses/availability/";
    static final String ENROLMENTS_ENROL = "/enrolments/enrol";
    static final String ENROLMENTS_DROP = "/enrolments/drop";
    static final String ENROLMENTS_HISTORY = "/enrolments/history";
    static final String ENROLMENTS_ACTIVE = "/enrolments/active";

    // Unique ID per scenario
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private final String runId = System.currentTimeMillis() + "_" + COUNTER.incrementAndGet();

    // Request spec
    private final RequestSpecification requestSpec;

    // Per-scenario state
    private Response lastResponse;
    private String instructorUsername;
    private String instructorToken;
    private String otherInstructorUsername;
    private String otherInstructorToken;
    private String studentUsername;
    private String studentToken;
    private String courseId;
    private String courseCode;
    private int courseTotalCapacity;

    public TestContext() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }

    // ---- Request helpers ----

    public RequestSpecification jsonRequest() {
        return given().spec(requestSpec);
    }

    public RequestSpecification authRequest(String token) {
        return given()
                .spec(requestSpec)
                .header("Authorization", "Bearer " + token);
    }

    // ---- Retry helper for rate-limited API ----

    public Response retryOnRateLimit(Supplier<Response> request) {
        Response resp = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            resp = request.get();
            if (resp.statusCode() != 429) {
                return resp;
            }
            try { Thread.sleep(RETRY_DELAY_MS * attempt); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        }
        return resp;
    }

    // ---- Registration / login helpers ----

    public String registerInstructor(String firstName, String lastName) {
        Response resp = retryOnRateLimit(() -> jsonRequest()
                .body(String.format(
                        "{\"firstname\": \"%s\", \"lastname\": \"%s\", \"password\": \"%s\"}",
                        firstName, lastName, PASSWORD))
                .when().post(INSTRUCTOR_REGISTER));

        if (resp.statusCode() == 201 || resp.statusCode() == 200) {
            return resp.jsonPath().getString("username");
        }
        return "instructor_" + firstName.toLowerCase() + lastName.toLowerCase();
    }

    public String registerStudent(String username) {
        Response resp = retryOnRateLimit(() -> jsonRequest()
                .body(String.format(
                        "{\"username\": \"%s\", \"firstname\": \"Test\", \"lastname\": \"Student\", \"password\": \"%s\"}",
                        username, PASSWORD))
                .when().post(STUDENT_REGISTER));

        String result = resp.jsonPath().getString("username");
        return result != null ? result : username;
    }

    public String loginInstructor(String username) {
        Response resp = retryOnRateLimit(() -> jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"password\": \"%s\"}", username, PASSWORD))
                .when().post(INSTRUCTOR_LOGIN));
        if (resp.statusCode() != 200) {
            throw new AssertionError("Instructor login failed with status " + resp.statusCode() + ": " + resp.asString());
        }
        return resp.jsonPath().getString("token");
    }

    public String loginStudent(String username) {
        Response resp = retryOnRateLimit(() -> jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"password\": \"%s\"}", username, PASSWORD))
                .when().post(STUDENT_LOGIN));
        if (resp.statusCode() != 200) {
            throw new AssertionError("Student login failed with status " + resp.statusCode() + ": " + resp.asString());
        }
        return resp.jsonPath().getString("token");
    }

    // ---- Getters / Setters ----

    public String getRunId() { return runId; }

    public Response getLastResponse() { return lastResponse; }
    public void setLastResponse(Response lastResponse) { this.lastResponse = lastResponse; }

    public String getInstructorUsername() { return instructorUsername; }
    public void setInstructorUsername(String instructorUsername) { this.instructorUsername = instructorUsername; }

    public String getInstructorToken() { return instructorToken; }
    public void setInstructorToken(String instructorToken) { this.instructorToken = instructorToken; }

    public String getOtherInstructorUsername() { return otherInstructorUsername; }
    public void setOtherInstructorUsername(String otherInstructorUsername) { this.otherInstructorUsername = otherInstructorUsername; }

    public String getOtherInstructorToken() { return otherInstructorToken; }
    public void setOtherInstructorToken(String otherInstructorToken) { this.otherInstructorToken = otherInstructorToken; }

    public String getStudentUsername() { return studentUsername; }
    public void setStudentUsername(String studentUsername) { this.studentUsername = studentUsername; }

    public String getStudentToken() { return studentToken; }
    public void setStudentToken(String studentToken) { this.studentToken = studentToken; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public int getCourseTotalCapacity() { return courseTotalCapacity; }
    public void setCourseTotalCapacity(int courseTotalCapacity) { this.courseTotalCapacity = courseTotalCapacity; }
}
