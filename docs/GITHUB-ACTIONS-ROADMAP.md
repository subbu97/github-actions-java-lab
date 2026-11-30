# GitHub Actions — Next Steps Roadmap

Continues from [LEARNING-NOTES.md](LEARNING-NOTES.md) (stages 1–9). Every topic below uses
**this repo** (Maven + Java 21 + Docker) so you can try it straight away.

Each topic has: **Goal → Steps → Example → Try it → References**.

| # | Topic | Level | New file / change |
|---|---|---|---|
| 10 | Expressions, contexts & `if:` conditions | Beginner | `build.yml` |
| 11 | Env vars, secrets & variables | Beginner | `build.yml` |
| 12 | Path filters & concurrency | Beginner | `build.yml` |
| 13 | Job summaries, annotations & status badges | Beginner | `build.yml`, `README.md` |
| 14 | Matrix builds | Intermediate | `matrix.yml` |
| 15 | Multiple jobs: `needs`, outputs & artifacts | Intermediate | `pipeline.yml` |
| 16 | Caching in depth | Intermediate | any workflow |
| 17 | Docker images to GHCR (official actions) | Intermediate | `docker.yml` |
| 18 | Releases on tags | Intermediate | `release.yml` |
| 19 | Environments & manual approval | Intermediate | `deploy.yml` |
| 20 | Reusable workflows | Advanced | `maven-build.yml` (`workflow_call`) |
| 21 | Composite actions | Advanced | `.github/actions/maven-setup/action.yml` |
| 22 | Security hardening | Advanced | `dependabot.yml`, `codeql.yml` |
| 23 | Debugging & running workflows locally | Advanced | — |
| 24 | OIDC & self-hosted runners (overview) | Advanced | — |

> Tip: practise on a branch (`git switch -c actions-lab`) and open a pull request — most
> examples run on `pull_request`, and `workflow_dispatch` lets you run them by hand.

---

## 10 — Expressions, contexts & `if:` conditions

**Goal:** run steps/jobs only when it makes sense (e.g. push Docker images only from `master`).

**Steps**
1. Learn the main contexts: `github` (event, ref, sha, actor), `runner`, `env`, `secrets`,
   `steps`, `needs`, `matrix`.
2. Use `${{ … }}` to read them; inside `if:` the `${{ }}` is optional.
3. Use status functions: `success()`, `failure()`, `always()`, `cancelled()`.

**Example** — fix the current `build.yml` so PRs don't push images:
```yaml
      - name: Push Docker Image
        if: github.event_name == 'push' && github.ref == 'refs/heads/master'
        uses: mr-smithers-excellent/docker-build-push@v4
        with:
          image: subbu97/helloworld-app
          registry: docker.io
          username: ${{ secrets.DOCKER_USERNAME }}
          password: ${{ secrets.DOCKER_PASSWORD }}

      - name: Explain failure
        if: failure()
        run: echo "::error::Build failed on ${{ github.ref_name }} at ${{ github.sha }}"

      - name: Dump context (learning only)
        if: always()
        env:
          GITHUB_CONTEXT: ${{ toJSON(github) }}
        run: echo "$GITHUB_CONTEXT" | head -40
```

**Try it:** open a PR — the push step should show as *skipped*. Merge — it should run.

**References**
- Contexts — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/accessing-contextual-information-about-workflow-runs
- Expressions — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/evaluate-expressions-in-workflows-and-actions

---

## 11 — Env vars, secrets & variables

**Goal:** keep configuration out of YAML and secrets out of code.

**Steps**
1. `env:` can be set at workflow, job or step level (innermost wins).
2. **Secrets** (Settings → Secrets and variables → Actions → *Secrets*) — encrypted, masked in
   logs, read with `${{ secrets.NAME }}`.
3. **Variables** (same page → *Variables*) — non-secret config, read with `${{ vars.NAME }}`.
4. Pass values between steps by appending to `$GITHUB_ENV` (env var) or `$GITHUB_OUTPUT`
   (step output).

**Example**
```yaml
env:
  JAVA_VERSION: '21'
  TZ: Asia/Kolkata               # WorldClock "Local" line will show IST

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: ${{ env.JAVA_VERSION }}
          cache: maven

      - name: Read project version from pom
        id: pom
        run: echo "version=$(mvn -q help:evaluate -Dexpression=project.version -DforceStdout)" >> "$GITHUB_OUTPUT"

      - name: Use it
        run: echo "Building version ${{ steps.pom.outputs.version }} for ${{ vars.APP_NAME || 'world-clock' }}"
```

