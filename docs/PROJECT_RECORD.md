# Project Record

## Purpose and ownership

This record documents the decisions, task ownership and toolchain state for the individual reading-list assignment. Han-Wentao owned the repository, implementation, tests, analysis configuration, documentation and release evidence. There was no team allocation for Assignment 1.

The repository is the authoritative record. Each entry below identifies the change made, the reason for it and the pull request that contains the evidence.

## Decision and progress log

| Date | Work completed | Decision and reason | Evidence |
| --- | --- | --- | --- |
| 3 December 2026 | Created the Kotlin repository and build baseline | Used the committed Gradle Wrapper and pinned dependency versions so a clean laboratory checkout does not depend on a system Gradle installation. | Initial repository commit; pull request #1 |
| 4 December 2026 | Implemented the reading-list domain, CLI and JSON persistence | Kept domain rules independent of parsing and file I/O so validation, ranking and statistics can be tested directly. Added a schema version and atomic file replacement because persisted data is an external contract. | Pull request #2 |
| 4 December 2026 | Added tests, coverage enforcement and static analysis | Integrated JUnit, JaCoCo and Detekt into the normal build. Set an 80% line-coverage gate as a regression threshold and fixed Detekt findings by simplifying production code rather than suppressing rules. | Pull request #3 |
| 4 December 2026 | Prepared the submission report and release evidence | Exported the Markdown report to PDF, documented the branching and release model, and recorded the v1.0.0 verification procedure so the submitted tag can be checked from a clean clone. | Pull request #4 |
| 4 December 2026 | Added tag-triggered release publishing and completed the submission package | Made the tag the authoritative release input, repeated the quality gate in the release workflow, smoke-tested the installed CLI and attached the distribution and PDF so the assessor can verify the exact submitted tag. | Pull request #5 |
| 4 December 2026 | Corrected the reported coverage totals and prepared v1.0.1 | Re-read the generated JaCoCo CSV after a clean build and replaced stale totals with the measured 419/34 line result and 159/67 branch result. Regenerated the PDF so the report, README and release evidence agree. | Pull request #6 |
| 4 December 2026 | Closed the release verification gap | Matched the documented release process to the executable workflow: the tag must equal the Gradle project version, the installed distribution must complete a persisted add/list round trip before release assets are published, and generated Kotlin session state is excluded from version control. | Pull request #7 |
| 4 December 2026 | Fixed CLI identifier usability and strengthened release verification | Acceptance testing showed that displayed eight-character IDs could not be passed to update, show or remove. The CLI now prints full IDs, tests assert that they remain usable across invocations, and the release workflow updates and shows a persisted book before publishing. The clean build records 417/34 line and 159/67 branch counts. | Pull request #8 |
| 4 December 2026 | Embedded final submission links in the report | The assessment report must carry the repository and exact release reference rather than relying on separate submission notes. Added both links to the report metadata and a dedicated submission section, regenerated the PDF, and prepared v1.0.2. | Pull request #9 |

## Current toolchain state

| Area | State |
| --- | --- |
| Language and runtime | Kotlin 2.5.0 on Java 17 |
| Build | Gradle 9.8.2 through the committed Wrapper |
| Dependencies | Versions pinned in `gradle/libs.versions.toml` |
| Tests | JUnit 5, with domain, parser, CLI and persistence coverage |
| Coverage | JaCoCo HTML, XML and CSV reports; 80% line-coverage gate |
| Static analysis | Detekt default rules plus project configuration; no suppressions |
| Continuous integration | GitHub Actions runs `./gradlew clean build --stacktrace` on every push and pull request |
| Documentation | README, report source, exported PDF, branching model and this record |
| Release | Version 1.0.2 distribution, annotated tag and report with submission links, validated from `main` |

## Maintenance rule

A decision entry is added with the branch that implements it. Verification results are copied from the actual local or CI run rather than estimated. Generated build directories, reports and credentials remain outside version control.
