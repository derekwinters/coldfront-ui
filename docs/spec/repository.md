# Repository (`REPO`)

How changes reach `main` and become releases. The library's own behaviour is
specified on the other pages; this one covers the repository tooling under
`.github/scripts/` and the release-please configuration.

---

## Invariants

> **Invariant — the squash title is the commit.** Pull requests merge by squash,
> and the title is the one commit release-please parses. A title it cannot parse
> ships the change with no version bump and no changelog line, so it is refused
> before merge rather than discovered after.

## 1. Pull request titles

`pr-title-lint.yml` runs `.github/scripts/check_pr_title.py` on every pull
request.

- **REPO-001** A title of the form `type(scope)!: description` is accepted when
  `type` is one of `feat`, `fix`, `chore`, `ci`, `docs`, `build`, `refactor`,
  `test`, `perf`, `revert`. The scope and the `!` are optional; a scope may hold
  dashes and dots. release-please's own `chore(main): release X.Y.Z` passes.
- **REPO-002** A title is refused when it is empty, has no type, has an unknown
  type (types are lower case), has no colon, has an empty scope `()`, or has no
  description after the colon.
- **REPO-003** A refusal names the offending title and the reason, and lists
  every valid type.
- **REPO-004** The command line exits `0` and prints `OK` for a valid title,
  exits `1` with the explanation on stderr for an invalid one, and exits `2`
  with a usage line when it is not given exactly one argument.

## 2. Versions before 1.0

`release-please.yml` runs release-please with
`.github/release-please/config.json` and `manifest.json`. The library starts at
0.x (decision 5 in #1).

- **REPO-005** The first release is `0.1.0`, not release-please's default
  `1.0.0`: the root package sets `initial-version` to `0.1.0`, which applies
  while the manifest still reads `0.0.0` (release-please's "never released").
  Before 1.0 a breaking change bumps the minor (`bump-minor-pre-major`) and a
  feature bumps the minor, not the patch (`bump-patch-for-minor-pre-major` is
  false). The manifest stays below 1.0, and every release writes its version
  into `package.json` (`extra-files`).

---

## Traceability

| ID | Test |
| --- | --- |
| REPO-001 | `.github/scripts/tests/test_check_pr_title.py::TestAcceptedTitles` |
| REPO-002 | `.github/scripts/tests/test_check_pr_title.py::TestRejectedTitles` |
| REPO-003 | `.github/scripts/tests/test_check_pr_title.py::TestTheMessage` |
| REPO-004 | `.github/scripts/tests/test_check_pr_title.py::TestTheCommandLine` |
| REPO-005 | `.github/scripts/tests/test_release_config.py::TestThePreOnePointZeroPolicy` |
