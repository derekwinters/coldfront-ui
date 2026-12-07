# Components

Every component the library has, with what it is for and how it looks in the Dark and Light
palettes, in the default accent (every palette and every accent is on
[Theming](theming.md#palettes)). The images are the committed Roborazzi reference images that every pull request is verified
against ([Android build](spec/build.md#2-pull-request-gates)), so the gallery shows what the
code draws today, not a mock-up. Each component links to its specification, which has its full
signature and behaviour.

What every component shares: it reads colours, spacing and type only from
[`ColdfrontTheme`](theming.md), so it takes the app's palette and accent without being told; it is at least
48dp to touch whatever it draws; it is drawn at 0.38 opacity when disabled, with its size
unchanged; and wherever what it draws is not a label a screen reader can read — an icon, a glyph, a
toggle — it requires a non-blank description. An input is controlled: it draws the value it is
given and reports only what the user did. A dialog or a menu never closes itself: it reports, and
the caller stops showing it ([Components](spec/components.md#invariants)).

## Buttons

Four text buttons for the actions of a screen, and three icon buttons. Each sheet shows them
enabled, then disabled, with `TextButton` once on `bg` and once on a `chip` panel, as in a
dialog's content.

![buttons, dark](screenshots/components/buttons/dark.png)
![buttons, light](screenshots/components/buttons/light.png)

### `PrimaryButton`

The single primary action of a screen — Start, Save: `onAccent` text on an `accent` fill.
[Spec](spec/components.md#2-buttons)

### `SecondaryButton`

An optional or additive action — `+ Interval`, Skip, Custom…: `dim` text on `chip` with a dashed
outline. [Spec](spec/components.md#2-buttons)

### `DestructiveButton`

A confirmed or saved-state deletion, on a `destructive` fill. Deleting something undo restores is
not destructive and uses a plain button. [Spec](spec/components.md#2-buttons)

### `TextButton`

Any other labelled action — Clear filters, Mark as read, Previous and Next, Retry: `fg` text with
no fill and no outline, on a screen or in a dialog's content. It takes no colour.
[Spec](spec/components.md#2-buttons)

### `StatusIconButton`

A small round icon action on `chip`, such as a screen's settings. It takes an optional `badge`, an
unread count or a dot ([Badge](#badge)). [Spec](spec/components.md#3-icon-buttons)

### `TransportIconButton`

The running screen's larger round control — play, pause, skip. [Spec](spec/components.md#3-icon-buttons)

### `FabIconButton`

The screen's floating action, an `accent` square with rounded corners, flat; it goes in
`ListLayout`'s bottom slot. [Spec](spec/components.md#3-icon-buttons)

## Inputs

Controls that change a value the caller holds. Each sheet shows them enabled and disabled.

![inputs, dark](screenshots/components/inputs/dark.png)
![inputs, light](screenshots/components/inputs/light.png)

### `Toggle`

An on/off switch, drawn by the library rather than Material's `Switch`; announced as a switch with
its state. [Spec](spec/components.md#6-toggle)

### `ValueStepper`

`−` and `+` around a label the caller formats, for a value that is not a plain count, such as a
time of day in 30-minute steps. [Spec](spec/components.md#7-steppers)

### `CountStepper`

A `ValueStepper` for a whole number in a range, with a step; each button disables itself at its end
of the range. [Spec](spec/components.md#7-steppers)

### `ChoiceChips`

A row, or rows, of equal-width chips, single- or multi-select — a day of the week, a unit.
[Spec](spec/components.md#8-choice-chips)

### `NumberField`

A numeric text field with an optional suffix (`kg`, `ml`) and the keyboard's action.
[Spec](spec/components.md#9-number-field)

### `TextField`

A free-text field — a name, an address, a few lines of instructions — on one line or several, with
an optional placeholder, the keyboard it asks for and the keyboard's action. It never takes a
password. [Spec](spec/components.md#17-text-field)

### `DurationScrollPicker`

Minutes and seconds on two scrolling drums that clamp at their ends; each drum is one adjustable
control to a screen reader. [Spec](spec/components.md#10-duration-scroll-picker)

## Date and time pickers

A date or a time of day on scrolling drums, the duration picker's: the date as day, month and year
in the order the locale writes them, under the date written out in full, and the time as hour and
minute, with AM and PM on a 12-hour clock. The pickers are content, not dialogs: to choose a date
in a dialog, put the picker in `AlertDialog`'s content, hold the date being chosen in your own
state, and commit it in `onConfirm`. Each sheet shows the pickers enabled and disabled, and Simple
Stretch's skip-a-day and reminder-time dialogs.

![pickers, dark](screenshots/components/pickers/dark.png)
![pickers, light](screenshots/components/pickers/light.png)

```kotlin
var pending by remember { mutableStateOf(LocalTime.of(10, 0)) }
AlertDialog(
    title = "Reminder time",
    confirmText = "OK",
    onConfirm = { onConfirm(pending) },
    onDismissRequest = onDismiss,
    cancelText = "Cancel",
    content = { TimePicker(pending, { pending = it }, "Hour", "Minute", "AM or PM") },
)
```

### `DatePicker`

`DatePicker(date, onDateChange, dayDescription, monthDescription, yearDescription)` with an
optional `minDate` and `maxDate` (Simple Stretch's "today and later" is `minDate = today`). A
`LocalDate` in and out: no milliseconds and no time zone. A day past the end of a new month becomes
its last, and a date past either end becomes that end.
[Spec](spec/components.md#23-date-and-time-pickers)

### `TimePicker`

`TimePicker(time, onTimeChange, hourDescription, minuteDescription, periodDescription)`, a
`LocalTime` to the minute. It follows the device's 12- or 24-hour setting unless you pass
`is24Hour`. [Spec](spec/components.md#23-date-and-time-pickers)

## Checkbox and radio buttons

Controls for choosing: any number of things, or one of several. Each sheet shows them enabled and
disabled on `bg`, and beside them a dialog's panel, where they rest on `bg` as every input does.
Checked or selected is an `accent` fill with an `onAccent` mark; unchecked or unselected is the
resting fill inside a `dim` outline.

![selection, dark](screenshots/components/selection/dark.png)
![selection, light](screenshots/components/selection/light.png)

### `Checkbox`

A checkbox on its own, named by its required `contentDescription`: the trailing content of a
`StockListItem` whose headline and supporting text say what it checks.
[Spec](spec/components.md#18-checkbox-and-radio-buttons)

### `CheckboxRow`

A checkbox and its label, the whole row one tap target and one checkbox to a screen reader — a
setting (Every other week), a person in a filter. [Spec](spec/components.md#18-checkbox-and-radio-buttons)

### `RadioGroup`

One of several labelled options, or none, one to a row or in equal columns — a filter's state, a
schedule type. For a few short options in a row, `ChoiceChips` is the other way to choose one.
[Spec](spec/components.md#18-checkbox-and-radio-buttons)

## Divider and card

A rule between rows and a surface that groups content, both flat and drawn only in the roles: the
divider is `line`, the card `chip`. Each sheet shows a list with dividers, and cards holding stats,
a person to open, a divider, and inputs, which rest on `bg` inside a card as they do in a dialog.

![surfaces, dark](screenshots/components/surfaces/dark.png)
![surfaces, light](screenshots/components/surfaces/light.png)

### `HorizontalDivider`

A 1dp `line` rule as wide as it is allowed — under each list row, between settings sections. It
takes no space of its own: pad it with its `modifier`. [Spec](spec/components.md#19-divider-and-card)

### `Card`

A `chip` surface with 12dp corners that pads what it holds by `spacing.md` — a stat, a log entry,
a reminder time. With `onClick` the whole card is one button, read by its text; a button inside it
keeps its own tap. With `selected = true` it draws a 2dp `accent` outline — the chosen option, the
leg under way, an unread notification — and a clickable one tells a screen reader it is selected.
It has no elevation and no colour to choose. [Spec](spec/components.md#19-divider-and-card)

## Banners and selected cards

A status the screen reports, and the one card that stands out among its siblings. A banner is
the resting fill (`chip` on a screen, `bg` in a card or dialog) with a tone's icon — `Info` in
`accent`, `Success`, `Warning`, `Error` in `destructive` — `fg` text and an optional action; a
screen reader announces it when it appears. `ListLayout` and `FormLayout` take one under their
header as `banner = ScreenBanner(…)`, which stays put while the list scrolls. Each sheet shows the
call sites they replace, with their own text: Road Trip's offline banner and trip strip, Simple
Stretch's warnings, chores' saved settings and an import error in a card, Road Trip's checklist
with its offline banner, and the selected cards — the leg under way, spotted bingo cells, chores'
chosen theme and its unread notification.

![banners, dark](screenshots/components/banners/dark.png)
![banners, light](screenshots/components/banners/light.png)

Every palette, with a banner of each tone and a selected card, and every accent, which colours the
`Info` icon and the outline:

![banners in every palette](screenshots/components/banners/palettes.png)
![banners in every accent, dark](screenshots/components/banners/accents-dark.png)
![banners in every accent, light](screenshots/components/banners/accents-light.png)

### `Banner`

`Banner(text, tone = BannerTone.Warning, action = BannerAction("Enable") { … })` — offline, a
permission that is off, a save that failed or succeeded. It wraps its text, never hides itself and
never floats over content; the text says what happened, since the icon is decoration to a screen
reader. [Spec](spec/components.md#24-banner)

## Menus

A menu of actions or filters opened from a trigger, and a field that chooses one value from a
list. The menu is the library's one anchored overlay: a flat `chip` panel with a `dim` outline
that opens under what opened it. Like the dialog it never closes itself: it reports a tap outside
or the back gesture, and the caller stops showing it. Each sheet shows chores' user menu, its
filter menus (a checklist, an empty one and a single choice) and its settings fields, one with its
menu open and one in a card, where it rests on `bg`. The panels are drawn in the sheet under their
triggers rather than in popup windows of their own.

![menus, dark](screenshots/components/menus/dark.png)
![menus, light](screenshots/components/menus/light.png)

### `DropdownMenu`

A popup anchored to the layout it is placed in: put the trigger and the menu in one `Box`. It
opens below the trigger, or wherever the window has room, 112 to 280dp wide, and scrolls when it
is taller than the window allows. It is shown while `expanded` is true.
[Spec](spec/components.md#21-dropdown-menu-and-select-field)

### `DropdownMenuItem`

A 48dp row of text with an optional leading icon, or a check for a checklist (`checked`), which a
screen reader reads as a checkbox. A tap calls `onClick` and leaves the menu open: close it in the
callback when the choice is made. [Spec](spec/components.md#21-dropdown-menu-and-select-field)

### `SelectField`

A field showing the chosen option with a drop-down arrow; a tap opens a menu as wide as the field
with the chosen option checked, and a choice reports its index and closes it. Use it for one value
from a list too long for chips or radio buttons, such as a timezone or an hour.
[Spec](spec/components.md#21-dropdown-menu-and-select-field)

## Navigation

A bottom navigation bar, or on a wide screen a navigation rail, between an app's three to five top-level screens, and badges, a count or
a dot, on its items and on a status icon button. The bar is drawn by a layout around the app's
navigation host, so it stays still while the screens change; it is `chip` with an `accent`
indicator behind the selected item's icon. The layout insets the bar for the system navigation bar
and consumes that inset for the screens inside, so each screen, one of the screen layouts, ends at
the bar and pads nothing for it. Each sheet shows chores' bar with a count on Chores, the same bar
with Chores selected and more than 99 due, Simple Stretch's bar with its filled selected icon and a
label too long for its item, and badges on status icon buttons, the last disabled.

![navigation, dark](screenshots/components/navigation/dark.png)
![navigation, light](screenshots/components/navigation/light.png)

### `NavigationBarLayout`

`NavigationBarLayout(items, selectedIndex, onSelect) { NavHost(…) }`: each `NavigationBarItem`
has a label, an icon, an optional icon for when it is selected and an optional badge. A tap reports
the item's index, the selected one's too, and the bar shows whatever `selectedIndex` the caller
passes, or none for `null`. `barVisible = false` hides the bar on screens opened from a tab, and
the content keeps its state. [Spec](spec/components.md#22-navigation-bar-and-badges)

#### The rail, on a wide screen

From 600dp wide, the layout's own width rather than the device's, the same `NavigationBarLayout`
draws its items as a rail down the start edge instead of a bar along the bottom, as Material's
adaptive navigation suite does: the same items, badges, selection and `barVisible`, an 80dp `chip`
column with the items at the top, the first beside the screen header. Nothing in the call changes
and there is no parameter to choose the form. The rail insets its items for the status bar, the
navigation bar and a system bar on its edge, runs its `chip` behind them, and consumes the start
inset for the screens beside it, so a screen layout there starts at the rail and pads nothing for
it. The content keeps its state when the window is resized or turned and the form changes. Each
sheet shows Road Trip's five destinations on a tablet, chores' with more than 99 due on a phone on
its side, and Simple Stretch's in a right-to-left layout, where the rail is at the right.
[Spec](spec/components.md#22-navigation-bar-and-badges)

![navigation rail, dark](screenshots/components/navigation/rail-dark.png)
![navigation rail, light](screenshots/components/navigation/rail-light.png)

### `Badge`

`Badge.Count(count, contentDescription)` draws the count, or 99+, on a `destructive` pill;
`Badge.Dot(contentDescription)` a 6dp dot. A screen reader says the description, never the bare
number. Pass one as a `NavigationBarItem`'s `badge` or a `StatusIconButton`'s; with nothing to
count, pass none. [Spec](spec/components.md#22-navigation-bar-and-badges)

## Tabs

Two to four tabs that switch one screen between views of the same kind of thing, such as a games
lobby's Active and Finished. Each tab is an equal share of the row with its label in `fg`; the
selected one is bold over a 3dp `accent` indicator as wide as its label, and a `line` divider runs
under the row, which has no fill of its own. The row only reports a tap: the caller holds the
selection and shows the selected view under it. On a `ListLayout` screen the tabs are the layout's
`tabs = ScreenTabs(…)`, under the header and banner, where they stay while the list scrolls; a new
tab shows its list from the top. Each sheet shows Road Trip's games lobby on Active and on Finished
under its offline banner, three tabs, four with a label cut short, and a row in a card, on `chip`.

![tabs, dark](screenshots/components/tabs/dark.png)
![tabs, light](screenshots/components/tabs/light.png)

Every palette and every accent, which colours the indicator, on `bg` and in a card:

![tabs in every palette](screenshots/components/tabs/palettes.png)
![tabs in every accent, dark](screenshots/components/tabs/accents-dark.png)
![tabs in every accent, light](screenshots/components/tabs/accents-light.png)

### `TabRow`

`TabRow(listOf("Active", "Finished"), selectedIndex, onSelect = { selectedIndex = it })`: a
screen reader hears a group of tabs, each named by its label and saying whether it is selected. A
tap on the selected tab is reported too. There is no pager, swipe, icon or disabled tab. On a
`FullBleedLayout` screen place it directly under the `ScreenHeader`, outside whatever scrolls.
[Spec](spec/components.md#25-tabs)

## Slider

A whole number picked by position along a range, such as the move a game's replay shows. The track
is `accent` up to a round `accent` thumb at the value and the resting fill after it (`chip` on a
screen, `bg` in a card or a dialog). It reports as the finger moves: a press reports the stop
nearest it, and a drag each new stop as the finger reaches it, so what the slider controls follows
the thumb; the caller holds the value and passes it back. Each sheet shows Road Trip's replay
screen at move 12 of 40, sliders at the first, a middle and the last value, a range of two values,
a slider right to left, and one in a card, on `chip`.

![slider, dark](screenshots/components/slider/dark.png)
![slider, light](screenshots/components/slider/light.png)

Every palette and every accent, which colours the thumb and the track up to it, on `bg` and in a card:

![slider in every palette](screenshots/components/slider/palettes.png)
![slider in every accent, dark](screenshots/components/slider/accents-dark.png)
![slider in every accent, light](screenshots/components/slider/accents-light.png)

### `Slider`

`Slider(value = index, onValueChange = { index = it }, range = 0..moveCount, contentDescription =
"Move")`: every whole number in `range` is a stop, and the slider reports only stops, never the one
it is drawing. A screen reader hears its description and its value as a number, and increment and
decrement move it by one. There is no end-of-drag callback, no `enabled`, no ticks and no value
label: show the value beside it ("Move 12 of 40"). [Spec](spec/components.md#27-slider)

## Pull to refresh

A `ListLayout`'s list pulled down from its top reloads it, as Road Trip's games lobby does. The
pull is half the finger's travel, and an indicator comes down with it from under the header and
the tabs, over the list, which stays put: a `chip` disc with a `dim` outline around an `accent`
ring that fills as the pull nears 80dp. Lifting the finger with the ring full reports the pull; the
caller holds `refreshing`, and while it is true the disc rests below the tabs with the
`LoadingSpinner` turning in it. Each sheet shows the lobby refreshing and held mid-pull by a
finger, and the indicator at a quarter, a half and a full pull and refreshing, on `bg` and over a
card.

![pull to refresh, dark](screenshots/components/pull-refresh/dark.png)
![pull to refresh, light](screenshots/components/pull-refresh/light.png)

Every palette and every accent, which colours the ring, on `bg` and over a card:

![pull to refresh in every palette](screenshots/components/pull-refresh/palettes.png)
![pull to refresh in every accent, dark](screenshots/components/pull-refresh/accents-dark.png)
![pull to refresh in every accent, light](screenshots/components/pull-refresh/accents-light.png)

### `ScreenRefresh`

`ListLayout("Games", …, refresh = ScreenRefresh(refreshing, onRefresh = { refresh() },
actionLabel = "Refresh games")) { … }`: the layout reports a pull released at the threshold, never
on its own and never while `refreshing`, and shows the spinner only while the caller says so, so a
refresh that ends at once (offline) shows nothing. A screen reader finds the same refresh as an
action on the header's title, labelled `actionLabel`; keep a visible Refresh action in the header
for anyone who cannot make the gesture. `GridLayout`, `FormLayout` and `FullBleedLayout` take no
`refresh`. [Spec](spec/components.md#28-pull-to-refresh)

## Screen structure

A screen's root is one of the four layouts, which paint `bg` behind the system bars and keep the
content inside them; nothing else in an app handles the system-bar insets. Each sheet shows a list
screen, a full-bleed screen and a form screen; the grid layout has its own sheets, under
[`GridLayout`](#gridlayout).

![structure, dark](screenshots/components/structure/dark.png)
![structure, light](screenshots/components/structure/light.png)

### `ScreenHeader`

The 72dp row at the top of a list or form screen: an optional back button, the title on one line
with an optional overline of context above it, and up to three icon or text actions at the end.
An icon action can carry a `Badge` and open a `DropdownMenu` anchored to it, which the caller
shows through `ScreenHeaderMenu(expanded, onDismissRequest) { … }`. Each sheet shows Road Trip's
and chores' top bars, a title cut short, and an edit form's actions enabled and disabled.

![headers, dark](screenshots/components/headers/dark.png)
![headers, light](screenshots/components/headers/light.png)

```kotlin
ListLayout(
    title = "Chores",
    overline = householdName,
    actions = listOf(
        ScreenHeaderAction.Icon(Icons.Filled.Person, "Account", onClick = { accountMenu = true },
            menu = ScreenHeaderMenu(accountMenu, onDismissRequest = { accountMenu = false }) {
                DropdownMenuItem("Log out", onClick = { accountMenu = false; onLogout() })
            }),
        ScreenHeaderAction.Icon(Icons.Filled.Notifications, "Notifications", onClick = openLog,
            badge = if (unread > 0) Badge.Count(unread, "$unread unread notifications") else null),
        ScreenHeaderAction.Icon(Icons.Filled.Add, "Add chore", onClick = addChore),
    ),
) { … }
```

A fourth action fails: there is no overflow menu. [Spec](spec/components.md#11-screen-header)

### `StockListItem`

A list row: a headline, optional supporting text and optional trailing content such as a `Toggle`
or a value. [Spec](spec/components.md#12-stock-list-item)

### `ListLayout`

A header over a scrolling list, with an optional bottom slot for a FAB and an optional `banner`
under the header and optional `tabs` under that, neither of which scrolls — for a collection of like
items. [Spec](spec/components.md#13-screen-layouts)

### `FullBleedLayout`

A free composition with no header and no list — for a screen that is one focal element, such as a
running countdown. [Spec](spec/components.md#13-screen-layouts)

### `FormLayout`

An optional header, content centred, and one primary action at the bottom — for a screen that asks
the user to read or confirm something and take one next step. [Spec](spec/components.md#13-screen-layouts)

### `GridLayout`

A header over a scrolling grid, with an optional `banner` under the header that does not scroll —
for a collection of like items seen side by side and picked by sight, such as a bingo card or a
profile picker. The caller gives the narrowest a cell may be, `minCellWidth` (at least 48dp), and
the layout fits as many columns as its own width holds, so a phone, a tablet and a screen beside
the navigation rail each get their own count. The grid is padded `spacing.lg` with cells
`spacing.sm` apart, and a cell is the caller's own content, usually a `Card`, `selected` when it is
the chosen one; `item(span = { GridItemSpan(maxLineSpan) }) { … }` takes a whole row for a heading
or a line of totals.

```kotlin
GridLayout("Bingo", minCellWidth = 72.dp, back = ScreenHeaderBack("Back") { … }) {
    item(span = { GridItemSpan(maxLineSpan) }) { AppText("UNITED STATES", role = TextRole.Section) }
    items(plates, key = { it.code }) { plate ->
        Card(Modifier.aspectRatio(1f), onClick = { … }, selected = plate.spotted) { … }
    }
}
```

Each sheet shows Road Trip's bingo card and profile picker on a 360dp phone, and the bingo card
760dp wide beside the rail. [Spec](spec/components.md#26-grid-layout)

![grid, dark](screenshots/components/grid/dark.png)
![grid, light](screenshots/components/grid/light.png)

## Feedback

The dialog (the library's one modal overlay), the undo bar and the progress ring. The dialog panels are
drawn in the sheet rather than in windows of their own, without the platform's dimming behind
them.

![feedback, dark](screenshots/components/feedback/dark.png)
![feedback, light](screenshots/components/feedback/light.png)

### `AlertDialog`

A confirmation: a title, a sentence or content, Cancel and a filled affirmative, destructive when
it deletes. It never closes itself. An input in its content rests on `bg`, so a field or a chip
shows its box on the panel. [Spec](spec/components.md#14-alert-dialog)

### `UndoBar`

A message with one action, after something undo can restore; it goes in `ListLayout`'s bottom slot.
[Spec](spec/components.md#15-undo-bar)

### `ProgressRing`

Progress as a ring with content in the middle, and optionally an outer ring for an ideal pace, with
ticks. It is 220dp across unless it is given another size, which it draws to fit with the same
stroke. Announced as a percentage. Its arc is `accent`, or `recovery` or `neutral` with `arcRole`
(`ArcRole.Recovery`, `ArcRole.Neutral`), for an app that tells phases apart by colour, as Interval
Trainer's running screen does. [Spec](spec/components.md#16-progress-ring)

![progress ring arcs, dark](screenshots/components/progress-ring/dark.png)
![progress ring arcs, light](screenshots/components/progress-ring/light.png)
![progress ring arcs at 176dp, dark](screenshots/components/progress-ring/176-dark.png)
![progress ring arcs at 176dp, light](screenshots/components/progress-ring/176-light.png)

## Progress

A bar for progress towards a goal, and a spinner for waiting of unknown length. Both are `accent` on
a track in the fill an input rests on, `chip` on a screen and `bg` in a card or a dialog, and take
no colour: a status such as "behind" goes in text beside them. Each sheet shows Simple Stretch's
goals for a day and chores' points towards a goal in a card, and the spinner where chores shows
one: a loading screen, over a caption, in a card row, and beside a disabled button while a form
saves. The spinners are drawn at the start of their turn.

![progress, dark](screenshots/components/progress/dark.png)
![progress, light](screenshots/components/progress/light.png)

### `ProgressBar`

A 4dp bar as wide as it is allowed, filled from the start by a fraction from 0 to 1, announced as a
percentage. [Spec](spec/components.md#20-progress-bar-and-loading-spinner)

### `LoadingSpinner`

A 40dp ring whose quarter arc turns once a second while something loads, announced as in progress;
it needs no description. Given another size, it draws to fit with the same 4dp stroke.
[Spec](spec/components.md#20-progress-bar-and-loading-spinner)

## Text

Text is drawn in a role, never at a size ([Theming](theming.md#typography)). Typography is the same
in every app; the theme's `fg` and `dim` are on its [swatch sheet](theming.md#dark-and-light).

![The type specimen, dark](screenshots/typography/specimen-dark.png)
![The type specimen, light](screenshots/typography/specimen-light.png)

### `AppText`

Words, in one of the five text roles — `Title`, `Body`, `BodyStrong`, `Meta`, `Section` — and the
role's colour. [Spec](spec/typography.md#5-apptext-and-numerictext)

### `NumericText`

A value — a volume, a weight, a count, a time — in one of the three numeric roles, `Large`, `Stat`
and `Inline`: JetBrains Mono, tabular figures. [Spec](spec/typography.md#5-apptext-and-numerictext)
