# Typography (`TYPE`)

The text every app draws: five **text roles** for words and three **numeric roles** for values (a
volume, a weight, a time), merged from Simple Water's `AppText.kt` and `NumericTypography.kt` and
Interval Trainer's `TimerTypography.kt` (their `DS-030` to `DS-034`). Interval Trainer calls the
numeric roles `timer.large`, `timer.stat` and `timer.inline`; Simple Water renamed them
`numeric.*` because it shows volumes, not timers. The two apps ship the same three sizes, the same
font file and the same licence; Simple Water added the five text roles, naming the sizes Interval
Trainer's screens write inline. This page keeps Simple Water's names, since a value is not always
a time.

The values live in the token source (`tokens/shared/typography.json`, see [Tokens](tokens.md)), so
the web package carries them too. Typography is the same for every brand: only the colour a role
is drawn in comes from the brand (`fg` or `dim`, [Colour](color.md)).

---

## Invariants

> **Invariant — a value renders only in a numeric role.** A volume, a weight, a count or a time is
> drawn in `NumericRole.Large`, `Stat` or `Inline` (Interval Trainer's and Simple Water's
> `DS-033`). A fourth numeric size is a change to this page, not a font size at a call site.

> **Invariant — text never names a font size.** Every other piece of text is one of the five
> `TextRole`s, read from `ColdfrontTheme.typography`. A component or an app that needs another size
> changes this page first; it does not write `fontSize = …`.

> **Invariant — a type value is written once, in its token file.** Sizes, line heights, weights and
> letter spacing are the shared `typography` tokens, generated into the Kotlin the defaults are
> built from (TOK-050); they are never repeated by hand in Kotlin, CSS or JavaScript.

> **Invariant — typography carries no colour.** A style in `ColdfrontTypography` leaves its colour
> unspecified; `AppText` and `NumericText` take it from `ColdfrontTheme.colors` when they draw, so
> one typography serves every brand and mode, and an app's own colours reach every piece of text.

> **Invariant — the font is bundled, never fetched.** JetBrains Mono ships in the library as a
> resource font, with its SIL Open Font License beside it. No downloadable-fonts dependency and no
> Google Play services are needed at build or run time (as Interval Trainer decided).

## 1. The tokens

- **TYPE-001** `tokens/shared/typography.json` defines `font.weight.regular` 400 and
  `font.weight.bold` 700 (`$type` `fontWeight`), `font.family.numeric`
  `["JetBrains Mono", "ui-monospace", "monospace"]` (`$type` `fontFamily`), and for each of the
  eight roles below a `typography.<role>` group of `size`, `line-height` and `letter-spacing`
  (`$type` `dimension`: sp on Android, px on the web) and `weight` (an alias of a `font.weight`
  token), with exactly the values of the table.

| Role | Token group | Size | Line height | Weight | Letter spacing | Face |
| --- | --- | --- | --- | --- | --- | --- |
| `Title` | `typography.title` | 20 | 28 *derived* | bold | 0 | the platform's sans |
| `Body` | `typography.body` | 16 | 24 *derived* | regular | 0 | the platform's sans |
| `BodyStrong` | `typography.body-strong` | 16 | 24 *derived* | bold | 0 | the platform's sans |
| `Meta` | `typography.meta` | 13 | 18 *derived* | regular | 0 | the platform's sans |
| `Section` | `typography.section` | 13 | 18 *derived* | bold | 1 | the platform's sans |
| `Large` | `typography.numeric-large` | 64 | 72 *derived* | regular | 0 | JetBrains Mono, tabular |
| `Stat` | `typography.numeric-stat` | 20 | 28 *derived* | regular | 0 | JetBrains Mono, tabular |
| `Inline` | `typography.numeric-inline` | 16 | 24 *derived* | regular | 0 | JetBrains Mono, tabular |

