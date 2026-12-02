# Tokens (`TOK`)

The design tokens: named values every component and every app builds from, instead of literal
numbers. One source, under `tokens/`, builds both outputs: the Kotlin constants the Android
library reads, and the web token package `@derekwinters/coldfront-ui` (CSS custom properties, an
ESM module, and the chores palettes as JSON).

Section 1 is the spacing scale as the Android library exposes it: each token family is a Kotlin
type in `com.derekwinters.coldfront.ui`, read from composition through a `CompositionLocal`.
Sections 2 to 7 are the token source and its build, and section 8 is chores' Kotlin constants. The
shared theme, the accents, their outputs and `ColdfrontTheme` are [Colour](color.md); the
typography tokens and the type roles are [Typography](typography.md).

---

## Invariants

> **Invariant — a token is read from composition, never copied.** A component reads the spacing
> scale through `LocalSpacing.current`; it does not import a default or repeat a literal `dp`
> value. An app that provides its own `Spacing` therefore reaches every component.

> **Invariant — the scale is the whole vocabulary.** Padding and gaps come from the six named
> steps below. A component that needs a value outside the scale is a change to this page, not a
> literal in the component.

## 1. Spacing

The 4dp-base spacing scale, merged unchanged from the `Spacing` type that Simple Water and
Interval Trainer each carry (their `DS-040`).

- **TOK-001** `Spacing()` holds six steps with these defaults: `xs` 4dp, `sm` 8dp, `md` 12dp,
  `lg` 16dp, `xl` 20dp, `xxl` 24dp. `Spacing.Default` is that default scale.
- **TOK-002** Every default step is a positive multiple of 4dp, and the steps strictly increase
  from `xs` to `xxl`.
- **TOK-003** `Spacing` is a value: two scales with the same steps are equal, and `copy` changes
  one step and keeps the rest.
- **TOK-010** `LocalSpacing` is the `CompositionLocal` the scale is read from. With no provider
  above it, `LocalSpacing.current` is `Spacing.Default`.
- **TOK-011** A `Spacing` provided with `CompositionLocalProvider(LocalSpacing provides …)` is the
  one `LocalSpacing.current` returns below it.
- **TOK-020** A specimen of the scale, read from `LocalSpacing` — one row per step with its name,
  a square the size of the step, a bar four times its width and its value — is a committed
  screenshot, verified on every pull request:

![The spacing scale specimen: six bars, xs 4dp to xxl 24dp](../screenshots/tokens/spacing-scale.png)

`ColdfrontTheme` provides the scale alongside the colour roles (COLOR-050), so an app sets it once
at its root. The six default steps are not written in `Spacing.kt`: they are the shared `spacing`
tokens (TOK-031), read from the generated Kotlin (TOK-050).

---

## Invariants of the token source

> **Invariant — a value lives in one place.** Every token value is written once, in a DTCG source
> file under `tokens/`. The Kotlin constants and the web files are generated from it; a value
> copied by hand into Kotlin, CSS or JavaScript is a second source that will drift.

> **Invariant — generated output is never edited by hand.** `GeneratedTokens.kt` is committed so
> the Gradle build needs no Node, but it is rebuilt, never edited: a token change is a change to
> `tokens/` and a rebuild, in the same commit (TOK-051 fails a pull request otherwise).

> **Invariant — generated Kotlin is `internal`.** The library's public API stays hand-written
> (`Spacing`, `ColdfrontColors`, `ColdfrontTypography`), so renaming a token never silently changes the public
> API, and explicit API mode keeps reviewing what is public. The one exception is chores'
> constants (§8): `ChoresTokens` is public and generated, and its names are pinned instead, to
> design-tokens 0.4.0's (TOK-081) and to the ones chores-web-android reads (TOK-083).

> **Invariant — the theme and chores' layer never change each other's output.** The theme and
> chores' design-tokens 0.4.0 layer are built on their own, from their own folders, so changing
> one cannot rename or revalue a custom property the other's consumers read.

## 2. The token source

- **TOK-030** Token sources are [DTCG](https://www.designtokens.org/) JSON (`$value`, `$type`,
  `$description`, `{alias}` references) under `tokens/`. `tokens/shared/` holds the shared scales
  and the role vocabulary; `tokens/theme/` the curated palettes every app shares and the default
  accent's alias; `tokens/accent/` the curated accents ([Colour](color.md), COLOR-010); and
  `tokens/chores/` chores' design-tokens 0.4.0 tree and palettes (§5). There is no other source
  folder.
