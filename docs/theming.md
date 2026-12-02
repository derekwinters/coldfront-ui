# Theming

Every app draws from the same vocabulary — fourteen colour roles, five text roles and three
numeric roles, a six-step spacing scale — and one theme gives that vocabulary its values, the same
in every app. The one thing an app chooses is its **accent**, from a short, contrast-checked set;
with no choice it gets the default, the blue of the apps' launcher icons. This page is how to set
that up; the specification pages it links to hold the exact behaviour and every value.

## `ColdfrontTheme`

Wrap the app, or each activity's content, in `ColdfrontTheme`:

```kotlin
setContent {
    ColdfrontTheme {                     // the default accent; dark or light follows the system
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
a preview in another accent, a screen forced dark — reaches everything inside it. Reading
`ColdfrontTheme.colors` outside any `ColdfrontTheme` fails with an error that says so, rather than
painting another app's colours ([Colour §6](spec/color.md#6-coldfronttheme)).

Material 3 is set up underneath from the same roles, so a stock Material widget an app still uses
matches; but Material is not part of the library's API, and a screen built from these roles and
components does not need it.

## Dark and light

The theme has a dark set and a light set. Dark is the default look of the apps and light is
first-class: `ColdfrontTheme` follows the system setting, and `darkTheme` overrides it.

```kotlin
ColdfrontTheme(darkTheme = settings.forceDark ?: isSystemInDarkTheme()) { … }
```

Every value, and where it came from, is listed in [Colour §7](spec/color.md#7-values). The theme's
roles, drawn in the default accent:

![The theme's roles, dark](screenshots/color/dark.png)
![The theme's roles, light](screenshots/color/light.png)

## Accents

An app may choose one accent; everything else stays the theme's. The accent fills primary
buttons, the FAB, checked toggles, checkboxes and radio buttons, selected chips, the selected
navigation indicator and progress.

| Accent | Starts from |
| --- | --- |
| `ColdfrontAccent.Blue` (the default) | the launcher icons' blue, `#1361A7` (`#5B9FE0` at night) |
| `ColdfrontAccent.Gold` | chores' light primary |
| `ColdfrontAccent.Green` | Interval Trainer's work green |
| `ColdfrontAccent.Pink` | chores' pink palette |
| `ColdfrontAccent.Teal` | Simple Stretch's primary |
| `ColdfrontAccent.Violet` | Vocabulary's placeholder violet |

```kotlin
ColdfrontTheme(accent = ColdfrontAccent.Green) { … }
```

Each accent has a dark and a light value, and every one of them reaches the contrast every
component needs in both modes — 4.5:1 for `onAccent` text on it, 3:1 for it on `bg` and on `chip` —
so no choice can make a control unreadable ([Colour §5](spec/color.md#5-contrast)). There is no way
to pass a colour of your own: a new accent is added to the set, where the tests check it. Every
accent, drawn:

![Every accent, dark](screenshots/color/accents-dark.png)
![Every accent, light](screenshots/color/accents-light.png)

`ColdfrontAccent.color(darkTheme)` gives an accent's colour, for an app that lets its user pick
one and shows the choices.

## Colours

The roles are semantic: a screen asks for "the accent" (`accent`) or "secondary text" (`dim`),
never for a hex value. What each of the fourteen roles is for is the table in
[Colour §1](spec/color.md#1-the-roles); the contrast the theme and every accent are held to is
[Colour §5](spec/color.md#5-contrast).

```kotlin
Box(Modifier.background(ColdfrontTheme.colors.chip)) {
    AppText("Goal met", color = ColdfrontTheme.colors.accent)
}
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
Typography is the same for every app, so it has a default even outside `ColdfrontTheme`; an app
that needs to change a style passes its own, a `copy` of the default:

```kotlin
ColdfrontTheme(typography = ColdfrontTypography.Default.copy(numericLarge = biggerClock)) { … }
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

The web package carries the same roles and values as CSS custom properties. Import `colors.css`
and use `var(--color-<role>)`; the dark set is on `:root`, `data-theme="light"` switches to the
light set, and `data-accent="<name>"` on the same element chooses an accent:

```css
@import "@derekwinters/coldfront-ui/colors.css";

body { background: var(--color-bg); color: var(--color-fg); }
```

```html
<html data-theme="light" data-accent="green">
```

`@derekwinters/coldfront-ui/colors` exports the same values to JavaScript: `dark` and `light`
(with the default accent), `accents` and `defaultAccent`. The type roles are
`--typography-<role>-<property>` and the spacing scale `--spacing-<step>`, from
`@derekwinters/coldfront-ui/tokens.css`; installing the package is in
[Getting started](getting-started.md#web-npm).
