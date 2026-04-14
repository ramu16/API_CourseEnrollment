# Course Enrollment API Tests

Automated API test suite for the [Course Enrollment Management System](https://courseenrollmentapimanagementsystem.onrender.com) built with **Cucumber BDD**, **REST Assured**, and **JUnit 5**, with **Allure** reporting.

## Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 21 | Language |
| Maven | 3.x | Build & dependency management |
| JUnit 5 | 5.11.4 | Test engine |
| Cucumber | 7.20.1 | BDD framework |
| REST Assured | 5.5.1 | HTTP client for API testing |
| Allure | 2.29.1 | Test reporting |
| Log4j2 | 2.24.3 | Logging |

## Project Structure

```
src/test/
├── java/com/courseenrollment/
│   ├── config/
│   │   └── ConfigManager.java        # Loads config from properties / env vars
│   ├── runner/
│   │   └── CucumberTestRunner.java   # Cucumber-JUnit 5 suite runner
│   └── steps/
│       ├── CommonSteps.java          # Shared response assertion steps
│       ├── CourseSteps.java          # Course CRUD steps
│       ├── EnrolmentSteps.java       # Enrolment lifecycle steps
│       ├── LoginSteps.java           # Auth / registration steps
│       ├── Hooks.java                # Before/After hooks (cleanup)
│       └── TestContext.java          # Shared state & request helpers
└── resources/
    ├── config.properties             # Base URL & credentials
    ├── features/
    │   ├── courses.feature           # Course CRUD & search scenarios
    │   ├── enrolments.feature        # Enrol, drop, history, active
    │   ├── login.feature             # Instructor & student login
    │   ├── status.feature            # Health check
    │   └── user_journey.feature      # End-to-end lifecycle scenario
    ├── junit-platform.properties
    └── log4j2.xml
```

## API Endpoints Covered

| Area | Endpoints |
|------|-----------|
| Status | `GET /status` |
| Login | `POST /instructor/login`, `POST /student/login` |
| Registration | `POST /instructor/register`, `POST /student/register` |
| Courses | `GET /courses/all`, `POST /courses`, `DELETE /courses/:id`, `GET /courses/title/:title`, `GET /courses/instructor/:name`, `GET /courses/availability/:code` |
| Enrolments | `POST /enrolments/enrol`, `POST /enrolments/drop`, `GET /enrolments/active`, `GET /enrolments/history` |

## Test Scenarios

- **Login** — Valid login, wrong password, nonexistent user (instructor & student)
- **Courses** — Create, search by title/instructor, check availability, delete, auth failures, validation (missing fields, invalid dates, duplicate code)
- **Enrolments** — Enrol, drop, active list, history, duplicate enrol, capacity tracking, auth failures, 404 errors
- **User Journey** — Full end-to-end lifecycle: register → create course → enrol → verify slots → drop → verify history → delete course
- **Status** — Server health check

## Prerequisites

- **Java 21** (or higher)
- **Maven 3.x**
- **Allure CLI** (optional, for viewing reports)

## Configuration

Credentials and base URL are in `src/test/resources/config.properties`. Environment variables override file values (e.g. `BASE_URL`, `PASSWORD`).

## How to Run

```bash
# Run all tests
mvn clean test

# Run by tag
mvn clean test -Dcucumber.filter.tags="@Course"
mvn clean test -Dcucumber.filter.tags="@Login"
mvn clean test -Dcucumber.filter.tags="@Enrolment"
mvn clean test -Dcucumber.filter.tags="@UserJourney"
mvn clean test -Dcucumber.filter.tags="@Status"
```

## Allure Report

```bash
# Generate and open the report
mvn allure:serve
```

Results are saved to `target/allure-results/`.

## Key Design Decisions

- **PicoContainer DI** — `TestContext` is injected into all step classes for shared state (tokens, IDs, last response)
- **Automatic cleanup** — `@After` hook deletes any course created during a scenario
- **Rate-limit retry** — Built-in retry logic handles API rate limiting (429 responses)
- **Unique test data** — Each scenario generates unique usernames/course codes using timestamp + counter to avoid collisions
