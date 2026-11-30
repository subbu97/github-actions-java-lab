# GitHub Actions Java Lab — Learning Notes

A step-by-step learning path built from this repo. Each stage says **what was built**,
the **key concepts**, the **commands** to try, a **Q&A** drawn from real problems hit
along the way, and **references** for going deeper.

| Stage | Topic | Files |
|---|---|---|
| 1 | Java + Maven project basics | `pom.xml`, `src/main/java/HelloWorld.java` |
| 2 | Logging with Log4j 2 | `src/main/resources/log4j2.xml` |
| 3 | Unit testing with JUnit 5 | `src/test/java/*Test.java` |
| 4 | Java time zones (`java.time`) | `src/main/java/WorldClock.java` |
| 5 | Git & GitHub authentication | — |
| 6 | CI with GitHub Actions | `.github/workflows/build.yml` |
| 7 | Scheduled workflows (cron) | `.github/workflows/scheduled.yml` |
| 8 | Docker images | `Dockerfile`, `.dockerignore` |
| 9 | Publishing images from CI | `build.yml` → "Push Docker Image" step |

---

## Stage 1 — Java + Maven project basics

### What was built
A single-class Java program, then a Maven project around it so dependencies, compiling,
testing and packaging are handled by one tool.

### Key concepts
- **Standard layout:** `src/main/java` (code), `src/main/resources` (config on the classpath),
  `src/test/java` (tests), `target/` (build output — never commit it).
- **Coordinates:** `groupId:artifactId:version` uniquely identify a project or dependency.
- **`maven.compiler.release`:** the Java version the code is compiled for (here `21`).
  The JDK running Maven must be **this version or newer**.
- **Lifecycle phases:** `validate → compile → test → package → verify → install → deploy`.
  Running a phase runs every phase before it (`mvn package` also runs `test`).
- **Plugins** do the work: compiler, surefire (tests), exec (run a main class).
- **Single-file source launch:** `java HelloWorld.java` runs a file without a build — handy
  before any dependencies exist.

### Commands
```bash
java src/main/java/HelloWorld.java          # before Maven/Log4j existed
mvn compile                                 # compile to target/classes
mvn package                                 # build target/*.jar (runs tests)
mvn -q compile exec:java                    # run the default main class (pom: exec plugin)
mvn -q compile exec:java -Dexec.mainClass=HelloWorld   # run a specific main class
mvn dependency:tree                         # see where every jar comes from
```

### Q&A
**Q: Why does the pom pin plugin versions (`maven-compiler-plugin 3.13.0`, etc.)?**
A: Without explicit versions Maven uses defaults tied to the Maven version installed,
so builds differ between machines. Pinning makes local and CI builds identical.

**Q: What does `-B` mean in CI?**
A: Batch mode — no interactive prompts and no coloured progress output, so logs stay clean.

**Q: What does `-q` do?**
A: Quiet — only errors and your program's own output are printed.

**Q: `mvn: command not found` — what now?**
A: Install it (`sudo apt install maven`) or add the **Maven Wrapper** (`mvn wrapper:wrapper`),
which commits a `./mvnw` script that downloads the right Maven on first use.

### References
- Maven in 5 Minutes — https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html
- Build lifecycle — https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
- Exec Maven Plugin — https://www.mojohaus.org/exec-maven-plugin/
- Maven Wrapper — https://maven.apache.org/wrapper/
- JEP 330 (launch single-file programs) — https://openjdk.org/jeps/330

---

## Stage 2 — Logging with Log4j 2

### What was built
`System.out.println` was replaced by a Log4j 2 `Logger`, configured by `log4j2.xml`.

### Key concepts
- **Two jars:** `log4j-api` (what your code calls) and `log4j-core` (the implementation).
- **Logger per class:** `LogManager.getLogger(HelloWorld.class)` — the class name appears in output.
- **Levels:** `TRACE < DEBUG < INFO < WARN < ERROR < FATAL`. The root logger is `info`, so
  `debug` lines are hidden.
- **Appender + layout:** `Console` appender with a `PatternLayout`:
  `%d{HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n` → time, thread, level, logger, message.
- **Parameterised messages:** `LOGGER.info("{} : {}", label, value)` — the string is only built
  if the level is enabled; cheaper and safer than string concatenation.
- **Config discovery:** Log4j finds `log4j2.xml` on the classpath; Maven copies
  `src/main/resources` into it.

### Q&A
**Q: Why not just `System.out.println`?**
A: Logging gives levels you can switch on/off without code changes, timestamps, thread and
class names, and can write to files or other targets just by editing config.

