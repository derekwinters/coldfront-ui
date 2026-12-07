# Simple Stretch

**Accent:** `teal`

Simple Stretch has no design system of its own: its screens are Material 3 widgets read straight
from `MaterialTheme`, themed by `StretchTheme` in `ui/theme/Theme.kt`. Of the Compose apps it has
the most to move and the most the library does not provide yet, so its migration is in two
phases: first the theme, which changes little on screen, then the screens, one at a time, as the
library's components cover them. It supports light and dark already.

## Its accent

Simple Stretch chooses `teal`, its own primary, `#7FD8C1` in dark and `#2E7D6B` in light:
`ColdfrontTheme(accent = ColdfrontAccent.Teal)`. Everything else becomes the shared theme, and that
is the visible change: the app no longer shows Material's baseline neutrals. Dark `bg` goes from
`#141218` to `#121212` and light from `#FEF7FF` to `#FAFAFA`, the purple-tinged surfaces, text
and outlines become plain greys, `recovery` (its peach tertiary, `#F0BD8B`/`#8A5A2B`) becomes the
theme's yellow (`#F5C518`/`#A78300`), `neutral` its grey, `destructive` the theme's red
(`#E53D39`/`#C62828` instead of `#F2B8B5`/`#B3261E`), and the ink on teal is `#121212` in dark
(was the deep purple `#381E72`) and `#FAFAFA` in light (was white) ([Colour §7](../spec/color.md#7-values)).

## Add the dependency

Follow [Getting started](../getting-started.md#android-gradle). The app is at the library's floor
(Kotlin 2.0.21, Compose BOM 2024.12.01, `minSdk` 26). Keep the app's own
`androidx.compose.material3` dependency while any screen still uses a Material widget: the library
uses Material 3 internally and does not expose it.

## The theme

| Simple Stretch today | coldfront-ui |
| --- | --- |
| `StretchTheme(darkTheme, dynamicColor) { … }` (`ui/theme/Theme.kt`), called in `MainActivity` | `ColdfrontTheme(ColdfrontAccent.Teal, darkTheme) { … }` |
| `LightColors`, `DarkColors` (`lightColorScheme`/`darkColorScheme` setting `primary`, `secondary`, `tertiary`) | the shared theme with the `teal` accent, which keeps `primary` and replaces `secondary`, `tertiary` and the Material baseline (above) |
| `MaterialTheme.colorScheme.primary`, `.onSurfaceVariant`, `.error`, … | `ColdfrontTheme.colors.accent`, `.dim`, `.destructive`, … |
| `MaterialTheme.typography.titleMedium`, `.bodyMedium`, … | `AppText(text, role = …)` in a [text role](../theming.md#typography) |

`ColdfrontTheme` sets up `MaterialTheme` underneath from the same roles, so the Material widgets
keep working after the first step. It maps only some of Material's slots, though: `primary`,
`onPrimary`, `background`, `onBackground`, `surface`, `onSurface`, `surfaceVariant`,
`onSurfaceVariant`, `outline`, `error` and `onError`. The rest — `secondary`, `tertiary`, the
`…Container` slots, `outlineVariant` — are Material's baseline values. Stretch reads several of
them, so these change colour when the theme is swapped:

- `colorScheme.tertiary` for today's bar and `outline`/`outlineVariant` for the gaps and the grid in
  `ui/trends/TrendCharts.kt`;
- `colorScheme.secondaryContainer` behind a highlighted row (`SessionRow`) in
  `ui/session/SessionScreen.kt`;
- `colorScheme.errorContainer` on `WarningCard` (which becomes a `Banner`, below) and `outline` on
  greyed text in `ui/home/HomeScreen.kt`;
- `primaryContainer` and `surfaceContainerHighest` in `GoalStepperControl` in
  `ui/goals/GoalsScreen.kt`.

The Material type scale is replaced too: `MaterialTheme.typography.bodyMedium` becomes the `Body`
role (16sp, from Material's 14) and `labelSmall` the `Meta` role (13sp, from 11), so text grows.

**Dynamic colour goes.** `StretchTheme` takes the wallpaper's colours on Android 12 and newer
unless `dynamicColor = false`, which only the tests and store screenshots pass. The library has
no dynamic colour: every app shows the same theme. After the switch the app looks like its store
screenshots on every device.

**Palettes.** The app can let its user choose a palette in its settings (it follows the system
between Dark and Light by default), holding the choice and passing `palette = …` to
`ColdfrontTheme`, with a `SelectField` or `RadioGroup` of `ColdfrontPalette` entries as the picker
([Theming](../theming.md#letting-the-user-choose)). Nothing requires it.

## The components

| Simple Stretch today | coldfront-ui |
| --- | --- |
| `Scaffold` with `TopAppBar` (every screen under `ui/`) | `ListLayout(title, back, action)`; the layouts apply the system-bar insets the `Scaffold` did. `ScheduleEditScreen` saves from a top-bar action, which `ScreenHeaderAction.TextAction("Save", …)` keeps in the header; `FormLayout` would move it to a `PrimaryButton` at the bottom, which is the app's choice |
| `ListItem` | `StockListItem(headline, supportingText, trailingContent)` |
| `Switch` (`SchedulesScreen`, `ScheduleEditScreen`) | `Toggle` |
| `FilterChip` (the days in `ScheduleEditScreen`, Week and Month in `TrendsScreens`) | `ChoiceChips`; seven day chips go in two rows (`columns = 4`) on a phone (decision 50 in #1) |
| `GoalStepperControl` in `ui/goals/GoalsScreen.kt` (`−` count `+` on a `Surface`) | `CountStepper(count, onCountChange, decrementDescription = "Fewer …", incrementDescription = "More …", range = 0..GoalStepper.MAX)`; the app maps the new count back to its `StepperTap` for `GoalStepper.plan` |
| `IconButton` | `StatusIconButton` |
| `StretchBottomBar` (`ui/TopTab.kt`): a `NavigationBar` of `NavigationBarItem`s with `icon`, `selectedIcon` and `alwaysShowLabel = true`, in `StretchNavHost`'s `Scaffold` `bottomBar`, shown with `AnimatedVisibility` while a tab's screen is current | `NavigationBarLayout(TopTab.entries.map { NavigationBarItem(it.label, it.icon, it.selectedIcon) }, selectedIndex = selected?.ordinal ?: lastTab.ordinal, onSelect = { onSelect(TopTab.entries[it]) }, barVisible = selected != null) { NavHost(…) }` around the navigation host ([COMP-220](../spec/components.md#22-navigation-bar-and-badges)). Labels are always shown. The layout insets the bar and consumes the bottom inset for the screens, so `BarScaffold`'s bar-height bookkeeping and `TabPane`'s padding go; the tab screens' own layouts end at the bar. The bar appears and disappears without the slide (`NavMotion.SHARED_AXIS_*`), a visible change; the screens' own transitions stay the app's. From 600dp wide (a tablet, a phone on its side) the same layout draws a rail down the start edge instead, a visible change from today's bar at every width ([COMP-231](../spec/components.md#22-navigation-bar-and-badges)) |
| `FloatingActionButton` (`StretchesScreen`) | `FabIconButton`, in `ListLayout`'s `bottomSlot` |
| `Button` ("Stretch now" in `HomeScreen`) | `PrimaryButton`, which is text only: the play icon goes |
| `OutlinedButton` | `SecondaryButton` (a dashed outline, not Material's solid one) |
| `TextButton` in a screen or a dialog's content: Skip today and Resume today (`HomeScreen`'s `TodayHeaderRow`), Delete stretch (`StretchEditDialog`) | `TextButton(text, onClick, enabled = …)`, with `fg` text rather than Material's `accent`. The action on `HomeScreen`'s `WarningCard` becomes the banner's action (below) |
| `TextButton` with an `Add` icon: New stretch… (`GoalsScreen`'s list, `ScheduleEditScreen`'s stretch picker) | `TextButton("+ New stretch…", …)`: the library's text buttons are text only, so the icon becomes a `+` |
| `TextButton` as a dialog's `confirmButton` and `dismissButton` | `AlertDialog`'s `confirmText` and `cancelText`: the affirmative is a filled `PrimaryButton` (`DestructiveButton` with `isConfirmDestructive` for Delete) and Cancel is `dim` text |
| `TextButton` in a `TopAppBar`'s `actions`: Save (`SessionScreen`, `ScheduleEditScreen`) | `ScreenHeaderAction.TextAction("Save", …)` |
| `OutlinedTextField` for text (the stretch's name and instructions in `StretchEditDialog`, the schedule's name in `ScheduleEditScreen`) | `TextField(value, onValueChange, contentDescription)`; the instructions take `singleLine = false, minLines = 2`. There is no floating `label`: it becomes the `contentDescription`, and the visible hint a `placeholder` ("Instructions (optional)") or an `AppText` above the field. Inside `AlertDialog` the field rests on `bg` (COMP-136) |
| `OutlinedTextField` for digits (the duration in `StretchEditDialog`, the minute past the hour in `ScheduleEditScreen`) | `NumberField`, which keeps digits itself; the minute's range check stays the app's, and its `isError` outline has no counterpart |
| `AlertDialog` (`StretchEditDialog`, `ScheduleEditScreen`) | `AlertDialog`, with `TextField` and `NumberField` in its `content` |
| `Checkbox` before a stretch's name in a clickable `Row` (`ScheduleEditScreen`'s stretch picker dialog) | `CheckboxRow(checked = s.id in selected, onCheckedChange = …, label = s.name)`: the whole row takes the tap, so the row's own `clickable` goes. Inside `AlertDialog` the box rests on `bg` (COMP-136) |
| `HorizontalDivider()` under each list row (`GoalsScreen`, `StretchesScreen`, `SchedulesScreen`, `SkipDaysScreen`, `SettingsScreen`, `SessionScreen`'s `SessionRow`) and between today's upcoming and past reminders (`HomeScreen`) | `HorizontalDivider()`, in `line` (Stretch's `outlineVariant` already) |
| `Card(Modifier.fillMaxWidth())` with a `Column` or `Row` padded 12dp: the daily score and `StatCard` (`TrendsScreens`), each reminder time (`ScheduleEditScreen`) | `Card(Modifier.fillMaxWidth()) { … }` (`Modifier.weight(1f)` for the stat cards), without the 12dp padding, which the card now applies (`spacing.md`); a `Row` inside keeps its own layout. The reminder card's `IconButton` becomes a `StatusIconButton` |
| `WarningCard(text, action, onAction)` (`HomeScreen`): a `Card` filled `errorContainer` with a warning icon, the text and a `TextButton`, as items of Home's list | `item { Banner(text, tone = BannerTone.Warning, action = BannerAction(action, onAction)) }`, the same two items (notifications off with Enable, exact alarms with Allow): `chip` with `warning`'s triangle and `fg` text instead of a red fill, and announced when it appears ([§24](../spec/components.md#24-banner)). Delete `WarningCard` |
| `LinearProgressIndicator(progress = { done / target }, Modifier.fillMaxWidth())` under each of the day's goals (`TrendsScreens`) | `ProgressBar(g.done.toFloat() / g.target)`, which fills the width itself and clamps the fraction: 4dp in `accent` on a `chip` track, filled from the start, without Material 1.3's gap and stop dot ([COMP-190](../spec/components.md#20-progress-bar-and-loading-spinner)); the count beside the name stays the app's text |
| `TimePickerDialog` (`ScheduleEditScreen`'s own: Material's `AlertDialog` holding `TimePicker(rememberTimePickerState(initial.hour, initial.minute, is24Hour))`) for From, Until and each reminder time | `AlertDialog(title, confirmText = "OK", cancelText = "Cancel", onConfirm = { onConfirm(pending) }, onDismissRequest = onDismiss, content = { TimePicker(pending, { pending = it }, "Hour", "Minute", "AM or PM") })`, with `var pending by remember { mutableStateOf(initial) }`. The clock dial becomes hour and minute drums with an AM/PM drum ([COMP-243](../spec/components.md#23-date-and-time-pickers)); `is24Hour` follows `DateFormat.is24HourFormat` by default, so that argument goes, and `LocalTime.of(state.hour, state.minute)` becomes `pending` |
| `DatePickerDialog` with `DatePicker` (`SkipDaysScreen`): today and later selectable, Skip disabled while nothing is selected | `AlertDialog(title = "Skip a day", confirmText = "Skip", cancelText = "Cancel", onConfirm = { viewModel.add(pending); picking = false }, …, content = { DatePicker(pending, { pending = it }, "Day", "Month", "Year", minDate = today) })`, `pending` starting at `today`. The calendar becomes day, month and year drums under the date in full ([COMP-240](../spec/components.md#23-date-and-time-pickers)); the UTC-midnight millisecond conversion and `SelectableDates` go, and Skip needs no `confirmEnabled`, since a drum always shows a date |
| `Checkbox` as a `ListItem`'s `leadingContent` (`SessionScreen`'s `SessionRow`, with the progress as supporting text) | `StockListItem(entry.name, supportingText = progressLabel(entry), trailingContent = { Checkbox(checked, { onToggle() }, contentDescription = entry.name) })`. `StockListItem` has no leading slot, so the box moves to the end of the row; the `secondaryContainer` highlight has no role (a gap, below) |

## Gaps

What Stretch uses that the library has no component for. Each stays a Material widget, inside
`ColdfrontTheme`, until the library has one.

- **The highlighted session row**: `SessionRow`'s `secondaryContainer` fill has no role and
  `StockListItem` no fill parameter; the row stays unhighlighted or keeps a fill of its own.
- **The bar's slide** in and out (`AnimatedVisibility` with `NavMotion`): `NavigationBarLayout` shows and hides the bar at once.
- **An extended FAB with a label**: `ExtendedFloatingActionButton` in `SchedulesScreen` and
  `SkipDaysScreen` (`FabIconButton` is icon only).
- **The goal ring.** `GoalRingImage` in `ui/home/HomeRing.kt` draws several arcs, one per goal;
  `ProgressRing` draws one arc and an optional outer ring.
- **The charts** in `ui/trends/TrendCharts.kt` and the widget's renderer
  (`widget/GoalRingRenderer.kt`, `WidgetPalette.kt`, `LauncherIconColors.kt`) are the app's own;
  the widget draws outside Compose and could read `ColdfrontAccent.Teal.theme(darkTheme)` for
  its colours, which this guide has not checked against the launcher icon's.

## Migration order

1. **The theme.** Replace `StretchTheme` with `ColdfrontTheme(ColdfrontAccent.Teal)` in
   `MainActivity`, and in the tests and store screenshots
   (`StretchTheme(darkTheme = …, dynamicColor = false)` becomes
   `ColdfrontTheme(ColdfrontAccent.Teal, darkTheme = …)`). Delete `ui/theme/Theme.kt`. Re-record
   the store screenshots and check the slots listed above.
2. **Reads of the theme.** Replace `MaterialTheme.colorScheme.*` with `ColdfrontTheme.colors.*` and
   `Text(style = MaterialTheme.typography.*)` with `AppText` roles, screen by screen. This is
   where the unmapped slots above get a role chosen for them.
3. **The bottom bar.** Replace `StretchBottomBar`, `BarScaffold` and `TabPane` with one
   `NavigationBarLayout` around the navigation host (above); keep `TopTab` for the routes, labels and
   icons. Do it before the screens, so each screen moved onto a layout already ends at the bar.
4. **The screens the library covers**: `SettingsScreen` (list rows and dividers), `GoalsScreen`
   (list rows, dividers and the stepper), `StretchesScreen` (list rows, dividers and FAB),
   `SchedulesScreen` (list rows, dividers and toggles; its extended FAB stays), each onto
   `ListLayout`.
5. **The rest** — `ScheduleEditScreen` (its checkboxes are `CheckboxRow`s and its time picker a
   `TimePicker` in `AlertDialog` now; its reminder cards are `Card`s now), `SessionScreen` (its checkboxes are `Checkbox`es now), `SkipDaysScreen` (its date picker a
   `DatePicker` in `AlertDialog`; its extended FAB stays), `HomeScreen`
   (its warning cards are `Banner`s now), `TrendsScreens` (its cards are `Card`s and its goal bars `ProgressBar`s now) and the dialogs — as the gaps above are filled. Remove the app's `material3`
   dependency when nothing imports it.
