# chores-web-android

**Accent:** `blue`

The chores Android client draws Material 3 widgets themed by `ChoresTheme`
(`ui/theme/ChoresTheme.kt`), which turns the household's palette from the backend's `/theme` API
into a Material `ColorScheme`. Its fixed values — spacing, radii, sizes, motion, the component
tier — come from the design-tokens Maven artifact (`com.derekwinters.chores:design-tokens:0.4.0`)
through the `DesignTokens` object, which `ui/theme/Tokens.kt` re-exports as `Space`, `Corner`,
`IconSize` and the rest. coldfront-ui replaces both halves: the colours with the shared theme every
app draws, in an accent, through `ColdfrontTheme`, and the fixed values with `ChoresTokens`
(`com.derekwinters.coldfront.ui.chores`), which carries design-tokens' objects under the same
names, values and types ([Tokens §8](../spec/tokens.md#8-chores-kotlin-constants)). So the app
can drop design-tokens.

## Add the dependency

Follow [Getting started](../getting-started.md#android-gradle). The app already declares a GitHub
Packages repository for design-tokens in `settings.gradle.kts`, with the same `gpr.user`/`gpr.key`
and `GITHUB_ACTOR`/`GITHUB_TOKEN` credentials; the coldfront-ui repository is a second one beside
it, with its own URL.

The app is newer than the library's floor in everything but Compose: it builds with AGP 9.2.1,
Kotlin 2.4.0, `minSdk` 33 and `compileSdk` 37, but its Compose BOM is 2024.06.00. The library
declares BOM 2024.12.01 as an `api` dependency, so Gradle resolves 2024.12.01 for the whole app.
Raise the app's own BOM to match in the same change, so the build file says what is resolved.

## The theme

Every app draws from the same curated palettes and accents ([Colour](../spec/color.md)). chores'
own accent is `blue`, the default (the launcher icon's blue, close to its dark primary `#3574B3`).
A household's theme chooses a library palette and an accent
([Colour §8](../spec/color.md#8-chores-palettes)); the app keeps holding the choice, from
`/theme`, and passes it to `ColdfrontTheme`.

| chores-web-android today | coldfront-ui |
| --- | --- |
| `ChoresTheme(themeOption) { … }` in `ui/ChoresApp.kt` | `ColdfrontTheme(accent = …, palette = …) { … }`, with both from the `ThemeOption` as below |
| A resolved `ThemeOption`: its nine hex colours to a `lightColorScheme`/`darkColorScheme`, light when the background's luminance is above 0.5 | `palette` and `accent` by the theme's `id`: `dark` → `ColdfrontPalette.Navy`; `light` → `ColdfrontPalette.Light`; `charcoal` → `ColdfrontPalette.Dark`; `paper` → `ColdfrontPalette.Paper` with `ColdfrontAccent.Gold`; `pink` → `ColdfrontPalette.Pink` with `ColdfrontAccent.Pink`; `frog` → `ColdfrontPalette.Frog` with `ColdfrontAccent.Green`; the rest in `ColdfrontAccent.Blue`. A custom theme (any other `id`): `ColdfrontPalette.Dark` or `.Light` by the same luminance rule (`darkTheme = parseHexColor(themeOption.background).luminance() <= 0.5f` with the default `System` palette), and `ColdfrontAccent.Default` |
| No theme yet (`themeOption == null`): `tokenDefaultColorScheme()`, design-tokens' dark set | `ColdfrontTheme(palette = ColdfrontPalette.Navy)`, chores' dark as its default dark |
| `LocalThemeOption.current?.success` / `.warning` / `.error` / `.primary` / `.secondary`, parsed at each call site | `ColdfrontTheme.colors.success` / `.warning` / `.destructive` / `.accent` / `.neutral` |
| `pointsColor()` | `ColdfrontTheme.colors.points` |
| `DesignTokens.ColorDark.SUCCESS`, `.WARNING` (`SettingsBanner.kt`, which becomes a `Banner` below, and `ActivityLogScreen.kt`) | `ColdfrontTheme.colors.success`, `.warning`, which follow the mode rather than staying dark |
| The theme screens' swatches (`ThemeOptionCard`, `ThemePreferenceScreen`) | the palette's and accent's colours, `ColdfrontAccent.theme(darkTheme, palette)`'s `bg`, `chip` and `accent`, if they show what a choice looks like |

What visibly changes ([Colour §7](../spec/color.md#7-values)): `frog`'s page goes from `#1B4D2E` to
a near-black green `#07140C` with `#183A22` cards; `paper`'s page is its white `#FBF9F5` with
`#F5F0E9` cards (its cream `#F0EDE6` becomes the divider colour); `dark` keeps its navy surfaces and
`pink` its white and pinks; `light` and `charcoal` become the library's Light and Dark. Text and
status colours are the library's for each mode in every palette (`charcoal`'s grey statuses and
`pink`'s and `frog`'s light reds go). The dark blue is `#5B9FE0` rather than `#3574B3`, with dark
text on it rather than white.

### What the Material widgets will see

`ColdfrontTheme` maps the roles onto Material 3 underneath, but not the way `ChoresTheme` does.
`ChoresTheme` set `surface` to the palette's `surface`, `surfaceVariant` to `surface2`, and
`secondary` and `tertiary` to `secondary` and `accent`. The library sets `surface` to `bg`,
`surfaceVariant` to `chip` (the palette's), and leaves `secondary` and `tertiary` at
Material's baseline. So while the screens are still Material widgets, those that read `surface`,
`secondary` or `tertiary` from Material's theme will change colour after the swap. Which ones do
depends on each widget's Material defaults, and this guide has not gone through them one by one:
compare the Roborazzi snapshots (`app/src/test/snapshots/`) before and after.

## The components

The app is built almost entirely from Material widgets. Those the library has a counterpart for:

| chores-web-android today | coldfront-ui |
| --- | --- |
| `AlertDialog` (17 uses, among them `CompleterPickerDialog`, `ChoreFiltersDialog`, the theme and user dialogs) | `AlertDialog`, where the body is text or a library input |
| `DatePickerDialog` with `DatePicker` (Next Due in `ChoreFormScreen`, `DateFilterField`'s start and end in `ActivityLogScreen`), from an ISO date or none, with OK and Cancel | `AlertDialog(title = label, confirmText = "OK", cancelText = "Cancel", onConfirm = { onValueChange(pending.toString()); showDatePicker = false }, …, content = { DatePicker(pending, { pending = it }, "Day", "Month", "Year") })`, with `pending` starting at `LocalDate.parse(value)` or, with no date or an unparseable one, today. The UTC-midnight millisecond conversion goes ([COMP-240](../spec/components.md#23-date-and-time-pickers)). A drum always shows a date, so there is no "no selection": OK with nothing set now sets the date shown, and Cancel still sets nothing. The chore form's Today has no third dialog action; a `TextButton("Today")` in the content can set `pending` to today, which OK then commits |
| `Switch` | `Toggle` |
| `FilterChip` | `ChoiceChips` |
| `TopAppBar` in `ChoresAuthenticatedScaffold` (`ChoresApp`): the household's name over the screen's label, the avatar in the navigation-icon slot, the bell and, on the chore list, Add chore | each screen's `ScreenHeader`, through its layout: `ListLayout(title = currentLabel, overline = appTitle ?: stringResource(R.string.app_name), actions = listOfNotNull(account, bell, addChore.takeIf { isChoresListScreen })) { … }` ([COMP-104](../spec/components.md#11-screen-header)). The screen's label becomes the title, in `Title`, and the household's name the overline above it, one line of `Meta` in `dim`, so the brand serif and its size tokens leave the bar. The avatar moves from the start to the first action: `ScreenHeaderAction.Icon(Icons.Filled.Person, "Account", onClick = { userMenuExpanded = true }, menu = ScreenHeaderMenu(userMenuExpanded, onDismissRequest = { userMenuExpanded = false }) { /* Signed in as, divider, Log out */ })` ([COMP-107](../spec/components.md#11-screen-header)); its letter in a `tertiary` circle is not an icon, so it becomes the person icon, the name staying in the menu's "Signed in as" line. Add chore is `ScreenHeaderAction.Icon(Icons.Filled.Add, stringResource(R.string.add_chore)) { navController.navigate("chores/new") }` |
| `IconButton`, and the app's `ChoreActionIconButton` (`ui/chores/ChoreListScreen.kt`) | `StatusIconButton` |
| `Button`, `OutlinedButton` | `PrimaryButton`, `SecondaryButton` |
| `TextButton` on a screen or in a dialog's content: History, Mark as read, Clear filters, Previous and Next (`ActivityLogScreen`, `AuthLogScreen`, `PointsLogScreen`), View full log, Check now, the settings rows that open another screen, the releases links, Retry (`AuthGateScreen`), Cancel on `ChoreFormScreen` and `LoginScreen`, Delete user and Delete theme | `TextButton(text, onClick, enabled = …)`, with `fg` text rather than Material's `primary` |
| `TextButton` with `textButtonColors(contentColor = error)`: Delete entry and its confirmation's Delete (`PointsLogScreen`) | `TextButton("Delete entry", …)`, which takes no colour (`destructive` text fails 4.5:1 on a dialog's `chip`), and the confirmation's Delete as `AlertDialog`'s affirmative with `isConfirmDestructive = true` |
| `TextButton` as an `AlertDialog`'s `confirmButton` and `dismissButton` | `AlertDialog`'s `confirmText` and `cancelText`: the affirmative is a filled `PrimaryButton` (`DestructiveButton` for a deletion) and Cancel is `dim` text |
| `TextButton` holding a count over a caption: Due now and Due soon (`DashboardScreen`) | not a text button: a tile, which stays the app's own with `DashboardUserCard` |
| `FloatingActionButton` | `FabIconButton` |
| `OutlinedTextField` for text: names, the server address (`KeyboardType.Uri` and a placeholder), the user and theme dialogs | `TextField`, with the `label` as its `contentDescription` and, where the screen needs a visible name, an `AppText` above it; `keyboardType` and `placeholder` carry over |
| `OutlinedTextField` for digits (every N days, day of month, month, the offline-alert days) | `NumberField` |
| `Checkbox` with its `Text` in a `Row`: `ChoreFiltersDialog`'s private `CheckboxRow` (the assignees), Every other week (`ChoreFormScreen`), Require authentication (`SetupScreen`) | `CheckboxRow(checked, onCheckedChange, label, enabled = …)`; the whole row takes the tap, so the dialog's own `CheckboxRow` and its `selectable` go. Setup's hint under the box stays an `AppText` |
| `RadioButton` rows stacked one per option: `ChoreFiltersDialog`'s `RadioRow`s (state, due within, enabled status, schedule and assignment type), `CompleterPickerDialog`'s people | one `RadioGroup(options, selectedIndex, onSelect)` per question, with its section label an `AppText` above it; an "All" choice is an option like any other |
| `RadioGrid` and `RadioGridCell` (`ChoreFormScreen`'s assignment and schedule types, three to a row), the Skip and Delay pair | `RadioGroup(…, columns = 3)` and `RadioGroup(listOf("Skip", "Delay"), …, columns = 2)`; `enabled = !isSaving` is the group's |
| `Divider(modifier = Modifier.padding(…))` between settings sections (`SettingsScreen`, `SettingsGeneralScreen`, `SettingsAuthScreen`, `SettingsAboutScreen`, `SettingsChoresScreen`, `SettingsNotificationsScreen`, `DataSettingsScreen`), `HorizontalDivider()` above an expanded chore's details (`ChoreListScreen`) | `HorizontalDivider(modifier = Modifier.padding(…))`, the same padding; it is `line` (`surface2`) instead of Material's baseline `outlineVariant`, so it is much fainter, faintest in the light set (1.03:1 on `background`), as chores' web app draws its lines |
| `Card` with `Modifier.clickable` and its content padded `Space.md` or `Space.lg`: the chore row (`ChoreListScreen`), the activity log entry, the points log entry, the dashboard's person (`DashboardScreen`) | `Card(modifier, onClick = …) { … }`, the padding dropped (the card pads `spacing.md`, 12dp, so the dashboard's 16dp cards draw tighter); the ripple follows the corners and the card is one button read by its text. The outer `padding` stays the caller's |
| `Card` without a click: `AuthLogRow`, the user rows (`UserManagementScreen`, whose edit area and delete button keep their own taps), `UserDetailScreen`'s stats and redemptions, `ChoresStatsPanel` | `Card(modifier) { … }`, the padding dropped; `surfaceVariant` (`surface2`) on the stats panel becomes `chip` (`surface`), the fill chores' web app gives cards |
| `ThemeOptionCard` (`ThemePreferenceScreen`) and `ThemeRow` (`ThemeAdminScreen`): a `Card` with `Modifier.clickable`, the chosen or active one lifted by a `shadow` | `Card(Modifier.fillMaxWidth(), onClick = …, selected = isChosen) { … }` holding the same name and swatches: flat, the chosen one outlined in `accent` instead of a shadow, and read as selected or not selected ([COMP-187, COMP-188](../spec/components.md#19-divider-and-card)). The swatches stay the app's; `ThemeRow`'s Copy and Edit buttons keep their own taps |
| `NotificationRow` (`NotificationLogScreen`): a `Card` with its own shape, an unread row filled `accent` at `unreadFillAlpha` with an `accent` bar at its start | `Card(Modifier.fillMaxWidth(), selected = notification.isUnread) { … }`: every row `chip` with the card's corners, an unread one outlined in `accent`, a visible change. The unread dot, the bold title and Mark as read stay, and say it to a screen reader (the card takes no tap); the bar, the fill and `notificationLogRowShape` go |
| `SettingsBanner(message, type)` (`SettingsAuthScreen`, `SettingsNotificationsScreen`, `DataSettingsScreen`): `error` or design-tokens' dark `success` at the tint opacity with a 1dp border and text in the same colour | `Banner(message, Modifier.padding(…), tone = if (type == BannerType.ERROR) BannerTone.Error else BannerTone.Success)`, in the same places: the resting fill with the tone's icon and `fg` text rather than a tint, which follows the mode, and announced when it appears ([§24](../spec/components.md#24-banner)). Delete `SettingsBanner` and `BannerType`; the `ErrorBanner` and `SuccessBanner` test tags move to the call sites' modifiers |
| `Card` with `elevation = Elevations.level2` and `Space.xl` padding: the `LoginScreen` and `SetupScreen` panels | `Card(Modifier.widthIn(max = Sizes.formMax)) { … }`: flat, padded 12dp, a visible change; or `FormLayout` if the screen moves to one |
| `CircularProgressIndicator(Modifier.align(Alignment.Center))` while a screen loads (`DashboardScreen`, `ChoreListScreen`, `ActivityLogScreen`, `AuthLogScreen`, `PointsLogScreen`, `UserManagementScreen`, `UserDetailScreen`, `ThemeAdminScreen`, `ThemePreferenceScreen`, `NotificationLogScreen` and every settings screen), and the bare one in `ChoreFormScreen` and above `DbReadinessGate`'s caption | `LoadingSpinner(Modifier.align(Alignment.Center))`, or `LoadingSpinner()`: the same 40dp, in `accent` on a `chip` track (Material drew no track), and announced as in progress ([COMP-194, COMP-195](../spec/components.md#20-progress-bar-and-loading-spinner)) |
| `CircularProgressIndicator(Modifier.padding(end = Space.sm))` in an expanded chore row in place of its action buttons (`ChoreListScreen`) | `LoadingSpinner(Modifier.padding(end = Space.sm))`; inside the chore row's `Card` its track is `bg` (COMP-192) |
| `CircularProgressIndicator` inside a `Button` before its label while a form saves or a login checks (`ChoreFormScreen`, `SettingsScreen`, `SettingsGeneralScreen`, `SettingsAuthScreen`, `SettingsAboutScreen`, `SettingsChoresScreen`, and at `IconSize.sm` in `LoginScreen`, `SetupScreen` and `AuthGateScreen`) | `PrimaryButton("Save", onClick, enabled = !isSaving)` with `if (isSaving) LoadingSpinner()` beside it in a `Row`: the library's buttons draw text only, so the spinner moves out of the button, at 40dp. Material drew it in `primary` on the `primary` fill, where it barely showed |
| `LinearProgressIndicator(progress, Modifier.fillMaxWidth(), color = trendColor(trend), trackColor = Color.Transparent)` in `DashboardScreen`'s `ProgressRow` | `ProgressBar(progress, Modifier.padding(top = Space.xs))`: `accent` on a `bg` track inside the person's `Card` (COMP-192). The bar takes no colour, so the trend stays on the value above it (`AppText(…, color = …)` in `success`, `warning` or `destructive`), and the bar no longer repeats it, a visible change |
| `DropdownMenu` and `DropdownMenuItem` in a `Box` with its trigger: the user menu under the avatar (`ChoresApp`, which moves into the header's account action, above), the state and due-within filters (`ChoreListScreen`) | `DropdownMenu(expanded, onDismissRequest = { expanded = false }) { … }` in the same `Box`, and `DropdownMenuItem(text, onClick = { …; expanded = false })`: the menu never closes itself, as before. A flat `chip` panel with a `dim` outline replaces Material's shadow ([COMP-200](../spec/components.md#21-dropdown-menu-and-select-field)); a filter's current value can be marked with `checked = value == current` |
| The user menu's "Signed in as" `Text` in `labelMedium` and `onSurfaceVariant`, its `HorizontalDivider()`, and Log out's `leadingIcon = { Icon(Icons.Filled.Logout, null) }` | `AppText("Signed in as …", role = TextRole.Meta, modifier = Modifier.padding(horizontal = ColdfrontTheme.spacing.lg, vertical = ColdfrontTheme.spacing.sm))`, the library's `HorizontalDivider()`, and `DropdownMenuItem(…, leadingIcon = Icons.Filled.Logout)`: the item takes the `ImageVector` and tints it `fg` |
| The assignee filter's items with `leadingIcon = if (checked) { CheckCircle } else null`, kept open across taps | `DropdownMenuItem(assignee, onClick = { … }, checked = assignee in filters.assignees)`: a check in `fg`, and the labels line up because an unchecked item keeps the slot; a screen reader hears a checkbox and its state, which the icon did not say. The menu stays open as before, since only the caller closes it |
| The assignee filter's placeholder item with `onClick = {}` when there are no assignees | `DropdownMenuItem("…", onClick = {}, enabled = false)`, drawn and announced as disabled |
| A read-only `OutlinedTextField` with `Modifier.clickable` over a `DropdownMenu`: Timezone (`SettingsGeneralScreen`) and Due Time Hour (`SettingsChoresScreen`); the `OutlinedButton` over one in `PollIntervalPicker` (`SettingsNotificationsScreen`) | `SelectField(options.map { it.displayLabel }, selectedIndex = options.indexOf(current), onSelect = { i -> draft = draft.copy(…) }, contentDescription = "Timezone")`, its visible name an `AppText` above as now. The field opens its own menu as wide as itself with the current value checked and closes it on a choice, so the `expanded` state, the `Box` and the swallowed-tap workaround go. `PollIntervalPicker`'s `"$minutes minutes"` fallback for a value not in the list has no place: a field shows one of its options |
| `NavigationBar` in `ChoresAuthenticatedScaffold`'s `bottomBar` (`ChoresApp`), a `NavigationBarItem` per visible destination with `selected = isCurrent(destination)` | `NavigationBarLayout(visibleDestinations.map { NavigationBarItem(stringResource(it.labelRes), it.icon, badge = …) }, selectedIndex = visibleDestinations.indexOfFirst(::isCurrent).takeIf { it >= 0 }, onSelect = { i -> navController.navigate(visibleDestinations[i].route) { … } }) { NavHost(…) }` around the `NavHost`: four or five items, none selected on Notifications. The layout insets the bar and consumes the bottom inset, so the `innerPadding` the `Scaffold` passed for the bar goes ([COMP-220](../spec/components.md#22-navigation-bar-and-badges)). The bar is `chip` (`surface`) with an `accent` (`primary`) indicator rather than Material's `surfaceContainer` and `secondaryContainer`. From 600dp wide (a tablet, a phone on its side) the same layout draws a rail down the start edge instead, a visible change from today's bar at every width ([COMP-231](../spec/components.md#22-navigation-bar-and-badges)) |
| The Chores item's `BadgedBox` with `Badge { Text(dueNowCount.toString()) }` and its `semantics { contentDescription = … }`, while `dueNowCount > 0` | `badge = if (dueNowCount > 0) Badge.Count(dueNowCount, stringResource(R.string.chores_due_now_badge_description, dueNowCount)) else null`: the description is required, the bare number is not read, and a count above 99 shows 99+ |
| The top bar's notification bell, an `IconButton` with the same `BadgedBox` while `notificationUnreadCount > 0` | a header action, `ScreenHeaderAction.Icon(Icons.Filled.Notifications, bellDescription, onClick = …, badge = if (notificationUnreadCount > 0) Badge.Count(notificationUnreadCount, badgeDescription) else null)` ([COMP-106](../spec/components.md#11-screen-header)) |
| `FilterGroupIconButton` (`ChoreListScreen`): an `IconButton` with a bare `Badge()` on the icon, tinted `primary`, while a filter in the group is set | `StatusIconButton(icon, contentDescription, onClick, badge = if (active) Badge.Dot("Filter set") else null)`: the dot needs a description, and the icon stays `fg` (the dot is the state) |
| The Even days only and Odd days only `RadioButton`s, where a tap on the selected one clears it | `RadioGroup(listOf("Even days only", "Odd days only"), selectedIndex = …, columns = 2, onSelect = { i -> … })`: a tap on the selected option is reported too (COMP-176), so the app keeps clearing it to `null`, and `selectedIndex = null` shows neither |

## The fixed values

chores-web-android reads 56 of `DesignTokens`' constants that are not colours, almost all in
`ui/theme/Tokens.kt` (`Space`, `Corner`, `IconSize`, `AvatarSize`, `Elevations`, `StrokeWidth`,
`Sizes`, `TokenAlpha`, `elevationForLevel`, `PillBadgeTokens`, `ChoreRowTokens`, `CardTokens`,
`TopBarTokens`, `NotificationTokens`, `pillShape` and the other shapes), and the rest in
`ui/ChoresApp.kt` (`Motion.DURATION_LG` and `SCALE_IN_START` for the navigation transitions, the
brand title's size and letter spacing).

| chores-web-android today | coldfront-ui |
| --- | --- |
| `import com.derekwinters.chores.tokens.DesignTokens` | `import com.derekwinters.coldfront.ui.chores.ChoresTokens` |
| `DesignTokens.Space`, `.Radius`, `.Stroke`, `.Elevation`, `.Motion`, `.Size`, `.Icon`, `.Avatar`, `.Alpha`, `.Typography`, `.Component` | `ChoresTokens.Space` … `ChoresTokens.Component`: the same constant names, values and types |
| `DesignTokens.ColorDark.*`, `.ColorLight.POINTS`, `.BRAND` | not carried: the colours come from `ColdfrontTheme.colors` (above), or `ColdfrontAccent.Blue.theme(darkTheme)` where a fixed set is meant outside composition |
| `DesignTokens.FontWeight` | not read by the app, so not carried |

`Tokens.kt` keeps its accessors and only changes where they read from, so nothing the app draws
changes. These are chores' own values: `ColdfrontTheme.spacing` is the shared scale the library's
components use, which differs from chores' `Space` (`xl` is 20 there, 24 here), so keep reading
`Space` from `ChoresTokens` on the app's own screens.

## Gaps

- **The text fields `TextField` does not cover** ([Text field](../spec/components.md#17-text-field)):
  the password fields in `LoginScreen` and `SetupScreen` (`PasswordVisualTransformation`; a password
  keyboard fails in `TextField`), the theme editor's `isError` on an invalid hex colour, and the
  read-only fields with a date-picker icon (`ChoreFormScreen`, `ActivityLogScreen`): the dialog
  they open is `AlertDialog` with a `DatePicker` (above), but the field itself, a date shown
  read-only with a calendar `IconButton` that opens it, stays the app's `OutlinedTextField`. The
  read-only fields that open a menu are `SelectField`s.
- **The navigation transitions**: the fade-through between destinations stays the app's
  `NavHost`'s, inside `NavigationBarLayout`.
- **Households' own themes.** The theme admin screens save palettes of any nine colours, which the
  curated palettes have no place for. Which palette and accent a saved custom theme maps to (the
  table above falls back by luminance), or whether the editor becomes a palette and accent
  picker, is a decision for chores' owner, with the backend's `/theme` API that stores them.
- **The app's own components**: `PillBadge`, `DashboardCard`, `DashboardUserCard`, the theme
  swatches and the theme admin editor stay the app's.

## Migration order

1. **The dependency and the BOM.** Add coldfront-ui beside design-tokens and raise the Compose BOM
   to 2024.12.01; build and compare the snapshots before anything else changes.
2. **The theme.** Replace `ChoresTheme`'s body with `ColdfrontTheme(accent = …, palette = …)`
   chosen from the `ThemeOption` as above, or `ColdfrontTheme(palette = ColdfrontPalette.Navy)`
   while no theme is resolved. Replace the
   `LocalThemeOption` colour lookups and `pointsColor()` with `ColdfrontTheme.colors`, then delete
   `tokenDefaultColorScheme`, `pointsColor` and `LocalThemeOption` (the theme screens still need
   `ThemeOption` itself, and `parseHexColor` for their swatches). Re-record the snapshots and look
   at every change, especially to surfaces.
3. **Controls the library covers**, screen by screen: toggles, chips, checkboxes and radio
   buttons (the filters and completer dialogs, the chore form's types and constraints), icon
   buttons, dialogs whose body is text or library inputs (the date pickers' dialogs among them), dividers, cards (the log rows, the
   chore rows, the dashboard and user cards, and the theme options, theme rows and notification
   rows as selected cards), the settings banners as `Banner`s, progress (the loading spinners, the saving
   buttons and the dashboard's points bars), and menus (the user menu, the chore-list filter
   menus, and the timezone, due-hour and poll-interval fields as `SelectField`s), the bottom
   navigation bar as `NavigationBarLayout` around the `NavHost`, the top bar as each screen's
   `ScreenHeader` (the account menu, the bell and Add chore as its actions), and the badges on its
   Chores item, the bell and the filter buttons.
4. **The fixed values and design-tokens.** Point `Tokens.kt`, `ChoresApp.kt` and their tests at
   `ChoresTokens` instead of `DesignTokens` (an import and a name, nothing else), move any
   remaining `DesignTokens.Color*` reads to the theme, then remove the design-tokens dependency
   and its GitHub Packages repository from `settings.gradle.kts`.