**Q: Log4j had a famous vulnerability — is this safe?**
A: Log4Shell (CVE-2021-44228) affected 2.0-beta9 through 2.14.1. This repo uses **2.24.3**.
Keep dependencies updated (e.g. Dependabot) and avoid versions older than 2.17.1.

**Q: What does `status="WARN"` in `<Configuration>` mean?**
A: It controls Log4j's *own* internal logging (config problems), not your application's level.

### References
- Log4j 2 manual — https://logging.apache.org/log4j/2.x/manual/index.html
- Configuration — https://logging.apache.org/log4j/2.x/manual/configuration.html
- Pattern layout — https://logging.apache.org/log4j/2.x/manual/pattern-layout.html
- Log4j security page — https://logging.apache.org/security.html

---

## Stage 3 — Unit testing with JUnit 5

### What was built
`HelloWorldTest` and `WorldClockTest`. To make `HelloWorld` testable, the message moved
into a `getMessage()` method instead of being hard-coded in `main`.

### Key concepts
- **Design for testability:** pull logic into small methods that *return* values; keep
  `main` thin. `WorldClock.format(Instant, ZoneId)` takes the time as a parameter so tests
  can use a **fixed instant** instead of "now".
- **JUnit 5 (Jupiter):** `@Test` methods + `Assertions` (`assertEquals`, `assertTrue`,
  `assertDoesNotThrow`, …). Dependency scope is `test` — not shipped in the app.
- **Surefire plugin** runs tests during `mvn test`; reports go to `target/surefire-reports/`.
- **Package-private access:** `static String getMessage()` (no `public`) is visible to tests
  because they are in the same package.

### Commands
```bash
mvn test                                                   # all tests
mvn test -Dtest=WorldClockTest                             # one class
mvn test -Dtest=HelloWorldTest#messageIsExpectedGreeting   # one method
```

### Q&A
**Q: Why test with fixed dates like `2026-01-15T12:00:00Z` instead of `Instant.now()`?**
A: Tests must give the same result every run. "Now" changes, and DST makes some
moments behave differently — fixed winter/summer instants test both EST and EDT on purpose.

**Q: The message changed and the build broke. Why?**
A: `messageIsExpectedGreeting` asserts the exact text. Changing `"Hello, World! Subbu"` to
`"Hello, World Subbu!"` required updating the test too — that's the test doing its job.

**Q: Does `mainRunsWithoutError` really test anything?**
A: Only that nothing throws (a "smoke test"). Asserting on log output would need a test
appender — a good next exercise.

### References
- JUnit 5 user guide — https://junit.org/junit5/docs/current/user-guide/
- Maven Surefire Plugin — https://maven.apache.org/surefire/maven-surefire-plugin/

---

## Stage 4 — Java time zones (`java.time`)

### What was built
`WorldClock` logs the current time for Local, UTC, EST and IST from **one** `Instant`.

### Key concepts
- **`Instant`** = a point on the UTC timeline. **`ZoneId`** = rules for a region.
  **`ZonedDateTime.ofInstant(instant, zone)`** = that point shown in that region.
- **Use region IDs, not abbreviations:** `America/New_York`, `Asia/Kolkata`. Abbreviations
  like "EST" are ambiguous and don't know about daylight saving.
- **DST:** New York is `EST (-05:00)` in winter and `EDT (-04:00)` in summer. India has no DST.
- **Formatter locale:** `DateTimeFormatter.ofPattern(..., Locale.US)` — zone *names* (`z`)
  depend on locale; `xxx` prints the numeric offset like `+05:30`.
- **Capture "now" once** so every zone shows the exact same moment.

### Q&A
**Q: Why did New York print as `GMT-05:00` instead of `EST` at first?**
A: Zone names are localised. With the machine's default locale, Java had no short name for
New York. Pinning `Locale.US` gives `EST`/`EDT`.

**Q: I want EST all year, not EDT in summer.**
A: Use a fixed offset: `ZoneId.of("-05:00")`. You lose DST awareness — usually not what
people want for "New York time".

**Q: Why does "Local" show UTC inside Docker / GitHub Actions?**
A: Containers and CI runners default to UTC. Set `TZ`, e.g. `docker run -e TZ=Asia/Kolkata …`.

### References
- `java.time` package — https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/package-summary.html
- `DateTimeFormatter` patterns — https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/format/DateTimeFormatter.html
- Oracle Date-Time tutorial — https://docs.oracle.com/javase/tutorial/datetime/
- IANA tz database list — https://en.wikipedia.org/wiki/List_of_tz_database_time_zones

