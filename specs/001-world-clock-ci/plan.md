# Implementation Plan: World Clock App with CI/CD and Docker Delivery

**Branch**: `001-world-clock-ci` | **Date**: 2026-12-08 | **Spec**: [spec.md](spec.md)

## Summary
A minimal Java 21 console app (`HelloWorld`, `WorldClock`) using `java.time` for zone
conversion and Log4j 2 for output, tested with JUnit 5, built by Maven, verified by a GitHub
Actions `Build` workflow, run every 10 minutes by a `Scheduled World Clock` workflow, and
shipped as a multi-stage Docker image pushed to Docker Hub.

## Technical Context
**Language/Version**: Java 21 (Temurin)
**Primary Dependencies**: Log4j 2.24.3 (api + core); JUnit Jupiter 5.11.4 (test)
**Build**: Maven 3.9 — compiler 3.13.0, surefire 3.5.2, exec-maven-plugin 3.5.0 (default main `WorldClock`)
**Storage**: N/A
**Testing**: JUnit 5 via surefire; fixed `Instant`s for deterministic time tests
**Target Platform**: GitHub-hosted `ubuntu-latest` runners; any Docker host (linux/amd64)
**Project Type**: Single project, console app
**Performance Goals**: N/A (one-shot CLI); CI under 5 min
**Constraints**: No frameworks; default package; least-privilege workflow permissions
**Scale/Scope**: 2 main classes, 2 test classes, 2 workflows, 1 Dockerfile

## Constitution Check
- [x] **I. Learning-first** — built in stages 1–9, documented in `docs/LEARNING-NOTES.md`.
- [x] **II. Test-first** — logic in `getMessage()` / `format(Instant, ZoneId)`; 12 deterministic tests.
- [x] **III. Reproducible** — Java 21 pinned in pom, workflows and Dockerfile; plugin versions pinned.
- [x] **IV. CI source of truth** — `Build` runs on push/PR; `permissions: contents: read`.
- [x] **V. Secrets** — `DOCKER_USERNAME` / `DOCKER_PASSWORD` from secrets only.
- [x] **VI. Simplicity** — plain `main` methods, no DI/framework.
- [ ] ⚠️ Docker push runs on PRs (spec GAP-1); tracked, not a principle violation but a hygiene issue.

## Project Structure
```text
pom.xml
Dockerfile
.dockerignore
src/main/java/HelloWorld.java        # greeting
src/main/java/WorldClock.java        # ZONES map + format() + main()
src/main/resources/log4j2.xml        # console appender, root=info
src/test/java/HelloWorldTest.java    # 4 tests
src/test/java/WorldClockTest.java    # 8 tests
.github/workflows/build.yml          # CI: test → package → run → docker push
.github/workflows/scheduled.yml      # cron */10 + dispatch → run WorldClock
docs/LEARNING-NOTES.md               # stages 1–9
docs/GITHUB-ACTIONS-ROADMAP.md       # stages 10–24
```

## Phase 0: Research
See [research.md](research.md).

## Phase 1: Design
- [data-model.md](data-model.md) — zone map and format.
- [contracts/](contracts/) — CLI output contract and CI/Docker contract.
- [quickstart.md](quickstart.md) — run/verify locally, in CI and in Docker.

## Phase 2: Tasks
See [tasks.md](tasks.md).

## Complexity Tracking
| Violation | Why Needed | Simpler Alternative Rejected Because |
|---|---|---|
| — | — | — |