- **TOK-031** The shared spacing scale is `spacing.xs` 4, `spacing.sm` 8, `spacing.md` 12,
  `spacing.lg` 16, `spacing.xl` 20 and `spacing.xxl` 24, each of `$type` `dimension` (dp on
  Android, px on the web): the scale of TOK-001, which the Compose library uses.
- **TOK-032** The shared colour-role vocabulary, `tokens/shared/color-roles.json`, names exactly
  the roles of decision 7 in #1 plus `on-accent` (COLOR-002): `bg`, `fg`, `dim`, `line`, `chip`,
  `accent`, `on-accent`, `recovery`, `neutral`, `destructive`, `ideal`, `success`, `warning` and
  `points`, each with a `$description` and no `$value`. Values belong to the theme and the
  accents (§6), so the shared tier names the roles and defines none of them, and the build emits
  nothing for them.
- **TOK-033** Every `{alias}` in a token set resolves within the same set (the shared tier,
  chores' design-tokens tree, or the palettes with the accents, where `default-accent` names an
  accent's group, which holds a dark and a light value).

## 3. The web output

The package is `@derekwinters/coldfront-ui`. `npm run build` writes it under `dist/` (not
committed). The package root carries the shared tokens and the theme's colours; chores'
design-tokens 0.4.0 layer is under `./chores`.

- **TOK-040** `dist/web/tokens.css` declares one custom property on `:root` per shared token,
  named by its path joined with hyphens, a dimension in px: `--spacing-xs: 4px` …
  `--spacing-xxl: 24px`. The typography tokens beside them are TYPE-002, and the control tokens
  COMP-002.
- **TOK-041** `dist/web/tokens.js` is an ES module exporting each shared top-level group as a
  named export of plain values (`spacing.xs === 4`), and all of them as the default export: today
  `spacing`, `font` and `typography` (TYPE-003), and `size`, `radius`, `border` and `opacity`
  ([Components](components.md), COMP-002).
- **TOK-042** The package exports `.` (`dist/web/tokens.js`), `./tokens.css`, `./colors` and
  `./colors.css` (COLOR-022), and for chores `./chores` (its `tokens.js`), `./chores/tokens.css`
  and `./chores/themes.json`; it ships only `dist/`.

## 4. The Kotlin output

- **TOK-050** The build writes
  `coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedTokens.kt`: package
  `com.derekwinters.coldfront.ui`, a do-not-edit banner, and one top-level `internal const val`
  per shared token, named by its path in upper snake case, an `Int` for a whole number and a
  `Float` otherwise (`SPACING_XS: Int = 4`). A shared token whose value is not a number fails the
  build rather than being dropped, except a `fontFamily` token, which is left out (TYPE-004: on
  Android a face is a bundled font resource, not a name). `Spacing`'s and `ColdfrontTypography`'s
  defaults are these constants.
- **TOK-051** The committed `GeneratedTokens.kt` is exactly what the build generates from the
  committed sources; CI fails a pull request whose generated Kotlin is stale.

Top-level constants, rather than an `object`, because a `const val` is inlined where it is read:
an object holding only constants is never initialised, and its initialiser would be a line no
test reaches under the 100% coverage gate (BUILD-011).

## 5. chores' design-tokens 0.4.0 layer

Decision 1 in #1 absorbs `chores-web-design-tokens` here. Its token tree and its six runtime
palettes were copied from design-tokens 0.4.0, into `tokens/chores/design-tokens/` and
`tokens/chores/themes/`, and its build keeps
design-tokens' naming, so chores-web-frontend can switch packages by changing import paths alone
(that migration is later work in that repository). coldfront-ui now owns those tokens, so a value
may change here, but only as the divergence table of TOK-066 lists it: everything else stays
design-tokens 0.4.0's. The test fixture `test/fixtures/design-tokens-0.4.0/` is design-tokens' own
build output at its `v0.4.0` tag, and is never edited.

> **Invariant — parity is checked against the untouched fixture.** The parity tests apply
> TOK-066's table to design-tokens 0.4.0's own output and compare; a divergence is never made by
> editing the fixture, and never left out of the table.

> **Deprecated — chores' colours here are not the theme.** Since #72 every app, chores included,
> takes its colours from the shared theme and an accent ([Colour](color.md)): `./colors.css` on the
> web and `ColdfrontTheme(accent)` on Android. The colours in `./chores/tokens.css`,
> `./chores` (`tokens.js`) and `./chores/themes.json` are design-tokens 0.4.0's chores palettes,
> kept unchanged only so chores-web-frontend can first switch packages by changing import paths;
> its non-colour tokens are still its own. A later breaking release removes the colours from this
> layer once chores reads the theme; nothing new is built on them.

- **TOK-060** `dist/web/chores/tokens.css` declares exactly the custom properties of
  design-tokens 0.4.0's `tokens.css`, in the same order, each with the same value but for TOK-066's
  divergences, and is otherwise the same file apart from the generator's name in the banner.
- **TOK-061** `dist/web/chores/tokens.js` exports exactly what design-tokens 0.4.0's
  `tokens.js` exports, named and default, deep-equal but for TOK-066's divergences, and is
  otherwise the same file apart from the banner.
- **TOK-062** `dist/web/chores/themes.json` equals design-tokens 0.4.0's `themes.json` but for
  TOK-066's divergences: the six palettes `dark`, `light`, `charcoal`, `paper`, `pink`, `frog` in
  that order, keyed by the backend `/theme` API field names (role `background` is field `bg`).
- **TOK-063** Each palette source in `tokens/chores/themes/` defines exactly the nine
  runtime roles (`background`, `surface`, `surface2`, `primary`, `secondary`, `accent`,
  `success`, `warning`, `error`). A palette file beyond the six built-ins is emitted after them,
  in name order.
- **TOK-064** chores' component tokens alias foundation tokens; a raw value appears only on
  design-tokens' documented exception list (`chore-row.padding-inner-with-bar`,
  `pill-badge.padding-x`, `modal.padding`, `form-field.padding-y` and the elevation level
  indices).