---

## Stage 5 — Git & GitHub authentication

### What was built
A local repo pushed to `github.com/subbu97/github-actions-java-lab`, with a feature branch
(`future`) merged through a pull request.

### Key concepts
- **Identity vs authentication:** `git config user.name/user.email` only labels commits.
  Pushing needs **authentication** — SSH key or HTTPS + token.
- **HTTPS:** GitHub no longer accepts account passwords; the "password" is a
  **Personal Access Token (PAT)**.
  - *Classic PAT:* tick scopes `repo` (+ `workflow` to change `.github/workflows/*`).
  - *Fine-grained PAT:* choose **Only select repositories**, then add permissions
    **Contents: Read and write** and **Workflows: Read and write**.
- **SSH:** add `~/.ssh/id_ed25519.pub` to GitHub → no password prompts afterwards.
- **Credential helper:** `git config --global credential.helper store` saves the token
  (plain text in `~/.git-credentials`); `cache` keeps it in memory for a while.

### Commands
```bash
git remote -v                                         # where am I pushing?
git remote set-url origin git@github.com:subbu97/github-actions-java-lab.git   # SSH
git remote set-url origin https://github.com/subbu97/github-actions-java-lab.git # HTTPS
ssh -T git@github.com                                 # should say "Hi subbu97!"
git push -u origin future                             # push + set upstream

# Check what a token can do, without leaving it in shell history:
read -s -p "Token: " GH_TOKEN; echo
curl -s -o /dev/null -D - -H "Authorization: token $GH_TOKEN" \
  https://api.github.com/repos/subbu97/github-actions-java-lab \
  | grep -iE '^HTTP|x-oauth-scopes|github-authentication-token-expiration'
unset GH_TOKEN
```

### Q&A (all real errors from this lab)
**Q: `Author identity unknown` on commit.**
A: Set `git config user.name` / `user.email` (add `--global` for all repos).

**Q: `Permission denied (publickey)` over SSH.**
A: The key isn't on your GitHub account. Also check the remote URL for typos — here it had a
stray trailing dot (`...java-lab.git.`).

