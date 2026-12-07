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

**What exists today**: ai-sdlc, the release flow with publishing (Maven to
GitHub Packages, the npm tarball on the GitHub Release), the docs site, the
pull-request checks, the Android library build (`:coldfront-ui`) with its
coverage and screenshot gates, the token source with its build (the shared
spacing scale and colour-role vocabulary, and chores' design-tokens 0.4.0 layer absorbed from
`chores-web-design-tokens` 0.4.0 (its colours deprecated), with its non-colour constants generated as
the public `ChoresTokens` for chores-web-android, `docs/spec/tokens.md` §8), and colour: curated palettes,
each identical in every app (`ColdfrontPalette`: `System`, the default, following the system between
`Dark` and `Light`, and `Frog`, `Navy`, `Paper` and `Pink`, made from chores' household themes,
#75), with an optional `ColdfrontAccent` from a curated, contrast-checked set
(`Blue`, the default and the launcher icons' blue, `Gold`, `Green`, `Pink`, `Teal`, `Violet`),
`ColdfrontColors` and `ColdfrontTheme(accent, darkTheme, …, palette)` (`docs/spec/color.md`, #72):
an app chooses (or lets its user choose, holding the choice itself) a palette and an accent and
nothing else, every accent goes with every palette, and no public entry takes its own colours; and typography: the five text roles and
three numeric roles as shared tokens, `ColdfrontTypography`, `AppText`,
`NumericText` and the bundled JetBrains Mono with its licence
(`docs/spec/typography.md`); and the first components, the buttons
(`PrimaryButton`, `SecondaryButton`, `DestructiveButton`, `TextButton`, `StatusIconButton`,
`TransportIconButton`, `FabIconButton`) and the inputs (`Toggle`,
`CountStepper`, `ValueStepper`, `ChoiceChips`, `NumberField`,
`DurationScrollPicker`) and the selection controls (`Checkbox`, `CheckboxRow`,
`RadioGroup`) and the screen structure (`ScreenHeader`, a one-line title under an
optional overline and up to three actions, an icon action taking a `Badge` and a `ScreenHeaderMenu`
anchored to it, `StockListItem`, and the `ListLayout`, `GridLayout`, `FullBleedLayout` and `FormLayout`
screen layouts, `GridLayout` a header over a lazy grid whose columns are as many as fit its own
width at the caller's `minCellWidth` (at least 48dp), padded `spacing.lg` with `spacing.sm` gaps, its
cells the caller's own content) and the feedback components (`AlertDialog`, the only modal overlay,
`UndoBar` and `ProgressRing`) and the surfaces (`HorizontalDivider` and a flat
`Card`, inside which inputs rest on `bg` as in a dialog, and which `selected` outlines in
`accent`) and the banner (`Banner`, a status on the resting fill whose `BannerTone` — `Info`,
`Success`, `Warning`, `Error` — is an icon in an existing role, announced politely, and a
layout's `banner = ScreenBanner(…)` under the header of `ListLayout`, `GridLayout` and `FormLayout`) and the progress
indicators (`ProgressBar` and `LoadingSpinner`, `accent` on that same resting fill) and the
menus (`DropdownMenu` with `DropdownMenuItem`, the one anchored overlay, a flat
`chip` popup with a `dim` outline, and `SelectField`, which opens it) and the
navigation (`NavigationBarLayout`, a `chip` bottom bar of three to five
`NavigationBarItem`s around the app's navigation host, drawn instead as a `chip` rail down the
start edge from 600dp of its own width, with no parameter choosing the form, and `Badge`, a
`destructive` count or dot with a required description, on bar items and on
`StatusIconButton`) and the tabs (`TabRow`, two to four equal tabs with an `accent` underline under the
selected label, reporting only, and `ListLayout`'s `tabs = ScreenTabs(…)` under its header and banner,
outside the list) and pull to refresh (`ListLayout`'s `refresh = ScreenRefresh(refreshing, onRefresh,
actionLabel)`: a pull past 80dp released at the list's top reports, an indicator `chip` disc comes
down over the list from under the tabs and rests there with a `LoadingSpinner` while the caller's
`refreshing` is true, and the header's title carries the same refresh as a screen reader's action)
and the slider (`Slider`, a controlled slider over a range of whole numbers,
`accent` up to a round `accent` thumb on the resting fill, reporting each new stop as the finger
drags and stepping by one for a screen reader) and the date and time pickers (`DatePicker` and `TimePicker`,
`java.time` values on the duration picker's scroll drums, placed in `AlertDialog`'s
content rather than opening a dialog of their own), built on the shared control tokens
(`tokens/shared/controls.json`: touch target, drawn sizes, radii, strokes,
the dashed outline and the opacities) (`docs/spec/components.md`). The other
components are still to come (#14). A component reads colours, spacing and
type only from `ColdfrontTheme` and every other size from the control tokens,
is drawn with Compose Foundation (Material only for the ripple) on the shared
`ControlFrame` (`Control.kt`), lays out a 48dp touch target, and requires a
non-blank description wherever its drawing is not a label a screen reader can
read. An input is controlled: it draws the value it is given and reports only
what the user did, never on first composition; likewise a dialog or a menu never
closes itself, it reports and the caller stops showing it. A screen's root is one of the
four layouts, which paint `bg` behind the system bars and inset (and consume)
the system-bar insets for their content. The one other place that applies them
is `NavigationBarLayout`, around the screens: it insets its bar by the bottom
and side bars, runs the bar's `chip` down behind the navigation bar, and
consumes the bottom inset for its content, so a screen layout inside ends at
the bar; as a rail it insets its items by the top, bottom and start bars, runs
the rail's `chip` behind them, and consumes only the start inset, so a screen
layout beside it starts at the rail; nothing else applies those insets.
Compose Foundation is an `api` dependency, since the layouts' content slots
are its scopes; Material 3 stays `implementation`.

## Orientation

- `docs/` — the MkDocs site (`mkdocs.yml`, Material theme): the overview,
  getting started (its install snippets carry the released version, which
  release-please rewrites), theming, the component gallery (every public
  composable and every image under `docs/screenshots/components/`, checked by
  `test_docs_site.py`), the adoption guides under `docs/adoption/` (one per
  consuming app, written from that app's code: its accent, what the library
  replaces, its gaps and a migration order) and the decisions page, which
  points to #1 (`docs/spec/site.md`). A new component needs a gallery section;
  a new consuming app needs an adoption guide. `docs/spec/`
  holds the specification: every behaviour has a requirement ID, and
  `docs/spec/README.md` explains the conventions.
- `coldfront-ui/` — the Android library module (namespace
  `com.derekwinters.coldfront.ui`, Kotlin explicit API mode). Sources under
  `src/main/kotlin/`, tests (JVM and Robolectric, including the Roborazzi
  screenshot tests) under `src/test/kotlin/`. Every version is in
  `gradle/libs.versions.toml`; repositories are declared only in
  `settings.gradle.kts`. The versions are held at the consuming apps'
  generation (Kotlin 2.0.21, Compose BOM 2024.12.01, minSdk 26, compileSdk 35):
  `docs/spec/build.md` has the compatibility floor, and raising it breaks apps.
- `tokens/` — the DTCG token source: `tokens/shared/` (the scales and the role
  vocabulary), `tokens/theme/` (one file per palette, `dark.json`, `light.json`, `frog.json`,
  `navy.json`, `paper.json` and `pink.json`, every role but
  `accent`, and `default-accent.json`, the one alias naming the default),
  `tokens/accent/<name>.json` (one accent's dark and light value) and
  `tokens/chores/` (design-tokens 0.4.0's tree and six palettes, deprecated for
  colour). `build.js` and `src/` build it with Style
  Dictionary into the web package under `dist/` (not committed) and into
  `coldfront-ui/src/main/kotlin/.../GeneratedTokens.kt`,
  `GeneratedThemeColors.kt` and `chores/ChoresTokens.kt` (committed, never edited by hand: change `tokens/`,
  run `npm run build`, commit them). `ChoresTokens` is the only public generated Kotlin; no library component reads it. Adding a palette or an accent: `docs/spec/tokens.md` §6. Tests under
  `test/` are the token specification (`docs/spec/tokens.md`), at 100%
  coverage of `src/`; `test/fixtures/design-tokens-0.4.0/` is design-tokens'
  own built output, the parity reference for chores.
- `docs/screenshots/` — the committed Roborazzi reference images, one folder
  per area (`tokens/`, `color/`, `typography/`, `components/<component>/`), shown on the spec pages and the site's gallery.
- `coldfront-ui/src/main/res/` — the library's resources: the bundled
  JetBrains Mono (`font/`) and its SIL OFL licence (`raw/`). Library
  resources carry a `coldfront_` prefix so an app's own resource of the same
  name cannot replace them.
- `.github/scripts/` — repository tooling in Python, with its tests under
  `.github/scripts/tests/`. Today that is the pull-request title check, the
  checks on the artifacts a release publishes (`check_publication.py`), and
  tests that hold the release-please config to the 0.x policy (REPO-005), the
  publishing workflows to their shape (`docs/spec/publishing.md`) and the
  documentation site to its pages (`docs/spec/site.md`).
- `scripts/composite-gallery.mjs` — chores' cross-platform visual review
  page builder, moved from `chores-web-design-tokens` (#40) for
  chores-web-frontend's `composite-gallery` job, which fetches it at a release
  tag (`docs/spec/repository.md` §3). Repository tooling, not in the npm
  tarball; its tests are `test/gallery.test.js`, under the same Vitest 100%
  coverage gate as `src/`.
- `.github/workflows/` — CI. `pr.yml` is the Android gate: unit tests,
  `koverVerify` (100% line coverage), `verifyRoborazziDebug` and the library
  assemble. `tokens.yml` runs the token tests with coverage, builds, and fails
  when the committed generated Kotlin is stale. `docs.yml` builds the site with
  `mkdocs build --strict` on every pull request and publishes it to GitHub
  Pages from `main`; `pr-title-lint.yml` checks the title; `scripts.yml` runs
  the tooling tests at 100% line coverage (`.coveragerc`); `release-please.yml`
  cuts releases and calls `publish.yml` to publish them; `publish-check.yml`
  runs `publish.yml` as a dry run on every pull request. Files carrying an `# ai-sdlc:` header are managed by ai-sdlc
  (below) — do not edit them by hand.
- `.ai-sdlc/` — ai-sdlc's configuration (`repo-config.yml`, ours to edit) and
  the files `adopt` manages (pin, house rules, `adoption.md`).

Run the whole test suite with the command in `.ai-sdlc/repo-config.yml`
(`commands.test`). Today:

```sh
npm ci
python3 -m unittest discover -s .github/scripts/tests && npm test && ./gradlew test koverVerify verifyRoborazziDebug
```

The token half needs Node 22 or newer, declared as `devEngines` in
`package.json` (npm refuses an older Node here), never as `engines`, which npm
would check in every app that installs the package (PUB-013, TOK-074).
`npm run build` writes `dist/` and regenerates `GeneratedTokens.kt`.

The Gradle half needs the Android SDK (JDK 17, `platforms;android-35`). Where
Google's servers cannot be reached there is no local Android build at all, and
`pr.yml` is where the build is verified.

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
written by release-please and by nothing else; release-please also writes it into
`package.json` (`extra-files`), and the Gradle build reads it for the Maven
publication's version (there is no `-Pversion`).

Each release publishes both outputs (`docs/spec/publishing.md`): when
release-please reports `release_created`, `release-please.yml` calls the
reusable `publish.yml` with the tag, which checks that `version.txt` matches
it, stages and checks the Maven publication and publishes it to GitHub
Packages (`com.derekwinters.coldfront:coldfront-ui`), and packs, checks and
attaches the npm tarball to the GitHub Release (no npm registry: the release
asset is the zero-auth install, decision 6 in #1). It is chained from
release-please's output because a release made with `GITHUB_TOKEN` triggers no
other workflow. `publish-check.yml` runs the same workflow with no tag on every
pull request: the dry run, which publishes nothing. The checks are
`.github/scripts/check_publication.py`; a new `api` or `implementation`
dependency, or a change to what the AAR or tarball must hold, is a change to
that script's expectations and to PUB-004 … PUB-011.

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
3. **100% line coverage is the gate** (decision 13 in #1): Kover for Kotlin
   (`pr.yml`), Vitest for the token build (`tokens.yml`, which also holds
   branches, statements and functions at 100%).

## Screenshots

Every visual component gets Roborazzi screenshot tests in light and dark in the
default accent, the accents sheet shows every accent in both modes, and the palettes sheet every
palette (#72, #75;
decisions 8 and 12 in #1). Reference
images are committed under `docs/screenshots/` and verified in CI
(`verifyRoborazziDebug`). Look at every image you commit.

To record or update images: with an Android SDK, run
`./gradlew recordRoborazziDebug`. Without one, push the change: when `pr.yml`
fails it records the screenshots afresh and uploads them as the `screenshots`
artifact (BUILD-013), and also prints each one to the job log as base64
between `BEGIN-SCREENSHOT` / `END-SCREENSHOT` lines, for when artifacts cannot
be downloaded. Download or decode them, look at every image, and commit the ones
under `docs/screenshots/`; the next run verifies them. CI never commits images
itself.

## Never publish private links

Never put a private or session link (chat, session, project, thread or
artifact URL) in code, docs, commits, PR bodies, issues or comments.

@.ai-sdlc/house-rules.md
