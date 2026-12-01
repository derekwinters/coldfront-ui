# Android build (`BUILD`)

The Gradle build of the Android library, `:coldfront-ui`, and the gates every pull request passes:
the unit tests, 100% line coverage and the committed screenshots.

---

## Invariants

> **Invariant — the library never needs a newer toolchain than its consumers have.** A library
> compiled with Kotlin metadata newer than a consumer's compiler can read, or against Compose
> newer than the consumer resolves, breaks that consumer's build even though this repository is
> green. The compatibility floor below is a promise; raising it is a breaking change to every
> app, decided in #1 first, never a side effect of a version bump.

> **Invariant — `material3` is an `implementation` dependency, never `api`** (decision 9 in #1).
> Apps reach Material 3 only through this library's own types, so its widgets are not on a
> consumer's compile classpath.

> **Invariant — CI only verifies screenshots.** `pr.yml` never records over the committed
> reference images. Recording is a person's act: the recorded images are offered as an artifact
> and arrive in a pull request by a commit someone makes and reviews.

## Compatibility floor

What an app needs to consume the library. The consumers today are Interval Trainer and Simple
Water (Kotlin 2.0.21, AGP 8.7.3, Compose BOM 2024.12.01, compileSdk 35), Simple Stretch (Kotlin
2.0.21, AGP 8.9.1, compileSdk 36) and chores-web-android (Kotlin 2.4, AGP 9).

| | Library is built with | An app needs at least |
| --- | --- | --- |
| Kotlin | 2.0.21, `languageVersion` and `apiVersion` 2.0 | Kotlin 2.0 (reads 2.0 metadata) |
| Compose | BOM 2024.12.01 (`runtime`, `ui` and `foundation` 1.7.6), exposed as `api` | the same BOM or newer |
| Android | `minSdk` 26, `compileSdk` 35 | `minSdk` 26, `compileSdk` 35 |
| JVM | bytecode target 17 | JDK 17 |
| Build | AGP 8.7.3 on Gradle 8.14.3 | AGP 8.x |

## 1. The library module

- **BUILD-001** `:coldfront-ui` is an Android library with namespace
  `com.derekwinters.coldfront.ui`, `minSdk` 26 and `compileSdk` 35, compiled to JVM 17 bytecode.
  Repositories are declared once, in `settings.gradle.kts`; a module that declares its own fails
  the build (`FAIL_ON_PROJECT_REPOS`). Every version is in `gradle/libs.versions.toml`.
- **BUILD-002** The library compiles in Kotlin's explicit API mode: every public declaration states
  its visibility and its type, so nothing becomes public API by accident.
- **BUILD-003** Every class the library ships carries Kotlin metadata no newer than 2.0, the
  version the Kotlin 2.0.21 consumers read (`languageVersion` and `apiVersion` pinned to 2.0).

## 2. Pull request gates

`.github/workflows/pr.yml` runs on every pull request.

- **BUILD-010** Every unit test of the library runs, debug and release, on Robolectric. The
  Robolectric `android-all` jar comes from a cache keyed on the files that choose it, and the run
  that gates the pull request cannot download it (an unreachable repository URL makes a cold cache
  fail loudly instead).
- **BUILD-011** Line coverage of the library's own code is 100%: `koverVerify` fails the job when
  any line is not run by a test.
- **BUILD-012** `verifyRoborazziDebug` renders every screenshot test and compares it with the
  reference image committed under `docs/screenshots/`; a changed or missing image fails the job.
- **BUILD-013** When the job fails, the screenshots are recorded afresh and uploaded with the
  comparison images as the `screenshots` artifact, and each recorded image is also printed to the
  job log as base64 between `BEGIN-SCREENSHOT` and `END-SCREENSHOT` lines, so new or changed
  reference images can be reviewed and committed without a local Android SDK.
- **BUILD-014** The library's debug and release AARs assemble.

---

## Traceability

| ID | Test |
| --- | --- |
| BUILD-001 | `coldfront-ui/build.gradle.kts`, `settings.gradle.kts`, built by `.github/workflows/pr.yml` step *Assemble the library* |
| BUILD-002 | `coldfront-ui/build.gradle.kts` (`explicitApi()`), compiled by `.github/workflows/pr.yml` |
| BUILD-003 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/KotlinMetadataTest.kt::shippedClassesCarryKotlinTwoZeroMetadata` |
| BUILD-010 | `.github/workflows/pr.yml` step *Run the unit tests* |
| BUILD-011 | `.github/workflows/pr.yml` step *Require 100% line coverage* |
| BUILD-012 | `.github/workflows/pr.yml` step *Verify the screenshots* |
| BUILD-013 | `.github/workflows/pr.yml` steps *Record the screenshots for review*, *Upload the screenshots* and *Print the recorded screenshots* |
| BUILD-014 | `.github/workflows/pr.yml` step *Assemble the library* |
