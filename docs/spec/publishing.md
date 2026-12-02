# Publishing (`PUB`)

How a release reaches the apps (decision 6 in #1, following `chores-web-design-tokens`'
zero-auth decision): the Android library is published to GitHub Packages Maven, and the web token
package is packed with `npm pack` and attached to the GitHub Release as a tarball that installs
without credentials. Both carry the one version release-please writes into `version.txt`
(decision 5 in #1, [Repository](repository.md) §2).

Every pull request builds both artifacts exactly as a release would, checks them, and publishes
nothing (the dry run, §4). A release runs the same build and the same checks, then publishes.

---

## Invariants

> **Invariant — `version.txt` is the only version.** release-please writes it, and the Gradle
> build and `package.json` take the version from it. Nothing else names a release version: no
> `-Pversion`, no version typed into a workflow. A release whose `version.txt` does not match its
> tag fails before anything is published.

> **Invariant — what is published is what was checked.** The checks run in the same job, on the
> same files, immediately before they are published. A release never rebuilds after checking.

> **Invariant — publishing needs no stored secret.** The workflow's own `GITHUB_TOKEN`, with
> `packages: write` and `contents: write` granted only to the release run, publishes everything.
> A pull request's run holds a read-only token.

> **Invariant — Material 3 is never in the published API.** The published metadata (POM and Gradle
> module metadata) carries `material3` at runtime only, so the published artifact keeps decision 9
> in #1 and not only the build script ([Android build](build.md)).

## 1. The Maven artifact

The `:coldfront-ui` module applies `maven-publish` and publishes its `release` variant.

- **PUB-001** The artifact is `com.derekwinters.coldfront:coldfront-ui:<version>`, where
  `<version>` is the content of `version.txt` (trimmed), packaged as an `aar`.
- **PUB-002** One publication holds the release AAR, a sources jar (`-sources.jar`), the POM and
  the Gradle module metadata (`.module`). Nothing else is published (no debug AAR, no test jar).
- **PUB-003** The POM names the library and describes it, links the repository
  (`https://github.com/derekwinters/coldfront-ui`), carries the MIT licence with its URL, the SCM
  (`scm:git:` connection and developer connection, and the URL) and the developer
  (`derekwinters`, Derek Winters).
- **PUB-004** The POM's dependencies are exactly the library's API and runtime dependencies: Compose
  `runtime`, `ui-unit`, `ui-graphics`, `ui-text` and `foundation` and the Kotlin standard library
  at `compile` scope, `material3` at `runtime` scope, and the Compose BOM imported in
  `dependencyManagement` at the version the library is built against (`gradle/libs.versions.toml`).
  The Kotlin standard library is the version the library is built with, the consumers' 2.0 floor.
  No test dependency appears.
- **PUB-005** The Gradle module metadata agrees: the API variant (`java-api`) depends on the same
  `compile` set and the Compose BOM as a platform, and not on `material3`; the runtime variant
  (`java-runtime`) adds `material3`.
- **PUB-006** The AAR holds `AndroidManifest.xml`, `R.txt` and `classes.jar` with the library's
  classes (among them `ColdfrontTheme`, `ColdfrontAccent` and the buttons), the bundled font
  `res/font/coldfront_jetbrains_mono_regular.ttf` and its licence
  `res/raw/coldfront_jetbrains_mono_ofl.txt` (TYPE-040). No test class is in it.
- **PUB-007** The sources jar holds the library's Kotlin sources (among them `ColdfrontTheme.kt`).

## 2. The npm tarball

- **PUB-010** `npm pack` produces `derekwinters-coldfront-ui-<version>.tgz`: the package
  `@derekwinters/coldfront-ui` at the version in `version.txt`.
- **PUB-011** The tarball holds `package.json`, `README.md`, `LICENSE` and the built `dist/`: every
  file `main` and each `exports` entry of `package.json` names is in it, and nothing outside
  `dist/` apart from those three files.
- **PUB-012** The package is not published to any npm registry. The tarball attached to the
  release is the only distribution, because GitHub Packages npm needs a token for every install,
  including a Docker build and Dependabot, and nothing consumes a registry today.
- **PUB-013** The packed `package.json` constrains no consumer: it declares no `engines` and no
  install lifecycle script (`preinstall`, `install`, `postinstall`). Its files are plain data, an
  ES module of `export const` object literals with no import, CSS custom properties and JSON, which
  any ES-module bundler or runtime reads, so nothing about the installing app's Node needs
  checking. npm reads `engines` from an installed package, so the token build's Node floor
  declared there warned (`EBADENGINE`) on every install by an app on an older Node; that floor is
  `devEngines`, which npm applies only to this repository's own commands (TOK-074).

## 3. On a release

`.github/workflows/release-please.yml` calls the reusable `.github/workflows/publish.yml` with
the release tag. A release created by release-please with the workflow's `GITHUB_TOKEN` does not
trigger other workflows (no `release: published` run follows it), so publishing is chained from
release-please's own `release_created` output instead.

- **PUB-020** Publishing runs only when release-please reports `release_created`, in the same run,
  from the release tag, with `contents: write` and `packages: write` granted to that job alone.
- **PUB-021** Before publishing, each job requires `version.txt` at the tag to equal the tag's
  version (`vX.Y.Z` ↔ `X.Y.Z`); a mismatch fails the job and publishes nothing.
- **PUB-022** The Maven publication (PUB-001 … PUB-007) is published to GitHub Packages,
  `https://maven.pkg.github.com/derekwinters/coldfront-ui`, authenticated by the job's
  `GITHUB_TOKEN`.
- **PUB-023** The npm tarball (PUB-010 … PUB-013) is uploaded to the release as an asset, replacing
  an asset of the same name on a re-run. It installs from
  `https://github.com/derekwinters/coldfront-ui/releases/download/vX.Y.Z/derekwinters-coldfront-ui-X.Y.Z.tgz`
  with no credentials.
- **PUB-024** Each publish step runs only after the checks of §1 or §2 pass on the artifacts it
  publishes, in the same job.

## 4. The dry run on every pull request

- **PUB-030** `.github/workflows/publish-check.yml` runs on every pull request and calls
  `publish.yml` with no tag: it builds the Maven publication into a repository under the build
  directory (`coldfront-ui/build/staging-repo`), packs the npm tarball, and runs the checks of §1
  and §2 on both. With no tag nothing is published, and the run holds `contents: read` only.
- **PUB-031** The checks are `.github/scripts/check_publication.py`: `maven <repository> <version>`
  checks the staged Maven publication, `npm <pack.json> <package.json> <version>` checks the output
  of `npm pack --json`. Each exits `0` and prints `OK` when every check passes, exits `1` listing
  every failed check on stderr, and exits `2` with a usage line for any other command line.

## 5. Consuming a release

[Getting started](../getting-started.md) has the snippets an app copies, at the released version
(SITE-020).

- Android: GitHub Packages Maven needs credentials for every download, even of a public package.
  An app's build declares the repository with a GitHub username and a token that has
  `read:packages`: on a developer's machine a classic personal access token, kept in
  `~/.gradle/gradle.properties`, never in the app's repository; in the app's own GitHub Actions,
  the job's `GITHUB_TOKEN` with `packages: read`. The package inherits this repository's public
  visibility (the Maven registry is scoped to the repository), so any such token can read it.
- Web: the dependency is the tarball URL of PUB-023. Bumping it is a one-line change to the URL;
  Dependabot does not bump URL dependencies.

---

## Traceability

| ID | Test |
| --- | --- |
| PUB-001 | `.github/scripts/tests/test_check_publication.py::TestTheMavenRepository`, `TestThePom` (coordinates); run on the staged publication by `.github/workflows/publish.yml` step *Check the Maven publication* |
| PUB-002 | `.github/scripts/tests/test_check_publication.py::TestTheMavenRepository` |
| PUB-003 | `.github/scripts/tests/test_check_publication.py::TestThePom` (metadata) |
| PUB-004 | `.github/scripts/tests/test_check_publication.py::TestThePom` (dependencies) |
| PUB-005 | `.github/scripts/tests/test_check_publication.py::TestTheModuleMetadata` |
| PUB-006 | `.github/scripts/tests/test_check_publication.py::TestTheAar` |
| PUB-007 | `.github/scripts/tests/test_check_publication.py::TestTheSourcesJar` |
| PUB-010 | `.github/scripts/tests/test_check_publication.py::TestTheTarball`; run by `.github/workflows/publish.yml` step *Check the npm tarball* |
| PUB-011 | `.github/scripts/tests/test_check_publication.py::TestTheTarball` |
| PUB-012 | `.github/scripts/tests/test_publish_workflows.py::TestTheNpmJob` |
| PUB-013 | `.github/scripts/tests/test_check_publication.py::TestTheTarball` (consumer constraints); `test/package.test.js` › *TOK-074* |
| PUB-020 | `.github/scripts/tests/test_publish_workflows.py::TestTheReleaseRun` |
| PUB-021 | `.github/scripts/tests/test_publish_workflows.py::TestTheMavenJob`, `TestTheNpmJob` (version check before publishing) |
| PUB-022 | `.github/scripts/tests/test_publish_workflows.py::TestTheMavenJob` |
| PUB-023 | `.github/scripts/tests/test_publish_workflows.py::TestTheNpmJob` |
| PUB-024 | `.github/scripts/tests/test_publish_workflows.py::TestTheMavenJob`, `TestTheNpmJob` (step order) |
| PUB-030 | `.github/scripts/tests/test_publish_workflows.py::TestTheDryRun` |
| PUB-031 | `.github/scripts/tests/test_check_publication.py::TestTheCommandLine` |
