package com.courseenrollment.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CourseSteps {

    private final TestContext context;

    public CourseSteps(TestContext context) {
        this.context = context;
    }

    // ---- Helper: create a course via API ----

    private Response createCourseForCurrentInstructor(String title, int capacity) {
        String code = "TEST" + context.getRunId();
        context.setCourseCode(code);
        context.setCourseTotalCapacity(capacity);

        String body = String.format("""
                {
                    "title": "%s",
                    "instructor": "%s",
                    "courseCode": "%s",
                    "category": "Testing",
                    "totalCapacity": %d,
                    "startDate": "2026-05-01",
                    "endDate": "2026-08-01"
                }
                """, title, context.getInstructorUsername(), code, capacity);

        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body(body)
                .when().post(TestContext.COURSES));

        context.setCourseId(resp.jsonPath().getString("newCourse._id"));
        return resp;
    }

    // ---- Given steps ----

    @Given("a course exists with title {string}")
    public void aCourseExistsWithTitle(String title) {
        createCourseForCurrentInstructor(title, 25);
    }

    @Given("a course exists for the current instructor")
    public void aCourseExistsForTheCurrentInstructor() {
        createCourseForCurrentInstructor("Automated Test Course", 25);
    }

    @Given("a course exists with capacity {int}")
    public void aCourseExistsWithCapacity(int capacity) {
        createCourseForCurrentInstructor("Automated Test Course", capacity);
    }

    // ---- When steps: Create ----

    @When("I create a course with valid details")
    public void iCreateACourseWithValidDetails() {
        context.setLastResponse(createCourseForCurrentInstructor("Automated Test Course", 25));
    }

    @When("I create a course with title {string} and capacity {int}")
    public void iCreateACourseWithTitleAndCapacity(String title, int capacity) {
        String code = "E2E" + context.getRunId();
        context.setCourseCode(code);
        context.setCourseTotalCapacity(capacity);

        String body = String.format("""
                {
                    "title": "%s %s",
                    "instructor": "%s",
                    "courseCode": "%s",
                    "category": "E2E Testing",
                    "totalCapacity": %d,
                    "startDate": "2026-05-01",
                    "endDate": "2026-09-01"
                }
                """, title, code, context.getInstructorUsername(), code, capacity);

        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body(body)
                .when().post(TestContext.COURSES));

        context.setCourseId(resp.jsonPath().getString("newCourse._id"));
        context.setLastResponse(resp);
    }

    @When("I create a course with only a title")
    public void iCreateACourseWithOnlyATitle() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body("{\"title\": \"Incomplete Course\"}")
                .when().post(TestContext.COURSES));
        context.setLastResponse(resp);
    }

    @When("I create a course with start date after end date")
    public void iCreateACourseWithStartDateAfterEndDate() {
        String body = String.format("""
                {
                    "title": "Invalid Date Course",
                    "instructor": "%s",
                    "courseCode": "INVDATE%s",
                    "category": "Testing",
                    "totalCapacity": 10,
                    "startDate": "2026-09-01",
                    "endDate": "2026-05-01"
                }
                """, context.getInstructorUsername(), context.getRunId());

        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body(body)
                .when().post(TestContext.COURSES));
        context.setLastResponse(resp);
    }

    @When("I create another course with the same course code")
    public void iCreateAnotherCourseWithTheSameCourseCode() {
        String body = String.format("""
                {
                    "title": "Duplicate Code Course",
                    "instructor": "%s",
                    "courseCode": "%s",
                    "category": "Testing",
                    "totalCapacity": 10,
                    "startDate": "2026-05-01",
                    "endDate": "2026-08-01"
                }
                """, context.getInstructorUsername(), context.getCourseCode());

        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body(body)
                .when().post(TestContext.COURSES));
        context.setLastResponse(resp);
    }

    @When("I create a course without authentication")
    public void iCreateACourseWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body("{\"title\": \"No Token\", \"instructor\": \"x\", \"courseCode\": \"NT1\", \"category\": \"Test\", \"totalCapacity\": 5, \"startDate\": \"2026-05-01\", \"endDate\": \"2026-08-01\"}")
                .when().post(TestContext.COURSES));
        context.setLastResponse(resp);
    }

    @When("I create a course with an invalid token")
    public void iCreateACourseWithAnInvalidToken() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest("invalidtoken123")
                .body("{\"title\": \"Bad Token\", \"instructor\": \"x\", \"courseCode\": \"BT1\", \"category\": \"Test\", \"totalCapacity\": 5, \"startDate\": \"2026-05-01\", \"endDate\": \"2026-08-01\"}")
                .when().post(TestContext.COURSES));
        context.setLastResponse(resp);
    }

    // ---- When steps: Search ----

    @When("I search for courses by title {string}")
    public void iSearchForCoursesByTitle(String title) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_TITLE + title));
        context.setLastResponse(resp);
    }

    @When("I search for courses by the instructor username")
    public void iSearchForCoursesByTheInstructorUsername() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_INSTRUCTOR + context.getInstructorUsername()));
        context.setLastResponse(resp);
    }

    @When("I search for courses by instructor {string}")
    public void iSearchForCoursesByInstructor(String instructor) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_INSTRUCTOR + instructor));
        context.setLastResponse(resp);
    }

    // ---- When steps: Availability ----

    @When("I check availability for the current course code")
    public void iCheckAvailabilityForTheCurrentCourseCode() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_AVAILABILITY + context.getCourseCode()));
        context.setLastResponse(resp);
    }

    @When("I check availability for course code {string}")
    public void iCheckAvailabilityForCourseCode(String courseCode) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_AVAILABILITY + courseCode));
        context.setLastResponse(resp);
    }

    // ---- When steps: Update ----

    @When("I update the course with new details")
    public void iUpdateTheCourseWithNewDetails() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body("""
                    {
                        "title": "Updated Test Course",
                        "totalCapacity": 50,
                        "endDate": "2026-12-01"
                    }
                    """)
                .when().put(TestContext.COURSES + "/" + context.getCourseId()));
        context.setLastResponse(resp);
    }

    @When("I update the course without authentication")
    public void iUpdateTheCourseWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .body("{\"title\": \"No Token Update\"}")
                .when().put(TestContext.COURSES + "/" + context.getCourseId()));
        context.setLastResponse(resp);
    }

    @When("the other instructor tries to update the course")
    public void theOtherInstructorTriesToUpdateTheCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getOtherInstructorToken())
                .body("{\"title\": \"Hijack\"}")
                .when().put(TestContext.COURSES + "/" + context.getCourseId()));
        context.setLastResponse(resp);
    }

    @When("I update a nonexistent course")
    public void iUpdateANonexistentCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .body("{\"title\": \"Ghost\"}")
                .when().put(TestContext.COURSES + "/000000000000000000000000"));
        context.setLastResponse(resp);
    }

    // ---- When steps: Delete ----

    @When("I delete the course")
    public void iDeleteTheCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .when().delete(TestContext.COURSES + "/" + context.getCourseId()));
        context.setLastResponse(resp);
        context.setCourseId(null);
    }

    @When("I delete the course without authentication")
    public void iDeleteTheCourseWithoutAuthentication() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().delete(TestContext.COURSES + "/" + context.getCourseId()));
        context.setLastResponse(resp);
    }

    @When("the other instructor tries to delete the course")
    public void theOtherInstructorTriesToDeleteTheCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getOtherInstructorToken())
                .when().delete(TestContext.COURSES + "/" + context.getCourseId()));
        context.setLastResponse(resp);
    }

    @When("I delete a nonexistent course")
    public void iDeleteANonexistentCourse() {
        Response resp = context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                .when().delete(TestContext.COURSES + "/000000000000000000000000"));
        context.setLastResponse(resp);
    }

    // ---- Then steps: Course-specific assertions ----

    @Then("the first result should have title containing {string}")
    public void theFirstResultShouldHaveTitleContaining(String title) {
        String actual = context.getLastResponse().jsonPath().getString("[0].title");
        assertThat(actual, containsStringIgnoringCase(title));
    }

    @Then("the first result should have {string} that is not null")
    public void theFirstResultShouldHaveFieldThatIsNotNull(String field) {
        Object actual = context.getLastResponse().jsonPath().get("[0]." + field);
        assertThat(actual, notNullValue());
    }

    @Then("the first result should have {string} equal to the instructor username")
    public void theFirstResultShouldHaveFieldEqualToInstructorUsername(String field) {
        String actual = context.getLastResponse().jsonPath().getString("[0]." + field);
        assertThat(actual, equalTo(context.getInstructorUsername()));
    }

    @Then("all results should have the instructor username")
    public void allResultsShouldHaveTheInstructorUsername() {
        java.util.List<String> instructors = context.getLastResponse().jsonPath().getList("instructor");
        for (String instructor : instructors) {
            assertThat(instructor, equalTo(context.getInstructorUsername()));
        }
    }

    @Then("the availability should show the correct course code")
    public void theAvailabilityShouldShowTheCorrectCourseCode() {
        String actual = context.getLastResponse().jsonPath().getString("courseCode");
        assertThat(actual, equalTo(context.getCourseCode()));
    }

    @Then("the response should contain {string} equal to the course code")
    public void theResponseShouldContainEqualToTheCourseCode(String jsonPath) {
        String actual = context.getLastResponse().jsonPath().getString(jsonPath);
        assertThat(actual, equalTo(context.getCourseCode()));
    }

    @Then("the course title should be updated to {string}")
    public void theCourseTitleShouldBeUpdatedTo(String expectedTitle) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_AVAILABILITY + context.getCourseCode()));
        assertThat(resp.jsonPath().getString("title"), equalTo(expectedTitle));
    }

    @Then("the course should no longer be available")
    public void theCourseShouldNoLongerBeAvailable() {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_AVAILABILITY + context.getCourseCode()));
        assertThat(resp.statusCode(), equalTo(404));
    }

    @Then("the available slots should be {int}")
    public void theAvailableSlotsShouldBe(int expectedSlots) {
        Response resp = context.retryOnRateLimit(() -> context.jsonRequest()
                .when().get(TestContext.COURSES_AVAILABILITY + context.getCourseCode()));
        assertThat(resp.jsonPath().getInt("availableSlots"), equalTo(expectedSlots));
    }
}
