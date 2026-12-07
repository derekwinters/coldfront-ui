# Road Trip

**Accent:** `blue`

Road Trip (roadtrip-android) has no design system of its own: its screens are Material 3 widgets
read straight from `MaterialTheme`, themed by `RoadTripTheme` in `ui/theme/Theme.kt`, whose two
colour schemes are Material's baseline values written out by name (`ui/theme/Color.kt`, AND-018 and
AND-019 in its spec). Everything sits inside one shell, `ui/AppShell.kt`: a
`NavigationSuiteScaffold` over the five tabs (Journal, Map, Games, Checklist, Trip) and a
`Scaffold` whose one `CenterAlignedTopAppBar` serves every screen. It supports light and dark
already, and its user already chooses between them in Settings. Like Simple Stretch it has the most
to move and the most the library does not provide yet, so its migration is in two phases: first the
theme, then the screens, as the library's components cover them.

## Its accent

Road Trip takes the default accent, `blue`: `ColdfrontTheme { … }` with no `accent` (or
`accent = ColdfrontAccent.Blue`). Its launcher icon is the map pin in `#1361A7` with a `#818589` dot
(`res/drawable/ic_launcher_foreground.xml`, held there by `LauncherIconPaletteTest`), which is the
default accent's light value as it is; the dark value is `#5B9FE0`, the icons' night blue
([Colour §7](../spec/color.md#7-values)). Nothing in the app's theme is blue today: its primary is
Material's baseline purple, so choosing an accent to match its theme would mean a violet, and
matching its icon means the blue.

That makes the accent the largest visible change. Material's purple goes everywhere `primary` was
read: `#6750A4` with white ink in light becomes `#1361A7` with `#FAFAFA` ink, and `#D0BCFF` with
`#381E72` ink in dark becomes `#5B9FE0` with `#121212` ink. That is the buttons and chips, the
section headers (`SectionHeader`), the online icon, "Your turn" and "active", the checklist's
entered states, the highlighted leg, and the boards' `3.dp` selected and on-turn borders
(`Boards.kt`).

Everything else becomes the shared theme. Dark `bg` goes from `#141218` to `#121212` and light from
`#FEF7FF` to `#FAFAFA`; the purple-tinged surfaces, text and outlines become plain greys; and the
error red becomes `destructive`, `#E53D39`/`#C62828` instead of `#F2B8B5`/`#B3261E`
([Colour §7](../spec/color.md#7-values)).

## Add the dependency

Follow [Getting started](../getting-started.md#android-gradle): the GitHub Packages repository goes
in `settings.gradle.kts` beside `google()` and `mavenCentral()` (the app sets
`FAIL_ON_PROJECT_REPOS`, so it cannot go anywhere else), and `:app` takes the dependency. The app is
at the library's floor already (Kotlin 2.0.21, Compose BOM 2024.12.01, `minSdk` 26, `compileSdk`
35). Keep the app's own `androidx.compose.material3` dependency while any screen still uses a
Material widget: the library uses Material 3 internally and does not expose it. The `core` build
is untouched: it holds no UI.

## The theme

| Road Trip today | coldfront-ui |
| --- | --- |
| `RoadTripTheme(themeMode) { Surface { … } }` in `MainActivity.onCreate` | `ColdfrontTheme(palette = …) { … }`, with the palette from the theme preference (below); the `Surface` goes, since every layout paints `bg` |
| `AppLightColorScheme`, `AppDarkColorScheme` and the 72 values in `Color.kt` they are built from | the shared theme with the `blue` accent (above); `Color.kt` keeps only the board palette |
| `colorSchemeFor(theme)` | done inside `ColdfrontTheme`; not part of the API |
| `MaterialTheme.colorScheme.primary`, `.onSurfaceVariant`, `.error`, … | `ColdfrontTheme.colors.accent`, `.dim`, `.destructive`, … |
| `MaterialTheme.typography.titleMedium`, `.bodyMedium`, `.labelSmall`, … | `AppText(text, role = …)` in a [text role](../theming.md#typography) |
| `BoardColors`, `LightBoardColors`, `DarkBoardColors`, `LocalBoardColors` (`BoardColors.kt`) | stay the app's: board squares and piece inks are not roles. `RoadTripTheme`'s provider moves next to `ColdfrontTheme`, choosing by `palette.isDark(isSystemInDarkTheme())` |

**The theme preference is a palette.** Settings already offers Light, Dark and System
(`ThemeChoices`, ANDSET-007), one choice per device kept in DataStore, and resolves it with
`ThemeResolver` (ANDSET-008). Those are three of the library's palettes: `ThemeMode.LIGHT` is
`ColdfrontPalette.Light`, `DARK` is `ColdfrontPalette.Dark` and `SYSTEM` is
`ColdfrontPalette.System`, the default, which follows the system between the two. So the root
becomes `ColdfrontTheme(palette = themeMode.toPalette())`, and `ThemeResolver` is needed only for
what the app draws outside the theme, the board palette, which `palette.isDark(systemDark)` answers
the same way ([Theming](../theming.md#letting-the-user-choose)). The app can stop there. It can
also offer every palette (Frog, Navy, Paper and Pink beside the three) by storing
`ColdfrontPalette.name` instead of its own `ThemeMode`, with a `SelectField` or `RadioGroup` of
`ColdfrontPalette.entries` as the picker; that changes ANDSET-007's three options, so it is the
owner's call, and nothing requires it.

`ColdfrontTheme` sets up `MaterialTheme` underneath from the same roles, so the Material widgets
keep working after the first step. It maps only some of Material's slots: `primary`, `onPrimary`,
`background`, `onBackground`, `surface`, `onSurface`, `surfaceVariant` (to `chip`),
`onSurfaceVariant` (to `dim`), `outline` (to `line`), `error` and `onError`. The rest are
Material's baseline values, which are what Road Trip's `Color.kt` holds already, so they keep their
colours exactly; what changes is that they are now purple and pink beside a blue accent and grey
surfaces. The app reads several of them:

- `primaryContainer`: the spotted bingo cells (`BingoCellBox`, which become selected cards,
  below), the last move on the tic-tac-toe,
  ultimate and Four in a Row boards (`LastMoveShade.MARK_FILL`), and the last guessed hangman key;
- `secondaryContainer`: the `Avatar` circle, the between-trips strip (`TripStrip` in
  `AppShell.kt`, which becomes an `Info` banner, below) and a finished board's cells;
- `tertiary` and `tertiaryContainer`: a board's winning cells and line, the staged-move shade
  (`StagedMoveShade.STAGED_MOVE`), the journal's "syncing…" and Settings' GPS warning;
- `errorContainer`: `OfflineBanner` and the map's error strip, which become `Error` banners (below).

And `outline` is now `line`, a divider's colour: the checklist's not-yet-entered state icon and the
outlines of an ultimate board's sub-boards fade (`dim` is the role for an icon that must be
seen).

The Material type scale is replaced too: `headlineMedium` becomes the `Title` role (20sp, from
Material's 28: "Who are you?" and "Enter server address" shrink), `bodyMedium` the `Body` role (16sp,
from 14) and `labelSmall` the `Meta` role (13sp, from 11), so most text grows.

**Edge to edge.** `MainActivity` does not call `enableEdgeToEdge`; the shell's `Scaffold` keeps the
content out of the system bars. The library's layouts paint `bg` behind the bars and inset their
content themselves, so the activity calls `enableEdgeToEdge()` before `setContent` once the shell
is on them, and nothing in the app pads for the bars.

## The components

| Road Trip today | coldfront-ui |
| --- | --- |
| `NavigationSuiteScaffold` over the five `TopDestination`s (`AppShell`): a bottom bar on a phone, a navigation rail on a tablet (AND-004) | `NavigationBarLayout(destinations.map { NavigationBarItem(it.label, it.icon) }, selectedIndex = destinations.indexOfFirst { it.routePattern == currentRoute }.takeIf { it >= 0 }, onSelect = { navigate(destinations[it]) }) { NavHost(…) }` ([COMP-220](../spec/components.md#22-navigation-bar-and-badges)). Five tabs is the bar's most; a detail route (a board, Settings, trip history) selects none and keeps the bar, as today. On a phone it is a bottom bar; from 600dp wide (a tablet, a phone on its side) the same call draws a rail down the start edge ([COMP-231](../spec/components.md#22-navigation-bar-and-badges)), which is AND-004 as it stands: Material's compact width class ends at 600dp too. The layout decides from its own width, so the app passes nothing for it and needs no window-size class. Because the activity handles orientation and size changes itself, the `NavHost` keeps its state when the form changes, as the library holds the content in one place in both forms. The rail's items are those of the bar (its 64dp-wide indicator rather than Material's 56dp), at the top, the first beside the screen's header. The fade-through and shared-axis transitions (AND-011) stay the `NavHost`'s |
| The shell's one `CenterAlignedTopAppBar`, titled by `titleFor(route)` under the active trip's "On the road: …" (ANDTRIP-009), with `OnlineBadge` and a Settings `IconButton` | each screen's own header, from its layout: `ListLayout(title = "Journal", overline = tripBarLabel?.let { "On the road: $it" }, actions = listOf(ScreenHeaderAction.Icon(Icons.Filled.Refresh, "Refresh") { … }, ScreenHeaderAction.Icon(Icons.Filled.Settings, "Settings") { … })) { … }` ([COMP-104](../spec/components.md#11-screen-header)). The overline is one line of `Meta` in `dim` above the title, cut short when long, as ANDTRIP-009 asks; it is no longer `primary`. The title is start-aligned rather than centred, and one line with an ellipsis, as now. A header holds up to three actions, so the screen-specific actions join Settings in it (below). `OnlineBadge` is a status, not a button, and the header draws only buttons: the online state goes into the overline's text ("On the road: … · Offline"), or a `Badge.Dot("Offline")` on Settings or Refresh, or stays with `OfflineBanner` alone, which already says it (the owner's call) |
| The journal's and the lobby's Refresh, an `IconButton` in a row of its own under the top bar, beside a `titleMedium` repeat of the screen's name ("Family journal", "Games") | an action in the screen's header beside Settings, `ScreenHeaderAction.Icon(Icons.Filled.Refresh, "Refresh", onClick = …, enabled = !refreshing)`; the row and its repeated title go |
| `Scaffold` around the five tabs and the detail screens | the layouts: `ListLayout` for a list of like items (Checklist, Trip, trip history, Games, Settings), `GridLayout` for a grid of them (Bingo, the profile picker, below), `FormLayout` for one step (`ServerSetupScreen`, `FirstRunSetup`), and `FullBleedLayout` holding a `ScreenHeader` for a screen that is neither (Map, a board, Replay, and Journal with its composer under the list) |
| `LazyVerticalGrid(GridCells.Adaptive(minSize = 72.dp))` in `BingoScreen`, padded 12dp with 6dp gaps, its leaderboard, section headers and log spanning `maxLineSpan`, under the shell's top bar and `OfflineBanner` | `GridLayout("Bingo", minCellWidth = 72.dp, back = …, banner = if (!online) ScreenBanner("Offline — showing the saved card", BannerTone.Error) else null) { item(span = { GridItemSpan(maxLineSpan) }) { … }; items(section.cells, key = { it.stateCode }) { BingoCellBox(it) } }` ([COMP-270](../spec/components.md#26-grid-layout)). The `item`/`items` calls and their spans move across unchanged. The columns still follow the width: four of 76dp on a 360dp phone (today four of 79dp), and the width beside the rail on a tablet, eight at 760dp ([COMP-271](../spec/components.md#26-grid-layout)). The padding becomes 16dp and the gaps 8dp, the library's, with no parameter for either ([COMP-272](../spec/components.md#26-grid-layout)). The offline banner is the layout's, not scrolled with the grid; the history variant's load error stays a full-row item |
| `ProfileGrid`: `LazyVerticalGrid(GridCells.Adaptive(minSize = 140.dp))` with 16dp gaps inside the picker's 24dp-padded `Column`, under "Who are you?" and its Server address `IconButton`, then an Add family member `TextButton` | while the grid shows, `GridLayout("Who are you?", minCellWidth = 140.dp, actions = listOf(ScreenHeaderAction.Icon(Icons.Filled.Settings, "Server address") { showServerDialog = true })) { items(profiles, key = { it.id }) { Card(Modifier.fillMaxWidth(), onClick = { container.selectProfile(it) }) { … } }; item(span = { GridItemSpan(maxLineSpan) }) { TextButton("Add family member", …) } }`: the heading becomes the header's title and the settings button its action. Two columns of 160dp on a phone, with 8dp gaps rather than 16dp. The loading, unreachable and first-run states are not grids: a `FullBleedLayout` with the same header for the spinner and the unreachable actions, and `FirstRunSetup` its `FormLayout` |
| No back button on the detail routes (the system back only) | optionally `back = ScreenHeaderBack("Back") { navController.popBackStack() }` on Board, Replay, Bingo, trip history and Settings; the trip history's "All trips" `TextButton` becomes its back |
| `SectionHeader` (`ui/common/Ui.kt`: `titleMedium` in `primary`) | `AppText(text, role = TextRole.Section)`, the library's section label (13sp bold in `dim`), or `AppText(text, role = TextRole.BodyStrong, color = ColdfrontTheme.colors.accent)` to stay as it is; the app's choice |
| `SingleChoiceChips` (`ui/common/Ui.kt`, AND-013): a `FlowRow` of `FilterChip`s with a check on the selected one | `ChoiceChips(options.map(label), isSelected = { options[it] == selected }, onToggle = { onSelect(options[it]) })`: the theme (three), the role (Kid, Parent) and the game mode (two) fit one row; the six game types go in rows of `columns = 2` in the new-game dialog. Chips are equal widths and 48dp tall, the selected one an `accent` fill with no check, which AND-013 in the app's spec describes and has to change with it |
| `Switch` (Settings' tracker, `ConfigTuningForm`'s `SwitchRow`s, `ProfileAdminSection`'s open creation, the board's "Confirm move before making it", the new-game dialog's dictionary) | `Toggle(checked, onCheckedChange, contentDescription = …)`; a labelled row is a `StockListItem(label, trailingContent = { Toggle(…) })` |
| `IconButton` (the journal's Post, the map's Move up, Move down and Remove, Edit in `ProfileAdminSection`, the profile picker's server address) | `StatusIconButton(icon, contentDescription, onClick)` |
| `IconButton` for Step back, Play/Pause and Step forward (`ReplayScreen`) | `TransportIconButton` |
| `FloatingActionButton` with `Add` (`GamesScreen`'s New game) | `FabIconButton(Icons.Filled.Add, "New game", …)` in `ListLayout`'s `bottomSlot`; the list's `FAB_CLEARANCE_DP` padding stays the app's |
| `Button` (Retry and Create profile on the profile picker, Continue on server setup) | `PrimaryButton`, or `FormLayout`'s one primary action |
| `TextButton` on a screen or a card: Open, Join, Accept, Spectate and Replay (`GameRow`), Load older entries, Past trips, Plan the next trip, the planned-trip card's three actions, End leg, Save server address, Save tuning, Switch profile, Add profile, Add family member, Confirm and Cancel on the board | `TextButton(text, onClick, enabled = …)`, with `fg` text rather than Material's `primary`. A screen's one main action can be a `PrimaryButton` instead, such as Save tuning or the board's Confirm |
| `TextButton` with an `Add` icon: Address / coordinates (`DestinationPanel`) | `TextButton("+ Address / coordinates", …)`: the library's text buttons are text only |
| `TextButton` as a dialog's `confirmButton` and `dismissButton` (every dialog in `TripDialogs.kt`, the stop-name, plate, resign, end-leg, server, member and profile dialogs) | `AlertDialog(title, confirmText, onConfirm, onDismissRequest, cancelText = …)`: the affirmative is a filled `PrimaryButton` and the dismissal (Cancel, Not yet, Keep it, Keep going) `dim` text. Delete plan and Remove (a spotted plate) take `isConfirmDestructive = true`; Save stays disabled while a name is blank with `confirmEnabled`. A dialog with a sentence and a field, such as `StartTripDialog`, puts both in `content`, since the dialog takes `text` or `content`, not both. The plate's detail dialog shows only Close when the plate cannot be removed: `confirmText = "Close"` with no `cancelText` |
| `OutlinedTextField` for text (the composer, server address, stop name, trip name, approximate start, address search, destination name, latitude and longitude, word or phrase, member name, avatar) | `TextField(value, onValueChange, contentDescription)`. There is no floating `label`: it becomes the `contentDescription`, and the visible hint a `placeholder` ("Write something…", "http://…") or an `AppText` above the field. The server address keeps `keyboardType = KeyboardType.Uri`; latitude and longitude stay text fields, since `NumberField` keeps only digits and a coordinate has a sign and a point. `supportingText` (the composer's count, the hangman word's "Looks good") becomes an `AppText` in `Meta` under the field. Inside `AlertDialog` the field rests on `bg` (COMP-136) |
| `OutlinedTextField` for whole numbers (`ConfigTuningForm`'s ping interval and minimum city population) | `NumberField(value, onValueChange, contentDescription, suffix = "s")`; the radii and the stop duration are decimals and stay `TextField`s with `keyboardType = KeyboardType.Decimal`. The bounds check stays the app's (`ConfigBounds`) |
| The planned start, free text ("~ early August", ANDTRIP-006) | a `TextField`, as now: it is not a date, so `DatePicker` does not apply |
| `RadioButton` rows with an `Avatar` (the new-game dialog's "Challenge who?") | `RadioGroup(otherProfiles.map { it.name }, selectedIndex, onSelect)`; the options are text, so the avatars go |
| `Card` holding text (the journal's rows, the trip and trip-history summaries, `GameRow`, the bingo entry, a past trip's journal entries, the planned-trip card, the map's status overlay) | `Card(Modifier.fillMaxWidth()) { … }` without the 12dp or 16dp padding, which the card now applies (`spacing.md`); with `onClick` (a journal row that opens a target, a past trip) the whole card is one button. A journal stop's long press to copy its coordinates stays the app's `combinedClickable` on the card's modifier |
| `OutlinedCard` (`LegCard`), the highlighted leg with a `2.dp` `primary` border | `Card(Modifier.fillMaxWidth(), selected = highlighted) { … }`: a `chip` fill with no outline, and the highlighted leg a `2.dp` `accent` outline, as now ([COMP-187](../spec/components.md#19-divider-and-card)). The card takes no tap, so the outline is for the eye; the leg's "en route" says it to a screen reader |
| `BingoCellBox`: a `Card` filled `primaryContainer` when spotted and `surfaceVariant` when not, `enabled` only when it can be spotted | `Card(Modifier.aspectRatio(1f), onClick = if (cell.spotted \|\| cell.canSpot) onClick else null, selected = cell.spotted) { … }`: every cell `chip`, a spotted one outlined in `accent` and read as selected ([COMP-188](../spec/components.md#19-divider-and-card)). A cell that cannot be spotted takes no tap and is not dimmed. The card pads `spacing.md` (12dp) rather than the cell's 4dp, which leaves a cell of `GridLayout`'s four 76dp columns on a 360dp phone 52dp for the state code and the name |
| `OfflineBanner(text)` at the top of Journal, Checklist, Trip, trip history, Games, Board and Bingo: an `errorContainer` strip | on a `ListLayout` screen (Checklist, Trip, trip history, Games), `banner = if (!online) ScreenBanner("Offline — showing the saved checklist", BannerTone.Error) else null`: under the header, not scrolled with the list ([COMP-124](../spec/components.md#13-screen-layouts)); on a `GridLayout` screen (Bingo), its `banner` likewise; on a `FullBleedLayout` screen (Journal, Board), `Banner(text, tone = BannerTone.Error)` under its `ScreenHeader`. It is the resting fill with `destructive`'s icon and `fg` text, the card's corners and the screen's margin, rather than a full-width red strip, and it is announced when it appears ([§24](../spec/components.md#24-banner)) |
| The map's offline freshness label, an `errorContainer` `Surface` over the map's bottom edge | `Banner("Offline — $label", Modifier.align(Alignment.BottomCenter).padding(…), tone = BannerTone.Error)` in the map's `FullBleedLayout`; it is as wide as it is allowed rather than as its text |
| `TripStrip`, "No active road trip." with a parent's New trip `TextButton`, a `secondaryContainer` strip in the shell above every screen | `ScreenBanner(strip.banner, BannerTone.Info, BannerAction("New trip") { … }.takeIf { strip.newTripLinkVisible })` as each screen's `banner`, the offline banner taking its place while offline (starting a trip needs the server). The text wraps rather than ending in an ellipsis |
| `PrimaryTabRow` with Active and Finished `Tab`s (`GamesScreen`, ANDGAME-021), under the "Games" row and the offline banner, above the list | the lobby's `ListLayout(title = "Games", …, tabs = ScreenTabs(listOf("Active", "Finished"), selectedTab.ordinal) { selectedTab = LobbyTab.entries[it] }) { when (selectedTab) { … } }` ([COMP-266](../spec/components.md#25-tabs)): under the header and the offline banner, staying put while the list scrolls, as now. `selectedTab` stays plain `remember` state, so the lobby still opens on Active every time; a tap on the selected tab is reported too, which sets the same value. The tabs look like tabs, not chips: the selected label bold over an `accent` underline as wide as it, every label `fg`, and a `line` rule under the row. Switching tabs now shows the other list from its top rather than at the old scroll position. The `FAB_CLEARANCE_DP` padding and the shared refresh stay the app's |
| `PullToRefreshBox(isRefreshing = refreshing, onRefresh = { refresh() })` around the lobby's `LazyColumn` (`GamesScreen`, ANDGAME-010) | the lobby's `ListLayout(…, refresh = ScreenRefresh(refreshing, onRefresh = { refresh() }, actionLabel = "Refresh games")) { … }` ([§28](../spec/components.md#28-pull-to-refresh)). `refreshing` and the one `refresh()` stay the app's, shared with the header's Refresh action (keep it, disabled while refreshing: it is the refresh for anyone who cannot pull), and an offline reload that returns at once still draws no spinner. The pull is Material's (half the finger's travel, 80dp to refresh); the indicator comes down from under the tabs as a flat `chip` disc with a `dim` outline around an `accent` ring, rather than Material's shadowed container, and does not animate back. A screen reader also finds Refresh games among the title's actions |
| `Slider` over `0f..moveCount.toFloat()` (`ReplayScreen`'s scrubber), rounding the value to a move and seeking on every change | `Slider(value = session.index, onValueChange = { playing = false; session.pause(); session.seek(it); version++ }, range = 0..session.moveCount, contentDescription = "Move")` ([§27](../spec/components.md#27-slider)), still shown only when there is at least one move (its range needs two values). The value is the move itself, so the `roundToInt()` goes; it still reports on every move the thumb passes, so the board follows the finger. The track is 4dp with a round thumb rather than Material 1.3's 16dp track and bar handle, and a screen reader hears "Move, 12" rather than a percentage and steps one move at a time. The `padding(horizontal = 8.dp)` can go: the track is already inset by half the thumb |
| `CircularProgressIndicator` (a board and a replay loading, the profile picker loading) | `LoadingSpinner()` |
| The checklist's state, city and stop rows: a clickable `Row` of an icon, the name and its dates | `StockListItem(headline, supportingText = …, trailingContent = { … })` with the app's `clickable`, or `combinedClickable` for a stop's "Name this stop", on its `modifier`. `StockListItem` has no leading slot, so the entered and not-entered icons and the stop's place icon move into the text or the trailing content |
| `ProfileAdminSection`'s rows: an `Avatar`, the name and an Edit `IconButton` | `StockListItem(profile.name, supportingText = role, trailingContent = { StatusIconButton(Icons.Filled.Edit, "Edit ${profile.name}", …) })`; the avatar has no slot |
| `Text(…, color = MaterialTheme.colorScheme.error)` for an error (a failed load, a trip error, a bounds error) | `AppText(…, color = ColdfrontTheme.colors.destructive)` |
| Settings' GPS warning in `tertiary` | `AppText(…, role = TextRole.Meta, color = ColdfrontTheme.colors.warning)` |

## Gaps

What Road Trip uses that the library has no component for. Each stays the app's, or a Material
widget inside `ColdfrontTheme`, until the library has one.

- **The online icon.** `OnlineBadge` is a status drawn in the top bar with no action behind it;
  the header draws only buttons ([COMP-105](../spec/components.md#11-screen-header)), so the
  online state moves into the overline's text, a badge on an action, or the offline banner alone
  (above). ANDTRIP-009 and the app's spec of the bar change with it.
- **The planned-trip card above the screens.** It sits in the shell, above the `NavHost`, with
  `TripStrip` (which becomes each screen's banner, above); the screen layouts each start at the top
  of the window with their own header, so something drawn above them has to pad for the status bar
  itself. It could move into the screens instead (the journal's list, say), which changes
  ANDTRIP-006; moving `TripStrip` into the screens' banners changes ANDTRIP-001.
- **A list with a docked bottom bar.** The journal's composer sits under its list; `ListLayout`'s
  bottom slot draws over the list in a corner, for a FAB or an undo bar, so the journal is a
  `FullBleedLayout` of a `ScreenHeader`, its `LazyColumn` and the composer.
- **The avatar.** `Avatar`, an emoji on a `secondaryContainer` circle, stays the app's, recoloured
  from the theme's roles; `StockListItem` and `RadioGroup` have no place for it.
- **The boards.** `Boards.kt` draws every board itself and stays the app's, with `BoardColors`. Its
  highlights read Material slots that are no roles (`primaryContainer`, `secondaryContainer`,
  `tertiary`, `tertiaryContainer`); the board palette, which exists for colours with no role, is
  their natural home. The hangman keyboard's keys are `OutlinedButton`s, the last guess filled
  `primaryContainer`; `SecondaryButton` is dashed and takes no fill, so the keys stay the app's.
- **The map.** osmdroid's `MapView` in an `AndroidView`, its markers (`res/drawable/ic_map_*.xml`)
  and its breadcrumb's paint are the app's own; the markers' green, red and blue are not the theme's.
- **A field's error.** `TextField` has no `isError`; the hangman word's and the tuning form's
  errors are `AppText` in `destructive` under the field.

## Migration order

1. **The theme.** Replace `RoadTripTheme` with `ColdfrontTheme(palette = themeMode.toPalette())` in
   `MainActivity`, providing `LocalBoardColors` beside it from `palette.isDark(isSystemInDarkTheme())`
   so `NoRawColorLiteralsTest`'s AND-019 check still finds the system flag read only in the theme
   package. Delete the colour schemes and their values from `Color.kt` and `Theme.kt`, and
   `AppThemeTest`'s scheme tests; keep its board-palette tests. Amend AND-018 and AND-019 in the
   app's spec: the theme is no longer Material's baseline.
2. **Reads of the theme.** Replace `MaterialTheme.colorScheme.*` with `ColdfrontTheme.colors.*` and
   `Text(style = MaterialTheme.typography.*)` with `AppText` roles, screen by screen. This is where
   the unmapped slots above get a role chosen for them, and the boards' highlights a place in
   `BoardColors` (`BoardShadeColorsTest` moves with them).
3. **The shell.** Decide where the online state goes and the planned-trip card (the gaps above), move
   `TripStrip` into the screens' `banner`, then put `NavigationBarLayout`
   around the `NavHost`, call `enableEdgeToEdge()`, and drop the `Scaffold`s. AND-004 holds
   unchanged: a bar below 600dp, a rail from there up, with the same destinations; its manual check
   on a tablet now sees the library's rail. Do it before the screens, so each screen moved onto a
   layout already ends at the bar or begins beside the rail.
4. **The screens the library covers**: `ServerSetupScreen` and `FirstRunSetup` (`FormLayout` and a
   `TextField`), `SettingsScreen` with `ConfigTuningForm` and `ProfileAdminSection` (list rows,
   toggles, fields and chips), `ChecklistScreen`, `TripScreen` and `TripsScreen` (list rows and
   cards, `LegCard` selected, and the offline banner as the layout's `banner`), and every dialog in
   `TripDialogs.kt`, each onto `ListLayout` or `AlertDialog`.
5. **The rest** — `JournalScreen` (its composer under the list), `MapScreen`, `GamesScreen` (its
   tabs become the layout's `tabs`, its `PullToRefreshBox` the layout's `refresh`), `CreateGameDialog`, `BoardScreen` (its toggle, spinner and buttons;
   the boards stay), `ReplayScreen` (its transport buttons and the slider), `BingoScreen` and
   `ProfilePickerScreen` (each a `GridLayout`, the bingo cells selected cards) — as the gaps above are filled. Remove
   the app's `material3` and `material3-adaptive-navigation-suite` dependencies when nothing imports
   them, and `SingleChoiceChips`, `OfflineBanner` and `SectionHeader` from `ui/common/Ui.kt` when
   nothing calls them.
