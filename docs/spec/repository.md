# Repository (`REPO`)

How changes reach `main` and become releases. The library's own behaviour is
specified on the other pages; this one covers the repository tooling under
`.github/scripts/`.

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

---

## Traceability

| ID | Test |
| --- | --- |
| REPO-001 | `.github/scripts/tests/test_check_pr_title.py::TestAcceptedTitles` |
| REPO-002 | `.github/scripts/tests/test_check_pr_title.py::TestRejectedTitles` |
| REPO-003 | `.github/scripts/tests/test_check_pr_title.py::TestTheMessage` |
| REPO-004 | `.github/scripts/tests/test_check_pr_title.py::TestTheCommandLine` |
