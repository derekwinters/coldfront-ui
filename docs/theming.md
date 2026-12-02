# Theming

Every app draws from the same vocabulary — fourteen colour roles, five text roles and three
numeric roles, a six-step spacing scale — and a curated set of **palettes** gives the colour roles
their values, each palette the same in every app. What an app chooses, or lets its user choose, is
a palette and an **accent**, each from a short, contrast-checked set; with no choice it follows the
system between Dark and Light in the default accent, the blue of the apps' launcher icons. This page
is how to set that up; the specification pages it links to hold the exact behaviour and every
value.

## `ColdfrontTheme`

Wrap the app, or each activity's content, in `ColdfrontTheme`:

```kotlin
setContent {
    ColdfrontTheme {                     // the default accent; Dark or Light follows the system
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
a preview in another palette or accent, a screen forced dark — reaches everything inside it. Reading
`ColdfrontTheme.colors` outside any `ColdfrontTheme` fails with an error that says so, rather than
painting another app's colours ([Colour §6](spec/color.md#6-coldfronttheme)).

Material 3 is set up underneath from the same roles, so a stock Material widget an app still uses
matches; but Material is not part of the library's API, and a screen built from these roles and
components does not need it.

## Dark and light

The Dark and Light palettes are the system's pair. Dark is the default look of the apps and light
is first-class: by default `ColdfrontTheme` follows the system setting between them, and
`darkTheme` overrides it.

```kotlin
ColdfrontTheme(darkTheme = settings.forceDark ?: isSystemInDarkTheme()) { … }
```

Every value, and where it came from, is listed in [Colour §7](spec/color.md#7-values). Their
roles, drawn in the default accent:

![The theme's roles, dark](screenshots/color/dark.png)
![The theme's roles, light](screenshots/color/light.png)

## Palettes

A palette is every colour role but the accent: the surfaces (`bg`, `chip`, `line`) that give it
its character, and the inks and status colours, which are Dark's in every dark palette and Light's
in every light one, so `destructive` or `success` means the same colour wherever it appears. Beside
Dark and Light there are four more, made from chores' household themes:

| Palette | Mode | From |
| --- | --- | --- |
| `ColdfrontPalette.System` (the default) | the system's | Dark or Light, as the system is set |
| `ColdfrontPalette.Dark` | dark | the neutral set the apps shared |
| `ColdfrontPalette.Light` | light | its light mirror |
| `ColdfrontPalette.Frog` | dark | chores' `frog`: a near-black green with green fills |
| `ColdfrontPalette.Navy` | dark | chores' `dark`: navy |
| `ColdfrontPalette.Paper` | light | chores' `paper`: warm white with cream fills |
| `ColdfrontPalette.Pink` | light | chores' `pink`: white with pink fills |

```kotlin
ColdfrontTheme(palette = ColdfrontPalette.Navy) { … }
```

`darkTheme` only chooses between Dark and Light for `System`; any other palette is dark or light of
its own. Every palette goes with every accent, and each was moved, in lightness only, as far as it
had to so that every accent and every component passes in it
([Colour §7](spec/color.md#7-values)). Every palette, drawn in the default accent:

![Every palette](screenshots/color/palettes.png)

### Letting the user choose

The choice is the app's, like any input's value: the library draws the palette and the accent it
is given and stores nothing. An app that offers a choice keeps it in its own state and settings and
builds the picker from the existing components, by `displayName` (an English name; show your own
translation if you have one):

```kotlin
var palette by rememberSaveable { mutableStateOf(savedPalette) }

ColdfrontTheme(accent = accent, palette = palette) {
    SelectField(
        options = ColdfrontPalette.entries.map { it.displayName },
        selectedIndex = palette.ordinal,
        onSelect = { i -> palette = ColdfrontPalette.entries[i]; settings.savePalette(palette.name) },
        contentDescription = "Theme",
    )
}
```

A `RadioGroup` over the same list works as well, and `ColdfrontAccent.entries` the same way for the
accent. Save `entry.name` and read it back with
`ColdfrontPalette.entries.firstOrNull { it.name == saved } ?: ColdfrontPalette.Default`, so a name
the app no longer knows falls back to the default. `palette.isDark(systemDark)`
says whether the chosen palette is dark, for anything the app draws outside the theme, such as the
system bars' icons.

## Accents

An app may choose one accent; everything else stays the palette's. The accent fills primary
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

Each accent has a dark and a light value, used in dark and light palettes, and every one of them
reaches the contrast every component needs in every palette — 4.5:1 for `onAccent` text on it, 3:1
for it on `bg` and on `chip` — so no choice can make a control unreadable
([Colour §5](spec/color.md#5-contrast)). There is no way to pass a colour of your own: a new accent
or palette is added to the set, where the tests check it. Every accent, drawn in Dark and Light:

![Every accent, dark](screenshots/color/accents-dark.png)
![Every accent, light](screenshots/color/accents-light.png)

`ColdfrontAccent.color(darkTheme)` gives an accent's colour, for an app that lets its user pick
one and shows the choices, and `ColdfrontAccent.theme(darkTheme, palette)` the whole set as a plain
value, for drawing outside composition (an app widget).

## Colours

The roles are semantic: a screen asks for "the accent" (`accent`) or "secondary text" (`dim`),
never for a hex value. What each of the fourteen roles is for is the table in
[Colour §1](spec/color.md#1-the-roles); the contrast every palette and accent are held to is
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
and use `var(--color-<role>)`; Dark is on `:root` (and `data-theme="dark"`), `data-theme` with a
palette's name (`light`, `frog`, `navy`, `paper`, `pink`) switches to it, and `data-accent="<name>"`
on the same element chooses an accent. Following the system is the app's: set `data-theme="light"`
when `prefers-color-scheme` is light.

```css
@import "@derekwinters/coldfront-ui/colors.css";

body { background: var(--color-bg); color: var(--color-fg); }
```

```html
<html data-theme="paper" data-accent="gold">
```

`@derekwinters/coldfront-ui/colors` exports the same values to JavaScript: `dark` and `light`
(with the default accent), `themes` (every palette's `mode` and `colors`, in the default accent),
`accents` and `defaultAccent`. The type roles are
`--typography-<role>-<property>` and the spacing scale `--spacing-<step>`, from
`@derekwinters/coldfront-ui/tokens.css`; installing the package is in
[Getting started](getting-started.md#web-npm).
