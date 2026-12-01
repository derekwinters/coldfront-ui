# chores-web-android

**Brand:** `chores`

The chores Android client draws Material 3 widgets themed by `ChoresTheme`
(`ui/theme/ChoresTheme.kt`), which turns the household's palette from the backend's `/theme` API
into a Material `ColorScheme`. Its fixed values — spacing, radii, sizes, motion, the component
tier — come from the design-tokens Maven artifact (`com.derekwinters.chores:design-tokens:0.4.0`)
through the `DesignTokens` object, which `ui/theme/Tokens.kt` re-exports as `Space`, `Corner`,
`IconSize` and the rest. coldfront-ui replaces the colour half of that today. The rest of the
design-tokens artifact has no Kotlin counterpart in coldfront-ui (decision 25 in #1), so the app
keeps that dependency until it does.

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

| chores-web-android today | coldfront-ui |
| --- | --- |
| `ChoresTheme(themeOption) { … }` in `ui/ChoresApp.kt` | `ColdfrontTheme(colors) { … }`, with `colors` as below |
| A resolved `ThemeOption`: its nine hex colours to a `lightColorScheme`/`darkColorScheme`, light when the background's luminance is above 0.5 | `ColdfrontColors.fromChoresPalette(background, surface, surface2, primary, secondary, accent, success, warning, error)` after `parseHexColor` (`ui/theme/ColorHex.kt`) on each; it picks the text roles by the same luminance rule ([Theming](../theming.md#chores-runtime-palette)) |
| No theme yet (`themeOption == null`): `tokenDefaultColorScheme()`, design-tokens' dark set | `ColdfrontBrand.Chores.dark` |
| `LocalThemeOption.current?.success` / `.warning` / `.error` / `.primary` / `.secondary`, parsed at each call site | `ColdfrontTheme.colors.success` / `.warning` / `.destructive` / `.accent` / `.neutral` |
| `pointsColor()` | `ColdfrontTheme.colors.points` (chosen by the same luminance rule) |
| `DesignTokens.ColorDark.SUCCESS`, `.WARNING` (`SettingsBanner.kt`, `ActivityLogScreen.kt`) | `ColdfrontTheme.colors.success`, `.warning`, which follow the household's theme rather than staying dark |

The roles map onto chores' tokens as decision 28 in #1 and
[Colour](../spec/color.md#chores-chores) set out: `bg` is `background`, `chip` is `surface`,
`line` is `surface2`, `accent` is `primary`, `recovery` is chores' `accent`, `neutral` is
`secondary`, `destructive` is `error`. chores' light `error` is `#CD2B2B` rather than
design-tokens' `#d32f2f`, which no text colour reaches 4.5:1 on (COLOR-014, TOK-066); the light
preset and coldfront-ui's `paper` palette both carry it. A palette from `/theme` keeps its own
`error`, so a backend still serving design-tokens' `paper` draws `#d32f2f` until its copy of the
palette is updated.

### What the Material widgets will see

`ColdfrontTheme` maps the roles onto Material 3 underneath, but not the way `ChoresTheme` does.
`ChoresTheme` set `surface` to the palette's `surface`, `surfaceVariant` to `surface2`, and
`secondary` and `tertiary` to `secondary` and `accent`. The library sets `surface` to `bg`,
`surfaceVariant` to `chip` (the palette's `surface`), and leaves `secondary` and `tertiary` at
Material's baseline. So while the screens are still Material widgets, those that read `surface`,
`secondary` or `tertiary` from Material's theme will change colour after the swap. Which ones do
depends on each widget's Material defaults, and this guide has not gone through them one by one:
compare the Roborazzi snapshots (`app/src/test/snapshots/`) before and after.

## The components

The app is built almost entirely from Material widgets. Those the library has a counterpart for:

| chores-web-android today | coldfront-ui |
| --- | --- |
| `AlertDialog` (17 uses, among them `CompleterPickerDialog`, `ChoreFiltersDialog`, the theme and user dialogs) | `AlertDialog`, where the body is text or a library input |
| `Switch` | `Toggle` |
| `FilterChip` | `ChoiceChips` |
| `TopAppBar` | `ScreenHeader`, through a screen layout |
| `IconButton`, and the app's `ChoreActionIconButton` (`ui/chores/ChoreListScreen.kt`) | `StatusIconButton` |
| `Button`, `OutlinedButton` | `PrimaryButton`, `SecondaryButton` |
| `FloatingActionButton` | `FabIconButton` |
| `OutlinedTextField` for text: names, the server address (`KeyboardType.Uri` and a placeholder), the user and theme dialogs | `TextField`, with the `label` as its `contentDescription` and, where the screen needs a visible name, an `AppText` above it; `keyboardType` and `placeholder` carry over |
| `OutlinedTextField` for digits (every N days, day of month, month, the offline-alert days) | `NumberField` |

## Gaps

- **The text fields `TextField` does not cover** ([Text field](../spec/components.md#17-text-field)):
  the password fields in `LoginScreen` and `SetupScreen` (`PasswordVisualTransformation`; a password
  keyboard fails in `TextField`), the theme editor's `isError` on an invalid hex colour, and the
  read-only fields with a trailing icon that open a date picker or a menu (`ChoreFormScreen`,
  `ActivityLogScreen`, the settings screens), which are pickers and menus rather than text.
- **Radio buttons, menus and date pickers**: `RadioButton`, `DropdownMenu`, `DatePicker` and
  `DatePickerDialog`, and the app's own `DateFilterField` and `PollIntervalPicker`.
- **Progress**: `CircularProgressIndicator` (29 uses, mostly loading states) and
  `LinearProgressIndicator`.
- **Navigation and badges**: the `NavigationBar` with `BadgedBox`/`Badge` counts in
  `ui/ChoresApp.kt`, and `FilterGroupIconButton` in `ChoreListScreen.kt`, an icon button with a
  badge dot (`StatusIconButton` has no badge).
- **A borderless text button**: `TextButton`, 74 uses.
- **The design-tokens tiers beyond colour.** `Tokens.kt`'s `Space` (`none` … `xxxl`), `Corner`,
  `IconSize`, `AvatarSize`, `Elevations`, `StrokeWidth`, `Sizes`, `TokenAlpha`,
  `elevationForLevel`, the component tokens (`PillBadgeTokens`, `ChoreRowTokens`, `CardTokens`,
  `TopBarTokens`, `NotificationTokens`, `pillShape`) and `DesignTokens.Motion` (the navigation
  transitions in `ChoresApp.kt`) have no Kotlin output in coldfront-ui. chores' values are all in
  the web package (`@derekwinters/coldfront-ui/chores`), but the library's generated Kotlin is
  internal. `ColdfrontTheme.spacing` is the shared scale, which differs from chores' `space` at
  `xl` (20, not 24) and has none of `none`, `xxs` or `xxxl`
  ([Tokens §5](../spec/tokens.md#5-the-chores-brand)).
- **The app's own components**: `PillBadge`, `DashboardCard`, `DashboardUserCard`,
  `ThemeOptionCard` and the theme admin screens stay the app's.

## Migration order

1. **The dependency and the BOM.** Add coldfront-ui beside design-tokens and raise the Compose BOM
   to 2024.12.01; build and compare the snapshots before anything else changes.
2. **The theme.** Replace `ChoresTheme`'s body with `ColdfrontTheme` over
   `fromChoresPalette(…)`, or `ColdfrontBrand.Chores.dark` while no theme is resolved. Replace the
   `LocalThemeOption` colour lookups and `pointsColor()` with `ColdfrontTheme.colors`, then delete
   `tokenDefaultColorScheme`, `pointsColor` and `LocalThemeOption` (the theme screens still need
   `ThemeOption` itself, and `parseHexColor` for their swatches). Re-record the snapshots and look
   at every change, especially to surfaces.
3. **Controls the library covers**, screen by screen: toggles, chips, icon buttons, dialogs whose
   body is text.
4. **design-tokens** stays until its non-colour tiers have a home; removing it is a later step.
