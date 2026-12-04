# Reading List CLI

[![CI](https://github.com/Han-Wentao/sd-tools-reading-list/actions/workflows/ci.yml/badge.svg)](https://github.com/Han-Wentao/sd-tools-reading-list/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/Han-Wentao/sd-tools-reading-list)](https://github.com/Han-Wentao/sd-tools-reading-list/releases/latest)

A Kotlin command-line reading-list manager for the Software Development Tools individual assignment. It tracks books, reading progress, priorities, tags, ratings and summary statistics in a local JSON library.

## Purpose and scope

The application is intentionally small enough to demonstrate a professional toolchain clearly, but it is not a one-command demo. It supports a complete CRUD workflow, validates domain invariants, persists data safely, ranks the next book to read, and produces status and page statistics.

## Features

- Add, list, show, update and remove books.
- Filter books by reading status.
- Recommend the highest-priority unfinished book.
- Record progress, completion state and a 1-5 rating.
- Normalise and validate titles, authors, page counts, ratings and tags.
- Reject duplicate title/author pairs.
- Persist a versioned JSON snapshot with atomic file replacement.
- Return explicit exit codes and actionable error messages.
- Print full book identifiers so `add`/`list` output can be passed directly to `show`, `update` and `remove`.
- Print status and page-count statistics.

## Requirements

- Java 17 or newer.
- No system Gradle installation is required; use the committed Gradle Wrapper.

The wrapper distribution is pinned to Gradle 9.8.2 and all Kotlin, serialization, JUnit, JaCoCo and Detekt versions are pinned in `gradle/libs.versions.toml` or `build.gradle.kts`.

## Build and test

From a clean clone:

```text
./gradlew clean build
```

On Windows PowerShell:

```text
.\gradlew.bat clean build
```

`build` runs compilation, all JUnit tests, Detekt and the JaCoCo coverage gate. Useful focused commands are:

```text
./gradlew test
./gradlew detekt
./gradlew jacocoTestReport
./gradlew jacocoTestCoverageVerification
```

Reports are generated under:

- `build/reports/tests/test/index.html`
- `build/reports/jacoco/test/html/index.html`
- `build/reports/detekt/detekt.html`

## Run

Run directly through Gradle:

```text
./gradlew run --args='add --title "Clean Code" --author "Robert C. Martin" --pages 464 --priority high'
./gradlew run --args='list'
./gradlew run --args='update <id> --page 120'
./gradlew run --args='next'
./gradlew run --args='stats'
```

Or install a local distribution:

```text
./gradlew installDist
build/install/reading-list/bin/reading-list --help
```

The library path can be selected globally:

```text
./gradlew run --args='--data data/library.json add --title "Refactoring" --author "Martin Fowler" --pages 448'
```

The default file is `reading-list.json` in the working directory. `READING_LIST_DATA` can also define the path.

## CLI and error behaviour

```text
Usage: reading-list [--data <file>] <command> [options]

Commands:
  add       Add a book
  list      List books, optionally filtered by status
  show      Show one book by id
  update    Change a book and its progress
  remove    Remove a book by id
  next      Recommend the highest-priority unfinished book
  stats     Show totals for status and pages
  help      Show help
```

Exit codes are stable and documented for scripts:

| Code | Meaning |
| ---: | --- |
| 0 | Success |
| 2 | Command-line usage error |
| 3 | Book or requested resource not found |
| 4 | Invalid persisted data or I/O failure |
| 5 | Domain validation failure |
| 1 | Unexpected failure |

## Architecture

| Layer | Responsibility |
| --- | --- |
| `Main` / `CliApplication` | Process entry point, dependency wiring, exit codes and top-level error translation |
| `cli` | Typed command model, option parsing, validation of command syntax and output rendering |
| `domain` | `Book`, `BookRules`, `BookUpdates`, `ReadingListService`, priorities, statuses and domain exceptions |
| `persistence` | `ReadingListRepository` abstraction and versioned JSON implementation with atomic writes |

The CLI is parsed into a sealed `Command` hierarchy before application logic runs. Domain rules are centralised in `BookRules`, and the service owns use cases such as duplicate detection, progress transitions, recommendation and statistics. Persistence is hidden behind an interface, allowing service tests to run without file I/O.

### Data structures used for a real purpose

1. `PriorityQueue<Book>` ranks unfinished books by priority, creation time and title for the `next` command.
2. `TreeMap<ReadingStatus, Int>` provides a deterministic, complete status breakdown for `stats`, including zero-valued statuses.

The persisted JSON also carries a `schemaVersion`, so incompatible future snapshots fail explicitly rather than being silently misread.

## Quality results

The latest local and CI runs are green:

- 29 JUnit tests, 0 failures.
- 92.46% line coverage (417 covered, 34 missed).
- 70.35% branch coverage (159 covered, 67 missed).
- JaCoCo line-coverage gate: 80%.
- Detekt: no unresolved findings.
- Detekt suppressions: none.

The test suite covers domain validation, progress transitions, duplicate detection, priority recommendation, statistics, parser failures, CLI exit codes and JSON persistence failures.

## Release and submission

The assessed release is [v1.0.2](https://github.com/Han-Wentao/sd-tools-reading-list/releases/tag/v1.0.2). Pushing a `v*` tag runs `.github/workflows/release.yml`, which checks that the project version matches the tag, rebuilds and quality-checks the tagged source, verifies a persisted CLI round trip, and publishes the runnable distribution together with this report. Release assets are attached to the GitHub release rather than committed to Git.

The complete submission consists of the repository URL, the exported PDF at [`docs/REPORT.pdf`](docs/REPORT.pdf), and the exact release tag `v1.0.2`.

## Branching model and pull-request history

The repository uses short-lived branches from `main`, one purpose per branch, a green CI quality gate and merge commits through pull requests. The full model and history are recorded in [`docs/BRANCHING_MODEL.md`](docs/BRANCHING_MODEL.md).

| Pull request | Branch | Purpose |
| --- | --- | --- |
| [#1](https://github.com/Han-Wentao/sd-tools-reading-list/pull/1) | `feat/build-baseline` | Gradle wrapper, pinned dependencies and CI baseline |
| [#2](https://github.com/Han-Wentao/sd-tools-reading-list/pull/2) | `feat/reading-list-domain` | Domain model, CLI, persistence and tests |
| [#3](https://github.com/Han-Wentao/sd-tools-reading-list/pull/3) | `feat/quality-gates-v2` | JaCoCo, Detekt and expanded quality-gate tests |
| [#4](https://github.com/Han-Wentao/sd-tools-reading-list/pull/4) | `feat/submission-report` | Final README, project record, report source, PDF export and release notes |
| [#5](https://github.com/Han-Wentao/sd-tools-reading-list/pull/5) | `build/release-automation` | Tag-triggered release publishing, final report sync and submission verification |
| [#6](https://github.com/Han-Wentao/sd-tools-reading-list/pull/6) | `docs/correct-quality-evidence` | Corrected coverage evidence, regenerated PDF and v1.0.1 release preparation |
| [#7](https://github.com/Han-Wentao/sd-tools-reading-list/pull/7) | `build/release-verification` | Added tag/version, persisted CLI and generated-state checks to release verification |
| [#8](https://github.com/Han-Wentao/sd-tools-reading-list/pull/8) | `fix/cli-visible-ids` | Made displayed IDs usable for subsequent commands and extended the release smoke test through update/show |
| [#9](https://github.com/Han-Wentao/sd-tools-reading-list/pull/9) | `docs/final-submission-links` | Added the repository and final release links directly to the report and published the v1.0.2 submission package |

## Reflection

The toolchain changed the implementation rather than merely checking it afterwards. The coverage gate exposed untested command and persistence error paths, Detekt forced smaller parser helpers and clearer control flow, and the JSON repository tests drove explicit handling of malformed input and atomic writes. Running the same quality gate in CI also prevented local-only assumptions from becoming the definition of success.

The main trade-off is deliberate: the application remains a single-module CLI rather than adopting a larger framework. This keeps the architecture visible for assessment and makes the toolchain decisions easy to explain and demonstrate.

## Documentation

- [`docs/BRANCHING_MODEL.md`](docs/BRANCHING_MODEL.md) - branch, review, merge and release workflow.
- [`docs/REPORT.md`](docs/REPORT.md) - assignment report source.
- [`docs/REPORT.pdf`](docs/REPORT.pdf) - exported report for submission.
- [`docs/PROJECT_RECORD.md`](docs/PROJECT_RECORD.md) - decisions, task ownership and toolchain state.
- [`docs/RELEASE_NOTES.md`](docs/RELEASE_NOTES.md) - v1.0.2 release summary and verification evidence.

## References

- Kotlin documentation: <https://kotlinlang.org/docs/home.html>
- Gradle Wrapper documentation: <https://docs.gradle.org/current/userguide/gradle_wrapper.html>
- JaCoCo documentation: <https://www.jacoco.org/jacoco/trunk/doc/>
- Detekt documentation: <https://detekt.dev/docs/introduction/>

## AI assistance disclosure

The implementation and documentation were produced with AI assistance at the student's direction. The student remains responsible for understanding, explaining and demonstrating the submitted work.
