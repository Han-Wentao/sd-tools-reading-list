# Branching and release model

## Principles

The repository uses a short-lived feature-branch workflow with `main` as the only permanent branch. Each branch addresses one reviewable concern, is based on the current `main`, and reaches `main` through a pull request only after the CI quality gate passes.

This model was chosen because the individual assignment requires a readable narrative rather than a single final upload. Short branches keep commits focused, make pull-request summaries useful, and ensure every integration point is represented in the history.

## Branch naming

| Prefix | Use |
| --- | --- |
| `feat/` | User-visible application capability |
| `build/` | Build, dependency and automation changes |
| `docs/` | README, report and project documentation |
| `fix/` | Corrective work after a defect is reproduced |

Branch names describe the intended outcome, not a person or an arbitrary date.

## Commit rules

- A commit should build and test on its own where practical.
- Commit subjects use a type prefix and an imperative summary.
- Commit bodies explain why the change is needed when the subject alone is insufficient.
- Generated build output, reports, credentials and IDE state are ignored.
- Formatting-only changes are avoided unless required to make another change reviewable.

## Pull-request workflow

1. Start from an up-to-date `main`.
2. Create one short-lived branch for the task.
3. Implement the smallest complete change and add or update tests.
4. Run `./gradlew clean build` locally.
5. Push the branch and open a pull request that states the problem, decisions and verification evidence.
6. Let CI run the full quality gate.
7. Review the diff and the CI result, then merge with a merge commit.
8. Delete the remote branch and tag the release from the merged `main` commit.

For the individual assignment, the author performs a documented self-review of the pull-request diff and verifies the same quality gate that a second reviewer would use. The evidence is the pull request, the CI result and the commit graph, not a retrospectively created review comment.

## Integrated branch history

| Pull request | Branch | Integrated outcome |
| --- | --- | --- |
| [#1](https://github.com/Han-Wentao/sd-tools-reading-list/pull/1) | `feat/build-baseline` | Reproducible Gradle Wrapper, pinned dependencies, CLI skeleton and initial CI |
| [#2](https://github.com/Han-Wentao/sd-tools-reading-list/pull/2) | `feat/reading-list-domain` | Validated domain model, JSON persistence, complete CLI and tests |
| [#3](https://github.com/Han-Wentao/sd-tools-reading-list/pull/3) | `feat/quality-gates-v2` | JaCoCo coverage gate, Detekt, expanded tests and quality-report upload |
| [#4](https://github.com/Han-Wentao/sd-tools-reading-list/pull/4) | `feat/submission-report` | Final README, project record, written branching model, report source, exported PDF and release notes |
| [#5](https://github.com/Han-Wentao/sd-tools-reading-list/pull/5) | `build/release-automation` | Tag-triggered release publishing, final report sync and submission verification |
| [#6](https://github.com/Han-Wentao/sd-tools-reading-list/pull/6) | `docs/correct-quality-evidence` | Corrected coverage evidence, regenerated PDF and v1.0.1 release preparation |
| [#7](https://github.com/Han-Wentao/sd-tools-reading-list/pull/7) | `build/release-verification` | Release checks for tag/version consistency, a persisted CLI round trip and generated-state hygiene |
| [#8](https://github.com/Han-Wentao/sd-tools-reading-list/pull/8) | `fix/cli-visible-ids` | Full IDs in CLI output and a release workflow round trip through update and show |
| [#9](https://github.com/Han-Wentao/sd-tools-reading-list/pull/9) | `docs/final-submission-links` | Repository and final release links embedded in the report, with the v1.0.2 submission package |

## Quality gate

Every push and pull request runs `.github/workflows/ci.yml`. The workflow executes:

```text
./gradlew clean build --stacktrace
```

Because `build` depends on `check`, the CI job compiles the application, runs all tests, generates JaCoCo reports, enforces at least 80% line coverage and runs Detekt. Test, coverage and static-analysis reports are uploaded as workflow artefacts.

A pull request is not merged unless both the push and pull-request checks are green.

## Release model

After the final pull request is merged:

1. Run `./gradlew clean build installDist` from the merged `main`.
2. Verify the distribution with `--help` and a persistence round trip.
3. Create and push an annotated semantic-version tag such as `v1.0.2`.
4. The tag triggers `.github/workflows/release.yml`, which rejects a version/tag mismatch, rebuilds the tagged source, runs the quality gate, smoke-tests `--help` plus a persisted add/list round trip, and creates the GitHub release.
5. Confirm that the release contains `reading-list-1.0.2.zip` and `REPORT.pdf`, then submit the repository URL and exact tag.

Release artefacts are attached to the GitHub release rather than committed to Git. This keeps the repository source-only and makes each release reproducible from its tag.
