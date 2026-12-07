# Colour (`COLOR`)

The colour roles every app shares, the curated palettes that give them their values, the curated
accents, and `ColdfrontTheme`, the root composable that provides them. Every app draws from the
same set: the same palettes, each the same in every app, and the same accents (#72, replacing the
per-app brand presets of decision 7 in #1). By default an app follows the system between the
**Dark** and **Light** palettes in the default accent, so with no choice it looks exactly like every
other app. What an app may choose, or let its user choose (#75), is a **palette** from a short,
contrast-checked set (Dark, Light, Frog, Navy, Paper, Pink, grounded in chores' household themes)
and an **accent** from another; any palette goes with any accent. Dark is the default and light is
first-class (decision 8): Dark and Light are the system's pair, and each other palette is one or
the other.

The values live in the token source (`tokens/theme/` and `tokens/accent/`, see
[Tokens](tokens.md)); the build generates them into the web package and into the Kotlin the theme
is made of. This page is the contract for both.

---

## Invariants

> **Invariant — a palette is the same in every app.** Every role but `accent` has one value per
> palette, written once in `tokens/theme/<palette>.json`, and every app that draws the palette gets
> exactly those values. There is no per-app palette.

> **Invariant — an app chooses a palette and an accent, nothing else.** The public API takes a
> palette and an accent from the curated sets (and the system's mode, for the palette that follows
> it); no public entry takes an app's own `ColdfrontColors`, a `Color` for a role, or a runtime
> palette. A colour outside the curated sets never reaches the theme.

> **Invariant — the choice is the app's.** `ColdfrontTheme` draws the palette and the accent it is
> given. It does not store, restore or change them: an app that lets its user choose holds the
> choice in its own state and settings and passes it in, as every input holds its value.

> **Invariant — the palette and the accent are independent.** Every accent goes with every
> palette: an accent's colour depends only on whether the palette is dark or light, never on which
> palette it is, and no palette carries, forces or forbids an accent. There is no per-palette or
> per-accent exception.

> **Invariant — a palette or an accent that fails a pairing cannot be added.** The contrast tests
> (§5, and the component pairings of [Components](components.md)) run over every palette with every
> accent, with no list of known gaps. A palette or an accent is added only by passing all of them;
> where a pairing fails, the palette's surfaces move, never the rule.

> **Invariant — a component reads colour from the theme, never a literal.** A component reads
> `ColdfrontTheme.colors.<role>`; it does not name a hex value or an accent.

> **Invariant — a value is written once, in its token file.** The palettes and the accents are
> generated from `tokens/theme/` and `tokens/accent/`; their values are never repeated by hand in
> Kotlin, CSS or JavaScript. The default accent is one alias, so changing it is a one-line change.

> **Invariant — a palette differs in its surfaces.** A palette's character is its surfaces (`bg`,
> `chip`, `line`, and `onAccent`, which is its `bg`). Its inks and status colours (`fg`, `dim`,
> `recovery`, `neutral`, `destructive`, `ideal`, `success`, `warning`, `points`) are the Dark or
> Light palette's, by its mode, so a role means the same colour in every palette of a mode; one moves
> only in lightness, and only where the palette's surfaces make it fail §5 (COLOR-017).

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

`onAccent` is part of the palette, not of an accent: it is the palette's `bg` (`#121212` in Dark,
`#FAFAFA` in Light), and every accent is chosen to carry it. Dark accents are light tones and light
accents dark ones, so a primary button reads the same way whatever the accent and the palette.

`recovery` stays in the palette too. Its one use is the progress ring's `Recovery` arc
(Interval Trainer's rest phase, COMP-155): a phase colour with a meaning of its own, like
`success` and `warning`, not a second brand colour, so it does not follow the accent.

## 2. The palettes and the accents

- **COLOR-010** `tokens/theme/<palette>.json`, one file per palette named in lower case, each
  define `color.<role>` for exactly the roles of TOK-032 but `accent`, each a literal `#RRGGBB` in
  upper case; `dark.json` and `light.json` are two of them.
  `tokens/accent/<name>.json` defines `accent.<name>.dark` and `accent.<name>.light`, each a literal
  `#RRGGBB` in upper case, one file per accent, named in lower case.
  `tokens/theme/default-accent.json` names the default accent with one alias,
  `"default-accent": { "$value": "{accent.<name>}" }`.
- **COLOR-011** The build fails, naming the file, the palette and the role, when a palette leaves a
  role out, names a role the vocabulary does not have, defines `accent` (which comes from
  `tokens/accent/`), or gives a value that is not `#RRGGBB`; when `dark.json` or `light.json` is
  missing;
  when an accent file's group is not named after the file, leaves a mode out or gives a value that
  is not `#RRGGBB`; and when the default alias names no accent.
- **COLOR-012** The Dark and Light palettes are the neutral set Interval Trainer, Simple Water and
  Vocabulary already shared: their `DesignSystemColors.Default` in dark, and the light mirror this
  library derived for them (§7). In every palette `onAccent` is that palette's `bg`.
- **COLOR-013** The accents are `blue`, `gold`, `green`, `pink`, `teal` and `violet`, with the
  values of §7. They are named by hue, not by app: an app picks the one it wants.
- **COLOR-014** Each accent starts from a colour an app ships (§7). In a mode where that colour
  passes §5 it is used as it is; where it fails, its HSL hue (within 1°) and saturation are kept and
  its lightness is moved the least that passes, in steps no coarser than 0.005.
- **COLOR-015** The palettes are `dark`, `light`, `frog`, `navy`, `paper` and `pink`, with the values
  of §7.
- **COLOR-016** A palette is dark when its `bg`'s relative luminance is below 0.5 and light
  otherwise (the rule COLOR-060 and chores' clients already use). `dark`, `frog` and `navy` are
  dark; `light`, `paper` and `pink` are light. An accent draws its dark value in a dark palette and
  its light value in a light one.
- **COLOR-017** A palette other than Dark and Light starts from a chores palette (§8): its three
  surfaces, ordered from the mode's extreme inwards (darkest first in a dark palette, lightest first
  in a light one), are `bg`, `chip` and `line`, and every other role is the Dark or Light palette's,
  by its mode. A starting value that passes §5 with every accent is used as it is; one that fails
  keeps its HSL hue and saturation and takes the least lightness move that passes, in steps of
  0.005 (towards the mode's extreme for a surface), each channel rounded to `#RRGGBB`. (Near black
  and white the rounding moves the hue a few degrees, so COLOR-014's 1° cannot hold there.) The tables mark a
  moved value *adjusted*, with the value it started from.

## 3. The outputs

The palettes' order, wherever they are listed, is `dark`, `light`, then the others in name order.

- **COLOR-020** `dist/web/colors.css` declares one custom property per role, `--color-<role>`:
  the Dark palette with the default accent under `:root, [data-theme="dark"]` (the default,
  decision 8), then every other palette with the default accent in its mode under
  `[data-theme="<palette>"]`, then, per accent in name order, `[data-accent="<name>"]` setting only
  `--color-accent` to its dark value and one rule with a selector
  `[data-theme="<palette>"][data-accent="<name>"]` for each light palette setting it to its light
  value. An app puts `data-accent` on the same element as `data-theme` (the root); the accent rules
  come last, and the light ones are more specific, so the pair always wins over the palette's
  default.
- **COLOR-021** `dist/web/colors.js` is an ES module exporting `dark` and `light`, each the complete
  set with the default accent, by token names (`"on-accent"`) in vocabulary order; `themes`, every
  palette by name in palette order as `{ mode, colors }`, `mode` `"dark"` or `"light"` (COLOR-016)
  and `colors` its complete set with the default accent in that mode; `accents`, each accent's
  `{ dark, light }` by name in name order; and `defaultAccent`, the default's name; and all five as
  the default export.
- **COLOR-022** The package exports `./colors` and `./colors.css`.
- **COLOR-023** The build writes
  `coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedThemeColors.kt`: a
  do-not-edit banner; one `internal val Theme<Palette>: ColdfrontColors` per palette in palette
  order (`ThemeDark`, `ThemeLight`, `ThemeFrog`, …), each with every role as a named argument,
  `Color(0xFFRRGGBB)`, and the default accent in the palette's mode as `accent`; one
  `internal val Accent<Name><Mode>: Color` per accent and mode in name order (`AccentBlueDark`);
  and `internal const val DEFAULT_ACCENT: String`, the default's entry name (`"Blue"`). It is
  committed, and CI fails a pull request whose copy is stale (as TOK-051).

## 4. `ColdfrontAccent` and `ColdfrontPalette`

- **COLOR-030** `ColdfrontAccent` has exactly the entries `Blue`, `Gold`, `Green`, `Pink`, `Teal`
  and `Violet`, one per file under `tokens/accent/`, in name order. Each carries `dark` and
  `light`, the generated colours of its accent, and `color(darkTheme)` returns `dark` when
  `darkTheme` is true and `light` otherwise.
- **COLOR-031** `ColdfrontAccent.Default` is the accent `tokens/theme/default-accent.json` names:
  `Blue`.
- **COLOR-032** The colours for an accent, a palette and the system's mode are the palette's set
  (for `System`, Dark when the system is dark and Light otherwise) with `accent` replaced by the
  accent's colour for the palette's mode (COLOR-016); every other role is the same for every
  accent. `ColdfrontAccent.theme(darkTheme, palette)`, `palette` defaulting to
  `ColdfrontPalette.Default`, returns them as a plain `ColdfrontColors` value, for code that draws
  outside composition (an app widget); it is the only public way to obtain one.
- **COLOR-033** In every dark palette `bg` is darker (lower relative luminance) than `fg`, and in
  every light palette `bg` is lighter than `fg`.
- **COLOR-035** `ColdfrontPalette` has exactly the entries `System`, `Dark`, `Light`, then one per
  other file under `tokens/theme/` in name order (`Frog`, `Navy`, `Paper`, `Pink`). `System` follows
  the system: it is the Dark palette when the system is dark and the Light palette otherwise.
- **COLOR-036** `ColdfrontPalette.Default` is `System`, so an app that chooses nothing follows the
  system between Dark and Light, as in 0.4.0.
- **COLOR-037** Each entry carries `displayName`, a non-blank English name for a picker:
  `"System default"` for `System` and the entry's name for the others. The names are unique.
- **COLOR-038** `palette.isDark(systemDark)` is true when the palette is dark (COLOR-016): the
  system's setting for `System`, and the palette's own mode for every other entry, whatever
  `systemDark` is.

**A picker is built from the existing components.** The choice is an app's state, so an app that
offers it lists `ColdfrontPalette.entries` (or `ColdfrontAccent.entries`) in a `RadioGroup` or a
`SelectField` by their `displayName` (or name), passes the chosen entry to `ColdfrontTheme`, and
saves `entry.name` in its own settings. No component is added for it.

**The default is the icons' blue.** Every app's launcher icon is drawn in `#1361A7` (Interval
Trainer, Simple Water, Simple Stretch, chores-web-android and roadtrip, in their
`ic_launcher_foreground` resources), and Interval Trainer's night icon in `#5B9FE0`. The default
accent is that blue: `#1361A7` in light, where it passes every pairing as it is, and `#5B9FE0`, the
icon's own night colour, in dark, where `#1361A7` reaches only 2.4:1 on `chip`. An app that
chooses nothing is drawn in the colour of its icon (the owner's choice, #72).

## 5. Contrast

WCAG 2 contrast ratios, `(L1 + 0.05) / (L2 + 0.05)` of the relative luminances, for every palette
with every accent (36 sets). Held both on the token sources (Vitest) and on the Kotlin values.

- **COLOR-040** Body text: `fg` on `bg` is at least 4.5:1.
- **COLOR-041** Primary-button text: `onAccent` on `accent` is at least 4.5:1.
- **COLOR-042** Secondary text: `dim` on `bg` is at least 3:1.
- **COLOR-043** Destructive-button text: whichever of `fg` and `bg` contrasts more with
  `destructive` (the ink `DestructiveButton` draws, COMP-006, and `onError`, COLOR-060) is at
  least 4.5:1 on it.
- **COLOR-044** `accent` drawn as a shape — a selected navigation indicator, a checked toggle,
  checkbox or radio, a selected chip, a progress bar, spinner or ring arc — is at least 3:1 on `bg`
  and on `chip`, the two surfaces it is drawn on (a screen, and a card, dialog or bar).

Every other pairing a component draws is held over every palette and accent as well (COMP-008,
COMP-135, COMP-137, COMP-140, COMP-155, COMP-178, COMP-186, COMP-189, COMP-196, COMP-211, COMP-230,
COMP-247, COMP-254), with no known gaps: the per-app presets' gaps (Simple Water's dark blue below 3:1 on
`chip`, chores' dark `neutral` arc) went with the presets.

With `onAccent` the palette's `bg`, COLOR-041 is the tightest rule on a palette's surfaces: the
darkest dark accents (`pink` `#E9208D`, `gold` `#9D7717`) carry a dark palette's `bg` at 4.5:1 only
while it is about as dark as `#121212`, and the lightest light accent (`pink` `#DB1581`) a light
palette's only while it is about as light as `#F9F9F9`. So every dark palette is near-black with its
tint in `chip` and `line`, and every light palette near-white, and that is where the chores palettes
it starts from were moved (§7).

## 6. `ColdfrontTheme`

- **COLOR-050** `ColdfrontTheme(accent, darkTheme, spacing, typography, palette) { … }` provides
  the colours of COLOR-032 for `accent`, `palette` and `darkTheme`, and `spacing`, to its content,
  read as `ColdfrontTheme.colors` and `ColdfrontTheme.spacing` (`ColdfrontTheme.spacing` is
  `LocalSpacing.current`, TOK-010). `accent` defaults to `ColdfrontAccent.Default`, `palette` to
  `ColdfrontPalette.Default` and `spacing` to `Spacing.Default`. `typography` is
  [Typography](typography.md)'s TYPE-030. `palette` comes after the 0.4.0 parameters, so a 0.4.0
  call compiles and draws as before.
- **COLOR-051** `darkTheme` defaults to the system's dark-mode setting (`isSystemInDarkTheme()`).
  It chooses between Dark and Light when `palette` is `System`; any other palette has its own mode
  and draws the same whatever `darkTheme` is.
- **COLOR-052** No public `ColdfrontTheme` entry takes colours: every public one takes a
  `ColdfrontAccent` and a `ColdfrontPalette`. The entry that provides a given `ColdfrontColors`
  unchanged is `internal`, for the library's own tests.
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

### Dark and Light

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

### The other palettes

Each starts from a chores palette (§8) and moves only where §5 requires (COLOR-017). Their inks
and status colours are the Dark or Light palette's above, unmoved: on these surfaces every one of
them already passes. The last column is the pairing closest to its minimum, over every
accent and every pairing of §5 and [Components](components.md).

| Palette | Mode | `bg` (= `onAccent`) | `chip` | `line` | From chores' | Lowest |
| --- | --- | --- | --- | --- | --- | --- |
| `frog` | dark | `#07140C` *adjusted* (`#1B4D2E`) | `#183A22` *adjusted* (`#2D6A3E`) | `#3D8B52` | `frog` | 4.54:1, `onAccent` on `pink` (4.5) |
| `navy` | dark | `#080C14` | `#16202E` | `#1E2D40` | `dark` | 4.71:1, `onAccent` on `pink` (4.5) |
| `paper` | light | `#FBF9F5` *adjusted* (`#FAF8F3`) | `#F5F0E9` | `#F0EDE6` | `paper` | 4.50:1, `onAccent` on `pink` (4.5) |
| `pink` | light | `#FFFFFF` | `#FFF0F5` | `#FFE0EA` | `pink` | 4.73:1, `onAccent` on `pink` (4.5) |

For comparison, Dark's lowest is 4.51:1 (`onAccent` on `pink`) and Light's 3.02:1 (`recovery` on
`chip`). `frog`'s surfaces moved the most: its green `#1B4D2E` is too light to carry the ink of four of
the six dark accents (all but `green` and `teal`), so it keeps its hue as a near-black green with a
green `chip`, and its bright `line` needed no move. `paper`'s ordering puts its lightest surface (`surface`) as `bg` and its page colour
(`background`) as `line` (COLOR-017), as the Light palette is ordered.

### The accents

Each accent with the app colour it starts from and its ratios in Dark and Light: `onAccent` on
`accent` (COLOR-041), and `accent` on `bg` and on `chip` (COLOR-044). Dark `bg`/`chip` are
`#121212`/`#262626`; light `#FAFAFA`/`#ECECEC`. The other palettes' ratios are within the lowest
column above.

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
The library's palettes are made from them (COLOR-017), so each chores palette is a library palette
and an accent:

| chores palette | Palette | Accent | Why |
| --- | --- | --- | --- |
| `dark` | `Navy` | `Blue` | its navy surfaces as they are; its primary `#3574B3` is within 2° of the icon blue |
| `light` | `Light` | `Blue` | its surfaces (`#F5F5F5`, `#FFFFFF`, `#EEEEEE`), ordered as COLOR-017 says, are `#FFFFFF`, `#F5F5F5`, `#EEEEEE` (its `#F5F5F5` page carries the light `pink` at only 4.3:1): a near-white grey too close to Light to be a palette of its own |
| `charcoal` | `Dark` | `Blue` | its `bg` `#1A1A1A` must move to `#121212` to carry the dark accents, which leaves it Dark with a `chip` 1.1:1 from Dark's; its grey primary has no hue |
| `paper` | `Paper` | `Gold` | its gold primary `#8B6914` is `gold`'s light value |
| `pink` | `Pink` | `Pink` | |
| `frog` | `Frog` | `Green` | its green primary `#5A9E6F` is closest to `green` |

The accent column is chores' mapping, not the palette's: any palette goes with any accent, and an
app that offers both choices offers them separately. A household's own palette has no place in the
curated set; how chores migrates its saved themes is that app's change, described in its adoption
guides. chores' own per-palette status colours (its `charcoal` greys for `success`, `warning` and
`error`, its `pink` and `frog` reds that fail 4.5:1, TOK-067) are not carried: a role means the
same colour in every palette of a mode. `ColdfrontColors.fromChoresPalette` (formerly COLOR-070)
stays removed.

## 9. Swatch sheets

- **COLOR-080** A swatch sheet per mode, in the default accent — the sheet's background is `bg`; a
  row per role with a swatch, its name in `fg` and its value in `dim`; and a primary-button sample,
  `onAccent` text on an `accent` fill — rendered inside `ColdfrontTheme(darkTheme = …)` and reading
  `ColdfrontTheme.colors`, is a committed screenshot, verified on every pull request.
- **COLOR-081** An accents sheet per mode — on `bg`, one row per accent, each drawn inside its own
  `ColdfrontTheme(accent, darkTheme)`: the accent's name (the default marked) and value, a
  `PrimaryButton`, a `FabIconButton`, a checked `Toggle` and `Checkbox`, a selected chip and a
  `ProgressBar` — is a committed screenshot, verified on every pull request.
- **COLOR-082** A palettes sheet — one row per palette but `System`, in palette order, each drawn
  inside its own `ColdfrontTheme(palette = …)` in the default accent on its own `bg`: the
  palette's name and `bg` value, a `PrimaryButton`, a `SecondaryButton`, a checked `Toggle` and
  `Checkbox`, a selected and an unselected chip, a `ProgressBar` and a `Card` holding `fg` and `dim`
  text — is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| Dark and Light | ![Dark's roles](../screenshots/color/dark.png) | ![Light's roles](../screenshots/color/light.png) |
| The accents | ![Every accent, dark](../screenshots/color/accents-dark.png) | ![Every accent, light](../screenshots/color/accents-light.png) |

![Every palette](../screenshots/color/palettes.png)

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
| COLOR-015 | `test/theme.test.js` › *COLOR-015*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontPaletteTest.kt::palettesCarryTheirSurfaces` |
| COLOR-016 | `test/theme.test.js` › *COLOR-016*; `ColdfrontPaletteTest.kt::anAccentDrawsThePalettesMode` |
| COLOR-017 | `test/theme.test.js` › *COLOR-017* |
| COLOR-020 | `test/theme.test.js` › *COLOR-020* |
| COLOR-021 | `test/theme.test.js` › *COLOR-021* |
| COLOR-022 | `test/package.test.js` › *TOK-042* |
| COLOR-023 | `test/theme.test.js` › *COLOR-023*; `.github/workflows/tokens.yml` step *Require the generated Kotlin to be current* |
| COLOR-030 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontAccentTest.kt::hasTheSixAccentsInNameOrder`, `::colorPicksTheMode`; `test/theme.test.js` › *COLOR-030* |
| COLOR-031 | `ColdfrontAccentTest.kt::theDefaultIsBlue`; `test/theme.test.js` › *COLOR-010* (the alias) |
| COLOR-032 | `ColdfrontAccentTest.kt::anAccentChangesOnlyTheAccent`; `ColdfrontPaletteTest.kt::themeTakesThePalette`, `::systemFollowsTheSystem` |
| COLOR-033 | `ColdfrontAccentTest.kt::theDarkThemeIsDarkAndTheLightThemeIsLight`; `test/theme.test.js` › *COLOR-033* |
| COLOR-035 | `ColdfrontPaletteTest.kt::hasSystemDarkLightThenTheOthersInNameOrder`, `::systemFollowsTheSystem`; `test/theme.test.js` › *COLOR-035* |
| COLOR-036 | `ColdfrontPaletteTest.kt::theDefaultIsSystem` |
| COLOR-037 | `ColdfrontPaletteTest.kt::everyPaletteHasADisplayName` |
| COLOR-038 | `ColdfrontPaletteTest.kt::isDarkFollowsTheSystemOnlyForSystem` |
| COLOR-040 | `test/theme.test.js` › *COLOR-040*; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ContrastTest.kt::bodyTextReachesFourAndAHalf` |
| COLOR-041 | `test/theme.test.js` › *COLOR-041*; `ContrastTest.kt::primaryButtonTextReachesFourAndAHalf` |
| COLOR-042 | `test/theme.test.js` › *COLOR-042*; `ContrastTest.kt::secondaryTextReachesThree` |
| COLOR-043 | `test/theme.test.js` › *COLOR-043*; `ContrastTest.kt::destructiveButtonTextReachesFourAndAHalf`, `FeedbackContrastTest.kt::theDestructiveAffirmativeReachesFourAndAHalf` |
| COLOR-044 | `test/theme.test.js` › *COLOR-044*; `ContrastTest.kt::accentReachesThreeOnBgAndOnChip` |
| COLOR-050 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontThemeTest.kt::providesTheAccentsThemeAndSpacing`, `::spacingDefaultsToTheDefaultScale`, `::theAccentDefaultsToTheDefault`, `::providesThePalette`, `::thePaletteDefaultsToSystem` |
| COLOR-051 | `ColdfrontThemeTest.kt::followsTheSystemLightSetting`, `::followsTheSystemDarkSetting`, `::aPaletteOtherThanSystemIgnoresDarkTheme` |
| COLOR-052 | `ColdfrontThemeTest.kt::noPublicEntryTakesColours`, `::providesAppColorsUnchanged` |
| COLOR-053 | `ColdfrontThemeTest.kt::colorsOutsideTheThemeFail` |
| COLOR-054 | `ColdfrontThemeTest.kt::aNestedThemeWins` |
| COLOR-060 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColorSchemeMappingTest.kt` (every test); `ColdfrontThemeTest.kt::providesTheMappedMaterialScheme` |
| COLOR-080 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SwatchScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/color/<mode>.png`) |
| COLOR-081 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/AccentScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/color/accents-<mode>.png`) |
| COLOR-082 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PaletteScreenshotTest.kt` (Roborazzi, `docs/screenshots/color/palettes.png`) |
