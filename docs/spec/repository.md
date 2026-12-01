# Repository (`REPO`)

How changes reach `main` and become releases. The library's own behaviour is
specified on the other pages; this one covers the repository tooling under
`.github/scripts/`, the release-please configuration, and the composite
gallery script that chores-web-frontend's CI runs.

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

## 3. The composite gallery script

`scripts/composite-gallery.mjs` builds chores' cross-platform visual review
page: it pairs the web app's visual-regression baselines with the Android
app's Roborazzi images by file name, so a reviewer sees both platforms side by
side. It came from `chores-web-design-tokens` (issue #40), with the same
behaviour; chores-web-frontend's `composite-gallery` job runs it. It is
repository tooling, not part of either published package.

> **Invariant — one file, fetched at a release tag.** The script imports only
> Node's built-in modules, so a consumer runs it after downloading that one
> file, with no install. A consumer fetches it from a release tag
> (`https://raw.githubusercontent.com/derekwinters/coldfront-ui/vX.Y.Z/scripts/composite-gallery.mjs`),
> never from `main`, so the gallery it builds changes only when the consumer
> moves its pin. It is not in the npm tarball, which holds only `dist/`
> (PUB-011).

- **REPO-010** The script is at `scripts/composite-gallery.mjs`, starts with a
  `#!/usr/bin/env node` line, imports nothing but `node:` modules, and runs as
  `node composite-gallery.mjs --web <dir> --android <dir> --out <file>`.
- **REPO-011** A `.png` whose file name is in both directories is one paired
  row: its name without `.png`, then the web image, then the Android image.
  Paired rows are in the web directory's file-name order. Files that are not
  `.png` are ignored.
- **REPO-012** A `.png` in only one directory is not dropped: it is listed
  under "Unmatched snapshots", web-only names first, with "no android golden"
  or "no web baseline" in the empty column. With none unmatched, that table
  says "none — full parity".
- **REPO-013** The output is one self-contained HTML file: every image is
  inlined as a `data:image/png;base64,` URI and no `src` names a file. Names
  are HTML-escaped (`&` and `<`).
- **REPO-014** The page and a line on standard output both give the counts:
  `N paired`, `N web-only` and `N android-only`; the output line also names
  the file written.
- **REPO-015** A directory that does not exist counts as empty rather than
  failing, and the output file's directory is created when it is missing.
- **REPO-016** When `--web`, `--android` or `--out` is missing, or has no value
  after it, the script prints `missing --<name> <value>` on standard error,
  exits `2` and writes nothing.

---

## Traceability

| ID | Test |
| --- | --- |
| REPO-001 | `.github/scripts/tests/test_check_pr_title.py::TestAcceptedTitles` |
| REPO-002 | `.github/scripts/tests/test_check_pr_title.py::TestRejectedTitles` |
| REPO-003 | `.github/scripts/tests/test_check_pr_title.py::TestTheMessage` |
| REPO-004 | `.github/scripts/tests/test_check_pr_title.py::TestTheCommandLine` |
| REPO-005 | `.github/scripts/tests/test_release_config.py::TestThePreOnePointZeroPolicy` |
| REPO-010 | `test/gallery.test.js` › "the script file" |
| REPO-011 | `test/gallery.test.js` › "pairing" |
| REPO-012 | `test/gallery.test.js` › "unmatched snapshots" |
| REPO-013 | `test/gallery.test.js` › "a self-contained page" |
| REPO-014 | `test/gallery.test.js` › "the counts" |
| REPO-015 | `test/gallery.test.js` › "missing directories" |
| REPO-016 | `test/gallery.test.js` › "the command line" |