- **TOK-065** design-tokens' decisions of record still hold: no border colour token, `points`
  the same in the light and dark sets, no `info` slot.
- **TOK-066** chores' web output differs from design-tokens 0.4.0 in exactly the values of this
  table, each changed at its source in `tokens/chores/`. Every listed value is 0.4.0's
  before and coldfront-ui's after; a value not listed is 0.4.0's.

  | Output | Token | design-tokens 0.4.0 | coldfront-ui | Source | Why |
  | --- | --- | --- | --- | --- | --- |
  | `tokens.js` | `color.light.error` | `#d32f2f` | `#cd2b2b` | `design-tokens/color/base.json` › `base.color.red-700` | 4.5:1 on chores' light background (decision 76 in #1), hue kept, lightness moved under 0.02 |
  | `themes.json` | `paper.error` | `#d32f2f` | `#cd2b2b` | `themes/paper.json` › `error` | the same: `paper` is chores' light set as a palette, and chores-web-frontend's default |

  `tokens.css` declares only the dark set, so it has no divergence. The other palettes keep their
  own `error`: `light` (`#cc0000`) and `charcoal` (`#999999`) already meet TOK-067, and `pink`'s
  and `frog`'s are gaps (below).
- **TOK-067** In chores' web output, `error` is at least 4.5:1 on `background` and on `surface`
  for chores' own colour sets: `tokens.js` `color.dark` and `color.light`, and `themes.json`'s
  `dark`, `light`, `charcoal` and `paper` palettes (where `background` is `bg`). Both are surfaces
  chores-web-frontend draws `error` text on.

**Gaps.** `pink` and `frog` draw `error` `#ef5350` at 3.49:1 and 2.80:1 on their `bg` (3.16:1 and
1.86:1 on `surface`). They are household palettes with a light, saturated background, and moving
their red to 4.5:1 would be far beyond the 0.02 lightness move decision 77 allowed: a colour change
for chores' owner, not a contrast adjustment. With the shared theme (#72) these palettes no longer
colour any component; the gap stays only in the deprecated layer.

**Two spacing scales.** chores keeps its own `space` scale (`xs` 4, `sm` 8, `md` 12, `lg` 16,
`xl` 24, plus `none`, `2xs` and `2xl`…`5xl`), which disagrees with the shared `spacing` scale at
`xl` (24, not 20) and has no `xxl`. Both stay as they are: the shared scale is what the Compose
library has shipped since #19, and chores' values are what chores-web-frontend renders today.
Neither is rewritten to match the other here; a reconciliation would be a `fix:` to one of them,
decided in #1 first.

