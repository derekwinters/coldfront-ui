# Theming

Every app draws from the same vocabulary — fourteen colour roles, five text roles and three
numeric roles, a six-step spacing scale — and a brand gives that vocabulary its values. An app
picks its brand once, at the root, and every component and every piece of text follows. This page
is how to do that; the specification pages it links to hold the exact behaviour and every value.

## `ColdfrontTheme`

Wrap the app, or each activity's content, in `ColdfrontTheme` with the app's brand:

```kotlin
setContent {
    ColdfrontTheme(ColdfrontBrand.Water) {      // dark or light follows the system setting
        AppNavHost()
    }
}
```

Inside it, read the theme the way `MaterialTheme.colorScheme` is read:

```kotlin
val colors = ColdfrontTheme.colors          // ColdfrontColors: bg, fg, dim, line, chip, accent, …
val spacing = ColdfrontTheme.spacing        // Spacing: xs 4dp … xxl 24dp
val typography = ColdfrontTheme.typography  // ColdfrontTypography: the eight text and numeric styles
```

A component reads every colour, gap and type style from here, so a theme further down the tree —
a preview in another brand, a screen forced dark — reaches everything inside it. Reading
`ColdfrontTheme.colors` outside any `ColdfrontTheme` fails with an error that says so, rather than
painting another app's colours ([Colour §6](spec/color.md#6-coldfronttheme)).

Material 3 is set up underneath from the same roles, so a stock Material widget an app still uses
matches; but Material is not part of the library's API, and a screen built from these roles and
components does not need it.

## Brands

| Preset | App |
| --- | --- |
| `ColdfrontBrand.Interval` | Interval Trainer |
| `ColdfrontBrand.Water` | Simple Water |
| `ColdfrontBrand.Stretch` | Simple Stretch |
| `ColdfrontBrand.Chores` | chores, from its semantic tokens |
| `ColdfrontBrand.Vocabulary` | Vocabulary — a placeholder until that app has a brand of its own |

Each preset has a dark set and a light set. Dark is the default look of the apps and light is
first-class: `ColdfrontTheme(brand)` follows the system setting, and `darkTheme` overrides it.

```kotlin
ColdfrontTheme(ColdfrontBrand.Stretch, darkTheme = settings.forceDark ?: isSystemInDarkTheme()) { … }
```

Every value of every preset, and where it came from, is listed in
[Colour §7](spec/color.md#7-brand-values). Each preset's roles, drawn:

=== "interval"

    ![interval swatches, dark](screenshots/color/interval-dark.png)
    ![interval swatches, light](screenshots/color/interval-light.png)

=== "water"

    ![water swatches, dark](screenshots/color/water-dark.png)
    ![water swatches, light](screenshots/color/water-light.png)

=== "stretch"

    ![stretch swatches, dark](screenshots/color/stretch-dark.png)
    ![stretch swatches, light](screenshots/color/stretch-light.png)

=== "chores"

    ![chores swatches, dark](screenshots/color/chores-dark.png)
    ![chores swatches, light](screenshots/color/chores-light.png)

=== "vocabulary"

    ![vocabulary swatches, dark](screenshots/color/vocabulary-dark.png)
    ![vocabulary swatches, light](screenshots/color/vocabulary-light.png)

## Colours

The roles are semantic: a screen asks for "the brand colour" (`accent`) or "secondary text"
(`dim`), never for a hex value or a brand. What each of the fourteen roles is for is the table in
[Colour §1](spec/color.md#1-the-roles); the contrast every preset is held to is
[Colour §5](spec/color.md#5-contrast).

```kotlin
Box(Modifier.background(ColdfrontTheme.colors.chip)) {
    AppText("Goal met", color = ColdfrontTheme.colors.accent)
}
```

### Your own colours

An app that is not one of the presets passes its own `ColdfrontColors`, which names all fourteen
roles (there are no defaults, so a missing role does not compile). Starting from a preset and
changing a role or two is usually enough:

```kotlin
val colors = ColdfrontBrand.Water.dark.copy(accent = Color(0xFF00B8D4))
ColdfrontTheme(colors) { … }
```

### chores' runtime palette

chores lets a household pick its palette at run time. Its `/theme` API's nine colours become
`ColdfrontColors` through one function, which fills the text roles from the chores light or dark
set to suit the background ([Colour §8](spec/color.md#8-chores-runtime-palette)):

```kotlin
val colors = ColdfrontColors.fromChoresPalette(
    background = bg, surface = surface, surface2 = surface2, primary = primary,
    secondary = secondary, accent = accent, success = success, warning = warning, error = error,
)
ColdfrontTheme(colors) { … }
```

## Typography

Text is drawn in a role, never at a font size. Words use one of the five `TextRole`s with
`AppText`, values — a volume, a weight, a count, a time — one of the three `NumericRole`s with
`NumericText`, in the bundled JetBrains Mono with tabular figures, so digits do not shift as they
change. A role brings its colour too: `fg`, or `dim` for `Meta` and `Section`.

```kotlin
AppText("Today", role = TextRole.Title)
AppText("Last drink 40 min ago", role = TextRole.Meta)
NumericText("1,470", NumericRole.Large)
```

The sizes, line heights and weights are the table in [Typography §1](spec/typography.md#1-the-tokens).
Typography is the same for every brand, so it has a default even outside `ColdfrontTheme`; an app
that needs to change a style passes its own, a `copy` of the default:

```kotlin
ColdfrontTheme(ColdfrontBrand.Interval, typography = ColdfrontTypography.Default.copy(numericLarge = biggerClock)) { … }
```

![The type specimen, dark](screenshots/typography/specimen-dark.png)
![The type specimen, light](screenshots/typography/specimen-light.png)

## Spacing

Padding and gaps come from the six steps of `ColdfrontTheme.spacing` — `xs` 4dp, `sm` 8dp, `md`
12dp, `lg` 16dp, `xl` 20dp, `xxl` 24dp — never a literal `dp`
([Tokens §1](spec/tokens.md#1-spacing)). An app can pass its own `Spacing` to `ColdfrontTheme`,
and every component follows it.

![The spacing scale](screenshots/tokens/spacing-scale.png)

Sizes that are not spacing — touch targets, button and icon sizes, corner radii, strokes, the
disabled opacity — are the control tokens, fixed in the library so every app's controls match
([Components §1](spec/components.md#1-the-control-tokens)).

## On the web

The web package carries the same roles and values as CSS custom properties. Import the brand's
`colors.css` and use `var(--color-<role>)`; the dark set is on `:root`, and `data-theme="light"`
on an element switches it and everything inside it to the light set:

```css
@import "@derekwinters/coldfront-ui/water/colors.css";

body { background: var(--color-bg); color: var(--color-fg); }
```

```html
<html data-theme="light">
```

The type roles are `--typography-<role>-<property>` and the spacing scale `--spacing-<step>`, from
`@derekwinters/coldfront-ui/tokens.css`; installing the package is in
[Getting started](getting-started.md#web-npm).
