package com.courseenrollment.steps;

import io.cucumber.java.en.When;
import io.restassured.response.Response;

public class LoginSteps {

    private final TestContext context;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    private String getEndpoint(String role) {
        return role.equals("instructor") ? TestContext.INSTRUCTOR_LOGIN : TestContext.STUDENT_LOGIN;
    }

    private String getUsername(String role) {
        return role.equals("instructor") ? context.getInstructorUsername() : context.getStudentUsername();
    }

    @When("I log in as {string} with valid credentials")
    public void iLogInWithValidCredentials(String role) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"password\": \"%s\"}",
                        getUsername(role), TestContext.PASSWORD))
                .when().post(getEndpoint(role)));
        context.setLastResponse(resp);
    }

    @When("I log in as {string} with password {string}")
    public void iLogInWithPassword(String role, String password) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"password\": \"%s\"}",
                        getUsername(role), password))
                .when().post(getEndpoint(role)));
        context.setLastResponse(resp);
    }

    @When("I log in as {string} with username {string} and password {string}")
    public void iLogInWithUsernameAndPassword(String role, String username, String password) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body(String.format("{\"username\": \"%s\", \"password\": \"%s\"}", username, password))
                .when().post(getEndpoint(role)));
        context.setLastResponse(resp);
    }
}
