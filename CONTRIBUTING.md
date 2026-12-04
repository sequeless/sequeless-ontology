# Contributing to sequeless-ontology

## Setup

Requires JDK 25. The Maven wrapper (`./mvnw`) is committed, so no local Maven install is
needed. A devcontainer (`.devcontainer/`) provides a ready JDK 25 toolchain.

```bash
make verify    # confirm a green baseline
```

Builds that read from GitHub Packages need a token. Export `GITHUB_PACKAGES_TOKEN` in your shell,
with a token that can read packages. In `~/.m2/settings.xml`, the `github` server takes its
password from it: `<password>${env.GITHUB_PACKAGES_TOKEN}</password>`. CI reads the
`PACKAGES_READ_TOKEN` organisation secret.

There are no local git hooks — Conventional Commits and release-please run in CI only,
not via husky or any pre-commit/pre-push tooling.

## Workflow

1. **Branch** off `main`.
2. **Make the change** with tests — the test is the specification. Format with `make fmt`.
3. **Verify** with `make verify` (`./mvnw -B verify`).
4. **Commit** using **Conventional Commits** — nothing enforces this locally; the PR
   template and review are what keep PR titles to the convention.
5. **Open a PR** following the template; CI runs all gates.

## Conventional Commits

`feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`.
Use `feat!:` or a `BREAKING CHANGE:` footer for majors. release-please reads the commit history
to propose each module's SemVer bump and generates that module's `CHANGELOG.md` — **never
hand-edit a changelog**. The root `CHANGELOG.md` is the legacy semantic-release history and is no
longer generated.

## Recording a decision (ADR)

`make new-adr title="Short title"` scaffolds the next-numbered record under `docs/adr/`; fill
in Context / Decision / Consequences and reference its number in your PR. One ADR per
non-obvious decision; ADRs are immutable — supersede with a new one rather than editing.

## Quality gates

Spotless (format), Enforcer (dependency hygiene, including the "no Spring" ban —
"sequeless-ontology must stay transport-agnostic — no Spring dependency"), and ArchUnit
(boundaries) all run in `make verify`. CodeQL (static analysis) and gitleaks (secret scanning)
run in CI.

## Coverage (JaCoCo) convention

JaCoCo instrumentation runs on `verify`, but the line-coverage `check` (`jacoco-check`
execution) is **off by default** (`jacoco.check.skip=true` in the module's `pom.xml`, for example
`ontology-core/pom.xml`; the root `pom.xml` no longer carries it) — this repo has
**not yet opted in**. A project opts in once it carries settled production logic by flipping
the properties in the module's `pom.xml`:

```xml
<properties>
  <jacoco.check.skip>false</jacoco.check.skip>
  <jacoco.line.min>0.32</jacoco.line.min> <!-- measured line coverage minus ~5pp -->
</properties>
```

Set `jacoco.line.min` from the module's actually-measured coverage (see the report under
`ontology-core/target/site/jacoco/`), and ratchet it up over time rather than guessing a threshold now.