**Try it:** create a repo *variable* `APP_NAME` and watch the output change without editing YAML.

**References**
- Variables — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/store-information-in-variables
- Secrets — https://docs.github.com/en/actions/security-for-github-actions/security-guides/using-secrets-in-github-actions
- Workflow commands (`GITHUB_ENV`, `GITHUB_OUTPUT`) — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/workflow-commands-for-github-actions

---

## 12 — Path filters & concurrency

**Goal:** don't waste runs (e.g. editing docs shouldn't build Java) and cancel outdated runs.

**Steps**
1. `paths` / `paths-ignore` under `push` / `pull_request`.
2. `concurrency` with a group name; `cancel-in-progress: true` stops the older run when you
   push again.

**Example**
```yaml
on:
  push:
    branches: [master]
    paths-ignore:
      - 'docs/**'
      - '**/*.md'
  pull_request:
    paths:
      - 'src/**'
      - 'pom.xml'
      - '.github/workflows/build.yml'

concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true
```

**Try it:** push a change only to `docs/` — no build. Push twice quickly — the first run is cancelled.

**References**
- Path filters — https://docs.github.com/en/actions/writing-workflows/workflow-syntax-for-github-actions#onpushpull_requestpull_request_targetpathspaths-ignore
- Concurrency — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/control-the-concurrency-of-workflows-and-jobs

---

## 13 — Job summaries, annotations & status badges

**Goal:** make results readable without scrolling through logs.

**Steps**
1. Write Markdown to `$GITHUB_STEP_SUMMARY` — it appears on the run's summary page.
2. Emit annotations with `::notice::`, `::warning::`, `::error::` (optionally with `file=`/`line=`).
3. Add a badge to `README.md`.

**Example** — show WorldClock output as a table on the run page:
```yaml
      - name: World clock summary
        run: |
          echo "### 🌍 World clock" >> "$GITHUB_STEP_SUMMARY"
          echo "| Zone | Time |" >> "$GITHUB_STEP_SUMMARY"
          echo "|---|---|" >> "$GITHUB_STEP_SUMMARY"
          for z in UTC America/New_York Asia/Kolkata; do
            echo "| $z | $(TZ=$z date '+%Y-%m-%d %H:%M:%S %Z') |" >> "$GITHUB_STEP_SUMMARY"
          done
          echo "::notice title=World clock::Summary written for run ${{ github.run_number }}"
```

Badge for `README.md`:
```markdown
![Build](https://github.com/subbu97/github-actions-java-lab/actions/workflows/build.yml/badge.svg)
```

**Try it:** extend the summary with the number of tests passed from `target/surefire-reports/*.txt`.

**References**
- Job summaries — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/workflow-commands-for-github-actions#adding-a-job-summary
- Status badges — https://docs.github.com/en/actions/monitoring-and-troubleshooting-workflows/monitoring-workflows/adding-a-workflow-status-badge

---

## 14 — Matrix builds

**Goal:** test on several Java versions and operating systems in parallel.

**Steps**
1. Define `strategy.matrix` with lists; one job runs per combination.
2. Use `include` / `exclude` to add or remove combinations.
3. `fail-fast: false` lets other combinations finish when one fails.

> The pom compiles for **Java 21**, so the matrix must use JDK **21 or newer**
> (remember the Java 17 failure from Stage 6).

**Example** — `.github/workflows/matrix.yml`
```yaml
name: Matrix

on:
  pull_request:
  workflow_dispatch:

permissions:
  contents: read

jobs:
  test:
    name: Java ${{ matrix.java }} on ${{ matrix.os }}
    runs-on: ${{ matrix.os }}
    strategy:
      fail-fast: false
      matrix:
        os: [ubuntu-latest, windows-latest, macos-latest]
        java: ['21', '25']
        exclude:
          - os: macos-latest
            java: '25'
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: ${{ matrix.java }}
          cache: maven
      - run: mvn -B test
```

**Try it:** add `'17'` to `java` and observe exactly which jobs fail and why.

**References**
- Using a matrix — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/running-variations-of-jobs-in-a-workflow

---

## 15 — Multiple jobs: `needs`, outputs & artifacts

**Goal:** split one long job into a pipeline: **test → package → docker**, passing files between jobs.

**Steps**
1. Jobs run **in parallel** by default; `needs:` makes them wait.
2. Each job is a fresh machine — share files with `upload-artifact` / `download-artifact`.
3. Share small values with job `outputs`.

