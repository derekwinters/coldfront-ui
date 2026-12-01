# CLAUDE.md — Developer and AI Agent Reference

coldfront-ui is the shared UI design system for Derek's apps: one token source
with two outputs, an Android Jetpack Compose library
(`com.derekwinters.coldfront:coldfront-ui`, package
`com.derekwinters.coldfront.ui`, entry point `ColdfrontTheme`) and a web token
package (`@derekwinters/coldfront-ui`: CSS custom properties plus an ESM token
module). It supersedes `chores-web-design-tokens`.

The plan is issue #14 (roadmap) and the decisions of record are issue #1. Read
#1 before making a design decision; a new decision is recorded there, not only
in a pull request.

**What exists today is the repository foundation only**: ai-sdlc, the release
flow, the docs site and the pull-request checks. There is no Gradle build and
no token build yet; the sections below say so where it matters, and the pull
requests that add them extend this file.

## Orientation

- `docs/` — the MkDocs site (`mkdocs.yml`, Material theme). `docs/spec/` holds
  the specification: every behaviour has a requirement ID, and
  `docs/spec/README.md` explains the conventions.
- `.github/scripts/` — repository tooling in Python, with its tests under
  `.github/scripts/tests/`. Today that is the pull-request title check.
- `.github/workflows/` — CI. `docs.yml` builds the site with
  `mkdocs build --strict` on every pull request and publishes it to GitHub
  Pages from `main`; `pr-title-lint.yml` checks the title; `scripts.yml` runs
  the tooling tests at 100% line coverage (`.coveragerc`); `release-please.yml`
  cuts releases. Files carrying an `# ai-sdlc:` header are managed by ai-sdlc
  (below) — do not edit them by hand.
- `.ai-sdlc/` — ai-sdlc's configuration (`repo-config.yml`, ours to edit) and
  the files `adopt` manages (pin, house rules, `adoption.md`).

Run the whole test suite with the command in `.ai-sdlc/repo-config.yml`
(`commands.test`). Today:

```sh
python3 -m unittest discover -s .github/scripts/tests
```

Build the docs locally with:

```sh
python3 -m pip install -r requirements-docs.txt
mkdocs build --strict
```

## Releases

Versioning is fully automated by release-please (config and manifest under
`.github/release-please/`, workflow `.github/workflows/release-please.yml`). It
parses commit history on `main`, and **when a PR is squash-merged, the
squash-merge commit title IS the conventional commit release-please parses —
there is no separate "real" commit message**. An unparseable or misformatted
squash title does not just look wrong: it silently produces no release-please
entry, so the change ships unreleased with no version bump and no changelog
line. Treat the rule below as non-negotiable, not a style preference.

One version covers both outputs (decision 5 in #1). It lives in `version.txt`,
written by release-please and by nothing else; the Gradle and npm builds read
their version from the same release when they land.

Token-change severity maps to commit type like this (decision 5 in #1, the same
table `chores-web-design-tokens` uses):

| Change | Commit type | SemVer |
|---|---|---|
| Token or public API removed or renamed | `feat!:` / `BREAKING CHANGE:` footer | MAJOR |
| Token or public API added | `feat:` | MINOR |
| Token value changed | `fix:` | PATCH |

The library is still `0.x` (`bump-minor-pre-major: true` in
`.github/release-please/config.json`), so a pre-1.0 breaking change bumps
MINOR — use `feat!:` or a `BREAKING CHANGE:` footer regardless, so the
changelog and history stay correct once the library reaches `1.0.0`.

## Conventional Commits — required for every commit on `main`

Every commit landing on `main` — and especially every squash-merge PR title —
must be a valid Conventional Commit:

```
type(scope): description
```

`type` must match the actual semver impact of the change, one of: `feat`,
`fix`, `chore`, `ci`, `docs`, `build`, `refactor`, `test`, `perf`, `revert`.
Mark breaking changes with a `!` after the type/scope (`feat!:`) or a
`BREAKING CHANGE:` footer. `pr-title-lint.yml` enforces the title
(`.github/scripts/check_pr_title.py`), and `closing-keyword.yml` requires
exactly one closing keyword in the PR body.

Before merging any PR here, check the exact squash-merge title release-please
will see — not just that a PR description mentions "conventional commits."

## Delegate commit-authoring work — do not author commits directly

If you are an orchestrating/main Claude Code session: do not write the change,
craft the commit message, or open the PR yourself. Delegate that work to an
implementation agent. The orchestrating session's job is to delegate the work,
review CI results, and merge — and when it merges, it still owns getting the
squash-merge title right per the rule above.

## Spec first, strict TDD, 100% coverage

1. **Spec before code.** Each behaviour gets a requirement ID in
   `docs/spec/*.md` and a row in that page's traceability table naming the
   test that covers it. Change the spec in the same PR as the code.
2. **Strict TDD.** Write a real, meaningful failing test first, run it and see
   it fail for the right reason, then implement. Never weaken a test to make it
   pass.
3. **100% line coverage is the gate** (decision 13 in #1): Kover for Kotlin,
   Vitest for the token build, enforced in CI once those builds exist.

## Screenshots

Every visual component gets Roborazzi screenshot tests in every brand preset
that matters, in both light and dark (decisions 8 and 12 in #1). Reference
images are committed and verified in CI. Look at every image you commit.

## Never publish private links

Never put a private or session link (chat, session, project, thread or
artifact URL) in code, docs, commits, PR bodies, issues or comments.

@.ai-sdlc/house-rules.md
