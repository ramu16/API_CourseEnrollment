package com.courseenrollment.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        log.info("Starting scenario: {} | Run ID: {}", scenario.getName(), context.getRunId());
    }

    @After
    public void afterScenario(Scenario scenario) {
        // Cleanup: delete course if one was created during the scenario
        if (context.getCourseId() != null && context.getInstructorToken() != null) {
            try {
                context.retryOnRateLimit(() -> context.authRequest(context.getInstructorToken())
                        .when().delete(TestContext.COURSES + "/" + context.getCourseId()));
                log.info("Cleaned up course: {}", context.getCourseId());
            } catch (Exception e) {
                log.warn("Course cleanup failed (may already be deleted): {}", e.getMessage());
            }
        }
        log.info("Finished scenario: {} - {}", scenario.getName(), scenario.getStatus());
    }
}