**Example** — `.github/workflows/pipeline.yml`
```yaml
name: Pipeline

on:
  push:
    branches: [master]
  workflow_dispatch:

permissions:
  contents: read

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '21', cache: maven }
      - run: mvn -B test

  package:
    needs: test
    runs-on: ubuntu-latest
    outputs:
      jar: ${{ steps.find.outputs.jar }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '21', cache: maven }
      - run: mvn -B package -DskipTests
      - id: find
        run: echo "jar=$(ls target/*.jar | head -1 | xargs basename)" >> "$GITHUB_OUTPUT"
      - uses: actions/upload-artifact@v4
        with:
          name: app-jar
          path: target/*.jar

  smoke-test:
    needs: package
    runs-on: ubuntu-latest
    steps:
      - uses: actions/download-artifact@v4
        with:
          name: app-jar
      - run: echo "Received ${{ needs.package.outputs.jar }}" && ls -l
```

**Try it:** break a test on purpose — `package` and `smoke-test` should show as skipped.

**References**
- Using jobs — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/using-jobs-in-a-workflow
- Job outputs — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/passing-information-between-jobs
- Storing artifacts — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/storing-and-sharing-data-from-a-workflow

---

## 16 — Caching in depth

**Goal:** understand what `setup-java`'s `cache: maven` does, and cache anything else.

**Steps**
1. A cache is keyed by a string; a hash of files (`hashFiles('**/pom.xml')`) makes it change
   only when dependencies change.
