# Specs (GitHub Spec Kit)

Spec-driven development artifacts for this repo, following
[GitHub Spec Kit](https://github.com/github/spec-kit).

| Path | Purpose |
|---|---|
| `.specify/memory/constitution.md` | Project principles every plan is checked against |
| `.specify/templates/` | Templates for spec / plan / tasks |
| `specs/NNN-feature/` | One folder per feature: `spec.md` → `plan.md` → `tasks.md` (+ research, data-model, contracts, quickstart) |

## Features
| # | Feature | Status |
|---|---|---|
| 001 | [World Clock App with CI/CD and Docker Delivery](001-world-clock-ci/spec.md) | Implemented; follow-ups T022–T026 open |

## Adding the next feature
With the Spec Kit CLI (adds `/speckit.*` slash commands for Claude Code):
```bash
uvx --from git+https://github.com/github/spec-kit.git specify init --here --ai claude
```
Then in Claude Code: `/speckit.specify <description>` → `/speckit.plan` → `/speckit.tasks` → `/speckit.implement`.

Without the CLI: copy the templates from `.specify/templates/` into `specs/00N-<name>/` and fill them in.
