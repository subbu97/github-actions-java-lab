# GitHub Actions Java Lab — Constitution

## Core Principles

### I. Learning-First, Small Increments
Every change is a self-contained learning stage. A stage adds one concept (a tool, a workflow
feature, a packaging step) and is documented in `docs/LEARNING-NOTES.md` with
*What was built → Key concepts → Commands → Q&A → References*.

### II. Test-First (NON-NEGOTIABLE)
Behaviour lives in small, pure, package-private methods (e.g. `HelloWorld.getMessage()`,
`WorldClock.format(Instant, ZoneId)`) so it can be unit-tested with fixed inputs. Tests are
written or updated **before** the implementation changes, and `mvn -B test` must be green
before merge. Time-dependent logic is tested with fixed `Instant`s, never `Instant.now()`.

### III. Reproducible Builds
- Java version is pinned in one place per tool: `maven.compiler.release` (pom),
  `java-version` (workflows), base image tags (Dockerfile). They must agree (currently **21**).
- All Maven plugins and dependencies use explicit versions.
- Docker images are multi-stage: build with Maven, run on a JRE-only image as a non-root user.

### IV. CI is the Source of Truth
Every push and pull request runs the `Build` workflow. A change is "done" only when CI passes.
Workflows declare least-privilege `permissions:` (default `contents: read`).

### V. Secrets Stay Out of Code
Credentials (Docker Hub, tokens) are only read from GitHub Actions secrets
(`${{ secrets.* }}`) and are never committed, echoed or baked into images.

### VI. Simplicity
No frameworks beyond what a stage teaches. Default package, plain `main` methods, Log4j 2 for
output. Add abstraction only when a stage needs it.

## Technology Constraints

| Area | Choice |
|---|---|
| Language | Java 21 (Temurin) |
| Build | Maven 3.9 (`maven-compiler`, `surefire`, `exec-maven-plugin`) |
| Logging | Log4j 2 (`log4j2.xml`, console appender) |
| Tests | JUnit 5 (Jupiter) |
| CI | GitHub Actions, `ubuntu-latest` |
| Container | Docker multi-stage, `eclipse-temurin:21-jre` runtime |
| Registry | Docker Hub `subbu97/helloworld-app` (GHCR planned, roadmap #17) |

## Development Workflow

1. Write/update the spec in `specs/NNN-feature/spec.md`.
2. Plan in `plan.md`, break down in `tasks.md`.
3. Branch (`git switch -c NNN-feature`), write failing tests, implement, run `mvn -B test`.
4. Open a PR; CI must pass; update `docs/` with the stage notes.

## Governance

This constitution overrides ad-hoc preferences. Amendments require updating this file, bumping
the version below, and noting the reason in the commit message. Plans must include a
*Constitution Check* section that confirms each principle.

**Version**: 1.0.0 | **Ratified**: 2026-12-08 | **Last Amended**: 2026-12-08