2. `restore-keys` give a partial match when the exact key misses.
3. Caches are scoped to branch (feature branches can read the default branch's cache).

**Example** — the manual equivalent of `cache: maven`:
```yaml
      - uses: actions/cache@v4
        with:
          path: ~/.m2/repository
          key: maven-${{ runner.os }}-${{ hashFiles('**/pom.xml') }}
          restore-keys: |
            maven-${{ runner.os }}-
```

**Try it:** compare the duration of "Set up JDK"/"Run tests" on the first run vs the second.
See all caches under **Actions → Caches**.

**References**
- Caching dependencies — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/caching-dependencies-to-speed-up-workflows
- `actions/cache` — https://github.com/actions/cache

---

## 17 — Docker images to GHCR (official actions)

**Goal:** build and publish the image to GitHub Container Registry with the built-in
`GITHUB_TOKEN` (no extra secrets), with good tags and layer caching.

**Steps**
1. Grant `packages: write` in `permissions`.
2. Log in with `docker/login-action`, generate tags with `docker/metadata-action`, build/push
   with `docker/build-push-action`.
3. Push only on `master` / tags; PRs just build.

**Example** — `.github/workflows/docker.yml`
```yaml
name: Docker

on:
  push:
    branches: [master]
    tags: ['v*']
  pull_request:

permissions:
  contents: read
  packages: write

jobs:
  image:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: docker/setup-buildx-action@v3

      - uses: docker/login-action@v3
        if: github.event_name != 'pull_request'
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - id: meta
        uses: docker/metadata-action@v5
        with:
          images: ghcr.io/${{ github.repository }}
          tags: |
            type=ref,event=branch
            type=semver,pattern={{version}}
            type=sha

      - uses: docker/build-push-action@v6
        with:
          context: .
          push: ${{ github.event_name != 'pull_request' }}
          tags: ${{ steps.meta.outputs.tags }}
          labels: ${{ steps.meta.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max
```

**Try it:** after a push, find the image under your profile → **Packages**, then
`docker run --rm ghcr.io/subbu97/github-actions-java-lab:master`.

**References**
- Publishing Docker images — https://docs.github.com/en/actions/use-cases-and-examples/publishing-packages/publishing-docker-images
- `docker/metadata-action` — https://github.com/docker/metadata-action
- `docker/build-push-action` — https://github.com/docker/build-push-action
- Docker cache in GitHub Actions — https://docs.docker.com/build/ci/github-actions/cache/

---

## 18 — Releases on tags

**Goal:** pushing a tag like `v1.0.0` builds the jar and creates a GitHub Release with it attached.

**Steps**
1. Trigger on `push: tags: ['v*']`.
2. Grant `contents: write` (creating a release writes to the repo).
3. Use the `gh` CLI (pre-installed on runners) with `GITHUB_TOKEN`.

**Example** — `.github/workflows/release.yml`
```yaml
name: Release

on:
  push:
    tags: ['v*']

permissions:
  contents: write

jobs:
  release:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '21', cache: maven }
      - run: mvn -B package
      - name: Create GitHub Release
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: gh release create "${{ github.ref_name }}" target/*.jar --generate-notes
```

**Try it**
```bash
git tag v0.1.0
git push origin v0.1.0
```
Then open **Releases** on the repo page.

**References**
- Managing releases — https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository
- `gh release create` — https://cli.github.com/manual/gh_release_create
- Using `gh` in workflows — https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/using-github-cli-in-workflows

---

## 19 — Environments & manual approval

**Goal:** add a "deploy" step that waits for a human to approve it.

**Steps**
1. Settings → **Environments** → *New environment* `production`.
2. Add **Required reviewers** (yourself) and optionally environment-specific secrets.
3. Reference it with `environment:` on a job.

**Example** — `.github/workflows/deploy.yml`
```yaml
name: Deploy

on:
  workflow_dispatch:

permissions:
  contents: read

jobs:
  staging:
    runs-on: ubuntu-latest
    environment: staging
    steps:
      - run: echo "Deploying to staging..."

  production:
    needs: staging
    runs-on: ubuntu-latest
    environment:
      name: production
      url: https://github.com/subbu97/github-actions-java-lab
    steps:
      - run: echo "Deploying to production after approval"
```

**Try it:** run it manually — the `production` job pauses with a **Review deployments** button.

**References**
- Managing environments — https://docs.github.com/en/actions/managing-workflow-runs-and-deployments/managing-deployments/managing-environments-for-deployment
- Reviewing deployments — https://docs.github.com/en/actions/managing-workflow-runs-and-deployments/managing-deployments/reviewing-deployments

---

## 20 — Reusable workflows

**Goal:** write the Maven build once and call it from `build.yml`, `pipeline.yml`, etc.

**Steps**
1. Create a workflow with `on: workflow_call` and `inputs`.
2. Call it with `uses: ./.github/workflows/<file>.yml` at **job** level.

**Example** — `.github/workflows/maven-build.yml` (the reusable one):
```yaml
name: Reusable Maven build

on:
  workflow_call:
    inputs:
      java-version:
        type: string
        default: '21'
      goals:
        type: string
        default: 'test'

jobs:
  maven:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: ${{ inputs.java-version }}
          cache: maven
      - run: mvn -B ${{ inputs.goals }}
```

Caller — e.g. `.github/workflows/ci.yml`:
```yaml
name: CI

on:
  pull_request:

jobs:
  tests:
    uses: ./.github/workflows/maven-build.yml
    with:
      goals: test
  package:
    needs: tests
    uses: ./.github/workflows/maven-build.yml
    with:
      goals: package -DskipTests
```

**Try it:** add a `secrets: inherit` caller that passes Docker secrets through.

**References**
- Reusing workflows — https://docs.github.com/en/actions/sharing-automations/reusing-workflows

---

## 21 — Composite actions

**Goal:** bundle repeated *steps* (checkout-independent) into your own action.

**Reusable workflow vs composite action:** a reusable workflow replaces whole **jobs**;
a composite action replaces a few **steps** inside a job.

**Example** — `.github/actions/maven-setup/action.yml`
```yaml
name: Maven setup
description: Set up Temurin JDK with Maven cache and print versions
inputs:
  java-version:
    description: JDK version
    default: '21'
runs:
  using: composite
  steps:
    - uses: actions/setup-java@v4
      with:
        distribution: temurin
        java-version: ${{ inputs.java-version }}
        cache: maven
    - shell: bash
      run: java -version && mvn -v
```

Use it:
```yaml
    steps:
      - uses: actions/checkout@v4          # must come first — the action lives in the repo
      - uses: ./.github/actions/maven-setup
      - run: mvn -B test
```

**References**
- Creating a composite action — https://docs.github.com/en/actions/sharing-automations/creating-actions/creating-a-composite-action
- Metadata syntax — https://docs.github.com/en/actions/sharing-automations/creating-actions/metadata-syntax-for-github-actions

---

## 22 — Security hardening

**Goal:** keep workflows and dependencies safe.

**Checklist**
- `permissions:` set at top level to the minimum (already `contents: read` here).
- Pin third-party actions to a **full commit SHA** (e.g. the Docker Hub push action).
- Never `echo` secrets; never use untrusted input (`github.event.pull_request.title`, etc.)
  directly inside `run:` — pass it via `env:` instead.
- Be careful with `pull_request_target` — it runs with secrets on code from forks.
- Enable **Dependabot** and **CodeQL**.

**Example** — `.github/dependabot.yml`
```yaml
version: 2
updates:
  - package-ecosystem: maven
    directory: /
    schedule:
      interval: weekly
  - package-ecosystem: github-actions
    directory: /
    schedule:
      interval: weekly
  - package-ecosystem: docker
    directory: /
    schedule:
      interval: weekly
```

**Example** — `.github/workflows/codeql.yml`
```yaml
name: CodeQL

on:
  push:
    branches: [master]
  pull_request:
  schedule:
    - cron: '0 3 * * 1'

permissions:
  contents: read
  security-events: write

jobs:
  analyze:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '21', cache: maven }
      - uses: github/codeql-action/init@v3
        with:
          languages: java-kotlin
          build-mode: manual
      - run: mvn -B -DskipTests package
      - uses: github/codeql-action/analyze@v3
```

**References**
- Security hardening — https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions
- `GITHUB_TOKEN` permissions — https://docs.github.com/en/actions/security-for-github-actions/security-guides/automatic-token-authentication
- Dependabot options — https://docs.github.com/en/code-security/dependabot/working-with-dependabot/dependabot-options-reference
- CodeQL code scanning — https://docs.github.com/en/code-security/code-scanning/introduction-to-code-scanning/about-code-scanning-with-codeql

---

## 23 — Debugging & running workflows locally

**Goal:** find out *why* a run failed, faster.

**Steps**
1. **Re-run with debug logging:** on a failed run → *Re-run jobs* → tick **Enable debug logging**
   (or set repo secret/variable `ACTIONS_STEP_DEBUG=true`).
2. **Download logs** from the run page (⋯ menu) and search them locally.
3. **Validate YAML** before pushing — use an editor with the GitHub Actions extension, or
   `actionlint`.
4. **Run locally** with [`act`](https://github.com/nektos/act) (uses Docker):
   ```bash
   act -l                         # list jobs
   act pull_request -j build      # run the build job as if a PR was opened
   act workflow_dispatch -W .github/workflows/scheduled.yml
   ```
5. **Check runs from the terminal** with the GitHub CLI:
   ```bash
   gh run list --limit 5
   gh run view --log-failed
   gh workflow run scheduled.yml
   ```

**References**
- Enabling debug logging — https://docs.github.com/en/actions/monitoring-and-troubleshooting-workflows/troubleshooting-workflows/enabling-debug-logging
- `actionlint` — https://github.com/rhysd/actionlint
- `act` — https://github.com/nektos/act
- `gh run` — https://cli.github.com/manual/gh_run

---

## 24 — OIDC & self-hosted runners (overview)

**OIDC (keyless cloud login):** instead of storing long-lived cloud keys as secrets, the
workflow requests a short-lived token (`permissions: id-token: write`) that AWS / Azure / GCP
trust. Learn this before deploying to any cloud.
- About OIDC — https://docs.github.com/en/actions/security-for-github-actions/security-hardening-your-deployments/about-security-hardening-with-openid-connect

**Self-hosted runners:** run jobs on your own machine (`runs-on: self-hosted`) for special
hardware, private networks or lower cost. Never use them on **public** repos — anyone's PR
could run code on your machine.
- About self-hosted runners — https://docs.github.com/en/actions/hosting-your-own-runners/managing-self-hosted-runners/about-self-hosted-runners

---

## Suggested order & practice plan

| Week | Topics | Hands-on outcome |
|---|---|---|
| 1 | 10, 11, 12, 13 | `build.yml` skips docs changes, cancels stale runs, PRs don't push images, run summary shows world clock |
| 2 | 14, 15, 16 | Matrix on 3 OSes, test → package → smoke-test pipeline, faster cached runs |
| 3 | 17, 18, 19 | Image on GHCR with SHA tags, `v0.1.0` release with jar, approval-gated deploy |
| 4 | 20, 21, 22, 23 | Shared build via reusable workflow + composite action, Dependabot & CodeQL on, debug with `act` |

## Official learning resources
- GitHub Actions docs (start here) — https://docs.github.com/en/actions
- Understanding GitHub Actions — https://docs.github.com/en/actions/about-github-actions/understanding-github-actions
- GitHub Skills (free interactive courses) — https://skills.github.com/
- Starter workflows — https://github.com/actions/starter-workflows
- GitHub Marketplace (actions) — https://github.com/marketplace?type=actions
