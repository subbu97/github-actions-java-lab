# Tasks: World Clock App with CI/CD and Docker Delivery

**Input**: `/specs/001-world-clock-ci/` (spec.md, plan.md, data-model.md, contracts/)
**Format**: `[ID] [P?] [Story] Description` — `[P]` = parallelisable (different files)
**Status**: `[x]` = already implemented in the repo, `[ ]` = open follow-up

## Phase 1: Setup
- [x] T001 Create Maven project `pom.xml` (groupId `com.example`, Java 21 `maven.compiler.release`)
- [x] T002 [P] Pin plugins: compiler 3.13.0, surefire 3.5.2, exec 3.5.0 (`mainClass=WorldClock`)
- [x] T003 [P] Add `.gitignore` (`target/`, `.idea/`, `*.iml`)

## Phase 2: Foundational
- [x] T004 Add Log4j 2.24.3 api+core to `pom.xml`
- [x] T005 Create `src/main/resources/log4j2.xml` (console appender, root `info`)
- [x] T006 Add JUnit Jupiter 5.11.4 (test scope)

## Phase 3: US2 – Greeting (P3, built first as toolchain smoke test)
- [x] T007 [P] [US2] Write `src/test/java/HelloWorldTest.java` (exact message, not blank, starts with "Hello", main runs)
- [x] T008 [US2] Implement `src/main/java/HelloWorld.java` (`getMessage()` + log in `main`)

## Phase 4: US1 – World clock (P1) 🎯 MVP
- [x] T009 [P] [US1] Write `src/test/java/WorldClockTest.java`: zone order, zone IDs, UTC, EST winter, EDT summer, IST, IST date rollover, main runs
- [x] T010 [US1] Implement `WorldClock.ZONES` (`LinkedHashMap`: UTC, America/New_York, Asia/Kolkata)
- [x] T011 [US1] Implement `WorldClock.format(Instant, ZoneId)` with `yyyy-MM-dd HH:mm:ss z (xxx)`, `Locale.US`
- [x] T012 [US1] Implement `main`: one `Instant.now()`, log Local + each zone
**Checkpoint**: `mvn -B test` → 12/12 green; `mvn -q compile exec:java` prints 4 lines

## Phase 5: US3 – CI build (P1)
- [x] T013 [US3] Create `.github/workflows/build.yml` with triggers push (main/master), PR, dispatch; `permissions: contents: read`
- [x] T014 [US3] Steps: checkout@v4, setup-java@v4 (temurin 21, `cache: maven`), `mvn -B test`
- [x] T015 [US3] Upload `target/surefire-reports/` as `test-reports` with `if: always()`
- [x] T016 [US3] Package (`mvn -B package -DskipTests`) and run (`mvn -B -q exec:java`)

## Phase 6: US4 – Scheduled run (P2)
- [x] T017 [P] [US4] Create `.github/workflows/scheduled.yml` (cron `*/10 * * * *` + dispatch) running `WorldClock`

## Phase 7: US5 – Docker image (P2)
- [x] T018 [P] [US5] Create `.dockerignore`
- [x] T019 [US5] Create multi-stage `Dockerfile` (maven build → temurin 21 JRE, non-root `appuser`, `ENTRYPOINT` + `CMD ["WorldClock"]`)
- [x] T020 [US5] Add Docker build & push step to `build.yml` (Docker Hub `subbu97/helloworld-app`, secrets)

## Phase 8: Polish & Follow-ups
- [x] T021 [P] Document stages 1–9 in `docs/LEARNING-NOTES.md`; roadmap in `docs/GITHUB-ACTIONS-ROADMAP.md`
- [ ] T022 GAP-1: Guard Docker push with `if: github.event_name == 'push' && github.ref == 'refs/heads/master'` in `build.yml`
- [ ] T023 [P] GAP-2: Add `concurrency` (cancel-in-progress) and `paths-ignore: ['docs/**', '**/*.md']` to `build.yml`
- [ ] T024 GAP-3: Move image publishing to `docker.yml` with official `docker/*` actions + GHCR (`packages: write`)
- [ ] T025 [P] Add `README.md` with build badge and quickstart link
- [ ] T026 [P] Write `$GITHUB_STEP_SUMMARY` world-clock table in `scheduled.yml`

## Dependencies & Execution Order
- Phase 1 → Phase 2 → (Phase 3 ∥ Phase 4) → Phase 5 → (Phase 6 ∥ Phase 7) → Phase 8
- T020 depends on T019 and on repo secrets `DOCKER_USERNAME` / `DOCKER_PASSWORD`
- T022 must land before T024 (avoid PRs pushing images in both workflows)