Sizes, weights and letter spacing are the source apps' values, unchanged. *Derived* marks the line
heights: neither app sets one (Compose falls back to the font's own), but a token set every
platform reads needs one. They are about 1.4 times the size rounded to a whole sp, taking Material
3's own where its type scale has the size (16 on 24); a numeric value is one line of digits, which
have no descenders, so `Large` is held tighter, at 1.125.

- **TYPE-002** `dist/web/tokens.css` declares a custom property per typography token beside the
  spacing scale (TOK-040): `--typography-<role>-<property>` and `--font-weight-<name>`, a dimension
  in px and a weight as its number, and `--font-family-numeric` as a CSS font-family list, a name
  with a space in it quoted (`"JetBrains Mono", ui-monospace, monospace`).
- **TYPE-003** `dist/web/tokens.js` exports `font` and `typography` beside `spacing` (TOK-041), as
  plain values: `typography.title.size === 20`, `font.family.numeric` the array of family names.
- **TYPE-004** `GeneratedTokens.kt` holds an `internal const val` per numeric typography token
  (`TYPOGRAPHY_TITLE_SIZE: Int = 20`, `FONT_WEIGHT_BOLD: Int = 700`). `font.family.numeric` is left
  out: on Android the face is the bundled font resource (TYPE-010), not a name.

The web package does not ship the font file: a page that wants JetBrains Mono loads it itself, and
otherwise `--font-family-numeric` falls back to the platform's monospace. A web page sets
`font-variant-numeric: tabular-nums` with it for the tabular figures of TYPE-023.

## 2. The font

- **TYPE-010** The library bundles JetBrains Mono Regular as the resource font
  `res/font/coldfront_jetbrains_mono_regular.ttf`, the same file Simple Water and Interval Trainer
  ship, and the numeric roles render in it: it resolves under Robolectric, and in it a run of `i`
  and a run of `W` of the same length are the same width.
- **TYPE-011** The font's licence, the SIL Open Font License 1.1 with JetBrains' copyright line,
  ships in the library as the raw resource `res/raw/coldfront_jetbrains_mono_ofl.txt`, so an app's
  open-source licences screen can show it.

The resources carry a `coldfront_` prefix so an app's own resource of the same name (Simple Water
and Interval Trainer each have a `jetbrains_mono_regular` today) can never silently replace the
library's.

## 3. The roles

- **TYPE-020** `TextRole` has exactly the entries `Title`, `Body`, `BodyStrong`, `Meta` and
  `Section`, and `NumericRole` exactly `Large`, `Stat` and `Inline`.
- **TYPE-021** `ColdfrontTypography.Default` holds the eight styles of the table in §1, as
  `title`, `body`, `bodyStrong`, `meta`, `section`, `numericLarge`, `numericStat` and
  `numericInline`: each style's `fontSize`, `lineHeight`, `fontWeight` and `letterSpacing` in sp
  are the table's. The text roles name no font family (the platform's sans); the numeric roles are
  JetBrains Mono (TYPE-010).
- **TYPE-022** Every numeric role sets the OpenType feature `tnum` (tabular figures) in
  `fontFeatureSettings`, and no text role sets any feature. JetBrains Mono's figures are already
  fixed-width; the feature is kept because tabular figures are the requirement, not a side effect
  of the face (as Interval Trainer reasoned).
- **TYPE-023** No style in `ColdfrontTypography.Default` has a colour (`Color.Unspecified`).
- **TYPE-024** `ColdfrontTypography` is a value (a data class): two with the same styles are
  equal, `copy` changes one style and keeps the rest, and `ColdfrontTypography()` is `Default`.

## 4. `ColdfrontTheme`

- **TYPE-030** Both `ColdfrontTheme` overloads take `typography: ColdfrontTypography`, defaulting
  to `ColdfrontTypography.Default`, and provide it to their content, read as
  `ColdfrontTheme.typography`. A nested theme provides its own.
- **TYPE-031** Outside any `ColdfrontTheme`, `ColdfrontTheme.typography` is
  `ColdfrontTypography.Default`. Unlike the colours (COLOR-053), typography is the same for every
  brand, so a default cannot paint the wrong app.
