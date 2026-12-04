# Version 1.0.1 release notes

Release date: 4 December 2026

## Summary

The v1.0.1 release delivers the complete Kotlin command-line reading-list manager for the Software Development Tools individual assignment. It supports adding, listing, showing, updating and removing books, filtering by status, recommending the next unfinished book, and reporting status and page statistics. Data is stored in a versioned local JSON library with atomic replacement. This patch release corrects the coverage totals recorded in the submission evidence, regenerates the report PDF, and fixes CLI output so the full book identifier can be passed directly to update, show and remove.

## Quality evidence

- Gradle Wrapper 9.8.2 and all dependency versions are pinned.
- The normal `clean build` runs compilation, tests, Detekt and the JaCoCo coverage gate.
- The release candidate has 29 passing JUnit tests and 92.46% line coverage (417 covered, 34 missed).
- Branch coverage is 70.35% (159 covered, 67 missed).
- Detekt reports zero unresolved findings and no suppressions.
- GitHub Actions runs the same build on every push and pull request.
- The release workflow verifies add, update, show and list across separate CLI invocations.

## Submission artifacts

- Source repository: https://github.com/Han-Wentao/sd-tools-reading-list
- Assessment tag: `v1.0.1`
- Report source: `docs/REPORT.md`
- Exported report: `REPORT.pdf` attached to the GitHub release
- Runnable distribution: `reading-list-1.0.1.zip` attached to the GitHub release

The `v*` tag workflow checks that the project version matches the tag, rebuilds the tagged source, repeats the quality gate, smoke-tests `--help` plus a persisted add/update/show/list round trip, and publishes both assets. The release can therefore be checked from the exact commit named by the tag rather than from a local build directory.

## Verification

From a clean checkout of the tag on a machine with Java 17:

```text
./gradlew clean build --stacktrace
./gradlew installDist
build/install/reading-list/bin/reading-list --help
```

On Windows PowerShell, use `.\gradlew.bat` for the same commands.