**chores' Kotlin.** design-tokens also emitted `DesignTokens.kt`
(`com.derekwinters.chores.tokens`) for chores-web-android, which reads its spacing, radii, sizes,
elevation, motion, alpha and component tiers. Its colours become the shared theme's with an accent
([Colour](color.md)); everything else is `ChoresTokens` (§8).

## 6. The palettes and the accents

The palettes' roles are `tokens/theme/<palette>.json` (`dark.json`, `light.json`, `frog.json`,
`navy.json`, `paper.json`, `pink.json`); the accents are `tokens/accent/<name>.json`; the default
accent is the one alias in `tokens/theme/default-accent.json`. They are built on their own into
`dist/web/colors.{css,js}` and into `GeneratedThemeColors.kt`. Their contract (COLOR-010 …
COLOR-023), the values and `ColdfrontTheme` are on [Colour](color.md).

There are no per-app colour sets. To add a palette: add `tokens/theme/<palette>.json` with every
role but `accent` (its surfaces from the colours it starts from and every other role Dark's or
Light's, moved only as COLOR-017 allows), add its entry to `ColdfrontPalette` in name order after
`Light`, run `npm run build`, list it on the colour page, and record why in #1. To add an accent: add `tokens/accent/<name>.json` with a dark and
a light value (an app's colour, adjusted only as COLOR-014 allows), add its entry to
`ColdfrontAccent` in name order, run `npm run build`, list it on the colour page, and record why in
#1. The contrast tests run over every palette with every accent and every pairing, so a palette or
an accent that fails one cannot be added. To change the default, change the alias.

## 7. Package, release and CI

- **TOK-070** `package.json` names the package `@derekwinters/coldfront-ui`, is not private, is
  an ES module (`"type": "module"`), and its `version` equals `version.txt`.
- **TOK-071** release-please writes the release version into `package.json` (`$.version`) as an
  extra file, so the npm package and the Android library always carry the same version
  (decision 5 in #1).
- **TOK-072** `.github/workflows/tokens.yml` runs on every pull request and on `main`: `npm ci`,
  the Vitest suite with coverage, `npm run build`, and a check that the build left the committed
  generated Kotlin unchanged.
- **TOK-073** Line, statement, function and branch coverage of the token build code (`src/`) is
  100%; Vitest fails below it (decision 13 in #1).
- **TOK-074** The token build needs Node 22 or newer (Style Dictionary and Vitest require it).
  `package.json` declares that as `devEngines.runtime` (`node`, `>=22`, `onFail: error`), so npm
  refuses to install or run this repository's scripts on an older Node, and not as `engines`,
  which npm would check in every app that installs the package (PUB-013). The workflows that build
  the tokens, `tokens.yml` and `publish.yml`, set up Node 22.

## 8. chores' Kotlin constants

chores-web-android reads 56 constants of design-tokens' `DesignTokens.kt` that are not colours,
from eleven of its objects: `Space` (all nine steps), `Radius`, `Stroke`, `Elevation`, `Motion`,
`Size`, `Icon`, `Avatar`, `Alpha`, `Typography` (the brand title) and `Component` (the pill
badge, chore row, card, top bar and notification tokens). Its `ui/theme/Tokens.kt` turns them
into `Dp` and shapes and holds no values of its own. coldfront-ui generates the same objects from
chores' token tree, so the app drops design-tokens by changing its imports, and draws nothing
differently (decision 1 in #1: coldfront-ui supersedes design-tokens; #39).

> **Invariant — chores' constants are design-tokens', not a second vocabulary.** `ChoresTokens`
> carries chores' own values under design-tokens' names for chores-web-android's own screens. The
> library's components never read it: they read `ColdfrontTheme` and the shared control tokens,
> like every other app's. `ColdfrontTheme.spacing` stays the shared scale; chores' `space` scale
> is not offered through the theme.

> **Invariant — a value lives in one place, here too.** `ChoresTokens.kt` is generated from
> `tokens/chores/design-tokens/`, the tree chores' web output is built from, and never
> written by hand; a chores value changes in the tree and reaches both outputs.

- **TOK-080** The build writes
  `coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/chores/ChoresTokens.kt` from chores'
  design-tokens tree (`tokens/chores/design-tokens/`): package `com.derekwinters.coldfront.ui.chores`, a do-not-edit banner, and
  one `public object ChoresTokens` holding exactly the `public object`s `Space`, `Radius`,
  `Stroke`, `Elevation`, `Motion`, `Size`, `Icon`, `Avatar`, `Alpha`, `Typography` and
  `Component`, in that order. It holds no colour (chores' colours are the shared theme's) and no
  `FontWeight`, which chores-web-android does not read (the type roles carry their own weights).
- **TOK-081** Each of those objects declares exactly the constants of the object of the same name
  in design-tokens 0.4.0's `DesignTokens.kt` (`test/fixtures/design-tokens-0.4.0/DesignTokens.kt`,
  design-tokens' own Android output at its `v0.4.0` tag), in the same order, with the same name
  and the same literal, each a `public const val` typed `Int` for a whole-number literal and
  `Float` for an `f` literal, as design-tokens' inferred types were. A string value (`radius.circle`
  `50%`, a web-only elevation or a text transform) has no constant, as in design-tokens.
- **TOK-082** The committed `ChoresTokens.kt` is exactly what the build generates from the
  committed sources; CI fails a pull request whose generated Kotlin is stale (`tokens.yml`, as for
  TOK-051).
- **TOK-083** The 56 constants chores-web-android reads are public in the library under
  `ChoresTokens`, with design-tokens 0.4.0's names, values and types, so each of its call sites
  compiles and draws as before with `ChoresTokens` in place of `DesignTokens`. Removing or renaming
  one is a breaking change (decision 5 in #1).
- **TOK-084** No Kotlin source of the library other than `ChoresTokens.kt` refers to
  `ChoresTokens`.

---

## Traceability

| ID | Test |
| --- | --- |
| TOK-001 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::defaultStepsAreTheFourDpScale` |
| TOK-002 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::defaultStepsArePositiveMultiplesOfFourAndStrictlyIncrease` |
| TOK-003 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::scalesWithTheSameStepsAreEqual`, `::copyChangesOnlyTheNamedStep` |
| TOK-010 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/LocalSpacingTest.kt::withoutAProviderTheDefaultScaleIsRead` |
| TOK-011 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/LocalSpacingTest.kt::aProvidedScaleIsReadBelowItsProvider` |
| TOK-020 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingScreenshotTest.kt::spacingScale` (Roborazzi, `docs/screenshots/tokens/spacing-scale.png`) |
| TOK-030 | `test/sources.test.js` › *TOK-030* |
| TOK-031 | `test/sources.test.js` › *TOK-031*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::defaultStepsAreTheFourDpScale` |
| TOK-032 | `test/sources.test.js` › *TOK-032* |
| TOK-033 | `test/sources.test.js` › *TOK-033* |
| TOK-040 | `test/shared.test.js` › *TOK-040* |
| TOK-041 | `test/shared.test.js` › *TOK-041* |
| TOK-042 | `test/package.test.js` › *TOK-042* |
| TOK-050 | `test/shared.test.js` › *TOK-050* |
| TOK-051 | `test/shared.test.js` › *TOK-051*; `.github/workflows/tokens.yml` step *Require the generated Kotlin to be current* |
| TOK-060 | `test/chores.test.js` › *TOK-060* |
| TOK-061 | `test/chores.test.js` › *TOK-061* |
| TOK-062 | `test/chores.test.js` › *TOK-062* |
| TOK-063 | `test/chores.test.js` › *TOK-063* |
| TOK-064 | `test/chores.test.js` › *TOK-064* |
| TOK-065 | `test/chores.test.js` › *TOK-065* |
| TOK-066 | `test/chores.test.js` › *TOK-066* |
| TOK-067 | `test/chores.test.js` › *TOK-067* |
| TOK-070 | `test/package.test.js` › *TOK-070* |
| TOK-071 | `test/package.test.js` › *TOK-071* |
| TOK-072 | `test/package.test.js` › *TOK-072* |
| TOK-073 | `vitest.config.js` (`coverage.thresholds`), run by `.github/workflows/tokens.yml` |
| TOK-074 | `test/package.test.js` › *TOK-074* |
| TOK-080 | `test/chores-kotlin.test.js` › *TOK-080* |
| TOK-081 | `test/chores-kotlin.test.js` › *TOK-081* |
| TOK-082 | `test/chores-kotlin.test.js` › *TOK-082*; `.github/workflows/tokens.yml` step *Require the generated Kotlin to be current* |
| TOK-083 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/chores/ChoresTokensTest.kt::theConstantsChoresWebAndroidReadsKeepDesignTokensValues`, `::everyObjectIsDesignTokensObject` |
| TOK-084 | `test/chores-kotlin.test.js` › *TOK-084* |
