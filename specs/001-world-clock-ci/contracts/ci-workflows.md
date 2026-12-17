# Contract: CI/CD workflows & image

## `.github/workflows/build.yml` — "Build"
| Item | Value |
|---|---|
| Triggers | `push` to `main`/`master`, `pull_request`, `workflow_dispatch` |
| Permissions | `contents: read` |
| Runner | `ubuntu-latest`, Temurin JDK 21, Maven cache |
| Steps (in order) | checkout → setup-java → `mvn -B test` → upload `test-reports` (always) → `mvn -B package -DskipTests` → `mvn -B -q exec:java` → Docker build & push |
| Artifact | `test-reports` = `target/surefire-reports/` |
| Secrets | `DOCKER_USERNAME`, `DOCKER_PASSWORD` |
| Output image | `docker.io/subbu97/helloworld-app` |

## `.github/workflows/scheduled.yml` — "Scheduled World Clock"
| Item | Value |
|---|---|
| Triggers | `schedule: '*/10 * * * *'` (UTC), `workflow_dispatch` |
| Permissions | `contents: read` |
| Steps | checkout → setup-java 21 → `mvn -B -q compile exec:java -Dexec.mainClass=WorldClock` |

## Docker image
| Item | Value |
|---|---|
| Build stage | `maven:3.9.9-eclipse-temurin-21`, `dependency:go-offline`, package (tests skipped), copy runtime deps to `lib/` |
| Runtime stage | `eclipse-temurin:21-jre`, `/app/app.jar` + `/app/lib/*` |
| User | `appuser` (system, non-root) |
| Entrypoint | `java -cp /app/app.jar:/app/lib/*` |
| Default CMD | `WorldClock` (override with `HelloWorld`) |
| Excluded from context | `target/ .git/ .github/ .idea/ *.iml Dockerfile .dockerignore` |
