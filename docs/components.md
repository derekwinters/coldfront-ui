# Components

Every component the library has, with what it is for and how it looks in every brand, dark and
light. The images are the committed Roborazzi reference images that every pull request is verified
against ([Android build](spec/build.md#2-pull-request-gates)), so the gallery shows what the
code draws today, not a mock-up. Each component links to its specification, which has its full
signature and behaviour.

What every component shares: it reads colours, spacing and type only from
[`ColdfrontTheme`](theming.md), so it takes the app's brand without being told; it is at least
48dp to touch whatever it draws; it is drawn at 0.38 opacity when disabled, with its size
unchanged; and wherever what it draws is not a label a screen reader can read — an icon, a glyph, a
toggle — it requires a non-blank description. An input is controlled: it draws the value it is
given and reports only what the user did. A dialog or a menu never closes itself: it reports, and
the caller stops showing it ([Components](spec/components.md#invariants)).

## Buttons

Four text buttons for the actions of a screen, and three icon buttons. Each sheet shows them
enabled, then disabled, with `TextButton` once on `bg` and once on a `chip` panel, as in a
dialog's content.

=== "interval"

    ![interval buttons, dark](screenshots/components/buttons/interval-dark.png)
    ![interval buttons, light](screenshots/components/buttons/interval-light.png)

=== "water"

    ![water buttons, dark](screenshots/components/buttons/water-dark.png)
    ![water buttons, light](screenshots/components/buttons/water-light.png)

=== "stretch"

    ![stretch buttons, dark](screenshots/components/buttons/stretch-dark.png)
    ![stretch buttons, light](screenshots/components/buttons/stretch-light.png)

=== "chores"

    ![chores buttons, dark](screenshots/components/buttons/chores-dark.png)
    ![chores buttons, light](screenshots/components/buttons/chores-light.png)

=== "vocabulary"

    ![vocabulary buttons, dark](screenshots/components/buttons/vocabulary-dark.png)
    ![vocabulary buttons, light](screenshots/components/buttons/vocabulary-light.png)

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

=== "interval"

    ![interval inputs, dark](screenshots/components/inputs/interval-dark.png)
    ![interval inputs, light](screenshots/components/inputs/interval-light.png)

=== "water"

    ![water inputs, dark](screenshots/components/inputs/water-dark.png)
    ![water inputs, light](screenshots/components/inputs/water-light.png)

=== "stretch"

    ![stretch inputs, dark](screenshots/components/inputs/stretch-dark.png)
    ![stretch inputs, light](screenshots/components/inputs/stretch-light.png)

=== "chores"

    ![chores inputs, dark](screenshots/components/inputs/chores-dark.png)
    ![chores inputs, light](screenshots/components/inputs/chores-light.png)

=== "vocabulary"

    ![vocabulary inputs, dark](screenshots/components/inputs/vocabulary-dark.png)
    ![vocabulary inputs, light](screenshots/components/inputs/vocabulary-light.png)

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

=== "interval"

    ![interval pickers, dark](screenshots/components/pickers/interval-dark.png)
    ![interval pickers, light](screenshots/components/pickers/interval-light.png)

=== "water"

    ![water pickers, dark](screenshots/components/pickers/water-dark.png)
    ![water pickers, light](screenshots/components/pickers/water-light.png)

=== "stretch"

    ![stretch pickers, dark](screenshots/components/pickers/stretch-dark.png)
    ![stretch pickers, light](screenshots/components/pickers/stretch-light.png)

=== "chores"

    ![chores pickers, dark](screenshots/components/pickers/chores-dark.png)
    ![chores pickers, light](screenshots/components/pickers/chores-light.png)

=== "vocabulary"

    ![vocabulary pickers, dark](screenshots/components/pickers/vocabulary-dark.png)
    ![vocabulary pickers, light](screenshots/components/pickers/vocabulary-light.png)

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

=== "interval"

    ![interval selection, dark](screenshots/components/selection/interval-dark.png)
    ![interval selection, light](screenshots/components/selection/interval-light.png)

=== "water"

    ![water selection, dark](screenshots/components/selection/water-dark.png)
    ![water selection, light](screenshots/components/selection/water-light.png)

=== "stretch"

    ![stretch selection, dark](screenshots/components/selection/stretch-dark.png)
    ![stretch selection, light](screenshots/components/selection/stretch-light.png)

=== "chores"

    ![chores selection, dark](screenshots/components/selection/chores-dark.png)
    ![chores selection, light](screenshots/components/selection/chores-light.png)

=== "vocabulary"

    ![vocabulary selection, dark](screenshots/components/selection/vocabulary-dark.png)
    ![vocabulary selection, light](screenshots/components/selection/vocabulary-light.png)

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

=== "interval"

    ![interval surfaces, dark](screenshots/components/surfaces/interval-dark.png)
    ![interval surfaces, light](screenshots/components/surfaces/interval-light.png)

=== "water"

    ![water surfaces, dark](screenshots/components/surfaces/water-dark.png)
    ![water surfaces, light](screenshots/components/surfaces/water-light.png)

=== "stretch"

    ![stretch surfaces, dark](screenshots/components/surfaces/stretch-dark.png)
    ![stretch surfaces, light](screenshots/components/surfaces/stretch-light.png)

=== "chores"

    ![chores surfaces, dark](screenshots/components/surfaces/chores-dark.png)
    ![chores surfaces, light](screenshots/components/surfaces/chores-light.png)

=== "vocabulary"

    ![vocabulary surfaces, dark](screenshots/components/surfaces/vocabulary-dark.png)
    ![vocabulary surfaces, light](screenshots/components/surfaces/vocabulary-light.png)

### `HorizontalDivider`

A 1dp `line` rule as wide as it is allowed — under each list row, between settings sections. It
takes no space of its own: pad it with its `modifier`. [Spec](spec/components.md#19-divider-and-card)

### `Card`

A `chip` surface with 12dp corners that pads what it holds by `spacing.md` — a stat, a log entry,
a reminder time. With `onClick` the whole card is one button, read by its text; a button inside it
keeps its own tap. It has no elevation and no colour to choose. [Spec](spec/components.md#19-divider-and-card)

## Menus

A menu of actions or filters opened from a trigger, and a field that chooses one value from a
list. The menu is the library's one anchored overlay: a flat `chip` panel with a `dim` outline
that opens under what opened it. Like the dialog it never closes itself: it reports a tap outside
or the back gesture, and the caller stops showing it. Each sheet shows chores' user menu, its
filter menus (a checklist, an empty one and a single choice) and its settings fields, one with its
menu open and one in a card, where it rests on `bg`. The panels are drawn in the sheet under their
triggers rather than in popup windows of their own.

=== "interval"

    ![interval menus, dark](screenshots/components/menus/interval-dark.png)
    ![interval menus, light](screenshots/components/menus/interval-light.png)

=== "water"

    ![water menus, dark](screenshots/components/menus/water-dark.png)
    ![water menus, light](screenshots/components/menus/water-light.png)

=== "stretch"

    ![stretch menus, dark](screenshots/components/menus/stretch-dark.png)
    ![stretch menus, light](screenshots/components/menus/stretch-light.png)

=== "chores"

    ![chores menus, dark](screenshots/components/menus/chores-dark.png)
    ![chores menus, light](screenshots/components/menus/chores-light.png)

=== "vocabulary"

    ![vocabulary menus, dark](screenshots/components/menus/vocabulary-dark.png)
    ![vocabulary menus, light](screenshots/components/menus/vocabulary-light.png)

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

A bottom navigation bar between an app's three to five top-level screens, and badges, a count or
a dot, on its items and on a status icon button. The bar is drawn by a layout around the app's
navigation host, so it stays still while the screens change; it is `chip` with an `accent`
indicator behind the selected item's icon. The layout insets the bar for the system navigation bar
and consumes that inset for the screens inside, so each screen, one of the screen layouts, ends at
the bar and pads nothing for it. Each sheet shows chores' bar with a count on Chores, the same bar
with Chores selected and more than 99 due, Simple Stretch's bar with its filled selected icon and a
label too long for its item, and badges on status icon buttons, the last disabled.

=== "interval"

    ![interval navigation, dark](screenshots/components/navigation/interval-dark.png)
    ![interval navigation, light](screenshots/components/navigation/interval-light.png)

=== "water"

    ![water navigation, dark](screenshots/components/navigation/water-dark.png)
    ![water navigation, light](screenshots/components/navigation/water-light.png)

=== "stretch"

    ![stretch navigation, dark](screenshots/components/navigation/stretch-dark.png)
    ![stretch navigation, light](screenshots/components/navigation/stretch-light.png)

=== "chores"

    ![chores navigation, dark](screenshots/components/navigation/chores-dark.png)
    ![chores navigation, light](screenshots/components/navigation/chores-light.png)

=== "vocabulary"

    ![vocabulary navigation, dark](screenshots/components/navigation/vocabulary-dark.png)
    ![vocabulary navigation, light](screenshots/components/navigation/vocabulary-light.png)

### `NavigationBarLayout`

`NavigationBarLayout(items, selectedIndex, onSelect) { NavHost(…) }`: each `NavigationBarItem`
has a label, an icon, an optional icon for when it is selected and an optional badge. A tap reports
the item's index, the selected one's too, and the bar shows whatever `selectedIndex` the caller
passes, or none for `null`. `barVisible = false` hides the bar on screens opened from a tab, and
the content keeps its state. [Spec](spec/components.md#22-navigation-bar-and-badges)

### `Badge`

`Badge.Count(count, contentDescription)` draws the count, or 99+, on a `destructive` pill;
`Badge.Dot(contentDescription)` a 6dp dot. A screen reader says the description, never the bare
number. Pass one as a `NavigationBarItem`'s `badge` or a `StatusIconButton`'s; with nothing to
count, pass none. [Spec](spec/components.md#22-navigation-bar-and-badges)

## Screen structure

A screen's root is one of the three layouts, which paint `bg` behind the system bars and keep the
content inside them; nothing else in an app handles the system-bar insets. Each sheet shows a list
screen, a full-bleed screen and a form screen.

=== "interval"

    ![interval structure, dark](screenshots/components/structure/interval-dark.png)
    ![interval structure, light](screenshots/components/structure/interval-light.png)

=== "water"

    ![water structure, dark](screenshots/components/structure/water-dark.png)
    ![water structure, light](screenshots/components/structure/water-light.png)

=== "stretch"

    ![stretch structure, dark](screenshots/components/structure/stretch-dark.png)
    ![stretch structure, light](screenshots/components/structure/stretch-light.png)

=== "chores"

    ![chores structure, dark](screenshots/components/structure/chores-dark.png)
    ![chores structure, light](screenshots/components/structure/chores-light.png)

=== "vocabulary"

    ![vocabulary structure, dark](screenshots/components/structure/vocabulary-dark.png)
    ![vocabulary structure, light](screenshots/components/structure/vocabulary-light.png)

### `ScreenHeader`

The 72dp row at the top of a list or form screen: an optional back button, the title, and an
optional icon or text action. [Spec](spec/components.md#11-screen-header)

### `StockListItem`

A list row: a headline, optional supporting text and optional trailing content such as a `Toggle`
or a value. [Spec](spec/components.md#12-stock-list-item)

### `ListLayout`

A header over a scrolling list, with an optional bottom slot for a FAB — for a collection of like
items. [Spec](spec/components.md#13-screen-layouts)

### `FullBleedLayout`

A free composition with no header and no list — for a screen that is one focal element, such as a
running countdown. [Spec](spec/components.md#13-screen-layouts)

### `FormLayout`

An optional header, content centred, and one primary action at the bottom — for a screen that asks
the user to read or confirm something and take one next step. [Spec](spec/components.md#13-screen-layouts)

## Feedback

The dialog (the library's one modal overlay), the undo bar and the progress ring. The dialog panels are
drawn in the sheet rather than in windows of their own, without the platform's dimming behind
them.

=== "interval"

    ![interval feedback, dark](screenshots/components/feedback/interval-dark.png)
    ![interval feedback, light](screenshots/components/feedback/interval-light.png)

=== "water"

    ![water feedback, dark](screenshots/components/feedback/water-dark.png)
    ![water feedback, light](screenshots/components/feedback/water-light.png)

=== "stretch"

    ![stretch feedback, dark](screenshots/components/feedback/stretch-dark.png)
    ![stretch feedback, light](screenshots/components/feedback/stretch-light.png)

=== "chores"

    ![chores feedback, dark](screenshots/components/feedback/chores-dark.png)
    ![chores feedback, light](screenshots/components/feedback/chores-light.png)

=== "vocabulary"

    ![vocabulary feedback, dark](screenshots/components/feedback/vocabulary-dark.png)
    ![vocabulary feedback, light](screenshots/components/feedback/vocabulary-light.png)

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

=== "interval"

    ![interval progress ring arcs, dark](screenshots/components/progress-ring/interval-dark.png)
    ![interval progress ring arcs, light](screenshots/components/progress-ring/interval-light.png)
    ![interval progress ring arcs at 176dp, dark](screenshots/components/progress-ring/interval-176-dark.png)
    ![interval progress ring arcs at 176dp, light](screenshots/components/progress-ring/interval-176-light.png)

=== "water"

    ![water progress ring arcs, dark](screenshots/components/progress-ring/water-dark.png)
    ![water progress ring arcs, light](screenshots/components/progress-ring/water-light.png)

=== "stretch"

    ![stretch progress ring arcs, dark](screenshots/components/progress-ring/stretch-dark.png)
    ![stretch progress ring arcs, light](screenshots/components/progress-ring/stretch-light.png)

=== "chores"

    ![chores progress ring arcs, dark](screenshots/components/progress-ring/chores-dark.png)
    ![chores progress ring arcs, light](screenshots/components/progress-ring/chores-light.png)

=== "vocabulary"

    ![vocabulary progress ring arcs, dark](screenshots/components/progress-ring/vocabulary-dark.png)
    ![vocabulary progress ring arcs, light](screenshots/components/progress-ring/vocabulary-light.png)

## Progress

A bar for progress towards a goal, and a spinner for waiting of unknown length. Both are `accent` on
a track in the fill an input rests on, `chip` on a screen and `bg` in a card or a dialog, and take
no colour: a status such as "behind" goes in text beside them. Each sheet shows Simple Stretch's
goals for a day and chores' points towards a goal in a card, and the spinner where chores shows
one: a loading screen, over a caption, in a card row, and beside a disabled button while a form
saves. The spinners are drawn at the start of their turn.

=== "interval"

    ![interval progress, dark](screenshots/components/progress/interval-dark.png)
    ![interval progress, light](screenshots/components/progress/interval-light.png)

=== "water"

    ![water progress, dark](screenshots/components/progress/water-dark.png)
    ![water progress, light](screenshots/components/progress/water-light.png)

=== "stretch"

    ![stretch progress, dark](screenshots/components/progress/stretch-dark.png)
    ![stretch progress, light](screenshots/components/progress/stretch-light.png)

=== "chores"

    ![chores progress, dark](screenshots/components/progress/chores-dark.png)
    ![chores progress, light](screenshots/components/progress/chores-light.png)

=== "vocabulary"

    ![vocabulary progress, dark](screenshots/components/progress/vocabulary-dark.png)
    ![vocabulary progress, light](screenshots/components/progress/vocabulary-light.png)

### `ProgressBar`

A 4dp bar as wide as it is allowed, filled from the start by a fraction from 0 to 1, announced as a
percentage. [Spec](spec/components.md#20-progress-bar-and-loading-spinner)

### `LoadingSpinner`

A 40dp ring whose quarter arc turns once a second while something loads, announced as in progress;
it needs no description. Given another size, it draws to fit with the same 4dp stroke.
[Spec](spec/components.md#20-progress-bar-and-loading-spinner)

## Text

Text is drawn in a role, never at a size ([Theming](theming.md#typography)). Typography is the same
for every brand, so one brand's specimen shows it; each brand's `fg` and `dim` are on its swatch
sheet.

![The type specimen, dark](screenshots/typography/specimen-dark.png)
![The type specimen, light](screenshots/typography/specimen-light.png)

### `AppText`

Words, in one of the five text roles — `Title`, `Body`, `BodyStrong`, `Meta`, `Section` — and the
role's colour. [Spec](spec/typography.md#5-apptext-and-numerictext)

### `NumericText`

A value — a volume, a weight, a count, a time — in one of the three numeric roles, `Large`, `Stat`
and `Inline`: JetBrains Mono, tabular figures. [Spec](spec/typography.md#5-apptext-and-numerictext)
