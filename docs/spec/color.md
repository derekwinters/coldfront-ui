# Colour (`COLOR`)

The colour roles every app shares, the brand presets that give them each app's values, and
`ColdfrontTheme`, the root composable that provides them. Decision 7 in #1: every app gets the
same semantic roles and an app picks a brand preset (`interval`, `water`, `stretch`, `chores`,
`vocabulary`) or passes its own colours. Decision 8: dark is the default and light is
first-class, so every preset ships both.

The values live in the token source (`tokens/brand/<brand>/dark.json` and `light.json`, see
[Tokens](tokens.md)); the build generates them into the web package and into the Kotlin the
presets are made of. This page is the contract for both.

---

## Invariants

> **Invariant — a component reads colour from the theme, never a literal.** A component reads
> `ColdfrontTheme.colors.<role>`; it does not name a hex value or a preset. An app that passes its
> own `ColdfrontColors`, or a chores runtime palette, therefore reaches every component.

> **Invariant — a brand value is written once, in its token file.** A preset is generated from
> `tokens/brand/<brand>/<mode>.json`; its values are never repeated by hand in Kotlin, CSS or
> JavaScript. The chores sets alias chores' own semantic tokens rather than copying their hex
> values, so a chores colour has one source, and an adjustment to one is made in chores' tree,
> where its web output sees it too.

> **Invariant — every role, every brand, every mode.** A brand set that leaves a role out, or names
> a role the vocabulary does not have, fails the build; it is never filled in with a default. The
> Kotlin type has no default values either, so a missing role is also a compile error.

