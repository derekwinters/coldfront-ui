# Colour (`COLOR`)

The colour roles every app shares, the one theme that gives them their values in every app, the
curated accents an app may choose from, and `ColdfrontTheme`, the root composable that provides
them. Every app looks the same: the same `bg`, `fg`, `dim`, `line`, `chip`, `destructive`,
`success`, `warning` and every other role, in dark and in light (#72, replacing the per-app brand
presets of decision 7 in #1). The one thing an app may choose is its **accent**, from a short,
contrast-checked set; with no choice it gets the default accent and looks exactly like every
other app. Dark is the default and light is first-class (decision 8), so the theme and every
accent ship both.

The values live in the token source (`tokens/theme/` and `tokens/accent/`, see
[Tokens](tokens.md)); the build generates them into the web package and into the Kotlin the theme
is made of. This page is the contract for both.

---

## Invariants

> **Invariant — one theme, the same in every app.** Every role but `accent` has one value per
> mode, written once in `tokens/theme/<mode>.json`, and every app gets exactly those values. There
> is no per-app palette, and no role but `accent` varies.

> **Invariant — an app chooses an accent, nothing else.** The public API takes an accent from the
> curated set and a mode; no public entry takes an app's own `ColdfrontColors`, a `Color` for a
> role, or a runtime palette. A colour outside the curated set never reaches the theme.

> **Invariant — an accent that fails a pairing cannot be added.** The contrast tests (§5, and the
> component pairings of [Components](components.md)) run over every accent in both modes, with no
> list of known gaps. An accent is added only by passing all of them.

> **Invariant — a component reads colour from the theme, never a literal.** A component reads
> `ColdfrontTheme.colors.<role>`; it does not name a hex value or an accent.

> **Invariant — a value is written once, in its token file.** The theme and the accents are
> generated from `tokens/theme/` and `tokens/accent/`; their values are never repeated by hand in
> Kotlin, CSS or JavaScript. The default accent is one alias, so changing it is a one-line change.

> **Invariant — Material 3 stays an implementation detail** (decision 9 in #1). `ColdfrontTheme`
> maps the roles onto a Material `ColorScheme` internally; no public signature names a Material
> type, so an app builds from these roles, not from `MaterialTheme.colorScheme`.

> **Invariant — an accent keeps its app's hue.** An accent starts from a colour an app ships. Where
> that colour fails §5 in a mode, its HSL hue and saturation are kept and only its lightness moves,
> the least that passes; it is never swapped for another colour, and a pairing is never met by
> changing which role is drawn on it. The tables mark it *adjusted* with the app's value beside it.

## 1. The roles

- **COLOR-001** `ColdfrontColors` is a value (a data class) of exactly fourteen `Color` roles, in
  this order: `bg`, `fg`, `dim`, `line`, `chip`, `accent`, `onAccent`, `recovery`, `neutral`,
  `destructive`, `ideal`, `success`, `warning`, `points`. No role has a default value.
- **COLOR-002** The roles are the shared vocabulary of TOK-032: the thirteen roles of decision 7
  plus `on-accent`, the ink drawn on an `accent` fill (primary-button text). Kotlin names a token
  role in lower camel case (`on-accent` is `onAccent`).

| Role | Meaning |
| --- | --- |
| `bg` | The screen background. |
| `fg` | Primary text and icons on `bg`. |
| `dim` | Secondary text and icons: captions, hints, inactive labels. |
| `line` | Dividers, outlines and track strokes. |
| `chip` | Raised fills on `bg`: chips, fields, cards and steppers. |
| `accent` | The chosen accent: primary actions, selection and the active state. |
| `onAccent` | Text and icons drawn on an `accent` fill. |
| `recovery` | A second emphasis beside `accent`, such as a rest or recovery phase. |
| `neutral` | A neutral state that is neither `accent` nor `recovery`. |
| `destructive` | Destructive actions and errors. |
| `ideal` | A target or ideal marker, such as the outer ring of a progress ring. |
| `success` | A successful outcome. |
| `warning` | A caution that needs attention but is not an error. |
| `points` | Rewards and points. |

`onAccent` is part of the theme, not of an accent: it is the theme's `bg` in each mode (`#121212`
in dark, `#FAFAFA` in light), and every accent is chosen to carry it. Dark accents are light
tones and light accents dark ones, so a primary button reads the same way whatever the accent.

`recovery` stays in the theme too. Its one use is the progress ring's `Recovery` arc
(Interval Trainer's rest phase, COMP-155): a phase colour with a meaning of its own, like
`success` and `warning`, not a second brand colour, so it does not follow the accent.

## 2. The theme and the accents

- **COLOR-010** `tokens/theme/dark.json` and `light.json` each define `color.<role>` for exactly
  the roles of TOK-032 but `accent`, each a literal `#RRGGBB` in upper case.
  `tokens/accent/<name>.json` defines `accent.<name>.dark` and `accent.<name>.light`, each a literal
  `#RRGGBB` in upper case, one file per accent, named in lower case.
  `tokens/theme/default-accent.json` names the default accent with one alias,
  `"default-accent": { "$value": "{accent.<name>}" }`.
- **COLOR-011** The build fails, naming the file, the mode and the role, when a theme set leaves a
  role out, names a role the vocabulary does not have, defines `accent` (which comes from
  `tokens/accent/`), or gives a value that is not `#RRGGBB`; when a mode's theme file is missing;
  when an accent file's group is not named after the file, leaves a mode out or gives a value that
  is not `#RRGGBB`; and when the default alias names no accent.
- **COLOR-012** The theme is the neutral set Interval Trainer, Simple Water and Vocabulary already
  shared: their `DesignSystemColors.Default` in dark, and the light mirror this library derived for
  them (§7). `onAccent` is the theme's `bg` in each mode.
- **COLOR-013** The accents are `blue`, `gold`, `green`, `pink`, `teal` and `violet`, with the
  values of §7. They are named by hue, not by app: an app picks the one it wants.
- **COLOR-014** Each accent starts from a colour an app ships (§7). In a mode where that colour
  passes §5 it is used as it is; where it fails, its HSL hue (within 1°) and saturation are kept and
  its lightness is moved the least that passes, in steps no coarser than 0.005.

## 3. The outputs

- **COLOR-020** `dist/web/colors.css` declares one custom property per role, `--color-<role>`:
  the dark theme with the default accent on `:root` (the default, decision 8), the light theme with
  the default accent under `[data-theme="light"]`, then, per accent in name order,
  `[data-accent="<name>"]` setting only `--color-accent` to its dark value and
  `[data-theme="light"][data-accent="<name>"]` setting it to its light value. An app puts
  `data-accent` on the same element as `data-theme` (the root); the accent rules come last, and the
  light one is more specific, so the pair always wins over the theme's default.
- **COLOR-021** `dist/web/colors.js` is an ES module exporting `dark` and `light`, each the complete
  set with the default accent, by token names (`"on-accent"`) in vocabulary order; `accents`, each
  accent's `{ dark, light }` by name in name order; and `defaultAccent`, the default's name; and all
  four as the default export.
- **COLOR-022** The package exports `./colors` and `./colors.css`.
- **COLOR-023** The build writes
  `coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedThemeColors.kt`: a
  do-not-edit banner; `internal val ThemeDark` and `ThemeLight`, each a `ColdfrontColors` with every
  role as a named argument, `Color(0xFFRRGGBB)`, and the default accent as `accent`; one
  `internal val Accent<Name><Mode>: Color` per accent and mode in name order (`AccentBlueDark`);
  and `internal const val DEFAULT_ACCENT: String`, the default's entry name (`"Blue"`). It is
  committed, and CI fails a pull request whose copy is stale (as TOK-051).

## 4. `ColdfrontAccent`

- **COLOR-030** `ColdfrontAccent` has exactly the entries `Blue`, `Gold`, `Green`, `Pink`, `Teal`
  and `Violet`, one per file under `tokens/accent/`, in name order. Each carries `dark` and
  `light`, the generated colours of its accent, and `color(darkTheme)` returns `dark` when
  `darkTheme` is true and `light` otherwise.
- **COLOR-031** `ColdfrontAccent.Default` is the accent `tokens/theme/default-accent.json` names:
  `Blue`.
- **COLOR-032** The colours for an accent and a mode are the theme set of that mode with `accent`
  replaced by the accent's colour for the mode; every other role is the same for every accent.
  `ColdfrontAccent.theme(darkTheme)` returns them as a plain `ColdfrontColors` value, for code that
  draws outside composition (an app widget); it is the only public way to obtain one.
- **COLOR-033** The dark theme's `bg` is darker (lower relative luminance) than its `fg`, and the
  light theme's `bg` is lighter than its `fg`.

**The default is the icons' blue.** Every app's launcher icon is drawn in `#1361A7` (Interval
Trainer, Simple Water, Simple Stretch, chores-web-android and roadtrip, in their
`ic_launcher_foreground` resources), and Interval Trainer's night icon in `#5B9FE0`. The default
accent is that blue: `#1361A7` in light, where it passes every pairing as it is, and `#5B9FE0`, the
icon's own night colour, in dark, where `#1361A7` reaches only 2.4:1 on `chip`. An app that
chooses nothing is drawn in the colour of its icon (the owner's choice, #72).

## 5. Contrast

WCAG 2 contrast ratios, `(L1 + 0.05) / (L2 + 0.05)` of the relative luminances, for the theme with
every accent in both modes. Held both on the token sources (Vitest) and on the Kotlin values.

- **COLOR-040** Body text: `fg` on `bg` is at least 4.5:1.
- **COLOR-041** Primary-button text: `onAccent` on `accent` is at least 4.5:1.
- **COLOR-042** Secondary text: `dim` on `bg` is at least 3:1.
- **COLOR-043** Destructive-button text: whichever of `fg` and `bg` contrasts more with
  `destructive` (the ink `DestructiveButton` draws, COMP-006, and `onError`, COLOR-060) is at
  least 4.5:1 on it.
- **COLOR-044** `accent` drawn as a shape — a selected navigation indicator, a checked toggle,
  checkbox or radio, a selected chip, a progress bar, spinner or ring arc — is at least 3:1 on `bg`
  and on `chip`, the two surfaces it is drawn on (a screen, and a card, dialog or bar).

Every other pairing a component draws is held over every accent and mode as well (COMP-008,
COMP-135, COMP-137, COMP-140, COMP-155, COMP-178, COMP-186, COMP-196, COMP-211, COMP-230,
COMP-247), with no known gaps: the per-app presets' gaps (Simple Water's dark blue below 3:1 on
`chip`, chores' dark `neutral` arc) went with the presets.

## 6. `ColdfrontTheme`

- **COLOR-050** `ColdfrontTheme(accent, darkTheme, spacing, typography) { … }` provides the colours
  of COLOR-032 for `accent` and `darkTheme`, and `spacing`, to its content, read as
  `ColdfrontTheme.colors` and `ColdfrontTheme.spacing` (`ColdfrontTheme.spacing` is
  `LocalSpacing.current`, TOK-010). `accent` defaults to `ColdfrontAccent.Default` and `spacing` to
  `Spacing.Default`. `typography` is [Typography](typography.md)'s TYPE-030.
- **COLOR-051** `darkTheme` defaults to the system's dark-mode setting (`isSystemInDarkTheme()`).
- **COLOR-052** No public `ColdfrontTheme` entry takes colours: every public one takes a
  `ColdfrontAccent`. The entry that provides a given `ColdfrontColors` unchanged is `internal`, for
  the library's own tests.
- **COLOR-053** Reading `ColdfrontTheme.colors` outside any `ColdfrontTheme` fails with an error
  that says so, rather than quietly rendering some colours.
- **COLOR-054** A `ColdfrontTheme` nested inside another provides its own colours to its content.
- **COLOR-060** Inside `ColdfrontTheme`, `MaterialTheme.colorScheme` is the roles mapped onto
  Material 3, from Material's dark baseline when `bg` is dark (relative luminance below 0.5) and
  its light baseline otherwise: `primary` ← `accent`, `onPrimary` ← `onAccent`, `background` and
  `surface` ← `bg`, `onBackground` and `onSurface` ← `fg`, `surfaceVariant` ← `chip`,
  `onSurfaceVariant` ← `dim`, `outline` ← `line`, `error` ← `destructive`, and `onError` ←
  whichever of `fg` and `bg` contrasts more with `destructive`. This mirrors Simple Water's and
  Interval Trainer's `ColorSchemeMapping.kt` (their `DS-051`), with a light variant.

## 7. Values

### The theme

The neutral set of Interval Trainer's and Simple Water's `DesignSystemColors.Default` (Vocabulary's
placeholder copied it), with the light mirror and the roles those apps lack derived as decision 30
in #1 derived them: keep the hue and take the lightness that holds §5 on the light `bg`.

| Role | Dark | Light |
| --- | --- | --- |
| `bg` | `#121212` | `#FAFAFA` *derived* |
| `fg` | `#F5F5F5` | `#121212` *derived* |
| `dim` | `#9AA0A6` | `#5F6368` *derived* |
| `line` | `#3C3C3C` | `#D6D6D6` *derived* |
| `chip` | `#262626` | `#ECECEC` *derived* |
| `onAccent` | `#121212` (`bg`) | `#FAFAFA` (`bg`) |
| `recovery` | `#F5C518` | `#A78300` *derived* (3.02:1 on `chip`, decision 91) |
| `neutral` | `#8A93A3` | `#6B7482` *derived* |
| `destructive` | `#E53D39` *adjusted* (app: `#E53935`, decision 76) | `#C62828` *derived* |
| `ideal` | `#818589` (Simple Water's brand grey) | `#6E7276` *derived* |
| `success` | `#4CAF50` *derived* | `#2E7D32` *derived* |
| `warning` | `#FFA726` *derived* | `#B26A00` *derived* |
| `points` | `#C9A84C` (chores' gold) | `#8B6914` *derived* |

### The accents

Each accent with the app colour it starts from and its ratios: `onAccent` on `accent`
(COLOR-041), and `accent` on `bg` and on `chip` (COLOR-044). Dark `bg`/`chip` are
`#121212`/`#262626`; light `#FAFAFA`/`#ECECEC`.

| Accent | Mode | Value | From | `onAccent` on it | On `bg` | On `chip` |
| --- | --- | --- | --- | --- | --- | --- |
| `blue` (default) | dark | `#5B9FE0` | the launcher icon's night blue, as it is | 6.67:1 | 6.67:1 | 5.39:1 |
| `blue` (default) | light | `#1361A7` | the launcher icon's blue and Simple Water's accent, as it is | 6.11:1 | 6.11:1 | 5.39:1 |
| `gold` | dark | `#9D7717` | *adjusted* from chores' light primary `#8B6914` (3.68:1) | 4.54:1 | 4.54:1 | 3.66:1 |
| `gold` | light | `#8B6914` | chores' light primary, as it is | 4.87:1 | 4.87:1 | 4.31:1 |
| `green` | dark | `#2ECC71` | Interval Trainer's work green, as it is | 8.91:1 | 8.91:1 | 7.20:1 |
| `green` | light | `#1B7F44` | its derived light value, as it is | 4.83:1 | 4.83:1 | 4.27:1 |
| `pink` | dark | `#E9208D` | *adjusted* from chores' pink primary `#E91E8C` (4.49:1) | 4.51:1 | 4.51:1 | 3.64:1 |
| `pink` | light | `#DB1581` | *adjusted* from chores' pink primary `#E91E8C` (4.00:1) | 4.54:1 | 4.54:1 | 4.01:1 |
| `teal` | dark | `#7FD8C1` | Simple Stretch's primary, as it is | 11.15:1 | 11.15:1 | 9.00:1 |
| `teal` | light | `#2E7D6B` | Simple Stretch's primary, as it is | 4.72:1 | 4.72:1 | 4.17:1 |
| `violet` | dark | `#9B8AFB` | Vocabulary's placeholder, as it is | 6.62:1 | 6.62:1 | 5.35:1 |
| `violet` | light | `#5B3FD0` | Vocabulary's placeholder, as it is | 6.56:1 | 6.56:1 | 5.80:1 |

chores ships two primaries: blue (`#3574B3` dark, `#0066cc` in its `light` palette), within 2° of
the icon blue and so drawn as `blue`, and gold (`#8B6914`, its light set and `paper` palette),
`gold`. Its `pink` palette's primary is `pink`, and its `frog` palette's green is close to `green`.
`gold` light is the same value as `points` light, and `gold` sits near `recovery` in hue: an app
that draws points or a recovery phase beside its accent (Interval Trainer) should not choose it.

## 8. chores' palettes

chores lets a household pick one of six palettes (`dark`, `light`, `charcoal`, `paper`, `pink`,
`frog`) or make its own, and the backend's `/theme` API returns the chosen palette's nine colours.
With one theme for every app, a palette no longer sets `bg`, `chip` or any role but the accent:
chores' light and dark are the theme's, and its picker chooses an accent. The palettes map onto
the accents as `dark` and `light` → `blue`, `paper` → `gold`, `pink` → `pink`, `frog` → `green`,
and `charcoal`, which has no hue, → the app's own accent. A household's own palette has no place in
the theme; how chores migrates its saved themes is that app's change, described in its adoption
guides. `ColdfrontColors.fromChoresPalette` (formerly COLOR-070) is removed with the presets.

## 9. Swatch sheets

- **COLOR-080** A swatch sheet per mode, in the default accent — the sheet's background is `bg`; a
  row per role with a swatch, its name in `fg` and its value in `dim`; and a primary-button sample,
  `onAccent` text on an `accent` fill — rendered inside `ColdfrontTheme(darkTheme = …)` and reading
  `ColdfrontTheme.colors`, is a committed screenshot, verified on every pull request.
- **COLOR-081** An accents sheet per mode — on `bg`, one row per accent, each drawn inside its own
  `ColdfrontTheme(accent, darkTheme)`: the accent's name (the default marked) and value, a
  `PrimaryButton`, a `FabIconButton`, a checked `Toggle` and `Checkbox`, a selected chip and a
  `ProgressBar` — is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| The theme | ![The theme's roles, dark](../screenshots/color/dark.png) | ![The theme's roles, light](../screenshots/color/light.png) |
| The accents | ![Every accent, dark](../screenshots/color/accents-dark.png) | ![Every accent, light](../screenshots/color/accents-light.png) |

---

## Traceability

| ID | Test |
| --- | --- |
| COLOR-001 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontColorsTest.kt::holdsTheFourteenRolesInOrder`, `::isAValue` |
| COLOR-002 | `test/sources.test.js` › *TOK-032*; `test/theme.test.js` › *COLOR-023* |
| COLOR-010 | `test/theme.test.js` › *COLOR-010* |
| COLOR-011 | `test/theme.test.js` › *COLOR-011* |
| COLOR-012 | `test/theme.test.js` › *COLOR-012*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontAccentTest.kt::theThemeIsTheSharedNeutralSet` |
| COLOR-013 | `test/theme.test.js` › *COLOR-013*; `ColdfrontAccentTest.kt::accentsCarryTheirValues` |
| COLOR-014 | `test/theme.test.js` › *COLOR-014* |
| COLOR-020 | `test/theme.test.js` › *COLOR-020* |
| COLOR-021 | `test/theme.test.js` › *COLOR-021* |
| COLOR-022 | `test/package.test.js` › *TOK-042* |
| COLOR-023 | `test/theme.test.js` › *COLOR-023*; `.github/workflows/tokens.yml` step *Require the generated Kotlin to be current* |
| COLOR-030 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontAccentTest.kt::hasTheSixAccentsInNameOrder`, `::colorPicksTheMode`; `test/theme.test.js` › *COLOR-030* |
| COLOR-031 | `ColdfrontAccentTest.kt::theDefaultIsBlue`; `test/theme.test.js` › *COLOR-010* (the alias) |
| COLOR-032 | `ColdfrontAccentTest.kt::anAccentChangesOnlyTheAccent` |
| COLOR-033 | `ColdfrontAccentTest.kt::theDarkThemeIsDarkAndTheLightThemeIsLight` |
| COLOR-040 | `test/theme.test.js` › *COLOR-040*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ContrastTest.kt::bodyTextReachesFourAndAHalf` |
| COLOR-041 | `test/theme.test.js` › *COLOR-041*; `ContrastTest.kt::primaryButtonTextReachesFourAndAHalf` |
| COLOR-042 | `test/theme.test.js` › *COLOR-042*; `ContrastTest.kt::secondaryTextReachesThree` |
| COLOR-043 | `test/theme.test.js` › *COLOR-043*; `ContrastTest.kt::destructiveButtonTextReachesFourAndAHalf`, `FeedbackContrastTest.kt::theDestructiveAffirmativeReachesFourAndAHalf` |
| COLOR-044 | `test/theme.test.js` › *COLOR-044*; `ContrastTest.kt::accentReachesThreeOnBgAndOnChip` |
| COLOR-050 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::providesTheAccentsThemeAndSpacing`, `::spacingDefaultsToTheDefaultScale`, `::theAccentDefaultsToTheDefault` |
| COLOR-051 | `ColdfrontThemeTest.kt::followsTheSystemLightSetting`, `::followsTheSystemDarkSetting` |
| COLOR-052 | `ColdfrontThemeTest.kt::noPublicEntryTakesColours`, `::providesAppColorsUnchanged` |
| COLOR-053 | `ColdfrontThemeTest.kt::colorsOutsideTheThemeFail` |
| COLOR-054 | `ColdfrontThemeTest.kt::aNestedThemeWins` |
| COLOR-060 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColorSchemeMappingTest.kt` (every test); `ColdfrontThemeTest.kt::providesTheMappedMaterialScheme` |
| COLOR-080 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SwatchScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/color/<mode>.png`) |
| COLOR-081 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/AccentScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/color/accents-<mode>.png`) |