**Q: `remote: Permission to … denied to subbu97` / HTTP 403.**
A: Authentication **worked** (GitHub knows it's you) but the token lacks **write** access.
Classic: add `repo`. Fine-grained: select the repo and grant Contents read/write.

**Q: I can't see "Contents"/"Workflows" in the fine-grained token page.**
A: Repository access is probably "Public repositories" (read-only), which hides repository
permissions. Switch to **Only select repositories**, then use **+ Add permissions**.

**Q: The curl check returned `401`.**
A: The literal text `YOUR_TOKEN` was sent. `401` = bad/expired token; `200` = token valid;
no `x-oauth-scopes` header = it's a fine-grained token.

**Q: `could not read Username … No such device or address`.**
A: The shell wasn't interactive (e.g. an IDE/agent prompt). Run `git push` in a real terminal.

**Q: Should I paste my token into chat or a file in the repo?**
A: Never. Treat tokens like passwords; if one leaks, revoke it on GitHub immediately.

### References
- Managing personal access tokens — https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens
- Adding an SSH key — https://docs.github.com/en/authentication/connecting-to-github-with-ssh/adding-a-new-ssh-key-to-your-github-account
- Troubleshooting `Permission denied (publickey)` — https://docs.github.com/en/authentication/troubleshooting-ssh/error-permission-denied-publickey
- Git credential storage — https://git-scm.com/book/en/v2/Git-Tools-Credential-Storage

---

## Stage 6 — CI with GitHub Actions (`build.yml`)

### What was built
A workflow that, on every push to `main`/`master` and every pull request, sets up JDK 21,
runs tests, uploads test reports, packages the jar and runs the app.

### Key concepts
- **Anatomy:** `on` (triggers) → `jobs` → `runs-on` (runner) → `steps` (`uses:` an action or
  `run:` a shell command).
- **Triggers used:** `push` (filtered by branch), `pull_request`, `workflow_dispatch`
  (manual "Run workflow" button).
- **`permissions: contents: read`:** least privilege for the automatic `GITHUB_TOKEN`.
- **`actions/setup-java` with `cache: maven`:** caches `~/.m2` so dependencies aren't
  re-downloaded every run.
- **Separate test step + `if: always()` upload:** the log shows clearly whether *tests* or
  *packaging* failed, and reports are downloadable even when tests fail.
- **`-DskipTests` on package:** tests already ran; don't run them twice.
- **Enable/disable:** a workflow can be disabled from the Actions tab without deleting the file.

### Q&A
**Q: The build failed after changing `java-version` to `17`. Why?**
A: `pom.xml` had `maven.compiler.release` = `21`. A JDK 17 cannot compile for Java 21
(`error: release version 21 not supported`). The workflow JDK must be ≥ the pom release.

**Q: Where are the test results?**
A: In the run's **Artifacts** section → `test-reports`.

**Q: The step is named "Run HelloWorld" but prints the world clock.**
A: `mvn exec:java` runs the pom's default `mainClass`, which is now `WorldClock`. Rename the
step or pass `-Dexec.mainClass=HelloWorld`.

**Q: Why pin `@v4` on actions?**
A: Major-version tags get fixes but no breaking changes. For maximum supply-chain safety,
pin to a full commit SHA instead.

### References
- Workflow syntax — https://docs.github.com/en/actions/writing-workflows/workflow-syntax-for-github-actions
- Events that trigger workflows — https://docs.github.com/en/actions/writing-workflows/choosing-when-your-workflow-runs/events-that-trigger-workflows
- `actions/setup-java` — https://github.com/actions/setup-java
- `actions/upload-artifact` — https://github.com/actions/upload-artifact
- Building and testing Java with Maven — https://docs.github.com/en/actions/use-cases-and-examples/building-and-testing/building-and-testing-java-with-maven
- Security hardening for Actions — https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions

---

## Stage 7 — Scheduled workflows (`scheduled.yml`)

### What was built
A workflow that runs `WorldClock` every 10 minutes (`cron: '*/10 * * * *'`), plus a manual
`workflow_dispatch` trigger.

### Key concepts
- **Cron fields:** `minute hour day-of-month month day-of-week`, always in **UTC**.
  `*/10 * * * *` = minute 0, 10, 20, … of every hour.
- **Default branch only:** scheduled workflows run from the default branch (`master` here).
  A cron file on a feature branch never fires on its own.
- **Best-effort timing:** runs can start late or be dropped under load; the shortest
  interval is 5 minutes.
- **Auto-disable:** in public repos, schedules are disabled after 60 days without repo activity.
- **Independent workflows:** disabling `build.yml` has no effect on `scheduled.yml`.

### Q&A
**Q: `scheduled.yml` is active on `master` but never ran. Why?**
A: Most often the schedule simply hasn't been picked up yet, or runs are delayed. It can
also happen when the file arrived via a merge. Fixes:
1. Run it manually once (Actions → Scheduled World Clock → **Run workflow**).
2. Push a commit that changes `scheduled.yml` itself on `master` (even a comment) so GitHub
   re-reads the schedule.
3. Wait 15–30 minutes before judging.

**Q: Will every-10-minutes cost money?**
A: Free on public repos. On private repos ~4,300 runs/month would quickly use the free
Actions minutes.

**Q: How do I check runs without the UI?**
A: `curl -s "https://api.github.com/repos/subbu97/github-actions-java-lab/actions/runs?per_page=5"`
(works unauthenticated for public repos) — look at `event: "schedule"`.

### References
- `schedule` event — https://docs.github.com/en/actions/writing-workflows/choosing-when-your-workflow-runs/events-that-trigger-workflows#schedule
- Disabling/enabling workflows — https://docs.github.com/en/actions/managing-workflow-runs-and-deployments/managing-workflow-runs/disabling-and-enabling-a-workflow
- Cron expression helper — https://crontab.guru/

---

## Stage 8 — Docker images (`Dockerfile`)

### What was built
A **multi-stage** image: Maven + JDK 21 builds the jar; a slim JRE 21 image runs it as a
non-root user. Default program is `WorldClock`; pass `HelloWorld` to run the other.

### Key concepts
- **Multi-stage build:** the final image contains only the JRE, `app.jar` and `lib/*.jar`
  — no Maven, no source code → smaller and safer.
- **Layer caching:** `COPY pom.xml` + `dependency:go-offline` *before* `COPY src` — editing
  code doesn't re-download dependencies.
- **`ENTRYPOINT` + `CMD`:** `ENTRYPOINT` is the fixed command (`java -cp …`); `CMD` is the
  default argument (`WorldClock`) and is replaced by whatever you pass to `docker run`.
- **Classpath wildcard:** `/app/lib/*` is expanded by Java itself, so it works in exec form.
- **Non-root user:** `USER appuser` limits damage if the app is compromised.
- **`.dockerignore`:** keeps `target/`, `.git/`, `.idea/` out of the build context.

### Commands
```bash
docker build -t github-actions-java-lab .
docker run --rm github-actions-java-lab                   # WorldClock (default)
docker run --rm github-actions-java-lab HelloWorld        # override CMD
docker run --rm -e TZ=Asia/Kolkata github-actions-java-lab   # local time = IST
docker images github-actions-java-lab                     # size
docker history github-actions-java-lab                    # layers
```

### Q&A
**Q: Why skip tests inside the Docker build?**
A: CI already runs them; skipping keeps image builds fast. (The alternative is to run them
in the build stage so a broken build can never produce an image.)

**Q: The image is ~480 MB. How to shrink it?**
A: Use an Alpine-based JRE (`eclipse-temurin:21-jre-alpine`), or build a custom minimal
runtime with `jlink`.

**Q: Fat jar vs `lib/` folder?**
A: Both work. A separate `lib/` layer is cached and changes rarely; a fat (shaded) jar is a
single file but changes on every code edit.

### References
- Multi-stage builds — https://docs.docker.com/build/building/multi-stage/
- Dockerfile reference — https://docs.docker.com/reference/dockerfile/
- Build best practices — https://docs.docker.com/build/building/best-practices/
- `.dockerignore` — https://docs.docker.com/build/concepts/context/#dockerignore-files
- Eclipse Temurin images — https://hub.docker.com/_/eclipse-temurin

---

## Stage 9 — Publishing images from CI

### What was built
`build.yml` ends with a step that builds and pushes `subbu97/helloworld-app` to Docker Hub
using `mr-smithers-excellent/docker-build-push@v4`.

### Key concepts
- **Secrets:** `DOCKER_USERNAME` / `DOCKER_PASSWORD` live in repo **Settings → Secrets and
  variables → Actions**, referenced as `${{ secrets.NAME }}`; they are masked in logs.
- **Use an access token, not your password,** for `DOCKER_PASSWORD` (Docker Hub → Account
  settings → Personal access tokens).
- **Secrets and forks:** secrets are not passed to `pull_request` runs from forks, so a push
  step there will fail — usually restrict pushing to `push` events on the default branch
  (`if: github.event_name == 'push'`).
- **Official alternative:** `docker/login-action` + `docker/build-push-action`, maintained by
  Docker, with built-in caching and multi-platform builds.

### Q&A
**Q: Every PR now tries to push an image. Is that OK?**
A: Usually not — images from unmerged code end up in the registry. Add an `if:` condition so
only pushes to `master` publish.

**Q: How should images be tagged?**
A: `latest` alone makes rollbacks hard. Also tag with the commit SHA (`${{ github.sha }}`)
or a version, so each build is traceable.

**Q: Docker Hub or GitHub Container Registry (GHCR)?**
A: GHCR (`ghcr.io/subbu97/...`) can authenticate with the built-in `GITHUB_TOKEN`
(`permissions: packages: write`) — no extra secrets needed.

### References
- Using secrets in Actions — https://docs.github.com/en/actions/security-for-github-actions/security-guides/using-secrets-in-github-actions
- `docker/build-push-action` — https://github.com/docker/build-push-action
- `docker/login-action` — https://github.com/docker/login-action
- Publishing Docker images — https://docs.github.com/en/actions/use-cases-and-examples/publishing-packages/publishing-docker-images
- Docker Hub access tokens — https://docs.docker.com/security/for-developers/access-tokens/

---

## Next steps (ideas to keep learning)

➡️ **GitHub Actions continues in [GITHUB-ACTIONS-ROADMAP.md](GITHUB-ACTIONS-ROADMAP.md)**
(stages 10–24: conditions, secrets, matrix, multi-job pipelines, caching, GHCR, releases,
environments, reusable workflows, composite actions, security, debugging).

Other ideas:
1. Add the **Maven Wrapper** so nobody needs Maven installed.
2. Add **Dependabot** (`.github/dependabot.yml`) for Maven, Actions and Docker updates.
3. Run CI on a **matrix** of Java versions (17, 21) and operating systems.
4. Only push Docker images from `master`, tag them with the commit SHA, and try GHCR.
5. Assert on log output in tests with a Log4j test appender.
6. Add a `docker-compose.yml` to run the app with environment settings such as `TZ`.
7. Shrink the image with Alpine or `jlink`, and scan it (e.g. Trivy, Docker Scout).