> **Invariant — Material 3 stays an implementation detail** (decision 9 in #1). `ColdfrontTheme`
> maps the roles onto a Material `ColorScheme` internally; no public signature names a Material
> type, so an app builds from these roles, not from `MaterialTheme.colorScheme`.

> **Invariant — an app's own colour is kept, a derived one is listed.** Where a source app ships a
> value for a role, the preset uses it unchanged, unless it fails a contrast rule of §5. Every
> value an app does not ship (light sets of the dark-only apps, roles an app lacks) is derived, and
> appears in the tables below marked *derived*.

> **Invariant — an adjustment keeps the hue.** An app value that fails §5 keeps its hue and moves
> its lightness the least that meets the rule; it is never swapped for another colour, and the
> rule is never met by changing which role is drawn on it. The tables mark it *adjusted* with the
> app's own value beside it.

## 1. The roles

- **COLOR-001** `ColdfrontColors` is a value (a data class) of exactly fourteen `Color` roles, in
  this order: `bg`, `fg`, `dim`, `line`, `chip`, `accent`, `onAccent`, `recovery`, `neutral`,
  `destructive`, `ideal`, `success`, `warning`, `points`. No role has a default value.
- **COLOR-002** The roles are the shared vocabulary of TOK-032: the thirteen roles of decision 7
  plus `on-accent`, the ink drawn on an `accent` fill (primary-button text). Kotlin names a token
  role in lower camel case (`on-accent` is `onAccent`).

`on-accent` is a role rather than a rule (such as "whichever of `fg` and `bg` contrasts more with
`accent`") because the apps disagree: Simple Water draws `fg` on its blue, Interval Trainer draws
`bg` on its green, and chores draws white (`on-primary`) on its blue, where neither its `fg` nor
its `bg` reaches 4.5:1.

| Role | Meaning |
| --- | --- |
| `bg` | The screen background. |
| `fg` | Primary text and icons on `bg`. |
| `dim` | Secondary text and icons: captions, hints, inactive labels. |
| `line` | Dividers, outlines and track strokes. |
| `chip` | Raised fills on `bg`: chips, fields, cards and steppers. |
| `accent` | The brand colour: primary actions, selection and the active state. |
| `onAccent` | Text and icons drawn on an `accent` fill. |
| `recovery` | A second emphasis beside `accent`, such as a rest or recovery phase. |
| `neutral` | A neutral state that is neither `accent` nor `recovery`. |
| `destructive` | Destructive actions and errors. |
| `ideal` | A target or ideal marker, such as the outer ring of a progress ring. |
| `success` | A successful outcome. |
| `warning` | A caution that needs attention but is not an error. |
| `points` | Rewards and points. |

## 2. The brand sets

- **COLOR-010** Every brand folder under `tokens/brand/` holds `dark.json` and `light.json`, each
  defining `color.<role>` for exactly the roles of TOK-032, and each value, once aliases are
  resolved, is an opaque `#RRGGBB` colour. The brands are `chores`, `interval`, `stretch`,
  `vocabulary` and `water`.
- **COLOR-011** The build fails, naming the brand, the mode and the role, when a set leaves a role
  out, names a role the vocabulary does not have, or gives a value that is not `#RRGGBB`.
- **COLOR-012** Each brand's set carries its source app's values, as the tables in §7 list them:
  Interval Trainer's and Simple Water's `DesignSystemColors.Default` (their dark sets), Simple
  Stretch's fixed `lightColorScheme`/`darkColorScheme` (with the Material 3 baseline roles it
  leaves unset), and chores' semantic tokens.
- **COLOR-013** The chores sets alias chores' semantic tokens
  (`tokens/brand/chores/design-tokens/color/semantic-{dark,light}.json`), never a raw value, by
  this mapping: `bg` ← `background`, `fg` ← `text`, `dim` ← `text-muted`, `line` ← `surface2`,
  `chip` ← `surface`, `accent` ← `primary`, `on-accent` ← `on-primary`, `recovery` ← `accent`,
  `neutral` ← `secondary`, `destructive` ← `error`, `ideal` ← `text-muted`, `success`,
  `warning` and `points` ← themselves. There is no exception: an adjusted chores value
  (COLOR-014) is changed in chores' tree, as a divergence from design-tokens 0.4.0 that TOK-066
  lists, and the set aliases it like any other.
- **COLOR-014** An app value that fails a rule of §5 is adjusted: its HSL hue is kept (within
  1°) and its lightness moved by less than 0.02, the least that meets the rule. The adjusted
  values are Interval Trainer's and Simple Water's dark `destructive`, `#E53935` → `#E53D39`, and
  chores' light `destructive`, `#d32f2f` → `#CD2B2B` (COLOR-043). chores' is made in its tree
  (`base.color.red-700`, which its light `error` aliases, and the `paper` palette's `error`;
  TOK-066), so chores' web output and its `paper` palette carry it too.

## 3. The outputs

- **COLOR-020** `dist/web/<brand>/colors.css` declares one custom property per role,
  `--color-<role>`, with the dark set on `:root` (the default, decision 8) and the light set
  under `[data-theme="light"]`.
- **COLOR-021** `dist/web/<brand>/colors.js` is an ES module exporting `dark` and `light`, each an
  object of the roles by their token names (`"on-accent"`) and resolved values, and both as the
  default export.
- **COLOR-022** The package exports `./<brand>/colors` and `./<brand>/colors.css` for every brand.
- **COLOR-023** The build writes
  `coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedBrandColors.kt`: a
  do-not-edit banner and, per brand and mode in name order, one `internal val <Brand><Mode>:
  ColdfrontColors` (`WaterDark`) built with every role as a named argument, `Color(0xFFRRGGBB)`.
  It is committed, and CI fails a pull request whose copy is stale (as TOK-051).

## 4. The presets

- **COLOR-030** `ColdfrontBrand` has exactly the entries `Interval`, `Water`, `Stretch`,
  `Chores` and `Vocabulary`. Each carries `dark` and `light`, the generated sets of its brand,
  and `colors(darkTheme)` returns `dark` when `darkTheme` is true and `light` otherwise.
- **COLOR-031** In every preset the dark set's `bg` is darker (lower relative luminance) than its
  `fg`, and the light set's `bg` is lighter than its `fg`.

## 5. Contrast

WCAG 2 contrast ratios, `(L1 + 0.05) / (L2 + 0.05)` of the relative luminances, for every preset
in both modes. Held both on the token sets (Vitest) and on the Kotlin presets.

- **COLOR-040** Body text: `fg` on `bg` is at least 4.5:1.
- **COLOR-041** Primary-button text: `onAccent` on `accent` is at least 4.5:1.
- **COLOR-042** Secondary text: `dim` on `bg` is at least 3:1.
- **COLOR-043** Destructive-button text: whichever of `fg` and `bg` contrasts more with
  `destructive` (the ink `DestructiveButton` draws, COMP-006, and `onError`, COLOR-060) is at
  least 4.5:1 on it.

Every source app's own values meet COLOR-040 … COLOR-042. COLOR-043 was missed by
`destructive` alone: `#E53935` reached 4.43:1 on Interval Trainer's and Simple Water's dark `bg`
(and on Vocabulary's, which copies it), and chores' light `#d32f2f` 4.26:1 on its `bg`, with
neither `fg` nor white doing better. Those three values are adjusted (COLOR-014): `#E53D39` reaches
4.51:1 on `#121212` and `#CD2B2B` 4.52:1 on `#f0ede6`.

## 6. `ColdfrontTheme`

- **COLOR-050** `ColdfrontTheme(brand, darkTheme, spacing, typography) { … }` provides
  `brand.colors(darkTheme)` and `spacing` to its content, read as `ColdfrontTheme.colors` and
  `ColdfrontTheme.spacing` (`ColdfrontTheme.spacing` is `LocalSpacing.current`, TOK-010). `spacing`
  defaults to `Spacing.Default`. `typography` is [Typography](typography.md)'s TYPE-030.
- **COLOR-051** `darkTheme` defaults to the system's dark-mode setting (`isSystemInDarkTheme()`).
- **COLOR-052** `ColdfrontTheme(colors, spacing, typography) { … }` provides the given `ColdfrontColors`
  unchanged: an app's own colours, or a runtime palette (§8).
- **COLOR-053** Reading `ColdfrontTheme.colors` outside any `ColdfrontTheme` fails with an error
  that says so, rather than quietly rendering some brand's colours.
- **COLOR-054** A `ColdfrontTheme` nested inside another provides its own colours to its content.
- **COLOR-060** Inside `ColdfrontTheme`, `MaterialTheme.colorScheme` is the roles mapped onto
  Material 3, from Material's dark baseline when `bg` is dark (relative luminance below 0.5) and
  its light baseline otherwise: `primary` ← `accent`, `onPrimary` ← `onAccent`, `background` and
  `surface` ← `bg`, `onBackground` and `onSurface` ← `fg`, `surfaceVariant` ← `chip`,
  `onSurfaceVariant` ← `dim`, `outline` ← `line`, `error` ← `destructive`, and `onError` ←
  whichever of `fg` and `bg` contrasts more with `destructive`. This mirrors Simple Water's and
  Interval Trainer's `ColorSchemeMapping.kt` (their `DS-051`), with a light variant.

## 7. Brand values

Dark is listed first. *Derived* marks a value the source app does not ship (COLOR-012).

**Derived values, shared by the dark-only apps.** Interval Trainer and Simple Water ship only a
dark palette, and Interval Trainer, Simple Water and Simple Stretch have no `success`, `warning`
or `points`. Their derived values follow one rule: keep the hue and the structure, and take the
lightness that holds the contrast rules of §5 on the light `bg` (at least 3:1 for a colour that is
drawn as a shape, 4.5:1 for a fill that carries `onAccent` or text). A colour drawn as a shape also
reaches 3:1 on `chip`, where the progress ring draws its arc (COMP-155): `recovery`, first derived
as `#A88400` for 3:1 on `bg` alone (2.98:1 on `chip`), is `#A78300`, 3.02:1 on `chip` and 3.42:1
on `bg`. The light neutrals are a mirror of the dark ones: `bg` `#FAFAFA`, `fg` `#121212`, `dim`
`#5F6368`, `line` `#D6D6D6`, `chip` `#ECECEC`. `success`, `warning` and `points` are `#4CAF50`, `#FFA726` and chores' gold
`#C9A84C` in dark, and `#2E7D32`, `#B26A00` and `#8B6914` in light.

### interval — Interval Trainer

Source: `designsystem/.../DesignSystemColors.kt` `Default` (accent is its `work` green;
`onAccent` is `bg`, as its `ColorSchemeMapping` draws `onPrimary`).

| Role | Dark | Light |
| --- | --- | --- |
| `bg` | `#121212` | `#FAFAFA` *derived* |
| `fg` | `#F5F5F5` | `#121212` *derived* |
| `dim` | `#9AA0A6` | `#5F6368` *derived* |
| `line` | `#3C3C3C` | `#D6D6D6` *derived* |
| `chip` | `#262626` | `#ECECEC` *derived* |
| `accent` | `#2ECC71` | `#1B7F44` *derived* |
| `onAccent` | `#121212` | `#FAFAFA` *derived* |
| `recovery` | `#F5C518` | `#A78300` *derived* |
| `neutral` | `#8A93A3` | `#6B7482` *derived* |
| `destructive` | `#E53D39` *adjusted* (app: `#E53935`) | `#C62828` *derived* |
| `ideal` | `#818589` *derived* (Simple Water's brand grey) | `#6E7276` *derived* |
| `success` | `#4CAF50` *derived* | `#2E7D32` *derived* |
| `warning` | `#FFA726` *derived* | `#B26A00` *derived* |
| `points` | `#C9A84C` *derived* | `#8B6914` *derived* |

### water — Simple Water

Source: `designsystem/.../DesignSystemColors.kt` `Default` (`onAccent` is `fg`, its
`primaryButtonInk`).

| Role | Dark | Light |
| --- | --- | --- |
| `bg` | `#121212` | `#FAFAFA` *derived* |
| `fg` | `#F5F5F5` | `#121212` *derived* |
| `dim` | `#9AA0A6` | `#5F6368` *derived* |
| `line` | `#3C3C3C` | `#D6D6D6` *derived* |
| `chip` | `#262626` | `#ECECEC` *derived* |
| `accent` | `#1361A7` | `#1361A7` *derived* (unchanged: it holds 6.1:1 on light) |
| `onAccent` | `#F5F5F5` | `#FAFAFA` *derived* |
| `recovery` | `#F5C518` | `#A78300` *derived* |
| `neutral` | `#8A93A3` | `#6B7482` *derived* |
| `destructive` | `#E53D39` *adjusted* (app: `#E53935`) | `#C62828` *derived* |
| `ideal` | `#818589` | `#6E7276` *derived* |
| `success` | `#4CAF50` *derived* | `#2E7D32` *derived* |
| `warning` | `#FFA726` *derived* | `#B26A00` *derived* |
| `points` | `#C9A84C` *derived* | `#8B6914` *derived* |

### stretch — Simple Stretch

Source: `ui/theme/Theme.kt`, its fixed `LightColors`/`DarkColors` (what it shows without dynamic
colour). It sets only `primary`, `secondary` and `tertiary`; every other role is the Material 3
baseline value those schemes leave in place (Compose Material 3 1.3, BOM 2024.12.01), which is
what the app renders. `accent` ← `primary`, `onAccent` ← `onPrimary`, `recovery` ← `tertiary`,
`neutral` ← `secondary`, `bg` ← `background`, `fg` ← `onBackground`, `dim` ←
`onSurfaceVariant`, `line` ← `outlineVariant`, `chip` ← `surfaceContainerHigh`, `destructive` ←
`error`, `ideal` ← `outline`.

| Role | Dark | Light |
| --- | --- | --- |
| `bg` | `#141218` | `#FEF7FF` |
| `fg` | `#E6E0E9` | `#1D1B20` |
| `dim` | `#CAC4D0` | `#49454F` |
| `line` | `#49454F` | `#CAC4D0` |
| `chip` | `#2B2930` | `#ECE6F0` |
| `accent` | `#7FD8C1` | `#2E7D6B` |
| `onAccent` | `#381E72` | `#FFFFFF` |
| `recovery` | `#F0BD8B` | `#8A5A2B` |
| `neutral` | `#B1CCC4` | `#4A635D` |
| `destructive` | `#F2B8B5` | `#B3261E` |
| `ideal` | `#938F99` | `#79747E` |
| `success` | `#4CAF50` *derived* | `#2E7D32` *derived* |
| `warning` | `#FFA726` *derived* | `#B26A00` *derived* |
| `points` | `#C9A84C` *derived* | `#8B6914` *derived* |

Stretch's dark `onAccent`, `#381E72`, is Material's baseline `onPrimary` (a deep purple) left in
place by the app; it is kept because the app ships it and it holds 7.8:1 on `#7FD8C1`.

### chores — chores

Source: chores' semantic tokens (design-tokens 0.4.0, but for the adjusted light `error`,
TOK-066), aliased by the mapping of COLOR-013.

| Role | Dark | Light |
| --- | --- | --- |
| `bg` | `#080c14` (`background`) | `#f0ede6` (`background`) |
| `fg` | `#dce8f5` (`text`) | `#1a1a1a` (`text`) |
| `dim` | `#7899b8` (`text-muted`) | `#555555` (`text-muted`) |
| `line` | `#1e2d40` (`surface2`) | `#f5f0e9` (`surface2`) |
| `chip` | `#16202e` (`surface`) | `#faf8f3` (`surface`) |
| `accent` | `#3574B3` (`primary`) | `#8b6914` (`primary`) |
| `onAccent` | `#ffffff` (`on-primary`) | `#ffffff` (`on-primary`) |
| `recovery` | `#73B1DD` (`accent`) | `#b8860b` (`accent`) |
| `neutral` | `#4a5568` (`secondary`) | `#7a7a6a` (`secondary`) |
| `destructive` | `#e05c6a` (`error`) | `#cd2b2b` (`error`) *adjusted* (design-tokens 0.4.0: `#d32f2f`) |
| `ideal` | `#7899b8` (`text-muted`) *derived* | `#555555` (`text-muted`) *derived* |
| `success` | `#3db87a` | `#558b2f` |
| `warning` | `#e8a930` | `#e0860b` |
| `points` | `#c9a84c` | `#c9a84c` |

chores has no `ideal`; its muted text colour stands in. chores has no border colour (TOK-065), so
`line` takes `surface2`, its second surface tier, which keeps both of the runtime palette's
surface slots (§8) reaching a role; in the light set it is a subtle line, as chores renders it.

### vocabulary — placeholder

Decision 10 in #1: Vocabulary has no brand of its own yet, so this preset is a **placeholder**,
to be replaced when it does. It is the shared neutral structure of the dark-only apps with a
violet `accent` and a coral `recovery`, distinct from every other preset.

| Role | Dark | Light |
| --- | --- | --- |
| `bg` | `#121212` | `#FAFAFA` |
| `fg` | `#F5F5F5` | `#121212` |
| `dim` | `#9AA0A6` | `#5F6368` |
| `line` | `#3C3C3C` | `#D6D6D6` |
| `chip` | `#262626` | `#ECECEC` |
| `accent` | `#9B8AFB` | `#5B3FD0` |
| `onAccent` | `#121212` | `#FAFAFA` |
| `recovery` | `#FF8A65` | `#C2502E` |
| `neutral` | `#8A93A3` | `#6B7482` |
| `destructive` | `#E53D39` | `#C62828` |
| `ideal` | `#818589` | `#6E7276` |
| `success` | `#4CAF50` | `#2E7D32` |
| `warning` | `#FFA726` | `#B26A00` |
| `points` | `#C9A84C` | `#8B6914` |

## 8. chores' runtime palette

chores lets a household pick its palette at run time: the backend's `/theme` API returns nine
colours (`bg`, `surface`, `surface2`, `primary`, `secondary`, `accent`, `success`, `warning`,
`error`; TOK-062). chores-web-android passes them to `ColdfrontTheme(colors = …)` through one
function.

- **COLOR-070** `ColdfrontColors.fromChoresPalette(background, surface, surface2, primary,
  secondary, accent, success, warning, error)` returns the chores preset with those nine slots
  mapped onto the roles exactly as COLOR-013 maps the tokens (`bg`, `chip`, `line`, `accent`,
  `neutral`, `recovery`, `success`, `warning`, `destructive`). The palette carries no text
  colours, so `fg`, `dim`, `onAccent`, `ideal` and `points` come from the chores light set when
  `background`'s relative luminance is above 0.5 and from the dark set otherwise: the rule
  chores-web-frontend and chores-web-android already use.

A palette's colours are taken as given. The `paper` palette, chores' own light colours, carries
the adjusted `error` `#cd2b2b` (TOK-066), so it is exactly the light preset, as `dark` is the dark
preset. A household's palette is the server's data, which this library does not adjust.

## 9. Swatch sheets

- **COLOR-080** A swatch sheet per brand and mode — the sheet's background is `bg`; a row per
  role with a swatch, its name in `fg` and its value in `dim`; and a primary-button sample,
  `onAccent` text on an `accent` fill — rendered inside `ColdfrontTheme(brand, darkTheme)` and
  reading `ColdfrontTheme.colors`, is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| interval | ![interval, dark](../screenshots/color/interval-dark.png) | ![interval, light](../screenshots/color/interval-light.png) |
| water | ![water, dark](../screenshots/color/water-dark.png) | ![water, light](../screenshots/color/water-light.png) |
| stretch | ![stretch, dark](../screenshots/color/stretch-dark.png) | ![stretch, light](../screenshots/color/stretch-light.png) |
| chores | ![chores, dark](../screenshots/color/chores-dark.png) | ![chores, light](../screenshots/color/chores-light.png) |
| vocabulary | ![vocabulary, dark](../screenshots/color/vocabulary-dark.png) | ![vocabulary, light](../screenshots/color/vocabulary-light.png) |

---

## Traceability

| ID | Test |
| --- | --- |
| COLOR-001 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontColorsTest.kt::holdsTheFourteenRolesInOrder`, `::isAValue` |
| COLOR-002 | `test/sources.test.js` › *TOK-032*; `test/brands.test.js` › *COLOR-023* |
| COLOR-010 | `test/brands.test.js` › *COLOR-010* |
| COLOR-011 | `test/brands.test.js` › *COLOR-011* |
| COLOR-012 | `test/brands.test.js` › *COLOR-012*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontBrandTest.kt::presetsCarryTheirAppsValues` |
| COLOR-013 | `test/brands.test.js` › *COLOR-013* |
| COLOR-014 | `test/brands.test.js` › *COLOR-014*; `test/chores.test.js` › *TOK-066*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ChoresPaletteTest.kt::choresPaperPaletteIsTheLightPreset` |
| COLOR-020 | `test/brands.test.js` › *COLOR-020* |
| COLOR-021 | `test/brands.test.js` › *COLOR-021* |
| COLOR-022 | `test/package.test.js` › *TOK-042* |
| COLOR-023 | `test/brands.test.js` › *COLOR-023*; `.github/workflows/tokens.yml` step *Require the generated Kotlin to be current* |
| COLOR-030 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontBrandTest.kt::hasTheFiveBrands`, `::colorsPicksTheMode` |
| COLOR-031 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontBrandTest.kt::darkSetsAreDarkAndLightSetsAreLight` |
| COLOR-040 | `test/brands.test.js` › *COLOR-040*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ContrastTest.kt::bodyTextReachesFourAndAHalf` |
| COLOR-041 | `test/brands.test.js` › *COLOR-041*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ContrastTest.kt::primaryButtonTextReachesFourAndAHalf` |
| COLOR-042 | `test/brands.test.js` › *COLOR-042*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ContrastTest.kt::secondaryTextReachesThree` |
| COLOR-043 | `test/brands.test.js` › *COLOR-043*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ContrastTest.kt::destructiveButtonTextReachesFourAndAHalf`, `FeedbackContrastTest.kt::theDestructiveAffirmativeReachesFourAndAHalf` |
| COLOR-050 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::providesTheBrandsColorsAndSpacing`, `::spacingDefaultsToTheDefaultScale` |
| COLOR-051 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::followsTheSystemLightSetting`, `::followsTheSystemDarkSetting` |
| COLOR-052 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::providesAppColorsUnchanged` |
| COLOR-053 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::colorsOutsideTheThemeFail` |
| COLOR-054 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::aNestedThemeWins` |
| COLOR-060 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColorSchemeMappingTest.kt` (every test); `ColdfrontThemeTest.kt::providesTheMappedMaterialScheme` |
| COLOR-070 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ChoresPaletteTest.kt` (every test) |
| COLOR-080 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SwatchScreenshotTest.kt` (one test per brand and mode; Roborazzi, `docs/screenshots/color/<brand>-<mode>.png`) |