- **TYPE-032** Inside `ColdfrontTheme`, `MaterialTheme.typography` is the roles mapped onto
  Material 3, so a stock Material component's text matches `AppText`: `displayLarge`,
  `displayMedium` and `displaySmall` ← `numericLarge` (Material draws a time picker's digits in
  them); `headlineLarge`, `headlineMedium`, `headlineSmall` and `titleLarge` ← `title`;
  `titleMedium`, `titleSmall` and `labelLarge` (button text) ← `bodyStrong`; `bodyLarge` (`Text`'s
  default and a text field's) and `bodyMedium` ← `body`; `bodySmall`, `labelMedium` and
  `labelSmall` ← `meta`.

## 5. `AppText` and `NumericText`

- **TYPE-040** `AppText(text, modifier, role = TextRole.Body, color = Color.Unspecified,
  textAlign = TextAlign.Unspecified)` draws `text` in `role`'s style from
  `ColdfrontTheme.typography`, in `ColdfrontTheme.colors.fg` for `Title`, `Body` and `BodyStrong`
  and `dim` for `Meta` and `Section`. A specified `color` replaces the role's (an `accent` "Goal
  met" line), and `textAlign` is applied.
- **TYPE-041** `NumericText(text, role, modifier, color = Color.Unspecified,
  textAlign = TextAlign.Unspecified)` draws `text` in `role`'s numeric style from
  `ColdfrontTheme.typography`, in `fg` unless `color` is specified, with `textAlign` applied.

`color` and `textAlign` default to Compose's `Unspecified` rather than the source apps' `null`, as
Compose's own text does; a call site that passes a value compiles unchanged.

## 6. The type specimen

- **TYPE-050** A type specimen — each text role naming itself, each numeric role showing a value,
  two tabular rows (`111.1` over `888.8`, the same width), and a stock Material `Text` beside an
  `AppText` `Body` — drawn inside `ColdfrontTheme(ColdfrontBrand.Interval, darkTheme)`, is a
  committed screenshot in dark and light, verified on every pull request.

One brand is enough: typography takes nothing from the brand except the `fg` and `dim` it is drawn
in, and every brand's `fg` and `dim` are already on its swatch sheet (COLOR-080). A specimen per
brand would add eight images that differ from these two only in those two colours.

| Dark | Light |
| --- | --- |
| ![Type specimen, dark](../screenshots/typography/specimen-dark.png) | ![Type specimen, light](../screenshots/typography/specimen-light.png) |

---

## Traceability

| ID | Test |
| --- | --- |
| TYPE-001 | `test/typography.test.js` › *TYPE-001* |
| TYPE-002 | `test/typography.test.js` › *TYPE-002* |
| TYPE-003 | `test/typography.test.js` › *TYPE-003* |
| TYPE-004 | `test/typography.test.js` › *TYPE-004*; `test/shared.test.js` › *TOK-050*, *TOK-051* |
| TYPE-010 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/JetBrainsMonoTest.kt::fontResolvesFromTheBundledResource`, `::numericRolesAreMonospaced` |
| TYPE-011 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/JetBrainsMonoTest.kt::licenceShipsAsARawResource` |
| TYPE-020 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontTypographyTest.kt::hasTheFiveTextRolesAndThreeNumericRoles` |
| TYPE-021 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontTypographyTest.kt::textRolesHaveTheirValues`, `::numericRolesHaveTheirValues` |
| TYPE-022 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontTypographyTest.kt::numericRolesUseTabularFigures` |
| TYPE-023 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontTypographyTest.kt::stylesCarryNoColour` |
| TYPE-024 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ColdfrontTypographyTest.kt::isAValue` |
| TYPE-030 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TypographyThemeTest.kt::brandThemeProvidesTypography`, `::colorsThemeProvidesTypography`, `::typographyDefaultsToTheDefault`, `::aNestedThemeWins` |
| TYPE-031 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TypographyThemeTest.kt::outsideTheThemeTypographyIsTheDefault` |
| TYPE-032 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TypographyThemeTest.kt::materialTypographyIsTheRolesMapped` |
| TYPE-040 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/AppTextTest.kt` (the `appText…` tests) |
| TYPE-041 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/AppTextTest.kt` (the `numericText…` tests) |
| TYPE-050 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TypeSpecimenScreenshotTest.kt` (`specimenDark`, `specimenLight`; Roborazzi, `docs/screenshots/typography/specimen-<mode>.png`) |
