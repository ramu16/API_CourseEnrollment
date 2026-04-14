package com.courseenrollment.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CommonSteps {

    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    // ---- Given: Registration & Login ----

    @Given("an instructor is registered and logged in")
    public void anInstructorIsRegisteredAndLoggedIn() {
        String username = context.registerInstructor("Auto", "Inst" + context.getRunId());
        context.setInstructorUsername(username);
        String token = context.loginInstructor(username);
        context.setInstructorToken(token);
    }

    @Given("a {string} account exists")
    public void aRoleAccountExists(String role) {
        if (role.equals("instructor")) {
            String username = context.registerInstructor("Login", "Tester" + context.getRunId());
            context.setInstructorUsername(username);
        } else {
            String username = context.registerStudent("loginstudent_" + context.getRunId());
            context.setStudentUsername(username);
        }
    }

    @Given("another instructor is registered and logged in")
    public void anotherInstructorIsRegisteredAndLoggedIn() {
        String username = context.registerInstructor("Other", "Inst" + context.getRunId());
        context.setOtherInstructorUsername(username);
        String token = context.loginInstructor(username);
        context.setOtherInstructorToken(token);
    }

    @Given("a student is registered and logged in")
    public void aStudentIsRegisteredAndLoggedIn() {
        String username = context.registerStudent("student_" + context.getRunId());
        context.setStudentUsername(username);
        String token = context.loginStudent(username);
        context.setStudentToken(token);
    }

    // ---- Then: Response assertions ----

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int statusCode) {
        assertThat(context.getLastResponse().getStatusCode(), equalTo(statusCode));
    }

    @Then("the response should contain {string} equal to {string}")
    public void theResponseShouldContainEqualTo(String jsonPath, String expectedValue) {
        String actual = context.getLastResponse().jsonPath().getString(jsonPath);
        assertThat(actual, equalTo(expectedValue));
    }

    @Then("the response should contain {string} containing {string}")
    public void theResponseShouldContainContaining(String jsonPath, String expectedSubstring) {
        String actual = context.getLastResponse().jsonPath().getString(jsonPath);
        assertThat(actual, containsString(expectedSubstring));
    }

    @Then("the response should contain {string} that is not null")
    public void theResponseShouldContainThatIsNotNull(String jsonPath) {
        Object actual = context.getLastResponse().jsonPath().get(jsonPath);
        assertThat(actual, notNullValue());
    }

    @Then("the response should contain {string} equal to {int}")
    public void theResponseShouldContainEqualToInt(String jsonPath, int expectedValue) {
        int actual = context.getLastResponse().jsonPath().getInt(jsonPath);
        assertThat(actual, equalTo(expectedValue));
    }

    @Then("the response body should be a list")
    public void theResponseBodyShouldBeAList() {
        assertThat(context.getLastResponse().jsonPath().getList("$"), instanceOf(java.util.List.class));
    }

    @Then("the response body should be an empty list")
    public void theResponseBodyShouldBeAnEmptyList() {
        assertThat(context.getLastResponse().jsonPath().getList("$"), empty());
    }

    @Then("the response body should not be empty")
    public void theResponseBodyShouldNotBeEmpty() {
        assertThat(context.getLastResponse().jsonPath().getList("$"), not(empty()));
    }

    @Then("the response should contain {string} equal to the instructor username")
    public void theResponseShouldContainEqualToInstructorUsername(String jsonPath) {
        String actual = context.getLastResponse().jsonPath().getString(jsonPath);
        assertThat(actual, equalTo(context.getInstructorUsername()));
    }

    // ---- When: Status endpoint ----

    @When("I send a GET request to the status endpoint")
    public void iSendAGETRequestToTheStatusEndpoint() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.STATUS_ENDPOINT));
        context.setLastResponse(resp);
    }

    @When("I send a GET request to the all courses endpoint")
    public void iSendAGETRequestToTheAllCoursesEndpoint() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_ALL));
        context.setLastResponse(resp);
    }
}
