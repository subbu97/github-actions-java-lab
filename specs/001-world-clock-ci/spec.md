# Feature Specification: World Clock App with CI/CD and Docker Delivery

**Feature Branch**: `001-world-clock-ci`
**Created**: 2026-12-08
**Status**: Implemented (retroactive spec of the existing code)
**Input**: User description: "A Java app that greets the user and prints the current time in
UTC, US Eastern and India, built and tested automatically on GitHub Actions, run on a schedule,
and shipped as a Docker image."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - See the time in key zones (Priority: P1)
As a developer working across time zones, I run one command and see the current time locally
and in UTC, US Eastern and India, so I can coordinate with colleagues.

**Why this priority**: This is the core value of the app.
**Independent Test**: `mvn -q compile exec:java` prints 4 lines (Local, UTC, EST, IST).

**Acceptance Scenarios**:
1. **Given** the instant `2026-01-15T12:00:00Z`, **When** formatted for EST, **Then** the output is
   `2026-01-15 07:00:00 EST (-05:00)`.
2. **Given** the instant `2026-07-15T12:00:00Z`, **When** formatted for EST, **Then** the output is
   `2026-07-15 08:00:00 EDT (-04:00)` (daylight saving is applied).
3. **Given** the instant `2026-01-15T12:00:00Z`, **When** formatted for IST, **Then** the output is
   `2026-01-15 17:30:00 IST (+05:30)`.
4. **Given** `2026-01-15T20:00:00Z`, **When** formatted for IST, **Then** the date rolls over to
   `2026-01-16 01:30:00 IST (+05:30)`.

### User Story 2 - Greeting (Priority: P3)
As a learner, I run `HelloWorld` and see a greeting logged, proving the toolchain works.

**Independent Test**: `mvn -q compile exec:java -Dexec.mainClass=HelloWorld` logs `Hello, World Subbu!`.

**Acceptance Scenarios**:
1. **Given** the app, **When** `HelloWorld.getMessage()` is called, **Then** it returns
   `Hello, World Subbu!` (non-blank, starts with "Hello").

### User Story 3 - Automatic build & test on every change (Priority: P1)
As a contributor, every push to `main`/`master` and every pull request is compiled, tested and
packaged automatically, so broken code is caught before merge.

**Independent Test**: Open a PR; the `Build` workflow runs and reports pass/fail on the PR.

**Acceptance Scenarios**:
1. **Given** a PR, **When** a test fails, **Then** the workflow fails and the surefire reports are
   still uploaded as the `test-reports` artifact.
2. **Given** a green build, **When** the workflow finishes, **Then** the JAR is packaged and
   `HelloWorld`/`WorldClock` run successfully.

### User Story 4 - Scheduled world clock (Priority: P2)
As the repo owner, I want the world clock to run automatically every 10 minutes and on demand,
so I can see scheduled workflows working.

**Independent Test**: Trigger `Scheduled World Clock` via *Run workflow*; the log shows the times.

**Acceptance Scenarios**:
1. **Given** the cron `*/10 * * * *`, **When** GitHub fires the schedule, **Then** `WorldClock` runs.
2. **Given** the Actions tab, **When** *Run workflow* is clicked, **Then** it runs immediately.

### User Story 5 - Container image (Priority: P2)
As an operator, I can pull a Docker image and run the world clock (default) or the greeting
anywhere Docker runs.

**Independent Test**: `docker build -t clock . && docker run --rm clock` prints the times;
`docker run --rm clock HelloWorld` prints the greeting.

**Acceptance Scenarios**:
1. **Given** a successful CI build, **When** the Docker step runs, **Then** the image is pushed to
   `docker.io/subbu97/helloworld-app` using the `DOCKER_USERNAME`/`DOCKER_PASSWORD` secrets.
2. **Given** the image, **When** it runs, **Then** the process runs as non-root user `appuser`.

### Edge Cases
- Daylight saving: `America/New_York` switches between EST (-05:00) and EDT (-04:00); labels
  stay "EST" as the key, the formatted output shows the real abbreviation.
- Half-hour offsets (IST +05:30) and date rollover across midnight.
- Runner/container default zone is UTC, so the "Local" line equals UTC in CI and Docker.
- GitHub may delay or skip scheduled runs under load; schedules run only on the default branch
  and are disabled after 60 days of repo inactivity.
- Pull requests from forks have no access to secrets, so the Docker push step fails there.

## Requirements *(mandatory)*

### Functional Requirements
- **FR-001**: The app MUST print the current instant for the system default zone ("Local") and
  for UTC, EST (`America/New_York`) and IST (`Asia/Kolkata`), in that order.
- **FR-002**: Times MUST use the pattern `yyyy-MM-dd HH:mm:ss z (xxx)` with `Locale.US`.
- **FR-003**: All output MUST go through Log4j 2 (console appender), not `System.out`.
- **FR-004**: `HelloWorld` MUST log the greeting `Hello, World Subbu!`.
- **FR-005**: CI MUST run on push to `main`/`master`, on pull requests and on manual dispatch.
- **FR-006**: CI MUST run unit tests, always upload `target/surefire-reports/`, package the JAR
  and run the app.
- **FR-007**: A scheduled workflow MUST run `WorldClock` every 10 minutes (UTC) and on dispatch.
- **FR-008**: The Docker image MUST be multi-stage, JRE-only at runtime, run as non-root, with
  `WorldClock` as the overridable default main class.
- **FR-009**: Workflows MUST use `permissions: contents: read` by default.
- **FR-010**: Registry credentials MUST come from GitHub secrets only.

### Key Entities
- **Zone entry**: label (`UTC`/`EST`/`IST`) → `ZoneId`; insertion-ordered (`LinkedHashMap`).
- **Formatted time**: string produced from an `Instant` + `ZoneId` (see data-model.md).

## Success Criteria *(mandatory)*
- **SC-001**: `mvn -B test` passes all 12 unit tests (4 HelloWorld + 8 WorldClock).
- **SC-002**: The `Build` workflow completes green on `master` in under 5 minutes with a warm cache.
- **SC-003**: The scheduled workflow produces a run log with 4 time lines at least hourly.
- **SC-004**: The runtime image contains no JDK/Maven and runs as a non-root user.

## Known Gaps (follow-ups)
- **GAP-1**: The Docker push step has no `if:` guard, so it also runs on pull requests
  (fails on forks, pushes unreviewed images). Fix: roadmap #10.
- **GAP-2**: No `concurrency` / path filters; doc-only commits trigger full builds (roadmap #12).
- **GAP-3**: Third-party push action instead of official `docker/*` actions + GHCR (roadmap #17).
