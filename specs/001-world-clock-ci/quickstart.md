# Quickstart: 001-world-clock-ci

## Prerequisites
JDK 21, Maven 3.9+, Docker (optional).

## Local
```bash
mvn -B test                                             # 12 tests pass
mvn -q compile exec:java                                # WorldClock (default)
mvn -q compile exec:java -Dexec.mainClass=HelloWorld    # greeting
TZ=Asia/Kolkata mvn -q compile exec:java                # "Local" line shows IST
```

## Docker
```bash
docker build -t world-clock .
docker run --rm world-clock               # times
docker run --rm world-clock HelloWorld    # greeting
docker run --rm --entrypoint whoami world-clock   # appuser (non-root)
```

## CI
1. Add repo secrets `DOCKER_USERNAME`, `DOCKER_PASSWORD` (Settings → Secrets and variables → Actions).
2. Push to `master` or open a PR → **Actions → Build** goes green; download `test-reports`.
3. **Actions → Scheduled World Clock → Run workflow** → log shows 4 time lines.
4. `docker pull subbu97/helloworld-app && docker run --rm subbu97/helloworld-app`.
