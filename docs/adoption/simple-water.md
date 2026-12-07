# Simple Water

**Accent:** `blue`

Simple Water already builds its screens from a design system of its own, the `:designsystem`
module (`com.derekwinters.water.designsystem`), which is one of the two modules coldfront-ui was
merged from. Adopting the library is mostly a change of imports and of a few parameters, then
deleting the module. The app is dark-only today.

## Its accent

Simple Water takes the default accent, `blue`: `ColdfrontTheme { … }` with no `accent`. The theme
is the neutral set the app already ships, so its background, text, surfaces and every other role
are unchanged. What visibly changes is the blue in dark mode: the app's `#1361A7` reaches only
2.4:1 on `chip` and 2.9:1 on `bg`, so the accent is `#5B9FE0`, the launcher icon's own night blue
(a lighter blue of the same hue), and the ink on it is the theme's `#121212` rather than `fg`, so
primary buttons, toggles and selected chips are a lighter blue with dark text, and so are the
history bars and the "Goal met" text (`HistoryScreen`, `HomeScreen`).
The light mode keeps `#1361A7` ([Colour §7](../spec/color.md#7-values)).

## Add the dependency

Follow [Getting started](../getting-started.md#android-gradle): the GitHub Packages repository goes
in `settings.gradle.kts` beside `google()` and `mavenCentral()` (the app sets
`FAIL_ON_PROJECT_REPOS`, so it cannot go anywhere else), and `:app` takes the dependency where it
now has `implementation(project(":designsystem"))`. The app is already at the library's floor
(Kotlin 2.0.21, Compose BOM 2024.12.01, `minSdk` 26, `compileSdk` 35).

## The theme

| Simple Water today | coldfront-ui |
| --- | --- |
| `AppTheme { … }` in `MainActivity.onCreate` | `ColdfrontTheme(darkTheme = true) { … }` |
| `AppTheme.colors`, `DesignSystemColors` (`AppTheme.kt`, `DesignSystemColors.kt`) | `ColdfrontTheme.colors`, `ColdfrontColors`: the same ten roles, plus `onAccent`, `success`, `warning` and `points` |
| `AppTheme.spacing`, `Spacing` (`Spacing.kt`) | `ColdfrontTheme.spacing`, `Spacing`: the same six steps and values |
| `AppTheme.numericTypography.large` / `.stat` / `.inline` (`NumericTypography.kt`) | `ColdfrontTheme.typography.numericLarge` / `.numericStat` / `.numericInline` |
| `designSystemColorScheme` (`ColorSchemeMapping.kt`) | done inside `ColdfrontTheme`; not part of the API |
| `JetBrainsMono`, `res/font/jetbrains_mono_regular.ttf` | bundled in the library as `coldfront_jetbrains_mono_regular` |

`darkTheme = true` keeps the app dark-only, which `MainActivity` also assumes: it calls
`enableEdgeToEdge` with `SystemBarStyle.dark` for both bars. The theme has a light set
too ([Colour](../spec/color.md#7-values)); following the system setting instead means
dropping `darkTheme = true` and choosing the bar styles to match.

`WaterNavHost` paints `AppTheme.colors.bg` behind the nav host in a `Box`; that becomes
`ColdfrontTheme.colors.bg`, or goes, since every layout paints `bg` itself.

### The widget

The home-screen widget reads the theme outside composition: `widget/WaterWidget.kt` takes
`DesignSystemColors.Default` and `Spacing.Default`, and `widget/CupBitmap.kt` takes
`DesignSystemColors` as a parameter. Those become `ColdfrontAccent.Default.theme(darkTheme = true)` (a plain
`ColdfrontColors` value, readable anywhere) and `Spacing.Default`. `WaterWidget.kt` also loads the
font as `com.derekwinters.water.designsystem.R.font.jetbrains_mono_regular`; the library's copy is
`com.derekwinters.coldfront.ui.R.font.coldfront_jetbrains_mono_regular`. The specification
names that resource as the font the library bundles ([Typography §2](../spec/typography.md#2-the-font)),
not as an API for apps to read, so the app may prefer to keep its own copy for the widget.

**Palettes.** With `ColdfrontTheme(darkTheme = true)` the app draws the Dark palette, as today.
It can also let its user choose a palette — Dark, or the other dark ones, Navy and Frog, or every
palette once it has a light mode — by holding the choice in its settings and passing
`palette = …` to `ColdfrontTheme`, with a `SelectField` or `RadioGroup` of `ColdfrontPalette`
entries as the picker ([Theming](../theming.md#letting-the-user-choose)). The widget's set is then
`ColdfrontAccent.Default.theme(darkTheme = true, palette = chosen)`. Nothing requires it.

## The components

Every component the app imports from `:designsystem` has a library counterpart of the same name.
Change the import from `com.derekwinters.water.designsystem` to `com.derekwinters.coldfront.ui`,
then the call sites below.

| Component | Used in | What changes at the call site |
| --- | --- | --- |
| `AppText`, `TextRole` | every screen | nothing; `color` and `textAlign` default to `Unspecified` rather than `null` |
| `NumericText(text, style = AppTheme.numericTypography.stat)` | `HomeScreen`, `HistoryScreen`, `FirstRunScreen` | takes a role: `NumericText(text, NumericRole.Stat)` |
| `PrimaryButton` | `HomeScreen` | nothing |
| `SecondaryButton` | `HomeScreen`, `HistoryScreen`, `FirstRunScreen` | nothing |
| `StatusIconButton` | `HomeScreen` | nothing |
| `Toggle` | `SettingsScreen`, `RemindersScreen` | nothing; it also takes `enabled` |
| `ValueStepper` | `RemindersScreen` | nothing |
| `ChoiceChips` | `SettingsScreen`, `RemindersScreen`, `FirstRunScreen` | nothing; chips are now 48dp tall (decision 50 in #1) |
| `NumberField` | `HomeScreen`'s `CustomAmountDialog`, `SettingsScreen`'s `WeightDialog`, `GoalDialog`, `SizesDialog` | nothing; it also takes `imeAction` and `onImeAction` |
| `ListLayout(title, onBack = …, trailingAction = …)` | `HomeScreen`, `HistoryScreen`, `SettingsScreen`, `RemindersScreen` | `back = ScreenHeaderBack(contentDescription, onClick)` and `action = …` |
| `FormLayout` | `FirstRunScreen` | nothing (it passes no header action; the parameter is now `headerAction`) |
| `ScreenHeaderAction.Icon` | `HomeScreen` (Settings) | nothing |
| `StockListItem` | `SettingsScreen`, `RemindersScreen` | nothing; drawn without Material's `ListItem`, at the same heights |
| `AlertDialog` | `HomeScreen`, `SettingsScreen` | nothing; the affirmative is now a filled button (decision 59 in #1) |
| `UndoBar` | `HomeScreen`, in `ListLayout`'s `bottomSlot` | nothing; the 5-second timer stays the app's (`LaunchedEffect(removed)`) |
| `ProgressRing` | `HomeScreen` | nothing; ticks without an outer ring, or a NaN fraction, now fail ([COMP-152](../spec/components.md#16-progress-ring)) |

The back button's description moves to the caller: the module's `ScreenHeader` labelled it
`"Back"` itself, and `ScreenHeaderBack` takes a non-blank `contentDescription`, so each screen
passes `ScreenHeaderBack("Back", onBack)` (or a translated string).

`ComponentGallery.kt` and the `@Preview`s in the module have no counterpart: the
[component gallery](../components.md) on this site shows every component, and [Theming](../theming.md#accents) every accent.

## What will look different

The library settled the points where Simple Water and Interval Trainer disagreed, and fixed a few
contrast failures; the [decisions](../decisions.md) say why. On Simple Water's screens:

- The destructive button's text is dark on the red, whichever of `fg` and `bg` contrasts more
  (decision 41), and the red is a shade lighter, `#E53D39` for `#E53935`, so that text reaches
  4.5:1 ([Colour](../spec/color.md), COLOR-014). Primary buttons are unchanged: Water's `onAccent`
  is its `fg`.
- The header is always 72dp tall, its title one line cut short with an ellipsis rather than
  wrapping, and its text action is `fg` on a `chip` fill (decisions 54, 55; [COMP-100](../spec/components.md#11-screen-header)).
- The undo bar's action is `fg`, not `accent` (decision 60).
- Text rows grow slightly: the text roles now have line heights (decision 35).
- The secondary button's dashed outline is drawn inside the button (decision 43), and disabled
  controls are at 0.38 opacity (decision 42).
- In the settings and custom-amount dialogs, the `NumberField`s and the unselected chips rest on
  `bg`, so they show a box on the dialog's `chip` panel where the app drew none
  ([Alert dialog](../spec/components.md#14-alert-dialog), COMP-136).

## Gaps

- **`HistoryScreen`'s bar chart** is drawn by the app itself and stays the app's.
- **`widget/CupBitmap.kt`** draws the cup on an Android `Canvas`; it only reads colours from the
  library.

## Migration order

1. Add the dependency beside `:designsystem` and switch `MainActivity` to
   `ColdfrontTheme(darkTheme = true)`. Both modules can be on the classpath
   at once, since their packages differ; screens still on `:designsystem` read `AppTheme`'s
   defaults, which are the same dark values but for the lighter blue.
2. Move the screens one at a time, smallest first: `RemindersScreen`, `HistoryScreen`,
   `FirstRunScreen`, `SettingsScreen`, `HomeScreen`.
3. Move the widget (`WaterWidget.kt`, `CupBitmap.kt`) to `ColdfrontAccent.Default.theme(darkTheme = true)`.
4. Remove `:designsystem` from `settings.gradle.kts` and delete the module with its tests
   (`ColorSchemeMappingTest`, `DesignSystemColorsTest`) and its spec, `docs/spec/design-system.md`,
   replacing references to it with links to this site. Re-record the app's screenshots and look at
   every change against the list above.
