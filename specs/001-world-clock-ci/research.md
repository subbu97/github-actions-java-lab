# Research: 001-world-clock-ci

| Decision | Rationale | Alternatives considered |
|---|---|---|
| `java.time` (`ZonedDateTime`, `ZoneId`) | Built-in, DST-aware via IANA tz database | Joda-Time (legacy), fixed offsets (break on DST) |
| IANA IDs (`America/New_York`), not `"EST"` | `ZoneId.of("EST")` is a fixed -05:00 and ignores DST | Short IDs (deprecated, ambiguous) |
| `LinkedHashMap` for zones | Stable output order UTC → EST → IST | `Map.of` (no order), `TreeMap` (alphabetical) |
| `Locale.US` in formatter | Zone abbreviations (EST/EDT/IST) stable across runner locales | Default locale (nondeterministic) |
| Log4j 2 | Learning goal (stage 2); config via `log4j2.xml` | `System.out`, SLF4J+Logback |
| `exec-maven-plugin` | Run main classes in CI without assembling a classpath | `java -cp` with manual classpath |
| `actions/setup-java` with `cache: maven` | One-line dependency caching | Manual `actions/cache` (roadmap #16) |
| `upload-artifact` with `if: always()` | Test reports available even when tests fail | Only on success (loses failure evidence) |
| Cron `*/10 * * * *` | Frequent enough to observe; GitHub minimum is 5 min | Hourly (slow feedback) |
| Multi-stage Dockerfile, `eclipse-temurin:21-jre`, `useradd appuser` | Small image, no build tools, non-root | Single stage `maven` image (large, root) |
| `ENTRYPOINT java -cp …` + `CMD ["WorldClock"]` | Main class overridable at `docker run` | Fat/shaded JAR with fixed `Main-Class` |
| `mr-smithers-excellent/docker-build-push@v4` | One step to build+push to Docker Hub | Official `docker/build-push-action` + GHCR (planned, roadmap #17) |
