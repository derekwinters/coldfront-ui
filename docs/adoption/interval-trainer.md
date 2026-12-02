# Interval Trainer

**Accent:** `green`

Interval Trainer builds its screens from its own `:designsystem` module
(`com.derekwinters.intervaltrainer.designsystem`), one of the two modules coldfront-ui was merged
from, and its ADR 0007 is where the library's rule that Material 3 stays an implementation detail
comes from. Adopting the library is a change of imports and of a few parameters, then deleting the
module. Unlike Simple Water, the app has no `AppText`: its screens draw words with Compose's
`BasicText` and literal sizes, which the library's text roles replace. The app is dark-only today.

## Its accent

Interval Trainer chooses `green`, its own work green, `#2ECC71` (`#1B7F44` in light):
`ColdfrontTheme(accent = ColdfrontAccent.Green)`. The theme is the neutral set the app already
ships, so nothing visibly changes. Without `accent` the app would take the default, the launcher
icon's blue, which is the owner's call; the ring's `Recovery` arc stays the theme's yellow either
way, since `recovery` does not follow the accent ([Colour §1](../spec/color.md#1-the-roles)).

## Add the dependency

Follow [Getting started](../getting-started.md#android-gradle). `:app` takes the dependency where it
now has `implementation(project(":designsystem"))`. The app is at the library's floor already
(Compose BOM 2024.12.01, `minSdk` 26, `compileSdk` 35).

## The theme

| Interval Trainer today | coldfront-ui |
| --- | --- |
| `AppTheme { … }` in `MainActivity.onCreate` and the screens' previews | `ColdfrontTheme(ColdfrontAccent.Green, darkTheme = true) { … }` |
| `AppTheme.colors`, `DesignSystemColors` (`DesignSystemColors.kt`) | `ColdfrontTheme.colors`, `ColdfrontColors` |
| `DesignSystemColors.work` | `accent` (the green; [Colour](../spec/color.md#7-values)) |
| `recovery`, `neutral`, `bg`, `fg`, `dim`, `line`, `chip`, `destructive` | the same names (`destructive` a shade lighter, `#E53D39` for `#E53935`, so the destructive button's text reaches 4.5:1; COLOR-014) |
| `AppTheme.spacing`, `Spacing` (`Spacing.kt`) | `ColdfrontTheme.spacing`, `Spacing`: the same six steps and values |
| `AppTheme.timerTypography.large` / `.stat` / `.inline` (`TimerTypography.kt`) | `ColdfrontTheme.typography.numericLarge` / `.numericStat` / `.numericInline`, or `NumericText(text, NumericRole.Large)` |
| `designSystemColorScheme` (`ColorSchemeMapping.kt`) | done inside `ColdfrontTheme` |
| `JetBrainsMono`, `res/font/jetbrains_mono_regular.ttf` | bundled in the library |

`darkTheme = true` keeps the app dark-only, which `MainActivity` assumes: it calls
`enableEdgeToEdge` with `SystemBarStyle.dark` for both bars. The theme has a light set
too; following the system setting means dropping `darkTheme = true` and choosing the bar styles to
match.

The code that maps an interval's kind to a colour — `IntervalKind.dotColor(colors)` in
`screens/editor/KindLabel.kt` and `ColorRole.toColor(colors)` in `screens/home/HomeScreen.kt` —
takes `ColdfrontColors` and reads `accent` where it read `work`.

**Palettes.** With `darkTheme = true` the app draws the Dark palette, as today. It can also let its
user choose a palette (Dark, Navy or Frog while it stays dark-only, every palette once it follows
the system), holding the choice in its settings and passing `palette = …` to `ColdfrontTheme`, with
a `SelectField` or `RadioGroup` of `ColdfrontPalette` entries as the picker
([Theming](../theming.md#letting-the-user-choose)); `palette.isDark(systemDark)` then picks the bar
styles. Nothing requires it.

## Text

The screens draw words with `BasicText(text, style = TextStyle(color = …, fontSize = …))` at
literal sizes from 10 to 15sp (`PresetEditorScreen.kt`, `RunningScreen.kt`, `KindLabel.kt`,
`RoundGeneratorDialog.kt`). Each becomes `AppText(text, role = …)` in one of the five
[text roles](../theming.md#typography), which bring their colour: `Meta` (13, `dim`) and `Body`
(16) or `BodyStrong` (16, bold) cover most of them. The 10, 12 and 12.5sp labels have no role of
their size, so those rows change size; which role each takes is a design choice for the app.

The countdown digits in `RunningScreen.kt` use `AppTheme.timerTypography.large.copy(fontSize =
RingDigitsSize)` (51sp). `ColdfrontTheme.typography.numericLarge.copy(fontSize = 51.sp)` is the
same, except that `numericLarge` now carries a 72sp line height (decision 35 in #1), so the copy
should set `lineHeight` too or the ring's centre will grow.

## The components

Change the import from `com.derekwinters.intervaltrainer.designsystem` to
`com.derekwinters.coldfront.ui`, then the call sites below.

| Component | Used in | What changes at the call site |
| --- | --- | --- |
| `PrimaryButton`, `SecondaryButton`, `DestructiveButton` | `HomeScreen`, `SummaryScreen`, `PresetEditorScreen` | nothing |
| `StatusIconButton`, `TransportIconButton` | `HomeScreen`, `RunningScreen` (`MuteButton` and the transport row) | nothing |
| `FabIconButton` | `HomeScreen` (new preset), in `ListLayout`'s `bottomSlot` | nothing; it is the library's own flat FAB rather than Material's `FloatingActionButton` (decision 44) |
| `Toggle` | `SettingsScreen`, `RoundGeneratorDialog` | nothing |
| `CountStepper(count, onCountChange)` | `RoundGeneratorDialog` | adds the required `decrementDescription` and `incrementDescription` (decision 48) |
| `DurationScrollPicker(minutes, seconds, onDurationChange)` | `PresetEditorScreen`, `RoundGeneratorDialog` | adds the required `minutesDescription` and `secondsDescription`; a drum stops at the ends of its range (decision 52) |
| `ListLayout(title, onBack = …, trailingAction = …)` | `HomeScreen`, `PresetEditorScreen`, `SummaryScreen`, `SettingsScreen` | `back = ScreenHeaderBack("Back", onBack)` and `action = …`: the module labelled the back arrow `"Back"` itself |
| `ScreenHeaderAction.Icon`, `.TextAction` | `HomeScreen` (Settings), `PresetEditorScreen` (Save) | nothing; the text action is drawn `fg` on `chip` (decision 54) |
| `FullBleedLayout` | `RunningScreen` | nothing |
| `FormLayout` | `FirstRunScreen` | nothing |
| `TextField(value, onValueChange, contentDescription)` | `PresetEditorScreen`, in place of the screen's own `NameField` | delete `NameField` and pass a `contentDescription` ("Preset name"); the name is drawn in `Body` rather than 15sp bold, and the cursor is `accent` rather than `work` (COMP-160) |
| `StockListItem` | `SummaryScreen`, `SettingsScreen` | nothing |
| `AlertDialog` | `RunningScreen` (stop), `PresetEditorScreen`, `RoundGeneratorDialog`, `CrashReportDialog` | nothing; the affirmative is a filled button, `DestructiveButton` when `isConfirmDestructive` (decision 59), and the round generator's stepper buttons and toggle rest on `bg` inside it, so they no longer vanish into the panel (COMP-136) |
| `ProgressRing(fraction, arcRole = …) { … }` | `RunningScreen`, in place of the screen's own `Ring` | delete `Ring`'s `Canvas`; pass the time remaining as `fraction` and the kind's colour role as `arcRole` (`WORK` → `ArcRole.Accent`, `RECOVERY` → `ArcRole.Recovery`, `NEUTRAL` → `ArcRole.Neutral`), with the kind label, digits and "of" line as the content, inside the `Box` whose `clearAndSetSemantics` gives the ring its one description today (SCREEN-034). The ring draws to fit the size it is laid out at, so in that 176dp `Box` (or given `Modifier.size(176.dp)`) it is 176dp across ([COMP-156](../spec/components.md#16-progress-ring)); its stroke keeps the library's 12dp rather than the app's 11dp. The track is `chip` rather than `line`, and an empty arc draws no dot ([COMP-150, COMP-154](../spec/components.md#16-progress-ring)) |

`ComponentGallery.kt` has no counterpart: the [component gallery](../components.md) shows every
component, and [Theming](../theming.md#accents) every accent.

## Gaps

- **The drag handle.** `screens/common/DragHandle.kt`, for reordering intervals, is the app's own.

## Migration order

1. Add the dependency beside `:designsystem` and switch `MainActivity` to
   `ColdfrontTheme(ColdfrontAccent.Green, darkTheme = true)`. Screens still on `:designsystem`
   read `AppTheme`'s defaults, which are the same dark values.
2. Move the screens one at a time: `SettingsScreen`, `FirstRunScreen`, `SummaryScreen`,
   `HomeScreen`, then `PresetEditorScreen` with `RoundGeneratorDialog` and `KindLabel`, and
   `RunningScreen` last, since it has the most literal text sizes and the ring.
3. Update the tests that import from `:designsystem` (`PresetEditorDeleteTest`, `KindLabelTest`,
   `RunningScreenSemanticsTest`).
4. Remove `:designsystem` from `settings.gradle.kts` and delete the module and its spec. The CI
   names it too: `pr.yml` and `release-candidate.yml` run
   `:designsystem:testDebugUnitTest --tests …DesignSystemConsistencyTest` and key a cache on
   `designsystem/build.gradle.kts`, and `screenshots.yml` refers to it. Re-record the app's
   screenshots and look at every change.
