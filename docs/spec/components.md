# Components (`COMP`)

The controls every app builds its screens from, merged from Simple Water's and Interval Trainer's
`:designsystem` modules: the buttons (`Buttons.kt`, `IconButtons.kt` and `PrimaryButtonColors.kt`,
their `DS-001` to `DS-007` and `DS-091`) and the inputs (`Toggle.kt`, `CountStepper.kt`,
`ValueStepper.kt`, `ChoiceChips.kt` and `NumberField.kt` from Simple Water, `DurationScrollPicker.kt`
from Interval Trainer: their `DS-008`, `DS-009`, `DS-014`, `DS-018`, `DS-019` and `DS-024`) and the
screen structure (`ScreenHeader.kt`, `StockListItem.kt` and `ScreenLayouts.kt`, their `DS-013`,
`DS-015`, `DS-016`, `DS-020`, `DS-021` and `DS-070` to `DS-080`) and the feedback components
(`AlertDialog.kt` from both apps, `UndoBar.kt` and `ProgressRing.kt` from Simple Water: their
`DS-010` to `DS-012`, `DS-017`, `DS-025` and `DS-026`) and the free-text field (§17, new: the
apps drew their own or Material's) and the borderless `TextButton` (COMP-007, new: Simple Stretch
and chores-web-android use Material's) and the checkbox and radio buttons (§18, new: Simple Stretch
and chores-web-android use Material's `Checkbox` and `RadioButton`) and the divider and the card
(§19, new: Simple Stretch and chores-web-android use Material's `HorizontalDivider` and `Card`) and
the progress bar and the loading spinner (§20, new: Simple Stretch and chores-web-android use
Material's `LinearProgressIndicator` and `CircularProgressIndicator`) and the menu and the select
field (§21, new: chores-web-android uses Material's `DropdownMenu`, anchored to an icon button, its
avatar, a button or a read-only text field) and the navigation bar and its badges (§22, new:
Simple Stretch and chores-web-android use Material's `NavigationBar`, and chores its `BadgedBox`
and `Badge`) and the date and time pickers (§23, new: Simple Stretch and chores-web-android
use Material's `DatePicker`, `DatePickerDialog` and `TimePicker`) and the banner and the selected
card (§24 and COMP-187, new: Road Trip's offline banner and trip strip, Simple Stretch's warning
card and chores-web-android's settings banner, and Road Trip's highlighted leg and bingo cells and
chores' selected theme option and unread notification) and the tab row (§25, new: Road Trip's
games lobby uses Material's `PrimaryTabRow`) and the grid layout (§26, new: Road Trip's bingo card
and profile picker use Foundation's `LazyVerticalGrid`) and the slider (§27, new: Road Trip's
replay scrubber uses Material's `Slider`) and pull to refresh (§28, new: Road Trip's games lobby
uses Material's `PullToRefreshBox`). The
two apps' files are the same apart from the colour each names for "on" or "primary", which the
shared roles now carry (`accent` and `onAccent`, [Colour](color.md)). The other components of the
roadmap (#14) add their sections here.

Every component reads its colours from `ColdfrontTheme.colors`, its padding from
`ColdfrontTheme.spacing`, its text from `ColdfrontTheme.typography` and its sizes from the control
tokens below, so the shared theme and the app's chosen accent reach all of them ([Colour](color.md)).

---

## Invariants

> **Invariant — an app builds from these, never from Material's controls.** A primary, secondary
> or destructive action is `PrimaryButton`, `SecondaryButton` or `DestructiveButton`, any other
> labelled action `TextButton`, an icon-only action one of the three icon buttons, a checkbox
> `Checkbox` or `CheckboxRow`, a choice of one among labelled options `RadioGroup`, and a dialog
> `AlertDialog`, a rule between rows `HorizontalDivider`, a surface that groups content `Card`,
> progress towards a goal on a line `ProgressBar`, waiting of unknown length `LoadingSpinner`,
> a list of actions or filters opened from a trigger `DropdownMenu` with `DropdownMenuItem`s,
> a choice of one value from a list in a form `SelectField`, navigation between top-level
> screens `NavigationBarLayout`, a count or dot on an icon a `Badge`, a date or a time of
> day `DatePicker` or `TimePicker`, a status the screen reports (offline, a permission that is
> off, a save that failed) a `Banner`, a switch between a few views of one screen a `TabRow`, and
> a position along a range of whole numbers (a replay's move) a `Slider`, and a list reloaded by
> pulling it down `ListLayout`'s `refresh`.
> Material 3 is an `implementation` dependency (decision 9 in #1), so Material's
> `Button`, `TextButton`, `IconButton`, `FloatingActionButton`, `Checkbox`, `RadioButton`,
> `AlertDialog`, `HorizontalDivider`, `Card`, `LinearProgressIndicator`,
> `CircularProgressIndicator`, `DropdownMenu`, `DropdownMenuItem`, `ExposedDropdownMenuBox`,
> `NavigationBar`, `NavigationBarItem`, `BadgedBox`, `Badge`, `DatePicker`, `DatePickerDialog`,
> `TimePicker`, `TabRow`, `PrimaryTabRow`, `Tab`, `Slider`, `RangeSlider` and `PullToRefreshBox` are not on an app's compile classpath at all; the components draw with Compose Foundation (a
> dialog's window is Compose UI's own `Dialog`, a menu's Compose UI's own `Popup`) and use Material
> only for the ripple.

> **Invariant — a component names no colour and no size.** Fill, ink and outline are colour roles;
> padding is the spacing scale; text is a `TextRole`; every other dimension and the disabled
> opacity are control tokens (§1). A literal `Color(…)` or `….dp` in a component is a second
> source that will drift.

> **Invariant — every icon-only control is labelled.** An icon button's `contentDescription` is a
> required `String`, with no default, no nullable type and no overload without it, and a blank one
> fails rather than reaching a screen reader as silence. The same holds for every input whose
> drawing says nothing a screen reader can read: the toggle, the bare `Checkbox`, each stepper
> button (a `−` glyph is not a label), the number field, the text field and each drum of the
> duration, date and time pickers. A control that draws its own label (`CheckboxRow`, `RadioGroup`'s options)
> requires that label non-blank instead, and it is what a screen reader says.

> **Invariant — a value control reports what the user did, never what it found.** A toggle,
> stepper, chip, field or picker calls its change callback only in response to the user's input
> (a tap, typed text, a scroll that settles, an accessibility action), never on first composition
> and never because its own layout read back a value different from the one it was given. A
> picker shown and dismissed untouched hands back the value it was given, by construction.

> **Invariant — a checkbox's or radio button's state is a mark, not only a colour.** Checked or
> selected draws a mark, a check or a dot, in `onAccent` on `accent`; unchecked or unselected draws
> an outline in `dim` around the resting fill. Each state differs from the other in shape, so it
> reads however close an `accent` is to its surroundings (every accent reaches 3:1, COLOR-044, but
> that is only 3:1) and to someone who cannot tell the colours apart; the mark and the outline are what must reach
> 3:1 (COMP-178).

> **Invariant — a value control is controlled.** It draws the value it was given and nothing else:
> a tap reports the new value and changes nothing on screen until the caller passes it back. No
> input holds its own copy of the value in `remember` state that can drift from the caller's.

> **Invariant — an input learns what it sits on from the dialog, never from its caller.** An
> input's resting fill is `chip` on a screen and `bg` inside `AlertDialog` (COMP-136) or a `Card`
> (COMP-184), and the dialog panel or the card is what tells it so. No input takes a parameter for it, so a field put in a dialog
> cannot be drawn without its box because the caller forgot an argument, and no screen can ask for
> the dialog's fill outside one.

> **Invariant — a text button has no fill, and one ink.** `TextButton` draws its label in `fg` on
> whatever is behind it, `bg` or `chip`, and takes no colour at all: not a `Color`, not a role. Its
> ink is the one that reaches 4.5:1 on both surfaces in every palette and accent (COMP-008), so a caller cannot
> put `accent` or `destructive` text where it fails, and a destructive action stays a
> `DestructiveButton`.

> **Invariant — a caller picks a colour role, never a colour.** Where a component lets its caller
> choose a colour, as `ProgressRing`'s arc does (COMP-154), the parameter is a choice among the
> theme's roles (`ArcRole`), resolved from `ColdfrontTheme.colors` as the component draws. It is
> never a `Color`, so the theme and its accent still reach it, and a caller cannot paint a value the contrast rules have not seen.

> **Invariant — progress is drawn in `accent` on the resting fill, and the caller picks neither.**
> `ProgressBar` and `LoadingSpinner` take no colour and no role: the indicator is `accent` and its
> track is the fill an input rests on, `chip` on a screen and `bg` on a dialog's panel or a card
> (COMP-192, COMP-196). A status a caller wants to show beside progress (on track, behind) is said
> in text beside it, never only in the indicator's colour.

> **Invariant — a text field never draws a password in clear.** `TextField` draws what is typed
> as it is, so it refuses a password keyboard (COMP-164) rather than show a password on screen and
> in every screenshot of it; masking is a password field's job, a different component.

> **Invariant — a dialog never closes itself.** `AlertDialog` is shown while the caller composes
> it and gone when the caller stops. A tap on an action, the back gesture and a tap outside it each
> report what the user did (COMP-133); none of them hides the dialog, so a caller that keeps it
> (a confirm the caller rejects, a dismissal it ignores) keeps it on screen, and the caller's state
> is always what the screen shows. A `DropdownMenu` is the same: it is shown while `expanded` is
> true, and a tap on an item, the back gesture and a tap outside it only report (COMP-203).

> **Invariant — there are two overlays, and only the menu is anchored.** `AlertDialog` is the one
> modal overlay, centred in a window of its own; `DropdownMenu` is the one anchored overlay, a
> popup placed against the layout that opens it (COMP-201), and `SelectField` and a header's icon
> action (COMP-107) open that same menu rather than one of their own. Nothing else in the library draws in a window over the screen: no
> bottom sheet, no tooltip, no snackbar host, no second kind of popup, and no picker dialog (a
> date or time is chosen in `AlertDialog`'s content, §23). A new overlay is a decision
> in #1, not a component that happens to call `Popup`.

> **Invariant — the system bars are inset by the layout, never by a screen.** `ListLayout`,
> `FullBleedLayout` and `FormLayout` (§13) and `GridLayout` (§26) inset their content by the window's system bars, and
> `NavigationBarLayout` (§22) insets its bar's items by the bottom and side bars and consumes the
> bottom inset for the screens it holds, or, as a rail, insets its items by the top, bottom and
> start bars and consumes the start inset; nothing else in an app does. A screen that pads itself
> for the status or navigation bar, or for the navigation bar's height, has fixed the symptom on
> one screen, and the next screen written without that line draws under the bar again. The
> background is not inset: `bg` fills the window behind both bars, except that under a
> `NavigationBarLayout`'s bar its `chip` fill runs down behind the navigation bar (COMP-221), and
> a rail's runs behind the status bar, the navigation bar and a start-side bar at its edge
> (COMP-233).

> **Invariant — a layout's header is `ScreenHeader`, built by the layout.** `ListLayout`,
> `FormLayout` and `GridLayout` take the header's parameters (title, overline, back, actions) and call
> `ScreenHeader` themselves, so a screen cannot put a different bar, or a fourth action, in its
> place.

> **Invariant — a surface is flat and has no colour of its own to pick.** `Card` is a `chip` fill
> and nothing else: no shadow, no elevation, and no colour, container or shape parameter. Depth
> would be a second way of telling surfaces apart that the roles do not carry (the FAB is flat for
> the same reason, decision 44 in #1), and a fill picked per call site is a colour the contrast
> rules have not seen. The one card that stands out from its siblings — the chosen option, the
> current leg, an unread notification — is `selected`, an `accent` outline the card draws
> (COMP-187), never a fill; a status — a warning, an error, offline — is a `Banner` (§24), whose
> caller picks a tone, never a colour. Neither adds a colour role: the outline is `accent`, the
> role of selection, and each tone is a role that already exists.

> **Invariant — a banner is in the flow, never over it, and insets nothing.** A `Banner` is laid
> out where it is composed, as wide as it is allowed, and pushes what follows it down: it is not
> an overlay, and it applies no system-bar or keyboard inset of its own, since the layout around
> it already has (COMP-120). A screen's own banner, the one that says what holds for the whole
> screen (offline), is the layout's `banner` (COMP-124): under the header, above the content, and
> not scrolled with it. Any other banner is content where the screen puts it.

> **Invariant — a banner's tone is a shape as well as a colour, and its text says it.** Each tone
> draws its own icon (COMP-252), so error, warning, success and information differ in shape for
> someone who cannot tell their colours apart, and the icon is decoration to a screen reader: the
> text, which is required, says what happened ("Offline — showing the saved journal").

> **Invariant — the touch target is laid out, not only drawn.** Every control measures at least
> `size.touch-target` (48dp) in both directions and the whole of that area takes the click, so a
> control drawn smaller still gets the full target and a neighbour cannot be placed over it.

## 1. The control tokens

- **COMP-001** `tokens/shared/controls.json` defines exactly these tokens, every one but the
  opacity of `$type` `dimension` (dp on Android, px on the web), the opacity of `$type` `number`:

| Token | Value | Used for |
| --- | --- | --- |
| `size.touch-target` | 48 | The minimum touch target of every control (COMP-022) |
| `size.button.min-width` | 58 | The text buttons' minimum drawn width (COMP-004) |
| `size.button.min-height` | 40 | The text buttons' minimum drawn height (COMP-004) |
| `size.icon-button.status` | 38 | `StatusIconButton`'s drawn circle (COMP-010) |
| `size.icon-button.transport` | 50 | `TransportIconButton`'s drawn circle (COMP-011) |
| `size.icon-button.fab` | 56 | `FabIconButton`'s drawn square (COMP-012) |
| `radius.button` | 8 | The text buttons' corners (COMP-004) |
| `radius.fab` | 16 | `FabIconButton`'s corners (COMP-012) |
| `border.dashed.width` | 2 | `SecondaryButton`'s dashed outline: stroke (COMP-005) |
| `border.dashed.dash` | 4 | … dash length |
| `border.dashed.gap` | 2 | … gap length |
| `opacity.disabled` | 0.38 | A disabled control's fill and ink (COMP-023) |
| `size.stepper-button` | 26 | The steppers' drawn `−` and `+` circles (COMP-060) |
| `size.toggle.width` | 44 | `Toggle`'s drawn track: width (COMP-050) |
| `size.toggle.height` | 24 | … height |
| `size.toggle.knob` | 18 | … the knob's diameter |
| `size.number-field.value-width` | 96 | `NumberField`'s value area, exactly: five digits in `NumericRole.Stat` with room to spare (COMP-080) |
| `size.picker.row` | 40 | One row of a duration-picker drum (COMP-090) |
| `size.picker.drum-width` | 48 | One drum's width (COMP-090) |
| `size.picker.word-drum-width` | 72 | A drum of words: the date picker's months and the time picker's periods (COMP-240, COMP-243) |
| `radius.chip` | 8 | A choice chip's corners (COMP-070) |
| `radius.field` | 8 | `NumberField`'s and `TextField`'s corners (COMP-080, COMP-160) |
| `opacity.picker-distant` | 0.3 | A picker row one row or more from the centre (COMP-091) |
| `size.icon` | 24 | An icon the library draws itself: the header's back arrow (COMP-101) |
| `size.list-item.one-line` | 56 | `StockListItem`'s minimum height with a headline alone (COMP-110) |
| `size.list-item.two-line` | 72 | … with a headline and supporting text |
| `size.dialog.min-width` | 280 | `AlertDialog`'s panel: its minimum width (COMP-130) |
| `size.dialog.max-width` | 560 | … its maximum width |
| `size.progress-ring.diameter` | 220 | `ProgressRing`'s ring, outer edge to outer edge (COMP-150) |
| `size.progress-ring.outer-gap` | 4 | The gap between the ring and the outer ring (COMP-151) |
| `size.progress-ring.tick-length` | 4 | An outer-ring tick's length (COMP-151) |
| `radius.dialog` | 28 | `AlertDialog`'s panel's corners (COMP-130) |
| `radius.undo-bar` | 8 | `UndoBar`'s corners (COMP-140) |
| `border.progress-ring.width` | 12 | `ProgressRing`'s ring: stroke (COMP-150) |
| `border.progress-ring.outer-width` | 4 | … the outer ring's stroke (COMP-151) |
| `border.progress-ring.tick-width` | 2 | … an outer-ring tick's width |
| `size.checkbox` | 18 | `Checkbox`'s and `CheckboxRow`'s drawn box (COMP-170) |
| `size.radio-button.diameter` | 20 | A `RadioGroup` option's drawn circle (COMP-175) |
| `size.radio-button.dot` | 8 | … the selected option's dot |
| `radius.checkbox` | 2 | The checkbox's corners (COMP-170) |
| `border.selection.width` | 2 | The unchecked checkbox's and unselected radio button's outline, the check's stroke, and a selected card's outline (COMP-170, COMP-175, COMP-187) |
| `radius.card` | 12 | `Card`'s corners (COMP-182) |
| `border.divider.width` | 1 | `HorizontalDivider`'s thickness (COMP-180) |
| `size.progress-bar.height` | 4 | `ProgressBar`'s height (COMP-190) |
| `size.loading-spinner.diameter` | 40 | `LoadingSpinner`'s ring, outer edge to outer edge (COMP-194) |
| `border.loading-spinner.width` | 4 | … its stroke |
| `size.menu.min-width` | 112 | `DropdownMenu`'s panel: its minimum width (COMP-200) |
| `size.menu.max-width` | 280 | … its maximum width |
| `size.menu.margin` | 48 | … the room it leaves between itself and the window's top and bottom (COMP-201, COMP-202) |
| `radius.menu` | 4 | … its corners (COMP-200) |
| `border.menu.width` | 1 | … its `dim` outline (COMP-200) |
| `size.navigation-bar.height` | 80 | `NavigationBarLayout`'s row of items, above the system bars (COMP-220) |
| `size.navigation-bar.indicator-width` | 64 | … the selected item's indicator: its width (COMP-224) |
| `size.navigation-bar.indicator-height` | 32 | … its height |
| `size.navigation-rail.breakpoint` | 600 | The narrowest `NavigationBarLayout` drawn as a rail rather than a bar (COMP-231) |
| `size.navigation-rail.width` | 80 | The rail's column of items, beside the system bars (COMP-232) |
| `size.navigation-rail.item-height` | 64 | … each item's height |
| `size.tab.indicator-height` | 3 | `TabRow`'s selected indicator: its height (COMP-261) |
| `size.tab.indicator-min-width` | 24 | … its narrowest width, under a short label |
| `size.slider.track-height` | 4 | `Slider`'s track: its height (COMP-280) |
| `size.slider.thumb` | 20 | … its thumb's diameter |
| `size.pull-refresh.indicator` | 48 | A `ListLayout`'s pull-to-refresh indicator: its disc's diameter (COMP-293) |
| `size.pull-refresh.threshold` | 80 | … the pull that refreshes when released, and where the disc rests while refreshing (COMP-291) |
| `border.pull-refresh.width` | 1 | … the disc's `dim` outline, inside its edge (COMP-293) |
| `size.badge.dot` | 6 | A `Badge.Dot`'s diameter (COMP-227) |
| `size.badge.count` | 18 | A `Badge.Count`'s minimum height and width: one line of `TextRole.Meta` (COMP-227) |
| `border.badge.width` | 2 | The `chip` ring around a badge, outside its edge (COMP-227) |

  The status size, the stepper button, the toggle track, the checkbox and the radio button are
  below the touch target, the toggle's knob is inside its track, the radio button's dot is inside
  its circle, the badge is smaller than the icon it sits on, the tab indicator is thinner than the
  divider's row it sits in and narrower than a touch target, the slider's thumb is below the touch
  target and its track thinner than the thumb, the pull-to-refresh disc holds the loading spinner
  inset `spacing.xs` and the threshold is a full disc or more, and the other sizes are at least as
  large: the
  point of COMP-022 is that a smaller drawn control still gets the full target.

- **COMP-002** `dist/web/tokens.css` declares a custom property per control token beside the
  spacing scale (TOK-040), a dimension in px and the opacity as a number (`--size-touch-target:
  48px`, `--opacity-disabled: 0.38`), and `dist/web/tokens.js` exports `size`, `radius`, `border`
  and `opacity` (TOK-041). The input tokens ship to the web too, though the web has no components
  (decision 3 in #1): one source, and a web form can match the apps' sizes if it wants to.
- **COMP-003** `GeneratedTokens.kt` holds an `internal const val` per control token (TOK-050):
  `SIZE_TOUCH_TARGET: Int = 48` … `OPACITY_DISABLED: Float = 0.38f`.

Where the values come from: the source apps draw the status button at 38dp and the transport
button at 50dp (Interval Trainer's spec gives "approximately 36–40" and "approximately 50"; Simple
Water fixed them at 38 and 50), and their FAB is Material 3's own, 56dp with 16dp corners. Their
text buttons are Material 3's `Button`, so they draw at least 58 by 40dp, and their corners are
`spacing.sm`, 8dp; their disabled opacity is Material's 0.38. (One line of `BodyStrong` is about
19dp tall once Compose trims its line height at the top and bottom, so the padding alone would draw
35dp: the minimum is what keeps the apps' 40.) The
dashed outline is new: both apps draw it 4dp wide with a 4dp dash and a 2dp gap on the outside of
the 48dp touch box, which puts it 4dp away from the 40dp button above and below. Here it is drawn
inside the button's own edge, so 2dp wide shows the same weight.

The input sizes are the source apps' own literals: the 26dp stepper button (their `DS-008`), the
44 by 24dp toggle track with an 18dp knob, the 96dp number field, and the picker's 40dp rows and
48dp drums (Interval Trainer's `DS-009`). The apps rounded chips and the number field with
`spacing.sm`, 8dp; that is now `radius.chip` and `radius.field`, since a radius is not padding.
A chip is drawn as tall as its touch target, 48dp, rather than 40dp inside it like a button, so
the gap between drawn chips is `spacing.sm` down as well as across whatever the labels wrap to. The picker's
0.3 is Interval Trainer's fade; its 0.7 scale and three visible rows are behaviour, stated in
COMP-090 and COMP-091, not tokens.

The word drum is new: a short month name or a period name in `NumericRole.Inline` runs to five
characters in common locales (`janv.`, `sept.`, `vorm.`), about 48dp at its 0.6em advance, so
72dp holds seven with room either side; the year's four digits fit the 48dp drum.

The selection sizes are what Simple Stretch and chores-web-android render through Material 3's
`Checkbox` and `RadioButton`: an 18dp box with 2dp corners and a 2dp stroke, and a 20dp circle with a
2dp stroke. Material's selected radio button is a 2dp ring around a 12dp dot, both in its primary
colour; here the selected circle is filled `accent` and the dot is `onAccent` (COMP-175), so it is
8dp, leaving a 6dp `accent` ring around it as wide as the toggle's 3dp inset is at its size.

The surface sizes are what Simple Stretch and chores-web-android render through Material 3's `Card`
and `HorizontalDivider`: the card's medium shape, 12dp corners (chores' own `Corner.md`, which it
uses for the shadow it draws around a selected theme card), and the divider's 1dp thickness.

The menu sizes are what chores-web-android renders through Material 3's `DropdownMenu`: a panel 112
to 280dp wide with 4dp corners (its extra-small shape), kept 48dp from the window's top and bottom.
Material separates the panel from the screen with a shadow; the library is flat, so the panel has
a 1dp outline instead (COMP-200).

The navigation sizes are what Simple Stretch and chores-web-android render through Material 3's
`NavigationBar`: an 80dp bar and a 64 by 32dp indicator, and Material's 6dp badge dot. Material's
count badge is 16dp tall around 11sp text; here it holds one line of `Meta`, so it is 18dp
(COMP-227). The ring is new: Material's badge has none (COMP-230 says why this one does).

The tab sizes are what Road Trip renders through Material 3's `PrimaryTabRow`: a 3dp indicator as
wide as its tab's label and at least 24dp. The row is a touch target high, Material's 48dp text
tab, so it needs no token of its own.

The slider sizes are Material 3's slider before version 1.3, a 4dp track and a 20dp round thumb
(§27 says why not 1.3's, which Road Trip renders today).

The pull-to-refresh threshold is Material 3's `PullToRefreshDefaults.PositionalThreshold`, 80dp,
which Road Trip's lobby renders. Material's indicator is a 40dp container with a shadow around a
smaller arc; here the disc holds the library's own 40dp `LoadingSpinner` (COMP-194) inset
`spacing.xs`, so it is 48dp, and it is outlined 1dp in `dim`, as the menu panel is, rather than
shadowed (COMP-293).

The progress sizes are what Simple Stretch and chores-web-android render through Material 3's
`LinearProgressIndicator` and `CircularProgressIndicator`: a 4dp bar, and a 40dp circle (Material's
48dp indicator less its 4dp inset) with a 4dp stroke.

The structure sizes are what the apps render through Material 3: its 24dp icon grid (their back
arrow was Material's `ArrowBack`) and its `ListItem`'s 56dp one-line and 72dp two-line rows.

The feedback sizes are the apps' own. Their dialog was Material 3's `AlertDialog`, which draws a
panel 280 to 560dp wide with 28dp corners; its 24dp padding and the 16dp and 24dp between title,
body and actions are the spacing scale's `xxl` and `lg`. Their undo bar's corners were `spacing.sm`,
8dp, now `radius.undo-bar`. Simple Water drew the ring 220dp across with a `spacing.md` (12dp)
stroke and the outer ring with a `spacing.xs` (4dp) stroke, gap and tick, its ticks 2dp wide: a
stroke is not padding, so those are `border.progress-ring.*` and `size.progress-ring.*` now, at the
same values.

## 2. Buttons

- **COMP-004** `PrimaryButton(text, onClick, modifier = Modifier, enabled = true)` draws `text` in
  `TextRole.BodyStrong` and `onAccent` on an `accent` fill with `radius.button` corners, padded
  `spacing.lg` left and right and `spacing.sm` above and below and centred, drawn at least
  `size.button.min-width` by `size.button.min-height` (58 by 40dp) inside its 48dp-high touch
  target. It is the single primary action of
  a screen — Start, Save.
- **COMP-005** `SecondaryButton(text, onClick, modifier = Modifier, enabled = true)` has
  `PrimaryButton`'s shape, padding and text role, a `chip` fill, `dim` text and a dashed `line`
  outline (`border.dashed.*`) drawn just inside its edge. It is for optional or additive actions —
  `+ Interval`, Skip, Custom….
- **COMP-006** `DestructiveButton(text, onClick, modifier = Modifier, enabled = true)` has
  `PrimaryButton`'s shape, padding and text role on a `destructive` fill, its text in whichever of
  `fg` and `bg` contrasts more with `destructive` — the rule `ColdfrontTheme` already uses for
  Material's `onError` (COLOR-060). It is reserved for a confirmed or saved-state deletion; deleting
  something undo restores, or an unsaved row, is plain (the apps' `DS-003` and `DS-004`).

- **COMP-007** `TextButton(text, onClick, modifier = Modifier, enabled = true)` has
  `PrimaryButton`'s shape, padding, minimum size and text role with no fill and no outline: `text`
  in `TextRole.BodyStrong` and `fg`, drawn over whatever is behind it — a screen's `bg`, a dialog's
  `chip` panel, a list row. It is any labelled action that is not the screen's primary, an optional
  addition or a deletion: Clear filters, Mark as read, View log, Previous and Next, Retry, a Cancel
  on a screen. A disabled one draws its text at `opacity.disabled` (COMP-023) and still has no fill.
- **COMP-008** In every palette and accent `TextButton`'s text, `fg`, reaches 4.5:1 on `bg` (COLOR-040) and on
  `chip`, the two surfaces it is put on.

There is no `onDestructive` colour role. Simple Water and Interval Trainer draw this text in `fg`,
which is light in their dark-only themes; in a light mode `fg` is near-black, and on Stretch's dark
`destructive` (a pale pink) light text fails. Taking the more contrasting of `fg` and `bg` keeps
every palette and accent legible without a fifteenth role.

`TextButton` is what Simple Stretch and chores-web-android draw with Material's `TextButton`
outside a dialog's own actions and a top bar's (those are `AlertDialog`'s, COMP-132, and
`ScreenHeader`'s, COMP-102): an action beside a heading (Stretch's Skip today and Resume today), in
a row (chores' History, Mark as read, Clear filters, Check now), under a list (Previous and Next),
a link-like row in settings (View event log, the releases pages), Retry and a Cancel on a screen,
and Delete stretch, Delete user and Delete theme inside a dialog's content, which open a
confirmation. They take `enabled` (Save until the form is valid, Previous on the first page) and a
`modifier` (`weight`, padding), and nothing else. Material drew their text in `accent`; `accent` on
`bg` is 2.9:1 in Water dark and 4.0:1 and 4.3:1 in chores dark and light, and on `chip` 2.4:1 in
Water dark, so the text is `fg`, set apart from body text by `BodyStrong` and its place, as the
header's text action (COMP-102) and the undo bar's action (COMP-140) already are. With no fill it
sits on a dialog's `chip` panel as well as on `bg`, and `fg` reaches 4.5:1 on both in every palette and accent
(COMP-008). The undo bar's action is a `TextButton` on the bar's `chip` (COMP-140).

What those call sites use that `TextButton` deliberately does not take:

- **A colour.** chores' points log draws Delete entry and its confirmation's Delete in `error`
  through `textButtonColors`. `destructive` text on `chip` is 3.6:1 in Interval, Water and
  Vocabulary dark, so it cannot go on the dialog panel; a confirmation's Delete is `AlertDialog`'s
  destructive affirmative (COMP-132), and the button that opens it is a `TextButton` like Stretch's
  Delete stretch. No other call site sets a colour.
- **An icon.** Stretch's New stretch… draws Material's `Add` icon before its text, in two places.
  The library's text buttons are text only (as `PrimaryButton` is, COMP-004), so the icon becomes a
  `+` in the label, as `SecondaryButton`'s `+ Interval` does.
- **Arbitrary content.** chores' dashboard draws a count over a caption inside a `TextButton` (Due
  now, Due soon): a tile, not a labelled action, which stays the app's own.

`AlertDialog`'s Cancel is not a `TextButton`: it is `dim`, quieter than any other action, beside a
filled affirmative (COMP-132, decision 59 in #1), and a second ink would be the colour parameter
`TextButton` does not take. The name is Material's, as `AlertDialog`'s and `TextField`'s are
(COMP-130, §17): an app that still has Material 3 of its own imports one `TextButton` or the
other, and a migrated call changes its import and passes its label as `text`.

## 3. Icon buttons

- **COMP-010** `StatusIconButton(icon, contentDescription, onClick, modifier = Modifier,
  enabled = true, badge = null)` draws `icon` (an `ImageVector`, at its own size) tinted `fg`,
  centred on a `chip` circle `size.icon-button.status` across, centred in its touch target, and
  over it `badge`, if given (COMP-229).
- **COMP-011** `TransportIconButton(icon, contentDescription, onClick, modifier = Modifier,
  enabled = true)` is the running-screen control: the same as `StatusIconButton` on a circle
  `size.icon-button.transport` across.
- **COMP-012** `FabIconButton(icon, contentDescription, onClick, modifier = Modifier,
  enabled = true)` draws `icon` tinted `onAccent` on an `accent` square `size.icon-button.fab`
  across with `radius.fab` corners, flat (no shadow).
- **COMP-013** `contentDescription` is the control's content description, so a screen reader
  announces it and `onNodeWithContentDescription` finds the clickable node. A blank one fails with
  an `IllegalArgumentException` that says so.

`FabIconButton` takes `enabled` too, though the apps' FAB had none, so the six controls share one
shape of call; the FAB is drawn by these components rather than wrapping Material's
`FloatingActionButton`, so it has the same touch, disabled and colour behaviour as the others and
no elevation of its own.

## 4. Behaviour every control shares

COMP-020 and COMP-021 are the buttons'; COMP-022 to COMP-024 hold for every control on this page,
the inputs (§6 to §10, §17, §18 and §27) and a clickable `Card` (§19) included, each of which states its own click and accessibility behaviour.

- **COMP-020** A click calls `onClick` once. A disabled control ignores clicks.
- **COMP-021** Each button is one node to accessibility services: role `Button`, its text or
  content description, and its enabled state (a disabled control reports itself disabled).
- **COMP-022** Each control measures at least `size.touch-target` wide and high, whatever it
  draws (a choice chip's width is its share of the row, COMP-070), and a click anywhere in that area reaches it: a `StatusIconButton` drawn 38dp
  across is 48dp to touch, and a click in its corner, outside the circle, counts; so does one
  beside a 24dp-high toggle track or a 26dp stepper button.
- **COMP-023** A disabled control draws its fill, outline and ink at `opacity.disabled` over what
  is behind it, and a control with no fill (`TextButton`, COMP-007) still has none: the opacity
  scales a colour's own alpha, so a transparent fill stays transparent. Its shape and size do not
  change. (Simple Water and Interval Trainer dim a disabled icon button's icon to `dim` instead,
  and their text buttons by opacity; one rule now covers all seven, and the inputs follow it.)
- **COMP-024** Every colour is read from `ColdfrontTheme.colors` and every padding from
  `ColdfrontTheme.spacing` when the control draws: an app's own `ColdfrontColors` and `Spacing`
  reach every control.

## 5. The components sheets

- **COMP-040** A buttons sheet per mode, in the default accent — on `bg`, the four text buttons enabled and
  then disabled (`TextButton` once on `bg` and once on a `chip` panel, as in a dialog's content),
  and the three icon buttons enabled and then disabled — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![buttons, dark](../screenshots/components/buttons/dark.png) | ![buttons, light](../screenshots/components/buttons/light.png) |

- **COMP-041** An inputs sheet per mode, in the default accent — on `bg`, toggles on and off, steppers, single-
  and multi-select chips, number fields, the duration picker and text fields (one line with a value,
  several lines empty with a placeholder), each enabled and disabled — rendered
  inside `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull
  request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![inputs, dark](../screenshots/components/inputs/dark.png) | ![inputs, light](../screenshots/components/inputs/light.png) |

- **COMP-042** A structure sheet per mode, in the default accent — side by side, a `ListLayout` (a header with
  a back button and an icon action, `StockListItem` rows with and without supporting text and
  trailing content, and a FAB in the bottom slot), a `FullBleedLayout` (a running countdown: a
  caption at the top, a `ProgressRing` in the centre and a `TransportIconButton` at the bottom)
  and a `FormLayout` (a header with a text action, centred content and the primary action) —
  rendered inside `ColdfrontTheme(darkTheme = …)`, is a
  committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![structure, dark](../screenshots/components/structure/dark.png) | ![structure, light](../screenshots/components/structure/light.png) |

- **COMP-043** A feedback sheet per mode, in the default accent — on `bg`, three dialog panels (a sentence with
  Cancel and an affirmative, a destructive confirmation, and composable content — a `TextField`, a
  `NumberField` with a suffix, `ChoiceChips` with one chip selected and a `CountStepper`, resting on `bg`
  (COMP-136) — with the affirmative disabled), an undo bar, and a progress ring without and then with the outer ring and its ticks —
  rendered inside `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every
  pull request. The panels are drawn in the sheet, not in windows of their own, so one image holds
  all three; the platform's dimming behind a real dialog is not part of the component.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![feedback, dark](../screenshots/components/feedback/dark.png) | ![feedback, light](../screenshots/components/feedback/light.png) |

- **COMP-044** A progress-ring arcs sheet per mode, in the default accent — on `bg`, three rings side by side,
  one for each `ArcRole` (`Accent`, `Recovery`, `Neutral`, COMP-154), each with a countdown and the
  phase it stands for in the middle, as Interval Trainer's running screen shows them — rendered
  inside `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull
  request. In both modes the same sheet is also shot with each ring at 176dp,
  Interval Trainer's running-screen size (COMP-156).

| | Dark | Light |
| --- | --- | --- |
| default accent | ![progress ring arcs, dark](../screenshots/components/progress-ring/dark.png) | ![progress ring arcs, light](../screenshots/components/progress-ring/light.png) |
| at 176dp | ![progress ring arcs at 176dp, dark](../screenshots/components/progress-ring/176-dark.png) | ![progress ring arcs at 176dp, light](../screenshots/components/progress-ring/176-light.png) |

- **COMP-045** A selection sheet per mode, in the default accent — on `bg`, checkboxes (a bare `Checkbox`
  checked and unchecked, and `CheckboxRow`s) and `RadioGroup`s in one column and in three, each
  enabled and then disabled, and beside them a dialog panel holding `CheckboxRow`s and a
  `RadioGroup` resting on `bg` (COMP-136), as chores' filters dialog would — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![selection, dark](../screenshots/components/selection/dark.png) | ![selection, light](../screenshots/components/selection/light.png) |

- **COMP-046** A surfaces sheet per mode, in the default accent — on `bg`, a list of `StockListItem`s with a
  `HorizontalDivider` between them, as Simple Stretch's settings and goals lists draw them; and
  beside it two cards side by side holding a stat each, as Stretch's trends screen does, a
  clickable card, as chores' dashboard draws a person, a card holding a `HorizontalDivider` between
  two lines of text, as chores' expanded chore row does, and a card holding a `StockListItem` with
  a `Toggle` and a `CountStepper`, resting on `bg` (COMP-184) — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![surfaces, dark](../screenshots/components/surfaces/dark.png) | ![surfaces, light](../screenshots/components/surfaces/light.png) |

- **COMP-047** A progress sheet per mode, in the default accent — on `bg`, Simple Stretch's goals for a day (a
  goal's name and count over a `ProgressBar`, met, partly met and not started), and a `Card` holding
  two bars side by side with their values, as chores' dashboard draws a person's points; beside
  them the `LoadingSpinner` where chores-web-android shows one: alone in a screen's content area, over
  a caption (the database gate), in a card in place of a chore row's actions, and beside a disabled
  `PrimaryButton` while a form saves — rendered inside `ColdfrontTheme(darkTheme = …)` with the
  test clock paused at the spinner's start (COMP-194), is a committed screenshot, verified on every
  pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![progress, dark](../screenshots/components/progress/dark.png) | ![progress, light](../screenshots/components/progress/light.png) |

- **COMP-048** A menus sheet per mode, in the default accent — on `bg`, chores-web-android's menus open under
  their triggers: the user menu under an avatar-sized icon button (a "Signed in as" line, a
  `HorizontalDivider` and Log out with a leading icon), the assignee checklist under a
  `StatusIconButton` (two of three checked), the same menu with no assignees (its one item
  disabled) and the due-within filter (its current choice checked); beside
  them `SelectField`s closed, enabled and disabled, one with its menu open under it, the chosen
  value checked, and one inside a `Card`, resting on `bg` (COMP-208) — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.
  The panels are drawn in the sheet, not in popup windows of their own, as the dialog's are
  (COMP-043), so one image holds them all with what they open from.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![menus, dark](../screenshots/components/menus/dark.png) | ![menus, light](../screenshots/components/menus/light.png) |

- **COMP-049** A navigation sheet per mode, in the default accent — on `bg`, three phones 360dp wide side by
  side, each a `NavigationBarLayout` holding a `ListLayout`: chores' five destinations with
  Dashboard selected and a count badge on Chores; the same bar with Chores selected and its count
  above 99, so the badge sits on the indicator; and Simple Stretch's five, Goals selected with its
  selected icon, a long label cut short and no badges; and under them `StatusIconButton`s with a
  count (chores' bell), with a dot (a set filter) and disabled with a dot — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.
  Robolectric's window has no system bars, so the bars end at the phones' bottom edges; COMP-221's
  tests dispatch insets of their own.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![navigation, dark](../screenshots/components/navigation/dark.png) | ![navigation, light](../screenshots/components/navigation/light.png) |

## 6. Toggle

- **COMP-050** `Toggle(checked, onCheckedChange, contentDescription, modifier = Modifier,
  enabled = true)` draws a pill-shaped track `size.toggle.width` by `size.toggle.height`, centred in
  its touch target, with a round knob `size.toggle.knob` across inset equally from the track's top,
  bottom and nearer end: when `checked`, an `accent` track with an `onAccent` knob at the end; when
  not, a `chip` track (`bg` inside a dialog, COMP-136) with an `fg` knob at the start. It is drawn with Compose Foundation, never
  Material's `Switch`.
- **COMP-051** A tap calls `onCheckedChange(!checked)` once. The toggle draws `checked` and nothing
  else: a tap the caller ignores leaves it as it was.
- **COMP-052** The toggle is one node to accessibility services: role `Switch`, toggleable state
  on or off (which a screen reader announces as its state), its `contentDescription`, and its
  enabled state. A blank `contentDescription` fails with an `IllegalArgumentException`.

The source apps drew the knob `fg` in both states. On a light mode's `accent` that is near-black on
a saturated fill, so the on knob is `onAccent`, the role made to sit on `accent` (decision 27 in
#1); off, the knob stays `fg` on `chip`.

## 7. Steppers

- **COMP-060** `ValueStepper(label, onDecrement, onIncrement, decrementDescription,
  incrementDescription, modifier = Modifier, decrementEnabled = true, incrementEnabled = true)` is a
  row of a `−` button, `label` in `NumericRole.Stat` (`fg`) padded `spacing.sm` left and right, and
  a `+` button, centred vertically. Each button is a `chip` circle (`bg` inside a dialog, COMP-136) `size.stepper-button` across with
  its glyph (`−` U+2212, `+`) in `TextRole.BodyStrong` and `fg`, centred in its touch target. It is
  for a value that is not a plain count, such as a time of day in 30-minute steps: the caller owns
  the value, the step and the label.
- **COMP-061** A tap on `−` calls `onDecrement` once and a tap on `+` calls `onIncrement` once. A
  disabled button ignores taps and draws at `opacity.disabled` (COMP-023).
- **COMP-062** Each stepper button is one `Button` node labelled by its description, not its glyph,
  with its enabled state. A blank description fails with an `IllegalArgumentException`. The label is
  a polite live region, so a screen reader announces the new value after a tap.
- **COMP-063** `CountStepper(count, onCountChange, decrementDescription, incrementDescription,
  modifier = Modifier, range = 1..99, step = 1, enabled = true)` is a `ValueStepper` whose label is
  `count`. `−` reports `count - step` and `+` reports `count + step`, each clamped to `range`: from 9
  in `1..10` with a step of 3, `+` reports 10.
- **COMP-064** `−` is disabled once `count` is at or below `range.first` and `+` once it is at or
  above `range.last`. A `count` outside `range` shows as it is, and the button towards the range
  reports the nearer end: 150 in `1..99` reports 99 for `−`. `enabled = false` disables both
  buttons and draws the count at `opacity.disabled` too (a count at an end of its range keeps its
  ink: only that button is disabled). An empty `range` or a `step` below 1 fails with an
  `IllegalArgumentException`.

`CountStepper` keeps the apps' 1 to 99 default, their rounds count. The apps wrote "Decrease
rounds" and "Increase rounds" into it; a library cannot know the noun, so the descriptions are
parameters, required like an icon button's. The apps laid the count in a fixed 24dp box; here it is
`ValueStepper`'s padded label, so a three-digit count is not clipped.

## 8. Choice chips

- **COMP-070** `ChoiceChips(options, isSelected, onToggle, modifier = Modifier, multiSelect = false,
  columns = options.size, descriptions = null, enabled = true)` lays the options out `columns` to a
  row, every chip the same width (a short last row keeps the full rows' width and leaves the rest
  empty). Each chip is drawn at least `size.touch-target` high, filling its touch target, with
  `radius.chip` corners, its label centred and padded `spacing.xs` left and right and `spacing.sm`
  above and below; chips are `spacing.sm` apart across and down. The whole chip takes the tap.
- **COMP-071** A chip for which `isSelected(index)` is true has an `accent` fill and its label in
  `TextRole.BodyStrong` and `onAccent`; any other chip has a `chip` fill (`bg` inside a dialog,
  COMP-136) and its label in
  `TextRole.Body` and `fg`.
- **COMP-072** A tap on a chip calls `onToggle(index)` once; the chips draw `isSelected` and nothing
  else. A disabled group ignores taps and draws every chip at `opacity.disabled`.
- **COMP-073** With `multiSelect` false the row is a selectable group and each chip a `RadioButton`
  node with its selected state; with `multiSelect` true each chip is a `Checkbox` node with its
  toggleable state. Each chip is one node with its enabled state.
- **COMP-074** `descriptions`, when given, replace each chip's label for accessibility ("Monday" for
  "M"). An empty `options`, `columns` below 1, or `descriptions` of another length than `options`
  fails with an `IllegalArgumentException`.

A chip's width is its share of the row, so whether it is 48dp wide is the caller's choice of
`columns`: seven day chips in one row need 7 × 48 + 6 × 8 = 384dp, wider than a 360dp phone's
content, so a week on a phone is two rows (four and three) for a full target, or one row a little
narrower. The height is always the full target.

The source apps drew a selected chip's label in `bg`; on `accent` that is `onAccent`'s job now
(decision 27 in #1).

## 9. Number field

- **COMP-080** `NumberField(value, onValueChange, contentDescription, modifier = Modifier,
  suffix = null, enabled = true, imeAction = ImeAction.Done, onImeAction = {})` draws a `chip` fill
  (`bg` inside a dialog, COMP-136) with `radius.field` corners, padded `spacing.md` left and right and `spacing.sm` above and below,
  at least `size.touch-target` high; inside it `value` in `NumericRole.Stat` and `fg` in an area
  exactly `size.number-field.value-width` wide, with an `accent` cursor, then `suffix`, if any, in
  `TextRole.Meta` (`dim`) `spacing.sm` after it. A disabled field draws its fill and ink at
  `opacity.disabled` and cannot be focused or edited.
- **COMP-081** Only digits are kept, at most five: typed or pasted text is filtered to its digits
  and cut to the first five, and `onValueChange` is called with the result only when it differs from
  `value`. Whether the number is valid (in range, non-empty) is the caller's decision.
- **COMP-082** The field asks for the number keyboard and `imeAction` (Done unless the caller says
  otherwise). The keyboard's action key calls `onImeAction`, then does what the platform does for
  that action: Done closes the keyboard, Next moves focus to the next field.
- **COMP-083** The field is one editable text node labelled by its `contentDescription`; a blank one
  fails with an `IllegalArgumentException`. The whole drawn field, the suffix and the padding
  included, is the text field: a tap anywhere on it focuses it.

The value area is a fixed width, where the apps gave it a minimum: Compose's `BasicTextField` has a
minimum width of its own, ten characters of its style (120dp in `NumericRole.Stat`), which
overrode the apps' 96dp minimum and drew their field wider than intended. A fixed 96dp holds the
five digits COMP-081 allows (about 60dp) and keeps a field the same width whatever it holds.

The IME action is new: the apps' field had none, so a form of several fields could not move from
one to the next from the keyboard. The minimum height is new too: the apps drew 44dp.

## 10. Duration scroll picker

- **COMP-090** `DurationScrollPicker(minutes, seconds, onDurationChange, minutesDescription,
  secondsDescription, modifier = Modifier, minutesRange = 0..59, secondsRange = 0..59,
  enabled = true)` is two drums, minutes and seconds, joined by a fixed `:` `spacing.lg` wide. Each
  drum is `size.picker.drum-width` wide and shows three rows `size.picker.row` high (the centre row
  and one either side), so the picker is 120dp tall. Each row is its value as two digits; the digits
  and the `:` are `NumericRole.Inline` in `fg`.
- **COMP-091** The value given is a drum's centre row, level with the `:`, at full size and opacity;
  a row one row or more from the centre is drawn at `opacity.picker-distant` and 0.7 of its size,
  easing linearly in between as the drum scrolls. The row is that size because of its role, never a
  larger role scaled down.
- **COMP-092** A drum reports only once the user has scrolled it and it has settled: it snaps a row
  to the centre and calls `onDurationChange` with that row's value and the other unit's current
  value (never one captured when the picker appeared), and only if the row differs from the value
  the drum shows (the value given, clamped to the range). Showing the picker reports nothing.
- **COMP-093** A drum stops at the ends of its range; it does not wrap from 59 to 00. A value given
  outside its range is shown at the nearer end and nothing is reported until the user scrolls.
- **COMP-094** When the caller passes a different value, the drum moves to it without reporting; a drum the user scrolled to a value the caller does not take moves back (COMP-246).
- **COMP-095** Each drum is one adjustable node: its description (`minutesDescription`,
  `secondsDescription`), its value as its state description, its range as range information, and a
  set-progress action that reports the value asked for, rounded and clamped to the range, as the
  user's choice (when it differs from the value shown, as in COMP-092). The rows themselves are hidden from accessibility services. A disabled picker does
  not scroll, has no set-progress action, reports itself disabled and draws at `opacity.disabled`. A
  blank description fails with an `IllegalArgumentException`.

The drums do not wrap because Interval Trainer's do not, and a duration's ends are real ends: 0 is
the shortest, and wrapping 59 seconds to 00 without carrying a minute would surprise. The
accessibility node, the response to a value the caller changes and `enabled` are new: Interval
Trainer's drums were plain scrolling lists, read row by row, that ignored a new value once shown.

## 11. Screen header

- **COMP-100** `ScreenHeader(title, modifier = Modifier, back = null, action = null,
  overline = null, actions = emptyList())` is a row as wide as it is allowed, padded `spacing.lg`
  left and right and `spacing.md` above and below, and exactly `size.touch-target` high inside that
  padding, so it is 72dp tall whatever it holds. In it, centred vertically: the back button, if
  any; the title, starting at the padding when there is no back button and taking the width the
  buttons leave; and the actions, if any, at the end edge. `title` is one line of
  `TextRole.Title` in `fg`, cut short with an ellipsis when it is wider than its space.
- **COMP-101** `back`, a `ScreenHeaderBack(contentDescription, onClick)`, is a `StatusIconButton`
  (COMP-010) drawing the library's back arrow — `size.icon` across, pointing to the start, so it
  points right in a right-to-left layout — `spacing.sm` before the title. Its `contentDescription`
  labels it, as COMP-013 says; a blank one fails.
- **COMP-102** Each action is a `ScreenHeaderAction`:
  `ScreenHeaderAction.Icon(icon, contentDescription, onClick, enabled = true, badge = null,
  menu = null)` is a `StatusIconButton`, and `ScreenHeaderAction.TextAction(label, onClick,
  enabled = true)` draws `label` in `TextRole.BodyStrong` and `fg` on a `chip` fill with the text
  buttons' corners, padding and minimum size (COMP-004), with no outline. Both share COMP-020 to
  COMP-023: a click calls `onClick` once, a disabled action ignores it and draws at
  `opacity.disabled`.
- **COMP-103** The title is a heading to accessibility services, so a screen reader can jump to it.
- **COMP-104** `overline`, if given, is one line of `TextRole.Meta` in `dim` directly above the
  title, starting where the title starts and cut short with an ellipsis as the title is: a line of
  context that stays while the screens change, such as Road Trip's "On the road: …" or a chores
  household's name. The overline and the title together are centred vertically in the 48dp, which
  holds both, so the header stays 72dp. The overline is its own text node,
  read before the title, and not a heading. A blank `overline` fails with an
  `IllegalArgumentException`; a screen with no context passes `null`.
- **COMP-105** `actions` are drawn in order, from the title's end toward the end edge (so the last
  is at the end edge, the left one in a right-to-left layout), `spacing.sm` after the title and
  `spacing.xs` between neighbours' touch targets. `action` is the one-action form kept from
  before: `action = a` draws exactly as `actions = listOf(a)`. A header holds at most three
  actions; a fourth, or an `action` given together with a non-empty `actions`, fails with an
  `IllegalArgumentException`. There is no overflow menu.
- **COMP-106** An icon action's `badge` (a `Badge`, COMP-227) is drawn on its `StatusIconButton`
  exactly as COMP-229 says, and its node says the action's `contentDescription` and then the
  badge's: chores' notification bell with its unread count. A text action takes no badge.
- **COMP-107** An icon action's `menu`, a `ScreenHeaderMenu(expanded, onDismissRequest, content)`,
  is a `DropdownMenu` (COMP-200 to COMP-204) of `expanded`, `onDismissRequest` and `content`
  anchored to that action's button: chores' account menu ("Signed in as …" and Log out). The
  action's `onClick` is what opens it, by the caller setting `expanded`; a tap on the action
  reports and opens nothing itself, as no menu closes itself (the invariant on overlays). At the
  end edge the menu opens below the button with their end edges aligned (COMP-201).
- **COMP-108** In every palette and accent the header adds no colour pairing of its own: the
  title is `fg` on `bg` (COLOR-040), the overline `dim` on `bg` (COLOR-042, as a list row's
  supporting text), the actions `StatusIconButton`s and text buttons on `chip` (COMP-008), and a
  badge `destructive` on its `chip` ring and on `bg` (COMP-230).
- **COMP-109** A headers sheet per mode, in the default accent — on `bg`, each 360dp wide, the top
  bars the apps draw: Road Trip's journal during a trip (an overline, Refresh and Settings); a
  title too long for the space a back button and two actions leave, cut short; chores' chore list
  (the household's name as the overline, the account menu's action, the bell with an unread count
  and Add chore); the same with a count above 99; an edit form's Delete and Save; and the same
  form with both disabled — rendered inside `ColdfrontTheme(darkTheme = …)`, is a committed
  screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![headers, dark](../screenshots/components/headers/dark.png) | ![headers, light](../screenshots/components/headers/light.png) |

> **Invariant — a header's actions are buttons it draws, never a slot.** `actions` is a list of
> `ScreenHeaderAction`s, at most three, each an icon button or a text button the header draws. It
> is not a `@Composable` slot, so a screen cannot put a status icon that is not a button, a
> search field or a fourth button in the bar, and every action keeps its 48dp target, its
> required description and its disabled rule. A state the bar shows, such as Road Trip's online
> icon, is said in the overline's text or as a `Badge` on an action, never as a drawing with no
> action behind it.

The apps' headers: Simple Water's and Interval Trainer's `ScreenHeader` held a title, a back
button and one action. Road Trip's shell has one `CenterAlignedTopAppBar` (`AppShell.kt`) whose
title is a `Column` of the active trip's name, "On the road: …" in `labelSmall`, one line with an
ellipsis (ANDTRIP-009, "a compact overline above the per-screen title"), over the screen's title,
also one line with an ellipsis; its actions are `OnlineBadge` (a Wi-Fi icon tinted `primary` or
`error`, not a button) and a Settings `IconButton`; the journal and the lobby draw a Refresh
`IconButton` in a row of their own under it. chores-web-android's `TopAppBar` (`ChoresApp.kt`) has a
`Column` title too, the household's name in the brand serif over the screen's label in
`bodySmall`; its avatar, a letter in a circle that opens the account menu, in the navigation-icon
slot; and as actions the notification bell with its unread count and, on the chore list, Add
chore. Both bars hold three things at most and cut their titles to one line.

So the header takes three actions and an overline. Three is what both bars hold, and on a 360dp
phone a back button and three actions still leave the title about 110dp; Material's own guidance
puts actions past three in an overflow menu, which no call site needs, so a fourth fails rather
than being drawn off the edge or hidden in a menu nobody asked for. The overline is the smaller
line above, as Road Trip has it: chores' order, a large brand name over a small screen label, puts
the household above the screen too, but in `Meta` and `dim`, so the screen's own title is the
heading on every screen. The title no longer wraps (the apps' headers let it): with three actions
beside it a wrapped title would make the header grow on some screens and not others, which
decision 55 in #1 ruled out, and both bars already cut theirs to one line.

The header's start holds only the back button. chores' avatar moves to the actions, as an icon
action with the account menu (COMP-107); the avatar's letter is not an icon, so it becomes the
app's person icon, the name staying in the menu's "Signed in as" line. The online state of Road
Trip is not an action: the invariant above leaves it to the overline's text or a badge. The
apps drew the text action as Material's `TextButton`, its label in `accent` on nothing. `accent`
text on `bg` falls below 4.5:1 in three presets (Water dark 2.9:1, chores dark 4.0:1 and light
4.4:1), so the label is `fg`, and the `chip` fill is what marks it as a button — the same `fg` on
`chip` as the icon action beside it. The minimum height is new: the apps' header was 52dp with a
title alone and 72dp with a button, so a screen's content moved when its header gained one. The
apps' `ScreenHeader` also took a `fab` slot, which every screen left empty (their `DS-079` puts a
list screen's FAB in the list layout's bottom slot instead); it is not carried over.

## 12. Stock list item

- **COMP-110** `StockListItem(headline, modifier = Modifier, supportingText = null,
  trailingContent = null)` is a row as wide as it is allowed, padded `spacing.lg` left and right and
  `spacing.sm` above and below, at least `size.list-item.one-line` high, or
  `size.list-item.two-line` with `supportingText`. `headline` in `TextRole.Body` (`fg`), with
  `supportingText` below it in `TextRole.Meta` (`dim`), starts at the padding and takes the width
  the trailing content leaves; `trailingContent` sits `spacing.lg` after the text at the end edge,
  and everything is centred vertically. The row has no fill: it shows whatever it is drawn on.
- **COMP-111** The headline and the supporting text are one node to accessibility services, read
  together; whatever `trailingContent` holds keeps its own nodes, so a `Toggle` in it is still its
  own `Switch` that a tap on it reaches.

The apps' `StockListItem` wrapped Material 3's `ListItem`. Here it is drawn with Compose Foundation
like every other component: `ListItem` would take its text styles and colours from Material's theme
(through the mapping in [Colour](color.md) and [Typography](typography.md)) and fill itself with
Material's `surface`, so the row would read the roles second-hand. It keeps `ListItem`'s heights and
padding, so a migrated screen's rows do not move.

## 13. Screen layouts

A screen's root is one of four layouts: the three below and `GridLayout` (§26), a header over a
scrolling grid. Each puts the screen's content in named places; a screen does not arrange its own
header, background or system-bar spacing.

- **COMP-120** Each layout fills the space it is given — the whole window, in an edge-to-edge app —
  with `bg`, behind the status and navigation bars too, and lays its content out inside the
  window's system-bar insets on all four sides. It consumes those insets: content inside that pads
  itself for the system bars again adds nothing.
- **COMP-121** `ListLayout(title, modifier = Modifier, back = null, action = null,
  bottomSlot = null, overline = null, actions = emptyList(), banner = null, tabs = null,
  refresh = null, content)`
  is a `ScreenHeader` (COMP-100) of `title`, `back`, `action`, `overline` and `actions` at the top,
  `banner` under it (COMP-124), `tabs` under that (COMP-266), and below them, filling the rest, a vertically scrolling lazy list of `content` (a
  `LazyListScope` receiver: `item { }`, `items(…) { }`), which `refresh` lets the user pull down to
  reload (COMP-290). `bottomSlot`, if given — a FAB, or a bottom
  action that sizes itself — is drawn over the list at the bottom end corner, `spacing.lg` from
  both edges. Use it when the screen's content is a collection of like items browsed top to bottom
  and acted on one at a time.
- **COMP-122** `FullBleedLayout(modifier = Modifier, content)` is a free composition: `content` is a
  `BoxScope` receiver filling the inset area, and places its own parts with `align`. Use it when the
  screen is one focal element a header and list would compete with, such as a running countdown.
  "Full-bleed" means no header and no list, not no insets: COMP-120 holds here too.
- **COMP-123** `FormLayout(primaryActionText, onPrimaryAction, modifier = Modifier,
  headerTitle = null, headerBack = null, headerAction = null, primaryActionEnabled = true,
  headerOverline = null, headerActions = emptyList(), banner = null, content)` is a `ScreenHeader`
  at the top when `headerTitle` is given, of it and the other `header…` parameters; `banner` under
  it, or at the top without one (COMP-124); `content` (a `ColumnScope`
  receiver) centred both ways in the space between the banner or header and the action, padded `spacing.lg`;
  and at the bottom, centred and padded `spacing.lg`, one `PrimaryButton` of `primaryActionText`,
  `onPrimaryAction` and `primaryActionEnabled`. A `headerBack`, `headerAction`, `headerOverline`
  or non-empty `headerActions` without a `headerTitle` fails with an `IllegalArgumentException`, since there is no header to put it in. Use
  it when the screen asks the user to read or confirm something and take exactly one next step.

- **COMP-124** A layout's `banner`, a `ScreenBanner(text, tone = BannerTone.Info, action = null)`,
  is drawn as `Banner(text, tone = tone, action = action)` (§24) between the header (or the top of
  the layout, in a `FormLayout` without one) and the content, padded `spacing.lg` at the start and
  end and `spacing.sm` above and below. It is not part of the list: the list starts under it and
  scrolls under the header and banner without moving them. With `banner = null` nothing is drawn
  there and the content starts right under the header, as before. The layout applies no inset to
  the banner beyond COMP-120's, and a banner that appears or changes is announced as COMP-253
  says.

The slots are typed to what each place holds: the header is `ScreenHeader`'s own parameters, the
list is `LazyColumn`'s content and the form's one action is `PrimaryButton`'s, so a screen cannot
fill them with something else. `FormLayout` gains `headerBack`, which the apps' form layout lacked,
so a confirmation opened from another screen can return to it. The layouts' scopes
(`LazyListScope`, `BoxScope`, `ColumnScope`) are Compose Foundation types, so Foundation is now an
`api` dependency of the library ([Android build](build.md)).

`GridLayout` (§26) is the fourth layout, and COMP-120 holds for it as for these three. Adding a
fifth is a change to this section first: its slots, and when to use it rather than one of these
four. `NavigationBarLayout` (§22) is not a layout of this kind: it holds screens rather than a
screen's content, and each screen in it is still one of the four.

## 14. Alert dialog

- **COMP-130** `AlertDialog(title, confirmText, onConfirm, onDismissRequest, modifier = Modifier,
  text = null, content = null, cancelText = null, onCancel = null, isConfirmDestructive = false,
  confirmEnabled = true)` shows a modal dialog in a window of its own over the screen, drawn as a
  panel with a `chip` fill and `radius.dialog` corners, padded `spacing.xxl`, at least
  `size.dialog.min-width` and at most `size.dialog.max-width` wide. In it, top to bottom and from
  the start edge: `title` in `TextRole.Title` (`fg`); `spacing.lg` below it the body; and
  `spacing.xxl` below that the actions (COMP-132), at the end edge. It is the only modal overlay:
  there is no bottom sheet (the apps' `DS-010`); the one other overlay is the anchored menu
  (§21).
- **COMP-131** The body is exactly one of `text`, a sentence in `TextRole.Body` and `dim`, or
  `content`, the caller's composable — an editor, a field and its hint. The body takes the height
  the title and actions leave, so the actions stay on screen under content taller than the window
  (content that may be that tall scrolls itself). Neither, or both, fails with an
  `IllegalArgumentException`.
- **COMP-132** The affirmative action sits at the end edge, and the cancel action, when
  `cancelText` is given, `spacing.sm` before it: cancel on the left and the affirmative on the
  right, mirrored in a right-to-left layout (the apps' `DS-011`). The affirmative is a
  `PrimaryButton` of `confirmText` (COMP-004), or a `DestructiveButton` (COMP-006) when
  `isConfirmDestructive`; `confirmEnabled = false` disables it (COMP-023), for a dialog whose
  content is not yet valid (the apps' `DS-012`). Cancel has the text buttons' shape, padding and
  minimum size (COMP-004), `cancelText` in `TextRole.BodyStrong` and `dim` on the panel's own
  `chip`, with no outline. Without `cancelText` the affirmative is the only action.
- **COMP-133** A tap on the affirmative calls `onConfirm` once (a disabled one ignores it). A tap on
  cancel calls `onCancel` once, or `onDismissRequest` when there is no `onCancel`. The back gesture
  and a tap outside the panel call `onDismissRequest` once. None of them closes the dialog: it is
  shown until the caller stops composing it.
- **COMP-134** The dialog is a dialog window to accessibility services, its title is a heading, and
  each action is one `Button` node with its text and enabled state (COMP-021). A blank `title`,
  `confirmText` or `cancelText` fails with an `IllegalArgumentException`.
- **COMP-136** Inside the panel's body, an input rests on `bg` instead of `chip`: a
  `NumberField`'s, `TextField`'s or `SelectField`'s fill (COMP-080, COMP-160, COMP-208), an unselected chip (COMP-071), a stepper button (COMP-060),
  an unchecked toggle's track (COMP-050), an unchecked checkbox's box (COMP-170) and an unselected
  radio button's circle (COMP-175). Everything else about them is unchanged: a selected chip,
  a checked toggle or checkbox and a selected radio button stay `accent`, an outline stays `dim`, ink stays `fg`, `dim` and `onAccent`, and a disabled input
  draws its `bg` at `opacity.disabled` over the panel (COMP-023). The panel's own cancel action
  keeps its `chip` fill (COMP-132), and an input outside a dialog is not affected (a `Card` makes the same
  change for what it holds, COMP-184).
- **COMP-135** In every palette and accent the title (`fg` on `chip`), a sentence body and the cancel label
  (`dim` on `chip`) reach a contrast of 4.5:1, and so does the affirmative's text on its fill:
  `onAccent` on `accent` (COLOR-041), or for a destructive affirmative the more contrasting of `fg`
  and `bg` on `destructive` (COMP-006, COLOR-043).
- **COMP-137** In every palette and accent an input inside the panel keeps its ink's contrast on its `bg`
  fill: a field's value and an unselected chip's label (`fg` on `bg`) and a field's suffix or
  placeholder (`dim` on `bg`) reach 4.5:1.

The apps drew both actions as Material's `TextButton`: a destructive affirmative as `destructive`
text and any other as `accent` text, both bare on the panel. On the `chip` panel `destructive` text
is 3.6:1 in Interval, Water and Vocabulary dark and `accent` text falls to 2.4:1 in Water dark, so
the affirmative is the library's own filled button instead — the destructive one in `destructive`,
which marks it as destructive more plainly than red text did — and its text contrast is the
buttons' (COMP-004, COMP-006). The destructive text once fell to 4.43:1 in Interval, Water and
Vocabulary dark and 4.26:1 in chores light; that was those presets' `destructive` values, shared
with `DestructiveButton` everywhere, and was fixed in the colours (COLOR-014), not the dialog. Cancel stays quiet: `dim` text on nothing, as the apps drew it.

The component keeps the apps' name, `AlertDialog`. Material 3 is not on an app's compile classpath
through this library, and an app that has Material 3 of its own imports one `AlertDialog` or the
other by name, so a migrated screen changes only its import. Requiring exactly one of `text` and
`content` is new: the apps drew an empty body for neither and preferred `content` for both.

The panel is `chip`, as the apps drew it, which is also the resting fill of every input: put in
`content` as the apps did (Simple Water's weight, goal, sizes and custom-amount dialogs hold
`NumberField`s and `ChoiceChips`, Interval Trainer's round generator a `CountStepper`), a field
showed its value and suffix on the panel with no box of its own, and an unselected chip or a
stepper button vanished the same way. Inside the panel an input therefore rests on `bg`
(COMP-136): the step between `chip` and `bg` is what marks an input on every screen, and contrast
is symmetric, so a `bg` field on the `chip` panel stands out exactly as much as a `chip` field on
a `bg` screen, in every palette and accent, with no new role and no new token.

Two other answers were weighed. A surface role a step above `chip` for the panel is a fifteenth
role (COLOR-001) with a value to choose in every brand's dark and light set, and in a light mode
"above `chip`" has nowhere to go: chores' light `chip` is already lighter than its `bg`. An
outlined field in `line` reaches 1.1:1 to 1.5:1 on `chip` across the presets, about what `bg`
does (1.1:1 to 1.3:1) and nowhere near 3:1 either, needs a stroke token, and would outline only the field, leaving chips, steppers and toggles to vanish
in the same dialog. Simple Stretch's dialogs use Material's outlined text field; the library's
field has no outline anywhere else, so it gets none here.

## 15. Undo bar

- **COMP-140** `UndoBar(message, actionLabel, onAction, modifier = Modifier)` is a row as wide as it
  is allowed and at least `size.touch-target` high, with a `chip` fill and `radius.undo-bar`
  corners, padded `spacing.lg` at the start and `spacing.xs` at the end. In it, centred vertically:
  `message` in `TextRole.Body` (`fg`), padded `spacing.sm` above and below and taking the width the
  action leaves; then the action, a `TextButton` of `actionLabel` (COMP-007): `TextRole.BodyStrong`
  and `fg` with the text buttons' shape, padding and minimum size, on the bar's own `chip`. It
  goes in a `ListLayout`'s bottom slot (COMP-121), which it fills from `spacing.lg` to `spacing.lg`.
  Its text, `fg` on `chip`, reaches a contrast of 4.5:1 in every palette and accent.
- **COMP-141** A tap on the action calls `onAction` once. The bar never hides itself: how long it is
  shown, and what replaces it, is the caller's decision (Simple Water shows it for 5 seconds, and a
  second deletion replaces its message).
- **COMP-142** The message is a polite live region, so a screen reader announces it when the bar
  appears and when its message changes; the action is one `Button` node labelled by
  `actionLabel`. A blank `message` or `actionLabel` fails with an `IllegalArgumentException`.

Simple Water drew the action as Material's `TextButton` with bold `accent` text. `accent` on `chip`
is 2.4:1 in Water dark, 3.4:1 in chores dark and 4.0:1 and 4.3:1 in Stretch and Interval light, so
the action is `fg`, set apart from the message by its weight and its place at the end, as the
header's text action is (decision 54 in #1). It is not an `accent` button either: a screen's one
`accent` button is its `PrimaryButton` (COMP-004), and the undo bar sits on screens that have one.

## 16. Progress ring

- **COMP-150** `ProgressRing(fraction, modifier = Modifier, outerFraction = null,
  outerTicks = emptyList(), arcRole = ArcRole.Accent, content)` draws a ring
  `size.progress-ring.diameter` across, outer edge to outer edge, centred in the component: a
  `chip` track of stroke `border.progress-ring.width` and over it a clockwise arc in the colour of
  `arcRole` (COMP-154; `accent` by default) from 12 o'clock with round caps, `fraction` of the circle
  after clamping it to 0 to 1. A fraction of 0 or below draws the track only (a round cap on an
  empty arc would draw a dot); 1 or above, the whole circle. `content` (a `BoxScope` receiver) is
  centred inside. Without `outerFraction` the component is exactly the ring, 220dp square at its
  default size (a caller's size: COMP-156).
- **COMP-151** With `outerFraction`, an outer ring shares the centre: a `line` track of stroke
  `border.progress-ring.outer-width`, `size.progress-ring.outer-gap` outside the ring's outer
  edge, and over it a clockwise `ideal` arc from 12 o'clock with round caps, `outerFraction` of the
  circle clamped to 0 to 1 (0 draws the track only). Each of `outerTicks`, a fraction of the circle
  clockwise from 12 o'clock, is a radial `dim` mark `border.progress-ring.tick-width` wide, from the
  outer ring's outer edge outwards `size.progress-ring.tick-length`. At the default size the ring
  keeps its 220dp and the component grows by the gap, the outer stroke and the tick on each side,
  to 244dp square.
- **COMP-152** `outerTicks` without an `outerFraction`, or a `fraction` or `outerFraction` that is
  not a number (NaN), fails with an `IllegalArgumentException`.
- **COMP-153** The component is one node with progress range information: the clamped `fraction`
  in the range 0 to 1, so a screen reader announces it as a percentage. `content` keeps its own
  nodes; the outer ring is not announced, since what it means is the caller's to say in `content`.
- **COMP-154** `ArcRole` names the colour role the ring's arc is drawn in: `Accent` (`accent`, the
  default), `Recovery` (`recovery`) or `Neutral` (`neutral`), read from `ColdfrontTheme.colors` as
  the ring draws. Whatever the role, the track stays `chip`, and the outer ring keeps its `ideal`
  arc on a `line` track (COMP-151). The ring takes no `Color` for its arc.
- **COMP-155** Against its `chip` track, the arc reaches a contrast of 3:1 (WCAG 1.4.11, a graphic
  that carries meaning) for every arc role in every palette and accent. There are no known gaps.

- **COMP-156** The sizes of COMP-150 and COMP-151 are the component's default, which a caller's
  `Modifier.size`, or a parent's smaller bounds, replaces. The ring draws to fit the size the
  component is laid out at, centred: its outer edge (with an outer ring, the ticks' outer ends)
  meets the smaller side of the bounds, so a 176dp component draws a ring 176dp across, and a
  300 × 176dp one a 176dp ring in the middle. Only the diameter follows the size: the ring's
  stroke, the outer ring's gap and stroke, and the tick's length and width keep their token
  widths at every size.

  **Invariant:** nothing the ring draws falls outside the bounds it is laid out at, and no width
  but the diameter is derived from them.

Simple Water ignored ticks given without an outer ring, and a NaN fraction (a goal of 0 divided
into 0) reached the semantics, which throw on one, from inside the drawing; both now fail at once
with a message. The ring was 220dp because that was Simple Water's home screen; a caller that needs
another size passes its own `Modifier.size` (COMP-156). Before COMP-156 the ring drew at 220dp
whatever it was given, so a smaller size clipped the box and the ring spilled out of it.

The strokes keep their widths rather than scale with the diameter. Interval Trainer's ring is 176dp
with an 11dp stroke: scaled by 176/220 the 12dp stroke would be 9.6dp and the 4dp outer ring and
ticks 3.2dp, further from what the app drew than the fixed 12dp, and a ring's stroke, like every
other stroke in the library (`tokens/shared/controls.json`), is a weight the apps share, not a
proportion of one screen's layout.

Interval Trainer's running screen draws its own ring (`Ring` in `RunningScreen.kt`): a depleting
arc of the time left in the current interval, in the colour of the interval's kind — its `work`
green, which is the `green` accent Interval Trainer chooses, `recovery`, or `neutral` for a warm-up or a
cool-down. `arcRole` is how it draws that with this ring: `IntervalKind`'s colour role maps to
`ArcRole.Accent`, `.Recovery` and `.Neutral`, and the fraction it passes is the time remaining.

The arc is chosen from three roles, not passed as a `Color`, so that the ring still reads only
from the theme: these are the three emphasis roles of decision 7 in #1, the ones an app tells its
phases apart by, and the only ones a call site asks for. `ideal` is the outer ring's, and
`destructive`, `success`, `warning` and `points` say something a ring of progress does not; a
role is added to `ArcRole` when an app needs it, as a `feat:`.

The app drew its track in `line`; this ring keeps `chip` for every arc. In every palette and accent
each of the three arcs contrasts more with `chip` than with `line` (in dark, `recovery`
9.3:1 against 6.8:1, `neutral` 4.9:1 against 3.6:1), the arc already meets the ring's `bg` along
both its edges, and `chip` is what Simple Water's ring, the library's first, is drawn on. The
track is the same in every app, so the arc's contrast is a property of the theme and the accent
alone.

Two gaps were documented here while each app had its own preset: Simple Water's blue `#1361A7` on
dark `chip` (2.37:1) and chores' dark `secondary` as `neutral` (2.18:1). Both went with the presets
(#72): `neutral` is the theme's `#8A93A3` (4.89:1) and the blue accent is `#5B9FE0` in dark
(5.39:1). Interval's and Water's light `recovery` was a third, at 2.98:1, fixed before that as
`#A78300`, 3.02:1 (decision 91 in #1). Every accent is held to 3:1 on `chip` (COLOR-044), so no
accent can bring a gap back.

## 17. Text field

- **COMP-160** `TextField(value, onValueChange, contentDescription, modifier = Modifier,
  placeholder = null, enabled = true, singleLine = true, minLines = 1,
  keyboardType = KeyboardType.Text, imeAction = if (singleLine) ImeAction.Done else
  ImeAction.Default, onImeAction = {})` is a field for free text,
  built as `NumberField` is: a `chip` fill (`bg` inside a dialog, COMP-136) with `radius.field`
  corners, padded `spacing.md` left and right and `spacing.sm` above and below, at least
  `size.touch-target` high and as wide as it is allowed; inside it `value` in `TextRole.Body` and
  `fg`, from the start edge, with an `accent` cursor, centred vertically while it is one line. A
  disabled field draws its fill and ink at `opacity.disabled` and cannot be focused or edited.
- **COMP-161** `placeholder`, when given, is drawn only while `value` is empty, where the text would
  start, in `TextRole.Body` and `dim`. It is a hint, not a value: it is never reported and never
  replaces `contentDescription` as the field's name.
- **COMP-162** Typed or pasted text is reported as it is, unfiltered: `onValueChange` is called
  with the field's new text only when it differs from `value` (moving the cursor or selecting
  reports nothing). Whether the text is valid (non-blank, trimmed, a URL) is the caller's decision.
- **COMP-163** With `singleLine` (the default) the field is one line that scrolls sideways, and the
  keyboard's action key never inserts a line break. With `singleLine = false` the text wraps and the
  field grows with it, never shorter than `minLines` lines, and the action key inserts a line break
  unless the caller asks for another action. A `minLines` below 1, or above 1 with `singleLine`,
  fails with an `IllegalArgumentException`.
- **COMP-164** The field asks for the `keyboardType` keyboard (`KeyboardType.Text` unless the caller
  says otherwise, `Uri` for an address) and `imeAction`: `ImeAction.Done` for a single line and
  `ImeAction.Default` (a line break) for several, unless the caller says otherwise. An action key
  other than a line break calls `onImeAction`, then does what the platform does for that action, as
  `NumberField`'s does (COMP-082). A password keyboard (`Password`, `NumberPassword`) fails with an
  `IllegalArgumentException`: this field draws its text in clear.
- **COMP-165** The field is one editable text node labelled by its `contentDescription`; a blank one
  fails with an `IllegalArgumentException`. The whole drawn field, the padding included, is the text
  field: a tap anywhere on it focuses it.

The apps' call sites are what it takes. Interval Trainer's preset name (`NameField`, a
`BasicTextField` on a `chip` box padded `spacing.md` by `spacing.sm`, single line) is this field
almost exactly; its text was 15sp bold in `fg`, now `TextRole.Body` like any text a user writes, and
its cursor was the `work` colour, now `accent`. Simple Stretch's `OutlinedTextField`s are a name and
a schedule name on one line and a stretch's instructions over at least two (`minLines = 2`), in a
dialog; chores-web-android's are names, a server address (the `Uri` keyboard and a placeholder) and
passwords. Digits-only fields at those call sites are `NumberField` (COMP-080).

What the call sites use that this field deliberately does not take:

- **A floating label.** Material's `label` is drawn in the field's outline and moves above it when
  the field is focused. Here the field's accessible name is `contentDescription`, as for every input,
  and a visible name is the screen's own `AppText` above the field, or the `placeholder`; the
  library has no outline to draw a label in (COMP-136).
- **A password field.** chores-web-android's login and setup screens mask passwords with
  `PasswordVisualTransformation`. A password field is a different component (masking, a show
  control, autofill), so a password keyboard fails here rather than drawing a password in clear.
- **An error state and supporting text.** chores' theme editor marks an invalid hex colour with
  `isError`. A field's validity is the caller's (COMP-162), and how an error is drawn is a decision
  for every input at once, not this one.
- **Read-only fields with a trailing icon.** chores' date and dropdown fields are read-only
  `OutlinedTextField`s that open a picker or a menu: those are pickers and menus, which the library
  does not have yet, not text a user types.
- **The shape.** chores' login fields pass flat corners; every field here has `radius.field`.
- **A maximum length, capitalisation and autocorrect.** No call site sets them.

The name is `TextField`, beside `NumberField`. Material 3's `TextField` is not on an app's compile
classpath through this library (decision 9 in #1), so the name does not clash inside it; an app that
has Material 3 of its own imports one `TextField` or the other by name, as it does `AlertDialog`
(COMP-130), and a migrated screen changes only its import and the arguments the field does not take.

## 18. Checkbox and radio buttons

- **COMP-170** `Checkbox(checked, onCheckedChange, contentDescription, modifier = Modifier,
  enabled = true)` draws a square box `size.checkbox` across with `radius.checkbox` corners,
  centred in its touch target. Checked, the box is filled `accent` and carries a check in
  `onAccent`: a stroke `border.selection.width` wide with round ends and join, from 22% across and
  52% down the box to 42% across and 72% down, and on to 78% across and 32% down. Unchecked, the
  box has the resting fill, `chip` (`bg` inside a dialog, COMP-136), and an outline in `dim`
  `border.selection.width` wide just inside its edge, and no check. It is drawn with Compose
  Foundation, never Material's `Checkbox`.
- **COMP-171** A tap calls `onCheckedChange(!checked)` once. The checkbox draws `checked` and
  nothing else: a tap the caller ignores leaves it as it was, and showing it reports nothing.
- **COMP-172** The checkbox is one node to accessibility services: role `Checkbox`, toggleable
  state on or off, its `contentDescription`, and its enabled state. A blank `contentDescription`
  fails with an `IllegalArgumentException`.
- **COMP-173** `CheckboxRow(checked, onCheckedChange, label, modifier = Modifier, enabled = true)`
  is a row as wide as it is allowed and at least `size.touch-target` high: the box of COMP-170
  centred in a `size.touch-target` square at the start edge, then `label` in `TextRole.Body` and
  `fg`, taking the rest of the width less `spacing.sm` at the end and wrapping onto more lines if
  it needs them, both centred vertically. A tap anywhere on the row, the label included, calls
  `onCheckedChange(!checked)` once; the row draws `checked` and nothing else. Disabled, it ignores
  taps and draws the box and the label at `opacity.disabled` (COMP-023).
- **COMP-174** The row is one node to accessibility services: role `Checkbox`, toggleable state,
  `label` as its text, and its enabled state. A blank `label` fails with an
  `IllegalArgumentException`.
- **COMP-175** `RadioGroup(options, selectedIndex, onSelect, modifier = Modifier, columns = 1,
  enabled = true)` is as wide as it is allowed and lays `options` out `columns` to a row, every
  option the same width (a short last row keeps the full rows' width and leaves the rest empty),
  one under another with no gap. Each option is laid out as a `CheckboxRow` is (COMP-173), at least
  `size.touch-target` high, with a circle `size.radio-button.diameter` across in place of the box.
  The option at `selectedIndex` is filled `accent` with a dot `size.radio-button.dot` across in
  `onAccent` at its centre; every other option has the resting fill, `chip` (`bg` inside a dialog,
  COMP-136), with a `dim` outline `border.selection.width` wide just inside its edge. A
  `selectedIndex` of `null` selects none.
- **COMP-176** A tap anywhere on an option calls `onSelect(index)` once, the selected option
  included, so a caller may treat it as clearing the choice; the group draws `selectedIndex` and
  nothing else, and showing it reports nothing. A disabled group ignores taps and draws every
  option at `opacity.disabled` (COMP-023).
- **COMP-177** The group is a selectable group, and each option one node in it: role
  `RadioButton`, its selected state, its label as its text, and its enabled state. An empty
  `options`, a blank option, `columns` below 1, or a `selectedIndex` outside `options`' indices
  fails with an `IllegalArgumentException`.
- **COMP-178** In every palette and accent the outline (`dim`) reaches 3:1 on `bg` and on `chip`, the two
  resting fills and the two surfaces a control sits on; the mark (`onAccent`) reaches 3:1 on
  `accent`; and a label (`fg`) reaches 4.5:1 on `bg` and on `chip`.

The call sites are Simple Stretch's and chores-web-android's, and they are nearly all labelled rows:
a `Checkbox` or `RadioButton` followed by its `Text` in a `Row` that the whole of takes the tap
(chores' `CheckboxRow`, `RadioRow` and `RadioGridCell`, Stretch's stretch picker), or, without the
row's tap, a checkbox before a sentence (chores' Every other week and Require authentication). They
are `CheckboxRow` and `RadioGroup`. The one bare checkbox is Stretch's `SessionRow`, a list row with
a headline, supporting text and the checkbox; that is a `StockListItem` with a `Checkbox`, labelled
by its `contentDescription`, as its trailing content, as a `Toggle` is (COMP-111).

Every radio call site is a group: chores' filters dialog stacks its options one per row (state,
due within, enabled status, schedule and assignment type), its form lays the assignment and
schedule types three to a row and Skip and Delay or Even and Odd two to a row, and its completer
picker lists people. So there is no single `RadioButton`: a radio button alone means nothing, and a
group knows how to be a selectable group (COMP-177). `columns` is chores' `RadioGrid`, as
`ChoiceChips`' is (COMP-070). chores' even and odd constraint clears itself when the selected option
is tapped again, which is why a tap on the selected option is reported (COMP-176) rather than
swallowed: whether that clears it is the caller's choice, and every other call site sets the same
value again, which changes nothing.

`ChoiceChips` (single-select) and `RadioGroup` both choose one of several: chips suit a few short
options in one row (a unit, a day), radio buttons options read as phrases (Due within the next 7
days), options in a list, and a choice that may be none.

The states are drawn the way `Toggle`'s are (COMP-050): `accent` with an `onAccent` mark when on,
the resting fill when off. Material draws the box and the circle in its primary colour on the
surface, which here would be `accent` on `bg` or `chip`, as little as 3:1 (COLOR-044); the mark on
`accent` and the `dim` outline reach 3:1 in every palette and accent (COMP-178), and the state is told by a
shape as well as a colour.

What those call sites use that these deliberately do not take:

- **A third, indeterminate state** (Material's `TriStateCheckbox`). No call site has a parent
  checkbox over children.
- **One option disabled on its own.** chores disables a whole group while saving; `enabled` is the
  group's.
- **Content beside the label**, such as an avatar before a name, or supporting text under it. A row
  with more than a label is a `StockListItem` with a `Checkbox` as its trailing content.
- **A colour.** No call site sets one (COMP-024 and the invariant on roles).
- **A separate accessibility description.** The label is drawn, so it is what a screen reader says;
  `ChoiceChips`' `descriptions` exist for one-letter labels, which no call site here has.

## 19. Divider and card

- **COMP-180** `HorizontalDivider(modifier = Modifier)` is a rule as wide as it is allowed and
  exactly `border.divider.width` high, filled `line`, with no space of its own above, below or at
  either end: the space around it is the caller's, given through `modifier` (chores pads its
  dividers `Space.lg` above and below). It is drawn with Compose Foundation, never Material's
  `HorizontalDivider`.
- **COMP-181** The divider is nothing to accessibility services: it adds no node, so a screen
  reader moves from the row above it to the row below.
- **COMP-182** `Card(modifier = Modifier, onClick = null, selected = null, content)` is a surface
  filled `chip` with `radius.card` corners that clip what it holds, with no shadow or elevation
  and, unless it is selected (COMP-187), no outline (the invariant on surfaces). `content` is a column, padded `spacing.md` on every side, starting at the
  top start; the card is as large as its content and padding unless `modifier` sizes it
  (`fillMaxWidth()`, a `weight` in a row). It is drawn with Compose Foundation, never Material's
  `Card`.
- **COMP-183** Without `onClick` the card adds nothing to accessibility services: no click action,
  no role and no node of its own, so what it holds keeps its own nodes.
- **COMP-184** Inside a card an input rests on `bg` instead of `chip`, exactly as inside a
  dialog's panel (COMP-136): a field's fill, an unselected chip, a stepper button, an unchecked
  toggle's track, an unchecked checkbox's box and an unselected radio button's circle. Everything
  else about them, and every input outside a card, is unchanged.
- **COMP-185** With `onClick`, the card is a control (COMP-022 to COMP-024): a tap anywhere on it
  calls `onClick` once and shows the ripple, in `fg`, clipped to the card's corners; it measures at
  least `size.touch-target` in both directions; and it is one node to accessibility services, role
  `Button`, whose text is everything its content says, read together. A control inside it — a
  `TextButton`, an icon button, a toggle — keeps its own node, and a tap on that control calls that
  control only, never `onClick`.
- **COMP-186** In every palette and accent `fg` and `dim` text, the ink of what a card holds, reach 4.5:1 on
  `chip`, and `chip` and `line` each differ from `bg`. Neither the card's edge nor the divider is
  held to 3:1 (see below).
- **COMP-187** With `selected = true` the card draws an outline in `accent`, `border.selection.width`
  wide, just inside its edge and following its `radius.card` corners, over its `chip` fill. Nothing
  else changes: the fill stays `chip`, the content keeps its `spacing.md` padding from the card's
  edge, so it does not move when the card is selected or unselected, and an input inside still
  rests on `bg` (COMP-184). With `selected = false` or `null` the card is drawn as COMP-182 draws
  it, with no outline.
- **COMP-188** A card with both `onClick` and a `selected` that is not `null` is one node as
  COMP-185 says, and that node also carries its selected state, true or false, so a screen
  reader says "selected" or "not selected" with the card's text; a tap still calls `onClick` and
  changes nothing on screen until the caller passes the new `selected` (the invariant on
  controlled inputs). With `selected = null`, a clickable card carries no selected state (COMP-185
  as before). A card without `onClick` adds nothing to accessibility services, selected or not
  (COMP-183): the outline marks it for the eye, and its text says why ("en route", an unread
  notification's own Mark as read).
- **COMP-189** In every palette and accent the selected card's outline, `accent`, reaches 3:1 on
  `chip`, the fill inside it, and on `bg`, the screen around it (COMP-178's rule for a selection
  mark, and COLOR-044's for `accent` drawn as a shape).

The call sites are Simple Stretch's and chores-web-android's. Stretch draws a `HorizontalDivider()`
under every list row (goals, stretches, schedules, skip days, settings, the session), and one
between today's upcoming and past reminders; chores-web-android draws `Divider(modifier =
Modifier.padding(…))` between the sections of its settings screens and a `HorizontalDivider()`
above an expanded chore's details and in the user menu. None sets a colour or a thickness, and the
only spacing is the caller's padding, so the divider takes `modifier` and nothing else. Material
draws it in `outlineVariant`: for Stretch that is its `line` already (COLOR-013's stretch row), and
chores, which never set `outlineVariant`, drew Material's baseline grey-violet, `#49454F` dark and
`#CAC4D0` light, which is no chores colour; here it is `line`, chores' `surface2`, the subtle line
chores' web app draws.

Every card call site is Material's default `Card`, a filled container sized by its modifier, with
the content padded by the caller: 12dp in all of Stretch's (its trends stats and score, the
schedule editor's reminder times, the home screen's warning) and `Space.md` (12dp) in most of
chores' (its chore rows, logs, user rows, theme options), `Space.lg` (16dp) in its dashboard and
user detail, and `Space.xl` in the login and setup panels. The padding is the card's own here,
`spacing.md`, so cards agree with each other: chores' dashboard and user detail cards draw 4dp
tighter, and its login and setup panels 12dp tighter. The fill is `chip`, the role for raised
fills on `bg` (COLOR-001), which is chores' `surface`, the surface its web app gives cards; chores'
dashboard and stats cards asked Material for `surfaceVariant` (its `surface2`) because Material's
default card colour was not a chores colour at all.

Chores' clickable cards (the chore row that expands, the activity log entry, the dashboard's
person, the points log entry, the theme options) put `Modifier.clickable` on Material's card: a
ripple not clipped to its corners, and no role. `onClick` is that, done once: the ripple follows
the corners and the card is a `Button` whose label is its text (COMP-185). The content is the
caller's text, so a screen reader reads that and no `contentDescription` is required (the
invariant on labels asks for one only where the drawing is not a label). Chores' user row and theme
admin row hold an icon button beside the clickable area; a control inside a clickable card keeps
its own node and its own tap, as Material's clickable card does.

Inside a card an input rests on `bg` (COMP-184) for the same reason as in a dialog: the card is
`chip`, which is every input's resting fill, so a toggle's track, a field or a stepper button
would vanish on it. Stretch's schedule editor puts an icon button in a card and chores' user detail
a filled button, neither of which rests on `chip`; the rule is there so the next card with a
`Toggle` in it does not lose the track.

Neither boundary reaches 3:1, and neither is asked to. `chip` on `bg` is 1.10:1 (chores light) to
1.29:1 (stretch dark), and `line` on `bg` 1.03:1 (chores light) to 1.99:1 (stretch dark). WCAG's
non-text contrast (1.4.11) covers what is needed to identify a control or understand a graphic: a
divider repeats the separation its rows' spacing already makes, and a card groups content that
says what it is, so neither edge carries anything that is lost without it, as the edge of a list
row with no fill carries nothing (COMP-110). A clickable card is identified by its text, like a
list row that opens a screen, not by its outline. What does carry meaning, the text inside, is
held to 4.5:1 (COMP-186). Raising `chip` to 3:1 on `bg` would make it a mid-tone that `fg` and
`dim` text could no longer both reach 4.5:1 on, in every palette and accent.

The selected card covers four call sites that each marked one card among its siblings in their
own way: Road Trip's `LegCard` gives the leg under way a `2.dp` `primary` border; its bingo cells
fill the spotted states `primaryContainer`; chores' `ThemeOptionCard` lifts the chosen theme with a
`12.dp` shadow; and chores' unread `NotificationRow` fills with `accent` at an opacity and adds an
`accent` bar at its start. A fill per state would be a colour no role carries and the contrast
rules have not seen (an `accent` tint under `fg` text is a different colour in every palette and
accent), and a shadow is depth, which the library does not draw; an outline in `accent` is the
selection mark the checkbox and radio button already draw (`border.selection.width`), it reaches
3:1 on both sides of it in every palette and accent (COLOR-044), and it is a shape rather than only
a colour. Road Trip's border was `2.dp` already. The bingo cells and the theme options are clickable choices, so
they are selectable to a screen reader (COMP-188); the current leg and the unread row are not, and
their text already says what the outline shows.

What those call sites use that these deliberately do not take:

- **Elevation and a shadow**: chores' login and setup panels (`Elevations.level2`) and the shadow
  around a selected theme option, which becomes `selected` (COMP-187). The library is flat (the
  invariant on surfaces).
- **A fill or container colour**: Stretch's `WarningCard` (`errorContainer`, which no role
  carries), which becomes a `Banner` (§24); chores' unread notification row (`accent` at an
  opacity) and Road Trip's spotted bingo cells (`primaryContainer`), which become `selected`; and
  chores' `surfaceVariant` cards, which become `chip`.
- **A shape**: chores' notification log row's own shape; its unread bar at the start goes with the
  fill, and the outline marks the row instead.
- **`OutlinedCard` and `ElevatedCard`**: Road Trip's `LegCard` is an `OutlinedCard` whose resting
  outline is Material's `outlineVariant`; it becomes a `Card`, outlined only when selected.
- **`enabled` and an `onClickLabel`** on a clickable card: no call site but Road Trip's bingo cell
  disables a card (a cell no one may spot), and none names its click. A cell that cannot be
  spotted is a card with `onClick = null`, which takes no tap; it is not drawn dimmed.
- **A padding parameter**: every card pads `spacing.md` (above).
- **A divider's colour, thickness or inset, and a `VerticalDivider`**: no call site sets any of
  them or draws a vertical rule; an inset divider is `Modifier.padding(start = …)`.

## 20. Progress bar and loading spinner

- **COMP-190** `ProgressBar(fraction, modifier = Modifier)` is a bar as wide as it is allowed and
  exactly `size.progress-bar.height` high, with fully rounded ends (a corner radius of half its
  height). Its track is the whole bar, in the resting fill (COMP-192); over it, from the start edge,
  an `accent` indicator `fraction` of the bar's width after clamping it to 0 to 1, clipped to the
  bar's rounded shape, so it starts rounded and ends square. A fraction of 0 or below draws the
  track only; 1 or above, the whole bar `accent`. In a right-to-left layout the start edge is the
  right. It is drawn with Compose Foundation, never Material's `LinearProgressIndicator`, and takes
  no colour and no role.
- **COMP-191** A `fraction` that is not a number (NaN) fails with an `IllegalArgumentException`,
  for the bar as for the ring (COMP-152).
- **COMP-192** The track of the bar and of the spinner is the fill an input rests on (COMP-136,
  COMP-184): `chip` on a screen, `bg` on a dialog's panel or inside a `Card`, so the track stays
  visible on the surface it sits on. The indicator is `accent` on either.
- **COMP-193** The bar is one node to accessibility services with progress range information: the
  clamped `fraction` in the range 0 to 1, announced as a percentage, as the ring is (COMP-153). It
  has no click action and no text of its own; what the progress is of is the caller's to say beside
  it.
- **COMP-194** `LoadingSpinner(modifier = Modifier)` is a ring `size.loading-spinner.diameter`
  across, outer edge to outer edge, centred in the component: a track of stroke
  `border.loading-spinner.width` in the resting fill (COMP-192) and over it an `accent` arc a
  quarter of the circle long with round caps. The arc turns clockwise, one whole turn every 1000ms
  at a constant speed, for as long as the spinner is composed: when it first draws, it runs from 12
  to 3 o'clock; 250ms later from 3 to 6. The component is the ring, 40dp square by default; a
  caller's `Modifier.size`, or a parent's smaller bounds, replaces that, and the ring draws to fit
  the smaller side, centred, with the stroke at its token width, as the ring does (COMP-156). It is
  drawn with Compose Foundation, never Material's `CircularProgressIndicator`, and takes no colour
  and no role.

  **Invariant:** nothing the spinner draws falls outside the bounds it is laid out at, and no width
  but the diameter is derived from them.

- **COMP-195** The spinner is one node to accessibility services with indeterminate progress range
  information (`ProgressBarRangeInfo.Indeterminate`), so a screen reader announces that something is
  in progress, not a percentage. It has no click action, no text and requires no description: what
  is loading is the screen's to say, and a spinner alone in a loading screen is announced as in
  progress, as Material's is.
- **COMP-196** In every palette and accent, `accent`, the indicator, reaches a contrast of 3:1 (WCAG
  1.4.11) against `chip` and against `bg` — its track and its surroundings on a screen, the other
  way round on a panel or in a card (COMP-192). There is no known gap: Simple Water's dark blue,
  2.37:1 on `chip`, went with the presets (#72), and every accent is held to it (COLOR-044).

The call sites are Simple Stretch's and chores-web-android's; Simple Water and Interval Trainer draw
no Material progress indicator (their progress is `ProgressRing`). Stretch's trends screen draws one
`LinearProgressIndicator(progress = { done / target }, Modifier.fillMaxWidth())` under each of the
day's goals, beneath the goal's name and its "done/target" count. chores-web-android's dashboard
draws two in each person's card, the points of the last 7 and 30 days towards their goals,
`fillMaxWidth()` with a transparent track and the indicator in the trend's colour (success,
warning or error), which is also the colour of the value printed above it. Both are determinate:
no call site draws a linear indicator without a fraction.

chores-web-android draws `CircularProgressIndicator` 29 times, always indeterminate, at Material's
default 40dp, in four places: alone in the middle of a screen's content area while it loads (the
dashboard, the chore list, the activity, auth and points logs, the user and theme screens, every
settings screen), above a caption while the database starts (`DbReadinessGate`), in an expanded chore
row in place of its action buttons while one runs, and inside a `Button`, before its label, while
a form saves or a login checks (`Modifier.padding(end = Space.sm)`, at 16dp `IconSize.sm` in the
login, setup and auth-gate screens). No call site draws a determinate circular indicator: that is
`ProgressRing`.

The bar's indicator is `accent` and the bar takes no colour, so chores' trend colour moves off the
bar: the value above it keeps the trend colour, which already says it in text, and the bar shows
progress only. An indicator in `warning` would fail 3:1 in chores light (2.37:1 on `bg`), and
colour alone cannot say "behind" to someone who cannot tell the colours apart (WCAG 1.4.1). Its
transparent track becomes `bg` inside the card (COMP-192), which shows the remaining distance where
chores showed none.

The spinner has a track, as the ring and the bar do and as Material's indeterminate circle does not,
so the circle it turns around is visible before the arc has moved; and it turns at one speed with a
fixed quarter arc rather than Material's growing and shrinking one, which is enough to say "busy"
and is simpler to hold still in a screenshot. The quarter, the 1000ms turn and the linear speed are
behaviour, stated here, not tokens, as the picker's scale is (COMP-090).

The spinner inside a button has no counterpart: the library's buttons draw a label and nothing else,
and a spinner as wide as their padding would change their size as it appeared. A form that saves
shows its button disabled with a `LoadingSpinner` beside it. The 16dp size those buttons asked for
was for the inside of a button only, so it is not a token; a caller that needs another size passes
`Modifier.size` and the spinner draws to fit.

What those call sites use that these deliberately do not take:

- **A colour or role for the indicator or the track**: chores' trend colours and transparent track
  (above). `ArcRole` stays the ring's, whose phases are told apart by colour; no bar or spinner call
  site does that.
- **An indeterminate bar and a determinate spinner**: no call site draws either; a determinate
  circle is `ProgressRing`.
- **Material 3's gap between indicator and track and its stop indicator**, which Material 1.3 added
  to the linear bar: the bar is one rounded track with the indicator over it.
- **A spinner inside a button**, and its 16dp size (above).
- **A `progress` lambda** as Material's newer API takes: the bar takes a `Float`, as the ring does.
- **Reduced motion**: the spinner turns at the speed the system's animator scale gives it, as every
  Compose animation does; it has no still state of its own.

## 21. Dropdown menu and select field

- **COMP-200** `DropdownMenu(expanded, onDismissRequest, modifier = Modifier, content)` shows,
  while `expanded` is true, a popup window over the screen holding a panel; while it is false it
  shows nothing and adds no node. The panel is filled `chip`, with `radius.menu` corners that clip
  what it holds and an outline in `dim` `border.menu.width` wide just inside its edge; no shadow
  and no elevation. `content` is a column, padded `spacing.sm` above its first child and below its
  last, as wide as its widest child but at least `size.menu.min-width` and at most
  `size.menu.max-width` wide (`modifier` applies to the panel). It appears and disappears with no
  animation. It is drawn with Compose Foundation in Compose UI's `Popup`, never Material's
  `DropdownMenu`.
- **COMP-201** The menu is anchored to the layout it is placed in, as Material's is: a caller puts
  the trigger and the menu in one `Box`. Its top is the anchor's bottom and its start edge the
  anchor's start edge (the right edge in a right-to-left layout). If that would take it past the
  window's end, its end edge is the anchor's end edge instead; if neither fits, it is moved just
  far enough to lie inside the window. If its bottom would come within `size.menu.margin` of the
  window's bottom, its bottom is the anchor's top instead, when that leaves `size.menu.margin`
  above it; if neither fits, its top is `size.menu.margin` from the window's top.
- **COMP-202** The panel is never taller than the window less `size.menu.margin` above and below
  it, so a tap outside it can always land on the screen; content taller than that scrolls inside
  the panel.
- **COMP-203** A tap on an item calls that item's `onClick` and nothing else. The back gesture and
  a tap outside the panel call `onDismissRequest` once. None of them closes the menu: it is shown
  until the caller sets `expanded` to false (the invariant on overlays). A menu whose items the
  caller closes it from (a single choice, an action) and one it leaves open (chores' assignee
  checklist) are the same component.
- **COMP-204** The popup is focusable, so it takes key focus while it is shown (the back gesture
  reaches it and the keyboard closes), and it is a popup to accessibility services, its items
  read in order.
- **COMP-205** `DropdownMenuItem(text, onClick, modifier = Modifier, leadingIcon = null,
  checked = null, enabled = true)` is a row as wide as the menu and at least `size.touch-target`
  high, padded `spacing.md` at the start and the end: an optional leading slot `size.icon`
  square, then, `spacing.md` after it, `text` in `TextRole.Body` and `fg`, wrapping onto more
  lines if it needs them, all centred vertically. With `leadingIcon` the slot holds that icon
  tinted `fg`; with `checked` it holds a check when `checked` is true, drawn as `Checkbox`'s is
  (COMP-170) in `fg`, and is left empty when it is false, so the labels of a checklist line up;
  with neither, there is no slot and the text starts at the padding. Both together fail with an
  `IllegalArgumentException`, as does a blank `text`.
- **COMP-206** A tap anywhere on the item calls `onClick` once and shows the ripple, in `fg`,
  across the whole row. A disabled item ignores taps and draws its text, icon and check at
  `opacity.disabled` (COMP-023).
- **COMP-207** The item is one node to accessibility services, with its `text` and enabled state:
  role `Button` when `checked` is null; role `Checkbox` with toggleable state on or off when it is
  not. The leading icon is decoration and adds nothing: the text names the item.
- **COMP-208** `SelectField(options, selectedIndex, onSelect, contentDescription, modifier =
  Modifier, enabled = true)` is drawn as `TextField` is (COMP-160): the resting fill (`chip`, `bg`
  inside a dialog or a card, COMP-136, COMP-184) with `radius.field` corners, as wide as it is
  allowed and at least `size.touch-target` high, padded `spacing.md` across and `spacing.sm` down.
  In it, the option at `selectedIndex` in `TextRole.Body` and `fg`, wrapping onto more lines if it
  needs them, and at the end edge, `spacing.sm` after it, an arrow pointing down in `dim`, a
  triangle in a `size.icon` square from 29% to 71% across and 42% to 63% down (Material's
  drop-down arrow).
- **COMP-209** A tap on the field opens its menu: a `DropdownMenu` (COMP-200 to COMP-204) exactly
  as wide as the field, below it, listing `options` in order, each an item (COMP-205) with the
  check on the one at `selectedIndex` and an empty slot on the others. A tap on an option calls
  `onSelect(index)` once, the selected option included, and closes the menu; the back gesture and
  a tap outside close it and report nothing. The field draws `selectedIndex` and nothing else, and
  showing it reports nothing. Whether its menu is open is the field's own state, as focus is a text
  field's; the value is the caller's. A disabled field ignores taps and draws its fill, text and
  arrow at `opacity.disabled` (COMP-023).
- **COMP-210** The field is one node to accessibility services: role `DropdownList`, its
  `contentDescription`, the selected option as its text, a click action and its enabled state. Its
  open menu is a selectable group, each option one node in it with role `RadioButton`, its selected
  state and its label. A blank `contentDescription`, an empty `options`, a blank option or a
  `selectedIndex` outside `options`' indices fails with an `IllegalArgumentException`.
- **COMP-211** In every palette and accent the item's text, icon and check (`fg` on `chip`) and the field's
  text (`fg` on `chip` and on `bg`) reach 4.5:1; the panel's outline (`dim`) reaches 3:1 on the
  panel's `chip` and on `bg` and `chip`, what a menu opens over; and the field's arrow (`dim`)
  reaches 3:1 on `chip` and `bg`.

The call sites are chores-web-android's; Simple Water, Interval Trainer and Simple Stretch draw no
menu, and no app uses `ExposedDropdownMenuBox`. chores draws Material's `DropdownMenu` in six
places, all anchored by putting it in a `Box` with its trigger:

- **An overflow menu of actions**: the user menu, opened from the avatar in the top bar
  (`ChoresApp`), holds a "Signed in as …" line in `labelMedium`, a `HorizontalDivider` and one
  item, Log out, with a leading icon.
- **Filter menus** opened from the chore list's icon buttons (`ChoreListScreen`): the state and
  due-within filters choose one value and close; the assignee filter is a checklist, each assignee
  with a check icon when chosen, that stays open across taps, and shows one item that does nothing
  when there are no assignees.
- **Fields that choose a value**: the settings' timezone (several hundred zones) and due hour (24
  hours) are a read-only `OutlinedTextField` with a `clickable` and a `DropdownMenu` under it
  (`SettingsGeneralScreen`, `SettingsChoresScreen`); the notification poll interval (seven
  choices) is an `OutlinedButton` with one (`SettingsNotificationsScreen`), because, its comment
  says, a read-only text field swallows the tap before the outer `clickable` sees it.

So the menu has two forms. `DropdownMenu` with `DropdownMenuItem`s is the first two, as Material's
is, with `checked` for the checklist (it was a leading icon, which a screen reader could not tell
from decoration); the "Signed in as" line is an `AppText` in the content, and the divider the
library's `HorizontalDivider`. `SelectField` is the third: one component for the field, its arrow,
its menu and the choice, so the tap is the field's own and cannot be swallowed, the menu is as
wide as the field, and the chosen value is marked in the list, which none of chores' three fields
did.

A menu is an overlay, so it is the second one, beside `AlertDialog` (the invariant on overlays).
The other answer weighed was to keep the dialog the only overlay and meet these needs with it: a
select field that opens an `AlertDialog` holding a `RadioGroup`, and the overflow and filter menus
as dialogs too. That needs no popup, but it serves the call sites worse: logging out would take a
modal dialog where a menu took one tap; a filter would cover the list it filters; the timezone's
several hundred options would be a `RadioGroup` of several hundred rows in a dialog; and a dialog
has an affirmative (COMP-132), which a menu that applies its choice on the tap has no use for.
The popup is Compose UI's own, as the dialog's window is, so the new mechanism is the placement
rule (COMP-201) and the height limit (COMP-202), which Material's menu has too.

The panel is `chip`, the role for a raised fill, and flat, as every surface is; where Material
lifts its menu off the screen with a shadow, the panel has a `dim` outline. A menu opens over
anything, a `bg` screen or a `chip` card or field, and the panel's fill alone would vanish over a
card; `dim` reaches 3:1 on both (COMP-178), so the edge is always there, as the edge of an
unchecked checkbox is. Its 1dp is the divider's weight, a boundary rather than a control's outline.

What those call sites use that these deliberately do not take:

- **A destructive item.** No call site has one (Log out is an ordinary action), and `destructive`
  text on the `chip` panel is 3.65:1 in three presets (decision 100 in #1). A destructive action
  in a menu opens an `AlertDialog` with a destructive affirmative.
- **A trailing icon, a keyboard shortcut and supporting text** on an item: no call site has one.
- **An offset, a scroll state, custom properties, a shape, colours or elevation** for the menu:
  no call site sets one, and the panel's look is the library's (the invariant on surfaces).
- **An editable or filterable select field** (Material's editable exposed menu, a combo box): no
  call site types into one. A timezone list that needs searching is a later issue.
- **A placeholder or no selection** in `SelectField`: every field shows a current value.
- **A heading item.** The "Signed in as" line is an `AppText` in the menu's content, `Meta` and
  `dim` with `spacing.lg` across and `spacing.sm` down, not a component.
- **An enter and exit animation.** Material scales and fades its menu in; this one appears and
  disappears, which a screenshot and a test can hold still.
- **Material's `MenuAnchorType`, `menuAnchor` and the box scope** of `ExposedDropdownMenuBox`:
  `SelectField` is the box, the anchor and the menu in one.

## 22. Navigation bar and badges

A navigation bar moves between an app's top-level screens. It is not part of a screen: both apps
that have one keep it still while the screens change beneath it (chores-web-android in its
`Scaffold`'s `bottomBar`, around its `NavHost`; Simple Stretch in a `Scaffold` around its tab
screens), so the library draws it as a layout around the screens, `NavigationBarLayout`, holding
the app's navigation host as its content. Each screen inside is still one of the four screen
layouts (§13, §26). On a wide window the same layout draws its items as a navigation rail down the
start edge instead of a bar along the bottom (COMP-231 to COMP-235), as Road Trip's
`NavigationSuiteScaffold` does (its AND-004).

- **COMP-220** `NavigationBarLayout(items, selectedIndex, onSelect, modifier = Modifier,
  barVisible = true, content)` fills the space it is given with `bg` and is a column: `content`,
  filling the space above the bar, and the bar, as wide as the layout, at the bottom. The bar is
  filled `chip` from its top edge to the bottom of the layout, and holds `items`, in order, in a
  row `size.navigation-bar.height` high, each item an equal share of the row's width with
  `spacing.sm` between neighbours. It is drawn with Compose Foundation, never Material's
  `NavigationBar`.
- **COMP-221** The bar's row lies inside the window's system-bar insets at the bottom, the start
  and the end; its `chip` fill does not, and runs down behind the navigation bar to the window's
  edge. The layout consumes the bottom system-bar inset for `content`, so a screen layout inside it
  insets its top and sides as COMP-120 says and adds nothing at the bottom: the screen ends flush
  with the bar's top.
- **COMP-222** With `barVisible` false the bar (or the rail, COMP-231) is not drawn and adds no node; `content` fills the
  whole space, and nothing is consumed for it, so a screen layout inside insets its own bottom
  again. `content` keeps its place in the composition whether the bar is shown or not, so the
  navigation host and the screen in it keep their state when the bar is hidden or shown (Simple
  Stretch hides it on the screens opened from a tab). The bar appears and disappears with no
  animation.
- **COMP-223** `NavigationBarItem(label, icon, selectedIcon = icon, badge = null)` is one
  destination: its `label`, its `icon` (an `ImageVector`) and the icon it shows while selected
  (Simple Stretch's filled icons; by default the same icon), and an optional `Badge` (COMP-227). A
  blank `label` fails with an `IllegalArgumentException`. The layout needs three to five `items`
  and a `selectedIndex` that is `null` or one of their indices; anything else fails with an
  `IllegalArgumentException`.
- **COMP-224** An item is centred in its share of the row: an indicator
  `size.navigation-bar.indicator-width` by `size.navigation-bar.indicator-height` (at most the
  share's width) with fully rounded ends, its icon `size.icon` square centred in it, and
  `spacing.xs` below it the `label` in `TextRole.Meta` and `fg` on one line, cut short with an
  ellipsis if it is wider than the share. The selected item's indicator is filled `accent` and
  shows `selectedIcon` tinted `onAccent`; every other item draws no indicator, the bar's `chip`
  showing through, and shows `icon` tinted `dim`. The selected item differs from the others in
  shape (the indicator), not only in colour.
- **COMP-225** A tap anywhere in an item's share calls `onSelect(index)` once, the selected item's
  included (chores navigates with `launchSingleTop` on every tap), and shows the ripple on the
  indicator, `onAccent` on the selected item and `fg` on the others. The bar draws `selectedIndex`
  and nothing else: a tap changes nothing until the caller passes the new index back, and showing
  the bar reports nothing. `selectedIndex = null` selects no item, as chores' bar shows while its
  Notifications screen, which is not a tab, is open.
- **COMP-226** The bar is a selectable group to accessibility services, and each item one node
  in it: role `Tab`, its `label` as its text, its selected state and a click action. The icon is
  decoration and adds nothing: the label names the item. An item's badge adds its
  `contentDescription` to the item's node (COMP-228).
- **COMP-227** A `Badge` marks an icon: `Badge.Dot(contentDescription)`, a dot that says something
  needs attention (chores' active filters), or `Badge.Count(count, contentDescription)`, a number
  (chores' due chores and unread notifications). Both are filled `destructive`, as Material's
  badge is filled `error`. A dot is a circle `size.badge.dot` across whose top end corner is the
  icon's top end corner. A count is `count`, or `99+` above 99, in `TextRole.Meta` and whichever
  of `fg` and `bg` contrasts more with `destructive` (as `DestructiveButton`'s text, COMP-006),
  centred in a shape with fully rounded ends at least `size.badge.count` high and wide, padded
  `spacing.xs` at the start and the end; its start edge is at the icon's horizontal centre and its
  top `spacing.xs` above the icon's top, so it grows toward the end edge (the left in a
  right-to-left layout). Each is ringed outside its edge by a band of `chip`
  `border.badge.width` wide. The badge is drawn over the icon and is not clipped by the indicator
  or by an icon button's circle.
- **COMP-228** A badge's `contentDescription` is what a screen reader says for it (chores' "3
  chores due now", "3 unread notifications"); the number it draws is not read on its own. A blank
  `contentDescription`, or a `count` below 1, fails with an `IllegalArgumentException`: an item
  with nothing to count takes no badge (`badge = null`), as chores shows none at zero.
- **COMP-229** `StatusIconButton` takes `badge: Badge? = null` (COMP-010) and draws it over its
  icon as COMP-227 says, treating the icon as the `size.icon` square at the circle's centre: chores'
  notification bell with its unread count, and its filter buttons with a dot while a filter is
  set. The button's node says its own `contentDescription` and then the badge's. A disabled
  button draws its badge at `opacity.disabled` too (COMP-023). A header's icon action takes a
  badge the same way (COMP-106).
- **COMP-230** In every palette and accent, in the bar and in the rail alike: an item's label (`fg` on `chip`) reaches 4.5:1; an unselected
  icon (`dim` on `chip`) and the selected icon (`onAccent` on `accent`) reach 3:1; the selected
  indicator (`accent` on `chip`) reaches 3:1, with no known gap (COLOR-044); a badge
  (`destructive`) reaches 3:1 on its `chip` ring and on `bg`, where it passes a status button's
  circle; and a count's text reaches 4.5:1 on `destructive`.

- **COMP-231** `NavigationBarLayout` is a bar (COMP-220) while the width it is given is below
  `size.navigation-rail.breakpoint` (600dp, Material's boundary between a compact and a medium
  window), and a rail (COMP-232) from that width up. The width is the layout's own incoming
  maximum width, not the window's or the device's, so a layout in half a split screen is the bar a
  phone shows. The caller does not choose the form: there is no parameter for it. Every other
  parameter means the same in both forms: the same `items`, badges, `selectedIndex`, `onSelect`
  and `barVisible`. `content` keeps its place in the composition when the form changes, as when
  the bar is hidden (COMP-222), so the navigation host and its screen keep their state when the
  window is resized, folded or unfolded, or turned without the activity being recreated (Road
  Trip handles those configuration changes itself).
- **COMP-232** The rail is a column at the layout's start edge (the left, or the right in a
  right-to-left layout) and `content` fills the rest of the layout beside it. The rail is filled
  `chip` from the layout's top edge to its bottom edge and holds `items`, in order, at its top: each
  item `size.navigation-rail.width` wide and `size.navigation-rail.item-height` high, `spacing.xs`
  apart, the first `spacing.xs` below the rail's top inset, so the first item is centred on a
  `ScreenHeader`'s 72dp row beside it. An item is drawn, taps, ripples and reads as COMP-224 to
  COMP-228 say, its indicator, icon, label and badge exactly as in the bar; the label is cut short
  with an ellipsis at the rail's width. When the items do not fit the rail's height (five items
  in a short window) the column scrolls, so every item can still be reached. It is drawn with
  Compose Foundation, never Material's `NavigationRail`.
- **COMP-233** The rail's items lie inside the window's system-bar insets at the top, the bottom
  and the start; its `chip` fill does not, and runs up behind the status bar, down behind the
  navigation bar and out behind a system bar on the start edge, to the window's edges. The layout
  consumes the start system-bar inset for `content`, so a screen layout inside it insets its top,
  end and bottom as COMP-120 says and adds nothing at the start: the screen begins flush with the
  rail's end edge. Nothing is consumed at the top, the end or the bottom: beside the rail, `bg`
  fills behind the status and navigation bars as on any screen.
- **COMP-234** The rail is a selectable group of `Tab` nodes, one per item, exactly as the bar
  (COMP-226), and each item lays out at least `size.touch-target` in both directions (80 by
  64dp).
- **COMP-235** A rail sheet per mode, in the default accent — on `bg`, Road Trip's five
  destinations (Journal, Map, Games, Checklist, Trip) in a tablet 840dp wide holding a `ListLayout`,
  Journal selected; under it chores' five in a phone turned on its side, 720 by 360dp, Chores
  selected with its count above 99, and Simple Stretch's five in a right-to-left layout 640 by
  360dp, so the rail is at the right, Goals selected with its selected icon — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request. As in
  COMP-049, Robolectric's window has no system bars; COMP-233's tests dispatch insets of their own.
  The rail draws no colour pairing the bar does not (COMP-230), so it has no palette or accent
  sheet of its own: the bar's pairings are tested in every palette and accent.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![navigation rail, dark](../screenshots/components/navigation/rail-dark.png) | ![navigation rail, light](../screenshots/components/navigation/rail-light.png) |

> **Invariant — the bar is drawn by its layout and stays still.** There is no public
> `NavigationBar` composable: the bar is `NavigationBarLayout`'s, built from its `items`, as a
> screen's header is its layout's `ScreenHeader`. So no screen can draw a second bar, a bar that
> misses the bottom inset, or a bar that slides away with the screen it was drawn in. The layout
> sits around the app's navigation host, not inside a screen.

> **Invariant — the rail is the bar's other form, chosen by width alone.** There is no public
> `NavigationRail` composable and no parameter that picks the form: `NavigationBarLayout` draws a
> bar or a rail from its own width (COMP-231), from the same items, so an app cannot show a bar on
> a tablet on one screen and a rail on the next, nor two navigation controls at once. The form is
> worked out from the space the layout is given, never from a window-size library, the
> configuration or the device type, so it is right in a split screen and in a test.

> **Invariant — the rail insets its own edge and nothing else.** A rail's items sit inside the
> top, bottom and start system-bar insets, its `chip` runs behind those bars at its edge, and only
> the start inset is consumed for the screens beside it (COMP-233), as the bar consumes only the
> bottom (COMP-221). A screen next to the rail insets its top, end and bottom itself, through its
> screen layout, and never pads for the rail's width: the layout has already placed it beside the
> rail.

> **Invariant — a badge is never only a colour or a number.** It always carries a
> `contentDescription` that says what it counts or marks, and it is separated from what it sits on
> by its `chip` ring, since `destructive` is close to `accent` in every palette and accent (1.0 to 2.0:1) and
> a badge on the selected item sits on its `accent` indicator.

The call sites: chores-web-android's `ChoresApp` draws Material's `NavigationBar` in its
`Scaffold`'s `bottomBar`: five destinations (four for a member who is not an admin), each a
`NavigationBarItem` with an `Icon` and a `Text` label, the current one found by its route, and on
the Chores item a `BadgedBox` with a `Badge` showing the user's count of chores due now, with a
content description, while it is above zero. Its top bar's notification bell is an `IconButton`
with the same kind of badge for unread notifications, and `ChoreListScreen`'s
`FilterGroupIconButton` puts a bare `Badge()`, a dot, on a filter's icon while it is set. Simple
Stretch's `StretchBottomBar` (`ui/TopTab.kt`) is a `NavigationBar` of five `NavigationBarItem`s
with an outlined icon and a filled one while selected and every label always shown, in a
`Scaffold` that hides it, sliding, on the screens opened from a tab. Simple Water, Interval
Trainer and the vocabulary app have no bottom navigation.

The sizes are Material 3's, which both apps render: an 80dp bar, a 64 by 32dp indicator and a 6dp
dot. Material's count badge is 16dp tall with 11sp text, a size no text role has; here it is one
line of `Meta`, the smallest role, so it is 18dp. Material's bar is `surfaceContainer` with a
`secondaryContainer` indicator and `onSurfaceVariant` for what is not selected; in the roles that is
a `chip` bar (a raised fill, as the menu's panel), an `accent` indicator with `onAccent` on it (as
a selected chip and a checked checkbox, decision 47 in #1) and `dim` icons. The labels are `fg`
whether selected or not, since `dim` text is not held to 4.5:1 on `chip`.

The insets: Material's `NavigationBar` pads itself for the navigation bar, and its `Scaffold`
passes the bar's height to the content as padding that each screen must apply; Stretch's tab
screens apply it and consume it themselves (`TabPane`). Here the layout does both, as the screen
layouts do for the system bars: the bar's row is inset and the content's bottom inset consumed, so
no screen pads for the bar and a screen layout inside ends at the bar. The bar's `chip` reaches
the window's bottom edge behind the navigation bar, as Material's does, so the bar does not end in
a band of `bg` above the gesture handle; that band is the one place where `bg` does not fill
behind a system bar (the invariant on the system bars).

Road Trip's `AppShell` is the rail's call site: a `NavigationSuiteScaffold` over its five
destinations, each an `item` with an `Icon` (described by its label) and a `Text` label, with no
badges, which Material shows as a `NavigationBar` while the window's width size class is compact
(below 600dp) and as a `NavigationRail` from medium up (AND-004 in its spec: "bottom bar on compact
width, navigation rail on medium/expanded — same destinations"). Its activity handles orientation
and size changes itself rather than being recreated, so the shell's state lives through the
switch. Material's rail is 80dp wide, `surface` (here `chip`, as the bar), with a 56 by 32dp
indicator and items 56dp high, at the top; here the indicator is the bar's 64 by 32dp, so an item
looks the same in either form, and an item is 64dp high to hold the label under it, its first
centred on the header's row beside it. Five 64dp items and their gaps take 344dp, which a phone
turned on its side (about 360dp tall once its status bar is inset) holds; the column scrolls
rather than clips below that. Material's rail, like its bar, insets itself for the system bars
at its own edges, and its `NavigationSuiteScaffold` gives the content only the space beside it;
here the layout does that and consumes the start inset for the screens, as it consumes the bottom
inset for the bar.

What those call sites use that these deliberately do not take:

- **Labels shown only on the selected item** (Material's `alwaysShowLabel = false`): no call site
  hides them, and Stretch's spec requires them.
- **Choosing the form, or the breakpoint**: `NavigationSuiteScaffold` takes a `layoutType`, which
  Road Trip leaves at its default, and no other app has a rail. A rail is the bar's form from
  600dp up for every app; Simple Stretch and chores, which have only the bar today, show the rail
  on a tablet or a phone on its side, as Material's adaptive scaffold would.
- **A rail header (a FAB or menu button above the items), items centred down the rail, or a
  navigation drawer** for expanded widths: Road Trip shows the rail at every width from medium up,
  with no header.
- **A disabled item**: no call site has one; a destination the user may not open is left out, as
  chores leaves out Users.
- **More than five or fewer than three destinations**: Material's own limits; a sixth item's share
  of a 360dp phone would be narrower than the indicator.
- **A badge on any other control** (the transport button, the FAB, a chip), **text other than a count in a badge, or a colour for it**, and
  **an animation** for the bar's showing and hiding (Stretch slides it): no call site needs the
  first three, and the library has no animation yet (the menu appears and disappears too).

## 23. Date and time pickers

- **COMP-240** `DatePicker(date, onDateChange, dayDescription, monthDescription, yearDescription,
  modifier = Modifier, minDate = LocalDate.of(1900, 1, 1), maxDate = LocalDate.of(2100, 12, 31),
  enabled = true)` is the date written out in the locale's full form (`FormatStyle.FULL`: "Tuesday,
  December 8, 2026" in `en-US`) in `TextRole.Body` and `fg`, centred, `spacing.sm` above three
  drums, `spacing.sm` apart: the day, the month and the year, in the order the locale's medium
  date pattern names them (month, day, year in `en-US`; day, month, year in `en-GB`). The locale
  is the configuration's first. Each drum is drawn as COMP-090 and COMP-091 draw one, three rows
  of `size.picker.row` in `NumericRole.Inline` and `fg`: the day drum `size.picker.drum-width`
  wide, its rows two digits; the month drum `size.picker.word-drum-width` wide, its rows the
  locale's short month names; the year drum `size.picker.drum-width` wide, its rows four digits.
- **COMP-241** The day drum holds the days of the month on show (28 to 31 of them), the month drum
  the twelve months, and the year drum the years from `minDate` to `maxDate`. A drum that settles on a row reports
  the date with that row's day, month or year and the other two units as the picker shows them; a
  day past the end of the month it lands in becomes that month's last day (31 January to February
  is 28 February, or 29th in a leap year), and a date before `minDate` or after `maxDate` becomes
  that end. `onDateChange` is called only when that date differs from the one shown.
- **COMP-242** A `date` before `minDate` or after `maxDate` is shown as that end, and nothing is
  reported until the user moves a drum. A `maxDate` before `minDate` fails with an
  `IllegalArgumentException`. (The bounds are two dates rather than a `ClosedRange`: `LocalDate` is
  `Comparable<ChronoLocalDate>`, so Kotlin's `..` cannot make a `ClosedRange<LocalDate>`.)
- **COMP-243** `TimePicker(time, onTimeChange, hourDescription, minuteDescription,
  periodDescription, modifier = Modifier, is24Hour = DateFormat.is24HourFormat(context), enabled =
  true)` is an hour drum and a minute drum, each `size.picker.drum-width` wide, joined by a fixed
  `:` `spacing.lg` wide, as `DurationScrollPicker` draws them (COMP-090). With `is24Hour` the hour
  drum holds 00 to 23, two digits; otherwise it holds 12, 1, 2 … 11, without a leading zero, and
  `spacing.sm` after the minutes a period drum `size.picker.word-drum-width` wide holds the
  locale's two period names (`AM`, `PM` in `en-US`). Minutes are two digits, 00 to 59. By default
  `is24Hour` follows the device's 12- or 24-hour setting, as Simple Stretch reads it.
- **COMP-244** A drum that settles on a row reports the time with that row's hour, minute or period
  and the others as the picker shows them, to the minute. On a 12-hour clock the period keeps the
  hour's half of the day: 12 is noon in `PM` and midnight in `AM`, and moving the period from `PM`
  to `AM` moves the time 12 hours back. A `time` with seconds is shown, and reported from, as its
  minute; `onTimeChange` is called only when the time differs from the one shown.
- **COMP-245** Every drum of both pickers behaves as the duration picker's (COMP-092 to COMP-095):
  it reports only once the user has scrolled it and it has settled, never on showing; it stops at
  the ends of its rows and does not wrap; a value the caller changes moves it without a report; and
  it is one adjustable node with its description, its value as its state description (the day
  "8", the month in full, "December", the year "2026", the hour "7" or "19", the minute "30", the
  period "PM"), its rows as range information and a set-progress action, which reports as a
  settled scroll does. The range information is the value for the day (1 to the month's length),
  the month (1 to 12), the year (`minDate`'s to `maxDate`'s), the minute (0 to 59) and the 24-hour hour (0
  to 23), and the row's position for the 12-hour hour (0 for 12 to 11 for 11) and the period (0
  and 1). A disabled picker does not scroll, has no set-progress actions, reports each drum
  disabled and draws at `opacity.disabled`. A blank description fails with an
  `IllegalArgumentException`.
- **COMP-246** A drum the user moved to a value the caller does not take returns to the value the
  caller passes: when the report is ignored, or changed (a date past `minDate` or `maxDate` becomes
  that end), the drum moves to what the caller shows, without another report. The same holds for
  `DurationScrollPicker`'s drums, which share them.
- **COMP-247** Neither picker has a fill: each draws on whatever is behind it, the same on a
  screen's `bg` as on a dialog's or a card's `chip` panel, so there is nothing for COMP-136 to
  change. In every palette and accent `fg`, the drums' and the written date's ink, reaches 4.5:1 on `bg` and
  on `chip`.
- **COMP-248** A pickers sheet per mode, in the default accent — on `bg`, a `DatePicker`, a 12-hour and a
  24-hour `TimePicker`, each enabled and then disabled; and beside them two dialog panels, Simple
  Stretch's skip-a-day date (`minDate` the day shown) and its reminder time on a 12-hour
  clock — rendered inside `ColdfrontTheme(darkTheme = …)` in `en-US`, is a committed
  screenshot, verified on every pull request. The panels are drawn in the sheet, as COMP-043
  draws them.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![pickers, dark](../screenshots/components/pickers/dark.png) | ![pickers, light](../screenshots/components/pickers/light.png) |

> **Invariant — a picker is content, never an overlay of its own.** `DatePicker` and `TimePicker`
> draw in place, where the caller composes them. A picker in a dialog is a picker in
> `AlertDialog`'s `content`: the caller holds the date or time being chosen in its own state,
> passes it to the picker, keeps what the picker reports, and commits it in `onConfirm`. There is
> no `DatePickerDialog` or `TimePickerDialog`, and no picker opens a window, so `AlertDialog` stays
> the one modal overlay and its rules (it never closes itself, its affirmative and cancel) hold for
> every picker dialog.

> **Invariant — a picker's value is a `java.time` value, never a number of milliseconds.** `date`
> is a `LocalDate` and `time` a `LocalTime`, with no time zone, so no caller converts to UTC
> midnight and back. Material's picker hands back UTC-midnight milliseconds, and both apps carry
> the conversion (and chores a comment explaining why its "Today" uses UTC).

The call sites: Simple Stretch's `ScheduleEditScreen` opens a private `TimePickerDialog`, Material's
`AlertDialog` holding Material's `TimePicker` dial, for a schedule's window start and end and each
reminder time, titled "From", "Until" or "Reminder time", from a `LocalTime`, with
`is24Hour = DateFormat.is24HourFormat(context)`, OK and Cancel. Its `SkipDaysScreen` opens
Material's `DatePickerDialog` at today, with only today and later selectable, and a "Skip"
affirmative disabled while nothing is selected. chores-web-android's `ChoreFormScreen` (Next Due)
and `ActivityLogScreen` (`DateFilterField`, the start and end of a date filter) open a
`DatePickerDialog` from a read-only field's calendar icon, from an ISO date or none, with OK and
Cancel, and the chore form adds a "Today" action. Simple Water, Interval Trainer and the
vocabulary app pick no dates or times.

Why drums and not Material's calendar and clock: one input idiom, the duration picker's
(decision 52 in #1), for every value chosen by scrolling; a drum is one adjustable node to a
screen reader where a calendar month is 28 to 42 buttons and a clock face 12 to 24 targets drawn
under 48dp apart; and the drums fit `AlertDialog`'s narrowest panel, 280dp less its padding, with
every target at full size. A seven-column calendar of 48dp days is 336dp before the panel's
`spacing.xxl` padding on each side, wider than a 360dp phone allows a dialog, which is why
Material's `DatePickerDialog` is a window of its own with no padding. The day of the week, which a
calendar shows by its columns, is in the written date over the drums.

What those call sites use that these deliberately do not take:

- **No selection** (chores' `initialSelectedDateMillis = null`): a drum always shows a value, so a
  caller with no date passes the one to start from (today) and commits only on its affirmative, as
  now.
- **A "Today" action** (chores' Next Due): `AlertDialog` has one affirmative and one cancel. A
  caller moves its pending date to today with its own `TextButton` in the dialog's content, or
  leaves it out; a third dialog action would be a decision in #1.
- **Selectable dates other than a first and last** (Material's `SelectableDates`): Stretch's rule,
  today and later, is `minDate = today`. Rows past either end are drawn as the others; the drum
  moves back to the end when it settles (COMP-246).
- **Date ranges, typed entry and a clock dial** (Material's `DateRangePicker`, its input mode and
  `TimeInput`): no call site uses them; chores' date-range filter is two single dates.
- **Seconds, and minute steps**: no call site picks seconds or rounds minutes.

## 24. Banner

- **COMP-250** `Banner(text, modifier = Modifier, tone = BannerTone.Info, action = null)` is a row
  as wide as it is allowed and at least `size.touch-target` tall, filled with the resting fill
  (COMP-251) with `radius.card` corners: padded `spacing.md` at the start, then the tone's icon
  (COMP-252), `size.icon` square, then `spacing.md`, then `text` in `TextRole.Body` and `fg`,
  filling the rest of the row, wrapping onto as many lines as it needs and padded `spacing.md`
  above and below, then, when `action`, a `BannerAction(label, onClick)`, is given, a
  `TextButton` of `label` calling `onClick` (COMP-007), `spacing.xs` from the end; without one the
  text is padded `spacing.md` at the end. The icon, the text and the action are centred
  vertically. It has no outline, shadow or elevation, and it is drawn with Compose Foundation.
- **COMP-251** The banner's fill is the resting fill an input takes (COMP-136, COMP-184): `chip`
  on a screen, and `bg` inside a `Card` or `AlertDialog`'s panel, so it is one step off whatever it
  sits on.
- **COMP-252** `BannerTone` has exactly the entries `Info`, `Success`, `Warning` and `Error`, and
  each draws its icon, which the library draws itself on Material's 24-unit grid, in a role:
  `Info` a filled circle holding an *i*, in `accent`; `Success` a filled circle holding a check,
  in `success`; `Warning` a filled triangle holding an *!*, in `warning`; and `Error` a filled
  circle holding an *!*, in `destructive`. The mark inside each icon is cut out of it, so the fill
  behind the banner shows through. No other part of the banner changes with its tone.
- **COMP-253** To accessibility services the banner is its text, one node that is a polite live
  region, so a screen reader announces it when it appears and when its text changes, without
  interrupting what it is saying; the icon adds no node; and the action is its own `Button` node
  (COMP-007), which a tap on it alone calls. The banner itself takes no tap. A blank `text`, or a
  blank action `label`, fails with an `IllegalArgumentException`.
- **COMP-254** In every palette and accent each tone's colour (`accent`, `success`, `warning`,
  `destructive`) reaches 3:1 on `chip` and on `bg`, the two fills the banner takes (COMP-251), as
  the icon it draws is the graphic that tells the tones apart (WCAG 1.4.11). The text, `fg`,
  reaches 4.5:1 on both (COLOR-040, COMP-186), and so does the action's (COMP-008).
- **COMP-255** A banners sheet per mode, in the default accent — on `bg`, the four tones, each
  with the text of a call site that uses it: Road Trip's offline banner (`Error`), Simple
  Stretch's two warnings with their Enable and Allow actions (`Warning`), chores' saved settings
  (`Success`) and Road Trip's trip strip with its New trip action (`Info`); a banner inside a
  `Card`, resting on `bg` (COMP-251); a 360dp `ListLayout` with Road Trip's offline banner under
  its header (COMP-124); and the selected cards of COMP-187: Road Trip's legs with the one under way
  selected, a row of its bingo cells with two spotted, chores' theme options with one chosen, and
  its notifications with the unread one selected — rendered inside `ColdfrontTheme(darkTheme =
  …)`, is a committed screenshot, verified on every pull request.
- **COMP-256** A banners palettes sheet — one row per palette but `System`, in palette order, each
  drawn inside its own `ColdfrontTheme(palette = …)` in the default accent on its own `bg`: the
  palette's name, a banner of each tone and a selected card — and a banners accents sheet per mode,
  one row per accent, each drawn inside its own `ColdfrontTheme(accent, darkTheme)`: the accent's
  name, an `Info` banner and a selected card (the two things here drawn in `accent`) — are
  committed screenshots, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![banners, dark](../screenshots/components/banners/dark.png) | ![banners, light](../screenshots/components/banners/light.png) |
| the accents | ![banners in every accent, dark](../screenshots/components/banners/accents-dark.png) | ![banners in every accent, light](../screenshots/components/banners/accents-light.png) |

![banners in every palette](../screenshots/components/banners/palettes.png)

The call sites, every one a coloured strip or card that says what holds for a screen:

| App | Call site | Fill today | Becomes |
| --- | --- | --- | --- |
| Road Trip | `OfflineBanner` at the top of Journal, Checklist, Trip, trip history, Games, Board and Bingo | `errorContainer` | the layout's `banner = ScreenBanner(text, BannerTone.Error)`, or a `Banner` under the `ScreenHeader` of a `FullBleedLayout` |
| Road Trip | the map's offline freshness label, over the map's bottom edge | `errorContainer` | a `Banner(…, tone = BannerTone.Error)` placed by the map screen in its `FullBleedLayout` |
| Road Trip | `TripStrip`, "No active road trip." with a parent's New trip link, in the shell above every screen | `secondaryContainer` | `ScreenBanner("No active road trip.", BannerTone.Info, BannerAction("New trip") { … })` on each screen's layout (the offline banner wins while offline: a new trip needs the server) |
| Simple Stretch | `WarningCard` on Home: notifications off (Enable), exact alarms not allowed (Allow) | `errorContainer` | `Banner(text, tone = BannerTone.Warning, action = BannerAction("Enable") { … })`, items in Home's list |
| chores-web-android | `SettingsBanner`, a save or import that failed or succeeded, in the settings screens | `error` or `success` at the tint opacity, a 1dp border and text in the same colour | `Banner(message, tone = BannerTone.Error)` or `BannerTone.Success`, in the same place |

**One component, two places.** Road Trip's offline banner is the screen's status: it stays put
while the list under it scrolls, as it does today above Road Trip's lists, and every screen draws
it in the same place. That is the layout's `banner` (COMP-124), typed like the header's parameters
so a screen cannot put something else there. Stretch's warnings and chores' save results belong to
what is around them (the day's list, the form just saved) and are content, `Banner` where the
screen composes it. A layout holds one banner: Road Trip's trip strip and its offline banner never
need to show together, since starting a trip needs the server.

**No new colour role.** Material's `errorContainer` and `secondaryContainer` are tints no role
carries, and filling a banner with its tone fails: `warning` light (`#B26A00`) carries neither `fg`
(4.4:1) nor `bg` (4.1:1) at 4.5:1, and chores' tint under same-colour text is a different colour in
every palette. So the banner is the surface every palette already checks, the resting fill, with
`fg` text, and the tone is the icon: a graphic, held to 3:1 (COMP-254), which every tone reaches
in every palette and accent, the lowest 3.03:1 (`destructive`, and `accent` in `pink`, on `frog`'s
`chip`). `Info` is `accent` rather than `neutral`, the app's own colour for something it tells you.

**Announced, but politely.** Every call site's banner appears because something changed — the
connection dropped, a save finished — so the text is a live region, as `UndoBar`'s message is
(COMP-142). An `Error` banner is polite too: none of these interrupts what the user is doing, and an
assertive one would cut off whatever the screen reader was reading.

What those call sites use that the banner deliberately does not take:

- **A fill, border or text colour per call site**: the tone picks all of it (the invariant on
  surfaces).
- **A dismiss button and a timeout**: no call site has either; a banner is shown while its state
  holds and the caller stops composing it when it no longer does. A message that comes and goes
  after an action with an undo is `UndoBar`.
- **One line with an ellipsis** (`TripStrip`): the text wraps, so a long status is read in full.
- **A full-bleed strip with square corners** (`OfflineBanner`, `TripStrip`): the banner has the
  card's corners and the screen's margin, so it looks the same in the layout and in content.
- **An animation** in or out: none of the library's components animates appearing.

## 25. Tabs

Tabs switch one screen between a few views of the same kind of thing, side by side, without
leaving the screen: Road Trip's games lobby shows its Active games or its Finished ones
(`GamesScreen`, ANDGAME-021). A tab row is not navigation between screens, which is
`NavigationBarLayout`'s (§22), and not a choice of a value, which is `ChoiceChips`' (§8): it
changes what the screen shows under it, and the screen, its header and its actions stay.

- **COMP-260** `TabRow(tabs, selectedIndex, onSelect, modifier = Modifier)` is a row as wide as it
  is allowed and `size.touch-target` high, with no fill of its own, so whatever is behind it shows
  (`bg` on a screen, `chip` in a card), and along its bottom edge, across its whole width, a
  `HorizontalDivider` (COMP-180). Each of `tabs` is a tab, in order, an equal share of the row's
  width with no gap between them: its label in `fg`, centred in the share, padded `spacing.sm` at
  the start and the end, on one line and cut short with an ellipsis if it is wider than that. It is
  drawn with Compose Foundation, never Material's `TabRow`, `PrimaryTabRow` or `Tab`.
- **COMP-261** The selected tab's label is `TextRole.BodyStrong` and every other tab's
  `TextRole.Body`. The selected tab draws an indicator at the bottom of the row, over the divider:
  `size.tab.indicator-height` high with fully rounded ends, filled `accent`, as wide as the label's
  drawn text (at least `size.tab.indicator-min-width`) and centred under it. Every other tab draws
  no indicator. The selected tab differs from the others in shape (the indicator) and weight, not
  only in colour.
- **COMP-262** `tabs` holds two to four labels, none of them blank, and `selectedIndex` is one of
  their indices; anything else fails with an `IllegalArgumentException`. One tab is always selected:
  there is no `null`.
- **COMP-263** A tap anywhere in a tab's share calls `onSelect(index)` once, the selected tab's
  included, and shows a `fg` ripple over the share. The row draws `selectedIndex` and nothing else:
  a tap changes nothing until the caller passes the new index back, and showing the row reports
  nothing. The row only reports: it holds no content, pager or swipe, and the caller shows the
  selected tab's view under it.
- **COMP-264** The row is a selectable group to accessibility services, and each tab one node in
  it: role `Tab`, its label as its text, its selected state and a click action. Each tab lays out at
  least `size.touch-target` in both directions.
- **COMP-265** In every palette and accent a label (`fg`) reaches 4.5:1 on `bg` and on `chip`, and
  the indicator (`accent`) reaches 3:1 on both, the two surfaces a row sits on (COMP-260). The
  divider is held to no ratio, as COMP-186 says of any divider: the indicator, not the rule, shows
  which tab is selected.
- **COMP-266** `ListLayout` takes `tabs: ScreenTabs? = null` (COMP-121). A
  `ScreenTabs(labels, selectedIndex, onSelect)` is drawn as `TabRow(labels, selectedIndex,
  onSelect)` across the layout's whole width, under the header and the banner (COMP-124) and
  above the list. It is not part of the list: the list starts under it and scrolls without moving
  it. When `selectedIndex` changes, the list is shown from its top, since the view it shows is
  another one. With `tabs = null` nothing is drawn there. The layout applies no inset to the row
  beyond COMP-120's.
- **COMP-267** A tabs sheet per mode, in the default accent — on `bg`, Road Trip's games lobby in
  two phones 360dp wide side by side, each a `ListLayout` titled Games with its Refresh action and
  `tabs` of Active and Finished: Active selected over its sections, and Finished selected under the
  offline banner over the replay archive; beside them a row of three tabs, a row of four with a
  label cut short, and a row inside a `Card`, on `chip` — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.
- **COMP-268** A tabs palettes sheet — one row per palette but `System`, in palette order, each
  drawn inside its own `ColdfrontTheme(palette = …)` in the default accent on its own `bg`: the
  palette's name, a row of tabs on `bg` and one in a `Card` — and a tabs accents sheet per mode, one
  row per accent, each inside its own `ColdfrontTheme(accent, darkTheme)`: the accent's name and the
  same two rows — are committed screenshots, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![tabs, dark](../screenshots/components/tabs/dark.png) | ![tabs, light](../screenshots/components/tabs/light.png) |
| the accents | ![tabs in every accent, dark](../screenshots/components/tabs/accents-dark.png) | ![tabs in every accent, light](../screenshots/components/tabs/accents-light.png) |

![tabs in every palette](../screenshots/components/tabs/palettes.png)

> **Invariant — a tab row sits under the header, above what it switches, and never scrolls with
> it.** On a `ListLayout` screen it is the layout's `tabs` (COMP-266): under the header and the
> banner, outside the list, so a long list scrolls under it and the other tab is always one tap
> away. On a `FullBleedLayout` screen the screen places a `TabRow` directly under its
> `ScreenHeader`, outside whatever scrolls. A tab row is never an item of a list, never part of
> the header (whose actions are the buttons it draws, decision 143 in #1), and never applies an
> inset.

> **Invariant — a tab row only reports.** It draws the `selectedIndex` it is given and reports a
> tap; it holds no pager, no content and no swipe between views, so the caller's state is the one
> place that says which view is showing, and the view under the row is the caller's to compose.

The call site: Road Trip's `GamesScreen` puts Material's `PrimaryTabRow` with two `Tab`s, Active
and Finished, each a `Text` label, under its "Games" title row and its offline banner and above a
`PullToRefreshBox` holding one `LazyColumn`, whose items it chooses by the selected tab. The
selection is plain `remember` state, reset to Active each time the screen is entered (ANDGAME-021);
the tabs take no icons, no badges and no swipe. No other reference app draws tabs.

The sizes are Material 3's primary tabs, which Road Trip renders: a 48dp row of text tabs, a
`line` divider under them (Material's `outlineVariant`), and a 3dp indicator as wide as the label,
at least 24dp, with rounded ends. Material's indicator is `primary`, here `accent`, the role of
selection, as on the navigation bar's indicator and a selected chip; it rests on `bg` or `chip`,
which every accent reaches 3:1 on (COLOR-044), so the row adds no colour pairing the library does
not already check. Material draws an unselected label in `onSurfaceVariant`; here every label is
`fg`, as the navigation bar's are, so no tab's state rests on its label's colour, and the
selected one is bold as well as underlined. Material pads a tab's label 16dp at each side; here it is
`spacing.sm`, so four labels of about eight characters (Finished) fit a 360dp phone's shares.

What the call site and Material use that the row deliberately does not take:

- **Scrollable tabs, and more than four**: a fixed row of equal shares is what Road Trip has, and
  four is the most whose labels fit a 360dp phone; a fifth view, or labels that need to scroll, is
  a decision in #1, not a parameter.
- **Icons, badges, or a tab with no label**: no call site has one.
- **A disabled tab, or `enabled`** for the row: no call site has one; a view the user cannot open
  is left out, as a navigation bar leaves out a destination (§22).
- **A pager, swipe between views, or an animated indicator**: Road Trip has none, and the library
  animates nothing appearing or moving (the bar's selection does not slide either).
- **A colour, fill or indicator style**: the row's look is the library's (the invariant on
  colour roles); Material's secondary tabs, a full-width indicator, are not offered.

## 26. Grid layout

A grid shows a collection of like items side by side, to be found by sight and picked one at a
time, where a list would show one per row: Road Trip's bingo card, 64 plates in a United States
and a Canada section with a leaderboard above and the log below (`BingoScreen`, ANDBNG-001), and
its profile picker, the family's profiles under "Who are you?" (`ProfilePickerScreen`, AND-001).
Both are Foundation's `LazyVerticalGrid` with adaptive columns. `GridLayout` is the fourth screen
layout (§13): a header over a scrolling lazy grid, as `ListLayout` is a header over a scrolling
lazy list.

- **COMP-270** `GridLayout(title, minCellWidth, modifier = Modifier, back = null, overline = null,
  actions = emptyList(), banner = null, content)` is a `ScreenHeader` (COMP-100) of `title`,
  `back`, `overline` and `actions` at the top, `banner` under it (COMP-124, as in `ListLayout`),
  and below them, filling the rest, a vertically scrolling lazy grid of `content` (a
  `LazyGridScope` receiver: `item { }`, `items(…) { }`, each taking a `span`). The grid is not the
  header's or the banner's: it scrolls under them without moving them. COMP-120 holds: the layout
  fills its space with `bg` and lays everything out inside the system-bar insets, which it
  consumes. Use it when the screen's content is a collection of like items seen side by side and
  picked by sight, rather than read top to bottom.
- **COMP-271** The grid has as many columns as fit its own width: with `W` the grid's width less
  its padding (COMP-272) and `g` the gap between cells, `max(1, ⌊(W + g) / (minCellWidth + g)⌋)`
  columns, sharing `W` equally less the gaps, so every cell is at least `minCellWidth` wide
  unless one column is all that fits. The count follows the width the layout is given, never the
  window's: beside a `NavigationBarLayout`'s rail (COMP-231) it is the width left beside the rail,
  and a layout made wider or narrower recounts. There is no parameter for a fixed number of
  columns.
- **COMP-272** The grid is padded `spacing.lg` on every side, inside its scrolling area (the first
  row starts `spacing.lg` under the header or banner, the last ends `spacing.lg` above the bottom
  once scrolled there), and its cells are `spacing.sm` apart across and down. Neither is a
  parameter.
- **COMP-273** A cell is the caller's content, drawn as it is given: the layout draws no fill,
  outline, card or selection around or behind a cell, and adds no node, click or role of its own
  to one. An item spanning `maxLineSpan` (`item(span = { GridItemSpan(maxLineSpan) }) { … }`)
  takes a whole row, its width `W`: a section heading, a line of totals, a row of the log. A cell
  the user picks is a `Card(onClick = …, selected = …)` (COMP-185, COMP-188), which says to a
  screen reader what it is and whether it is selected.
- **COMP-274** A `minCellWidth` narrower than `size.touch-target` fails with an
  `IllegalArgumentException`: a cell narrower than a touch target cannot hold a control.
- **COMP-275** A grid sheet per mode, in the default accent — on `bg`, Road Trip's bingo card in a
  phone 360dp wide (a `GridLayout` titled Bingo with its back and an offline banner, the totals
  line, the United States heading and its cells as cards, three spotted and selected), its
  profile picker in another (titled "Who are you?" with its Server address action, four profiles
  as clickable cards and an Add family member `TextButton` across the row), and the bingo card
  again 760dp wide inside a `NavigationBarLayout`, drawn as the rail, with more columns beside it
  — rendered inside `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every
  pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![grid, dark](../screenshots/components/grid/dark.png) | ![grid, light](../screenshots/components/grid/light.png) |

> **Invariant — a grid is a screen layout, never a list's item.** A grid of cells is a
> `GridLayout`'s content, so its cells are lazy, its columns are counted from the layout's own
> width (COMP-271) and its insets are the layout's (COMP-120). A grid is not put inside a
> `ListLayout`'s list, whose items are measured with unbounded height (a lazy grid there does not
> lay out at all, and a drawn grid of 64 cells would be one item composed whole), and a screen
> does not build a grid of `Row`s with a column count of its own.

> **Invariant — the layout spaces the cells, the cells are the caller's.** The padding and the
> gaps are the shared scale's (COMP-272), the same in every grid, and what a cell draws, how tall
> it is and whether it is selected is the cell's own (COMP-273); the layout never draws a cell's
> surface, so a cell looks the same in a grid as anywhere else.

The call sites: `BingoScreen` composes a `Column` of an offline banner and a `LazyVerticalGrid`
under the shell's top bar, `GridCells.Adaptive(minSize = 72.dp)`, padded 12dp at the sides with
6dp gaps; the leaderboard line, the two section headers, the empty-log line and each log row
span `maxLineSpan`, and every plate is a square `Card` (`aspectRatio(1f)`). `ProfileGrid` is a
`LazyVerticalGrid` with `GridCells.Adaptive(minSize = 140.dp)` and 16dp gaps inside the picker's
24dp-padded `Column`, under its "Who are you?" heading and its Server address button, followed by
an "Add family member" `TextButton`. Both count columns from the width (the bingo screen's own
comment: the cells "wrap on compact phones and spread out on expanded tablets alike"), and both
take the minimum width their cell's content needs, which only the screen knows, so
`minCellWidth` is the caller's and the count is not. On a 360dp phone the bingo card is four
columns of 76dp (its 12dp padding and 6dp gaps also gave four, of 79dp) and the picker two of
160dp; 760dp wide beside the rail it is eight. A fixed count would put four 160dp plates on a
tablet, or eight 32dp ones on a phone.

The padding is the screen margin every layout uses (the header's, the banner's and the bottom
slot's `spacing.lg`), and the gap the smallest step that still separates two `chip` cards on
`bg` (`spacing.sm`): the bingo card's 6dp is not on the scale and its 64 cells want the narrower
gap, while the picker's 16dp would cost the bingo card a column on a phone. One gap for every
grid keeps the two screens alike. The cells keep their own size: a bingo cell stays square by its
own `aspectRatio(1f)`, and a profile card is as tall as its content.

What the call sites and Foundation use that the layout deliberately does not take:

- **`GridCells.Fixed`, or any column parameter but `minCellWidth`**: neither app fixes the count
  (COMP-271).
- **Spacing, padding or arrangement parameters**: COMP-272.
- **A horizontal or staggered grid**: neither app has one.
- **`tabs` and a `bottomSlot`**: no grid screen has either; `ListLayout` keeps them. The picker's
  Add family member is a full-row item at the end of the grid.
- **The legacy one-`action` form of the header**: `actions` holds one to three (COMP-105);
  `ListLayout` and `FormLayout` keep `action` only so that 0.4.0 calls compile.
- **A grid state, scroll position or key parameter on the layout**: `items(…, key = …)` is the
  caller's, as in `ListLayout`.

## 27. Slider

A slider picks a whole number from a range by sliding a thumb along a track, where the position
along the range is what matters more than the number typed: Road Trip's replay scrubber moves
through a finished game's recorded moves, from before the first (0) to after the last
(`moveCount`), and the board follows the thumb (`ReplayScreen`, ANDGAME-006). A count the user
sets one step at a time is a `CountStepper` (§7); a number typed exactly is a `NumberField` (§9).

- **COMP-280** `Slider(value, onValueChange, range, contentDescription, modifier = Modifier)` is a
  row as wide as it is allowed and `size.touch-target` high, with no fill of its own. Across its
  middle runs a track `size.slider.track-height` high with fully rounded ends, from half of
  `size.slider.thumb` in from the start edge to half of it in from the end edge. Each whole number
  of `range` is a stop on the track, evenly spaced, `range.first` at the track's start and
  `range.last` at its end. On the track, centred on `value`'s stop, is the thumb: a circle
  `size.slider.thumb` across filled `accent`. The track from its start to the thumb is `accent`;
  from the thumb to its end it is the fill an input rests on (COMP-136, COMP-184): `chip` on a
  screen, `bg` in a dialog's panel or a `Card`. In a right-to-left layout the start edge is the
  right. It draws no ticks, no label and no value of its own. It is drawn with Compose Foundation,
  never Material's `Slider`, and takes no colour, no role and no `enabled`.
- **COMP-281** `range` holds at least two whole numbers (`range.first < range.last`), `value` is in
  `range`, and `contentDescription` is not blank; anything else fails with an
  `IllegalArgumentException`.
- **COMP-282** A press anywhere on the slider calls `onValueChange` with the stop nearest the
  press, and dragging it along the track calls `onValueChange` with the stop nearest the finger
  each time that stop changes, while the finger moves: the caller hears every stop the drag
  passes, as it passes. A finger before the track's start or past its end is at the first or last
  stop. A stop is reported only when it differs from the last one the same gesture reported, or,
  before it has reported any, from the `value` drawn when the finger went down: a press on the
  thumb, or a drag that stays within one stop, reports nothing, and two pointer events in one stop
  report it once even before the caller's new value has come back. Only movement along the slider
  drags it: when the slider is inside something that scrolls up and down and the finger moves up
  or down past the touch slop before it has moved along, the scroll takes the gesture and the
  thumb moves no further. Lifting the finger reports nothing: there is no callback for the end of
  a drag. The press is consumed, so a clickable parent (a `Card` with `onClick`) does not also
  take it, and the slider keeps its own node inside one (COMP-284).
- **COMP-283** The slider draws `value` and nothing else: a press or a drag the caller ignores
  leaves the thumb where it was, and the thumb moves when the caller passes the new value back.
  Showing the slider, and passing it a new `value`, reports nothing.
- **COMP-284** The slider is one node to accessibility services, its own even inside a clickable
  `Card`: its `contentDescription`, its
  value as the whole number (its state description, so a screen reader says "Move, 12" rather than
  a percentage), progress range information of `value` in `range.first` to `range.last` with a step
  between every whole number, and a set-progress action. The set-progress action calls
  `onValueChange` with the whole number nearest the value it is given, clamped to `range`, unless
  that is `value`; so a screen reader's increment and decrement (a swipe up or down on the focused
  slider in TalkBack) report `value + 1` and `value - 1`, and nothing at the ends of the range. The
  slider lays out at least `size.touch-target` in both directions, and a press anywhere in that
  area reaches it (COMP-022).
- **COMP-285** In every palette and accent, `accent` (the thumb and the track up to it) reaches
  3:1 (WCAG 1.4.11) against `bg` and against `chip`: what the slider sits on and the rest of its
  track, on a screen or the other way round in a card or a dialog. The rest of the track, the
  resting fill, is held to no ratio against what is behind it, as the progress bar's track is not
  (COMP-196): the thumb, not the track's ends, shows the value.
- **COMP-286** A slider sheet per mode, in the default accent — on `bg`, Road Trip's replay screen
  in a phone 360dp wide (a `FullBleedLayout` holding a `ScreenHeader` titled "Chess replay" with its
  back, "Move 12 of 40", the board's place, the step back, play and step forward
  `TransportIconButton`s, and the slider at move 12 of 0 to 40); beside it sliders at the first,
  a middle and the last value of a range, a range of two values, a slider in a right-to-left layout,
  and one inside a `Card` — rendered inside `ColdfrontTheme(darkTheme = …)`, is a committed
  screenshot, verified on every pull request.
- **COMP-287** A slider palettes sheet — one row per palette but `System`, in palette order, each
  drawn inside its own `ColdfrontTheme(palette = …)` in the default accent on its own `bg`: the
  palette's name, a slider on `bg` and one in a `Card` — and a slider accents sheet per mode, one
  row per accent, each inside its own `ColdfrontTheme(accent, darkTheme)`: the accent's name and
  the same two sliders — are committed screenshots, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![slider, dark](../screenshots/components/slider/dark.png) | ![slider, light](../screenshots/components/slider/light.png) |
| the accents | ![slider in every accent, dark](../screenshots/components/slider/accents-dark.png) | ![slider in every accent, light](../screenshots/components/slider/accents-light.png) |

![slider in every palette](../screenshots/components/slider/palettes.png)

> **Invariant — a slider reports as the finger moves, and only what the finger did.** It calls
> `onValueChange` for each new stop under the finger during the drag (COMP-282), never when it is
> first shown, never when the caller passes it a new `value`, and never twice running with one
> stop; it holds no value of its own between gestures, so the thumb is always at the caller's
> `value`.
> A caller that wants only the final value waits for the user to stop; there is no second
> callback for it.

> **Invariant — a slider's values are its stops.** It reports only whole numbers in `range`, from
> a finger, a press or a screen reader alike, so a caller never rounds or clamps what it is handed.

The call site: `ReplayScreen` draws Material's `Slider(value = session.index.toFloat(),
onValueChange = { value -> playing = false; session.pause(); session.seek(value.roundToInt());
version++ }, valueRange = 0f..session.moveCount.toFloat(), modifier = Modifier.fillMaxWidth()
.padding(horizontal = 8.dp))`, under its step back, play/pause and step forward buttons, and only
when the game has at least one move. It rounds Material's continuous value to a move itself, seeks
on every change while the thumb is dragged so the board follows the finger, and takes no
`onValueChangeFinished`; it never disables the slider (playback pauses when the user takes it). No
other reference app draws a slider: Interval Trainer's "volume slider" is the system's.

So the values are whole numbers, and every one is a stop: a slider over `Int`s reports the move
the replay seeks to, with no rounding at the call site and no fractional position in between. It
reports during the drag because the replay must: the board shows each move the thumb passes.

The sizes are Material 3's slider before version 1.3: a 4dp track with rounded ends and a 20dp
round thumb, the track inset by half the thumb so the thumb stays inside the slider at either end.
The 4dp track is as high as the progress bar (COMP-190), so a scrubber and a progress bar look
alike, and the thumb is round like the toggle's knob (COMP-050); Material 1.3's 16dp track with a
4 by 44dp handle and gaps either side of it, which Road Trip's Compose BOM now draws, would be a
third kind of track. The slider's sizes are tokens of their own (`size.slider.*`) rather than the
progress bar's, so changing one component does not move the other. The colours are the progress bar's: `accent` up to the value on the resting
fill (COMP-192), with the thumb `accent` too, as Material's thumb is its `primary`. Material 1.3
draws the rest of the track `secondaryContainer`, a fill no role carries.

What the call site and Material use that the slider deliberately does not take:

- **A continuous, `Float` value**: the one call site rounds to a whole number; a continuous slider
  would be a decision in #1 when an app needs one.
- **`steps`, ticks at the stops and a value label over the thumb**: every whole number is a stop,
  and the value is the caller's to show beside it ("Move 12 of 40"), as Road Trip does.
- **`onValueChangeFinished`**: no call site has one (COMP-282).
- **`enabled`**: Road Trip's slider is never disabled; it is hidden when there are no moves. An
  input that can be disabled takes `enabled` (decision 48 in #1); the slider joins them when an
  app needs one.
- **A range slider, a vertical slider, or a colour, track or thumb parameter**: no call site has
  one.
- **Keyboard and D-pad arrows**: no input in the library handles a key of its own yet; a screen
  reader adjusts the slider through COMP-284.

## 28. Pull to refresh

Pull to refresh reloads a list from where it came from when the user drags the list down past its
top: Road Trip's games lobby reloads its games that way, and from the Refresh button in its
header, both through one reload (`GamesScreen`, ANDGAME-010). It is part of `ListLayout`, which
owns the list and the space above it, not a component that wraps one: a pull is a drag the list
itself did not take, and only the layout holds both the list and the place the indicator is drawn.

- **COMP-290** `ListLayout` takes `refresh: ScreenRefresh? = null` (COMP-121). A
  `ScreenRefresh(refreshing, onRefresh, actionLabel)` lets the list be pulled (COMP-291), draws the
  indicator over it (COMP-293) and offers screen readers the same refresh as an action (COMP-295).
  `refreshing` is the caller's: whether a refresh it started is still running. With
  `refresh = null` the list cannot be pulled, nothing is drawn and no action is offered, as before.
  A blank `actionLabel` fails with an `IllegalArgumentException`. It is drawn with Compose
  Foundation, never Material's `PullToRefreshBox` or `pullToRefresh`.
- **COMP-291** When the list is at its top and the finger keeps dragging down, the list does not
  move: the drag pulls instead, by half the finger's travel, up to `size.pull-refresh.threshold`,
  and the finger's travel past that pulls no further. A drag that starts lower down scrolls the
  list to its top first and then pulls, in one gesture. Dragging back up shortens the pull before
  it scrolls the list again. Only a finger pulls: a fling that carries the list to its top stops
  there, and while `refreshing` is true nothing pulls and the list scrolls as it does without
  `refresh`.
- **COMP-292** When the finger lifts with the pull at `size.pull-refresh.threshold`, `onRefresh` is
  called once; with a shorter pull, nothing is. Either way the pull ends at once, with no animation,
  and the list does not fling. The layout calls `onRefresh` for nothing else but COMP-295's action:
  not when it is first shown, not when `refreshing` changes, and not for a pull while `refreshing`
  is true.
- **COMP-293** While the list is pulled, and while `refreshing` is true, the layout draws an
  indicator over the top of the list, centred across it: a disc `size.pull-refresh.indicator`
  across, filled `chip` with a `border.pull-refresh.width` `dim` outline inside its edge, around a
  ring inset `spacing.xs`. While the list is pulled, the ring is a track in `bg` with an `accent`
  arc from 12 o'clock clockwise, as long a share of the circle as the pull is of the threshold, so
  the whole ring is drawn exactly when lifting the finger will refresh; and the disc's bottom edge
  is the pull's distance below the list's top, so it comes down with the finger from under the
  header, the banner and the tabs. While `refreshing` is true, the ring is a `LoadingSpinner`
  (COMP-194) on the disc, its track `bg` as on any `chip` surface (COMP-192), and the disc rests
  where a full pull leaves it, its bottom edge `size.pull-refresh.threshold` below the list's top.
  Otherwise nothing is drawn. The indicator is clipped to the list's area, so it never draws over
  the header, the banner or the tabs; it is not an item of the list, so it neither scrolls with the
  list nor pushes it down; and it applies no inset of its own (COMP-120).
- **COMP-294** The spinner turns while `refreshing` is true and only then: a pull that reports
  leaves nothing drawn after the finger lifts until the caller passes `refreshing = true`, so a
  caller that does not refresh (offline, or a refresh already running elsewhere) shows nothing,
  and when `refreshing` turns false the spinner is gone at once.
- **COMP-295** The header's title (COMP-100) carries a custom accessibility action labelled
  `actionLabel` that calls `onRefresh`, while `refreshing` is false; while it is true the title
  carries none, as the gesture does nothing then. While `refreshing` is true the spinner is one
  node with indeterminate progress (COMP-195); the indicator of a pull is no node, since it shows
  only what the finger is doing.
- **COMP-296** In every palette and accent, `accent`, the arc, reaches 3:1 (WCAG 1.4.11) against
  `bg`, its track, and against `chip`, the disc; and `dim`, the disc's outline, reaches 3:1 against
  `bg` and `chip`, what the disc is drawn over: a list on `bg` and its cards. The disc's fill is
  held to no ratio against what it covers; its outline parts it.
- **COMP-297** A pull-to-refresh sheet per mode, in the default accent — on `bg`, Road Trip's games
  lobby in two phones 360dp wide, each a `ListLayout` titled Games with its Refresh and Settings
  actions, its Active and Finished `tabs` and its New game FAB: one refreshing, and one pulled most
  of the way by a finger that is still down; beside them the indicator at a quarter, half and a
  full pull and refreshing, on `bg` and over a `Card` — rendered inside
  `ColdfrontTheme(darkTheme = …)`, is a committed screenshot, verified on every pull request.
- **COMP-298** A pull-to-refresh palettes sheet — one row per palette but `System`, in palette
  order, each drawn inside its own `ColdfrontTheme(palette = …)` in the default accent on its own
  `bg`: the palette's name and the indicator at a full pull and refreshing, on `bg` and over a
  `Card` — and a pull-to-refresh accents sheet per mode, one row per accent, each inside its own
  `ColdfrontTheme(accent, darkTheme)`: the accent's name and the same four — are committed
  screenshots, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| default accent | ![pull to refresh, dark](../screenshots/components/pull-refresh/dark.png) | ![pull to refresh, light](../screenshots/components/pull-refresh/light.png) |
| the accents | ![pull to refresh in every accent, dark](../screenshots/components/pull-refresh/accents-dark.png) | ![pull to refresh in every accent, light](../screenshots/components/pull-refresh/accents-light.png) |

![pull to refresh in every palette](../screenshots/components/pull-refresh/palettes.png)

> **Invariant — a list reports a pull, it never refreshes itself.** The layout calls `onRefresh`
> when a pull past the threshold is released (or the screen reader's action is taken) and does
> nothing else: it holds no refreshing state of its own, starts no work and stops no spinner. The
> spinner shows the caller's `refreshing`, so the screen's state is the one place that says
> whether a refresh is running, and a pull while one runs reports nothing.

> **Invariant — the indicator is over the list and under everything above it.** It is drawn in the
> layout, inside the list's area and clipped to it: under the header, the banner and the tabs,
> which stay where they are, and over the list, which does not move for it. It is not an overlay in
> a window of its own (the invariant on overlays) and not an item of the list, and it pads for no
> system bar: the layout already has (COMP-120).

> **Invariant — refreshing never needs the gesture.** Every pull to refresh is also an action a
> screen reader can take from the title (COMP-295), so `actionLabel` is required, as a description
> is for every control whose drawing is not a label. A visible button for the same refresh, which
> someone using a keyboard, a switch or a mouse needs (WCAG 2.5.1), is the screen's: the header's
> actions (COMP-105) are where Road Trip already has it.

The call site: `GamesScreen` wraps its `LazyColumn` in Material 3's
`PullToRefreshBox(isRefreshing = refreshing, onRefresh = { refresh() })`, under its title row, its
offline banner and its `PrimaryTabRow`. `refreshing` is its own `remember` state, set by one
`refresh()` that the Refresh `IconButton` beside the title (disabled while refreshing) calls too:
it ignores a second call while one runs, and reloading offline returns at once, so the indicator
does not spin (ANDGAME-010). That is this section's shape: the screen holds `refreshing`, the
layout reports the pull, and a refresh that ends at once draws no spinner. No other reference app
pulls to refresh: Road Trip's other screens refresh from the server's events, its bingo card
updates live, its profile picker has a Retry button, and chores-web-android, Simple Stretch,
Simple Water and Interval Trainer have none.

So `GridLayout`, `FormLayout` and `FullBleedLayout` take no `refresh`: no grid, form or full-bleed
screen refreshes by pulling, and `GridLayout` takes only what a grid screen uses (§26). A grid
screen that needs it is a change to §26 first.

Material 3 1.3.1, which the BOM the library is built at (2024.12.01) resolves, has
`PullToRefreshBox`, so the floor is not why it is not used. It is an experimental API
(`@ExperimentalMaterial3Api`) whose shape may change between versions, and an app resolves Material
at its own BOM, so a library call into it could break in an app on a newer one; and its indicator
is Material's, a `surfaceContainerHigh` container with a shadow around a `primary` arc, colours no
role carries, which the library would have to replace in any case. The gesture is a nested-scroll
connection in Compose Foundation, the scrolling the list already does: a drag the list cannot take
at its top is the pull. Half the finger's travel is Material's drag multiplier, and the 80dp
threshold its positional threshold, so the pull feels as it does in Road Trip today.

The indicator is the library's progress, `accent` on the resting fill (the invariant on progress):
while pulled, a determinate ring like `ProgressRing`'s that fills as the pull nears the threshold,
and while refreshing, the `LoadingSpinner` itself. The disc it sits on is flat, `chip` with a `dim`
outline like the menu panel (COMP-200), rather than Material's shadow (the invariant on surfaces),
so it stands off both a `bg` list and a `chip` card, and its spinner's track is `bg`, as a
spinner's is on any `chip` surface. Every pairing it draws is one the library already holds to 3:1
(COMP-196, COMP-211), so it adds none.

The screen-reader action is on the title because the list cannot carry one usefully: a screen
reader moves between the items of a list and never stops on the list itself, so an action there is
one nobody reaches, while the title is a heading every `ListLayout` screen has, which TalkBack
reaches first and whose actions it lists. A custom action takes no room and no decision from the
screen, and it is there whenever the gesture is.

What the call site and Material use that the layout deliberately does not take:

- **A state object, a threshold or an indicator parameter** (`PullToRefreshState`,
  `positionalThreshold`, a custom `indicator`): the pull is the layout's, its look the library's.
- **`enabled`**: `refresh = null` is a list that cannot be pulled; a screen that cannot refresh for
  now (offline) still takes the pull and reports it, and decides what to do, as Road Trip does.
- **Animation**: the indicator does not spring back, fade or scale; the pull ends and the disc goes
  at once, as the library animates nothing appearing or moving (§25).
- **Moving the list with the pull**: the list stays put under the indicator, as in Material 3.
- **An announcement while refreshing, or when a refresh ends**: what has changed is the list's to
  say, and the spinner is announced as busy where a screen reader reaches it.

---

## Traceability

| ID | Test |
| --- | --- |
| COMP-001 | `test/controls.test.js` › *COMP-001* |
| COMP-002 | `test/controls.test.js` › *COMP-002*; `test/shared.test.js` › *TOK-041* |
| COMP-003 | `test/controls.test.js` › *COMP-003*; `test/shared.test.js` › *TOK-051* |
| COMP-004 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsTest.kt::primaryButtonDrawsOnAccentTextOnAnAccentFill`, `::aShortButtonIsDrawnAtTheMinimumSize`, `::paddingComesFromTheThemesSpacing` |
| COMP-005 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsTest.kt::secondaryButtonDrawsDimTextOnChipWithADashedLineOutline` |
| COMP-006 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsTest.kt::destructiveButtonDrawsTheMoreContrastingInkOnADestructiveFill`, `::destructiveButtonInkFollowsContrastNotAFixedRole` |
| COMP-007 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsTest.kt::textButtonDrawsFgBodyStrongTextWithNoFillOfItsOwn`, `::textButtonOnAChipPanelShowsThePanelBehindIt`, `::aShortTextButtonIsLaidOutAtTheMinimumWidth`, `::aDisabledTextButtonStillHasNoFill`; `UndoBarTest.kt::theMessageIsBodyFgAndTheActionBodyStrongFgAtTheEnd` (the undo bar's action) |
| COMP-008 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsContrastTest.kt::textButtonTextReachesFourAndAHalfOnBgAndOnChip` |
| COMP-010 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::statusIconButtonIsAChipCircleOfItsSizeWithAnFgIcon` |
| COMP-011 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::transportIconButtonIsAChipCircleOfItsSizeWithAnFgIcon` |
| COMP-012 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::fabIconButtonIsAnAccentSquareOfItsSizeWithAnOnAccentIcon` |
| COMP-013 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::contentDescriptionLabelsTheClickableNode`, `::aBlankContentDescriptionFailsForStatus`, `::aBlankContentDescriptionFailsForTransport`, `::aBlankContentDescriptionFailsForFab` |
| COMP-020 | `ButtonsTest.kt::aClickCallsOnClickOnce`, `::aDisabledButtonIgnoresClicks`; `IconButtonsTest.kt::aClickCallsOnClickOnce`, `::aDisabledIconButtonIgnoresClicks` |
| COMP-021 | `ButtonsTest.kt::eachButtonIsOneButtonNodeWithItsEnabledState`; `IconButtonsTest.kt::eachIconButtonIsOneButtonNodeWithItsEnabledState` |
| COMP-022 | `ButtonsTest.kt::everyButtonHasTheMinimumTouchTarget`; `IconButtonsTest.kt::everyIconButtonHasTheMinimumTouchTarget`, `::aClickOutsideTheDrawnCircleStillCounts`; `ToggleTest.kt::theToggleHasTheMinimumTouchTargetAndATapBesideTheTrackCounts`; `SteppersTest.kt::eachButtonHasTheMinimumTouchTargetAndATapOutsideTheCircleCounts`; `ChoiceChipsTest.kt::everyChipHasTheMinimumTouchTarget`; `NumberFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndTheValueAreaWide`; `TextFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndAsWideAsAllowed`; `CheckboxTest.kt::theCheckboxHasTheMinimumTouchTargetAndATapBesideTheBoxCounts`, `::aCheckboxRowIsTheBoxThenABodyFgLabelAsWideAsAllowed`; `RadioGroupTest.kt::everyOptionHasTheMinimumTouchTarget`; `SliderTest.kt::theSliderHasTheMinimumTouchTarget` |
| COMP-023 | `ButtonsTest.kt::aDisabledButtonDrawsFillAndInkAtTheDisabledOpacity`, `::aDisabledTextButtonStillHasNoFill`; `IconButtonsTest.kt::aDisabledIconButtonDrawsFillAndIconAtTheDisabledOpacity`; `ToggleTest.kt::aDisabledToggleIgnoresTapsAndDrawsAtTheDisabledOpacity`; `SteppersTest.kt::aDisabledButtonIgnoresTapsAndDrawsAtTheDisabledOpacity`; `ChoiceChipsTest.kt::aDisabledGroupIgnoresTapsAndDrawsAtTheDisabledOpacity`; `NumberFieldTest.kt::aDisabledFieldIsDimmedAndCannotBeFocusedOrEdited`; `TextFieldTest.kt::aDisabledFieldIsDimmedAndCannotBeFocusedOrEdited`; `DurationScrollPickerTest.kt::aDisabledPickerDoesNotScrollAndIsDimmed`; `CheckboxTest.kt::aDisabledCheckboxIgnoresTapsAndDrawsAtTheDisabledOpacity`, `::aDisabledCheckboxRowIgnoresTapsAndDimsBoxAndLabel`; `RadioGroupTest.kt::aDisabledGroupIgnoresTapsAndDrawsAtTheDisabledOpacity` |
| COMP-024 | Every colour test above draws inside `ColdfrontTheme(colors = …)` (internal, COLOR-052) with a set of colours no accent uses; `ButtonsTest.kt::paddingComesFromTheThemesSpacing` |
| COMP-040 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/buttons/<mode>.png`) |
| COMP-041 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/InputsScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/inputs/<mode>.png`) |
| COMP-042 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/StructureScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/structure/<mode>.png`) |
| COMP-050 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ToggleTest.kt::aCheckedToggleIsAnAccentTrackWithAnOnAccentKnobAtTheEnd`, `::anUncheckedToggleIsAChipTrackWithAnFgKnobAtTheStart` |
| COMP-051 | `ToggleTest.kt::aTapReportsTheOppositeOfCheckedOnce`, `::aTapTheCallerIgnoresChangesNothing`, `::aCallerThatKeepsTheValueFlipsItAndShowingItReportsNothing` |
| COMP-052 | `ToggleTest.kt::theToggleIsOneSwitchNodeWithItsStateLabelAndEnabledState`, `::aBlankContentDescriptionFails` |
| COMP-060 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SteppersTest.kt::eachButtonIsAChipCircleOfTheStepperSizeWithAnFgGlyph`, `::theLabelIsNumericStatPaddedBetweenTheButtons` |
| COMP-061 | `SteppersTest.kt::eachButtonReportsItsOwnTapOnce`, `::aDisabledButtonIgnoresTapsAndDrawsAtTheDisabledOpacity` |
| COMP-062 | `SteppersTest.kt::eachButtonIsOneButtonNodeLabelledByItsDescription`, `::theLabelIsAPoliteLiveRegion`, `::aBlankDecrementDescriptionFails`, `::aBlankIncrementDescriptionFails` |
| COMP-063 | `SteppersTest.kt::countStepperShowsTheCountAndStepsByOne`, `::countStepperStepsByStepClampedToTheRange` |
| COMP-064 | `SteppersTest.kt::countStepperDisablesEachButtonAtItsEndAndShowingItReportsNothing`, `::aCountAboveTheRangeStepsDownToItsEnd`, `::aCountBelowTheRangeStepsUpToItsEnd`, `::aDisabledCountStepperDisablesBothButtons`, `::aCountAtAnEndKeepsItsInk`, `::anEmptyRangeFails`, `::aStepBelowOneFails` |
| COMP-070 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ChoiceChipsTest.kt::chipsAreLaidOutInEqualColumnsSpacedBySmall`, `::aSelectedChipIsAccentWithAnOnAccentBodyStrongLabel`, `::everyChipHasTheMinimumTouchTarget` |
| COMP-071 | `ChoiceChipsTest.kt::aSelectedChipIsAccentWithAnOnAccentBodyStrongLabel`, `::anUnselectedChipIsChipWithAnFgBodyLabel` |
| COMP-072 | `ChoiceChipsTest.kt::aTapReportsTheIndexOnceAndChangesNothingItself`, `::aCallerThatKeepsTheSelectionMovesItAndShowingItReportsNothing`, `::aDisabledGroupIgnoresTapsAndDrawsAtTheDisabledOpacity` |
| COMP-073 | `ChoiceChipsTest.kt::singleChoiceChipsAreRadioButtonsInASelectableGroup`, `::multiChoiceChipsAreCheckboxes`, `::aMultiChoiceTapReportsTheIndex` |
| COMP-074 | `ChoiceChipsTest.kt::descriptionsReplaceTheLabels`, `::noOptionsFails`, `::noColumnsFails`, `::descriptionsOfAnotherLengthFail` |
| COMP-080 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NumberFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndTheValueAreaWide`, `::theValueIsNumericStatAndTheSuffixIsMeta`, `::aDisabledFieldIsDimmedAndCannotBeFocusedOrEdited`; the `accent` cursor is drawn only while the field is focused and blinking, so it is checked by eye, not by a test |
| COMP-081 | `NumberFieldTest.kt::onlyDigitsAreKept`, `::atMostFiveDigitsAreKept`, `::aChangeThatFiltersToTheSameValueReportsNothingAndNeitherDoesShowingIt` |
| COMP-082 | `NumberFieldTest.kt::theFieldAsksForTheNumberKeyboardAndDone`, `::theActionKeyCallsOnImeAction`, `::nextMovesFocusToTheNextField`, `::nextWithoutACallbackStillMovesFocus` |
| COMP-083 | `NumberFieldTest.kt::theFieldIsOneEditableNodeLabelledByItsDescription`, `::aBlankContentDescriptionFails`, `::aTapAnywhereOnTheFieldFocusesIt` |
| COMP-090 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/DurationScrollPickerTest.kt::thePickerIsSizedAsOneField`, `::theDigitsAndTheColonAreNumericInline` |
| COMP-091 | `DurationScrollPickerTest.kt::theGivenValueIsTheCentredFullSizeRow`; the fade is in the COMP-041 screenshots |
| COMP-092 | `DurationScrollPickerTest.kt::showingThePickerAndDismissingItUntouchedReportsNothing`, `::scrollingOneDrumAndThenTheOtherKeepsTheFirstDrumsUnit` |
| COMP-093 | `DurationScrollPickerTest.kt::aDrumStopsAtTheEndOfItsRange`, `::aValueOutsideTheRangeShowsAtTheNearerEnd` |
| COMP-094 | `DurationScrollPickerTest.kt::aValueTheCallerChangesMovesTheDrum`, `::setProgressThatTheCallerKeepsMovesTheDrum`, `::aScrollTheCallerIgnoresReturnsTheDrum` |
| COMP-095 | `DurationScrollPickerTest.kt::eachDrumIsOneAdjustableNode`, `::setProgressReportsTheValueAskedForClampedToTheRange`, `::aDisabledPickerDoesNotScrollAndIsDimmed`, `::aBlankMinutesDescriptionFails`, `::aBlankSecondsDescriptionFails` |
| COMP-100 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ScreenHeaderTest.kt::theTitleIsTitleFgAtThePaddingWithoutABackButton`, `::theHeaderIsSeventyTwoHighWithOrWithoutAButton`, `::theHeaderWithBothButtonsIsSeventyTwoHigh`, `::theActionSitsAtTheEndEdge`, `::aLongTitleIsOneLineCutShortWithAnEllipsis` |
| COMP-101 | `ScreenHeaderTest.kt::theBackButtonComesBeforeTheTitleAndReportsATap`, `::theBackArrowPointsToTheStart`, `::theBackArrowMirrorsRightToLeft`, `::aBlankBackDescriptionFails` |
| COMP-102 | `ScreenHeaderTest.kt::anIconActionIsAStatusIconButtonThatReportsATap`, `::aTextActionIsFgBodyStrongOnAChipFill`, `::aDisabledActionIgnoresTapsAndDrawsAtTheDisabledOpacity`, `::aDisabledIconActionIgnoresTaps`, `::anEnabledTextActionReportsEnabled`, `::aBlankIconActionDescriptionFails` |
| COMP-103 | `ScreenHeaderTest.kt::theTitleIsAHeading`, `::theOverlineIsReadBeforeTheTitleAndIsNotAHeading` |
| COMP-104 | `ScreenHeaderTest.kt::theOverlineIsMetaDimDirectlyAboveTheTitle`, `::theOverlineAndTheTitleAreCentredInTheSeventyTwoHighHeader`, `::aLongOverlineIsOneLineCutShortWithAnEllipsis`, `::theOverlineIsReadBeforeTheTitleAndIsNotAHeading`, `::aBlankOverlineFails` |
| COMP-105 | `ScreenHeaderTest.kt::actionsAreDrawnInOrderTowardTheEndEdge`, `::actionsMirrorRightToLeft`, `::eachActionReportsItsOwnTap`, `::oneActionDrawsAsAListOfOne`, `::aFourthActionFails`, `::anActionTogetherWithActionsFails` |
| COMP-106 | `ScreenHeaderTest.kt::anIconActionsBadgeIsDrawnAndSaidAfterItsDescription` |
| COMP-107 | `ScreenHeaderTest.kt::aMenuActionOpensNothingItselfAndTheCallersExpandedOpensIt`, `::aMenuOpensBelowItsActionWithTheirEndEdgesAligned` |
| COMP-108 | `ContrastTest.kt::bodyTextReachesFourAndAHalf`, `::secondaryTextReachesThree`; `ButtonsContrastTest.kt::textButtonTextReachesFourAndAHalfOnBgAndOnChip`; `NavigationContrastTest.kt::aBadgeReachesThreeOnItsRingAndOnBg`, `::aCountsTextReachesFourAndAHalf` (each over every palette and accent) |
| COMP-109 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/HeadersScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/headers/<mode>.png`) |
| COMP-110 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/StockListItemTest.kt::theHeadlineIsBodyFgAndTheSupportingTextMetaDim`, `::aOneLineRowIsFiftySixHighAndATwoLineRowSeventyTwo`, `::theTrailingContentSitsAtTheEndEdgeCentredVertically`, `::theRowHasNoFillOfItsOwn` |
| COMP-111 | `StockListItemTest.kt::theHeadlineAndSupportingTextAreOneNodeAndTheTrailingToggleKeepsItsOwn` |
| COMP-120 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ScreenLayoutInsetsTest.kt::theDispatchedInsetsReachTheComposition` (the fixture), `::theListLayoutKeepsItsContentInsideTheInsets`, `::theFullBleedLayoutKeepsItsContentInsideTheInsets`, `::theFormLayoutKeepsItsContentInsideTheInsets`; `ScreenLayoutsTest.kt::everyLayoutFillsItsSpaceWithBg` (each insets test also checks `bg` behind all four bars, and that a nested system-bar padding adds nothing) |
| COMP-121 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ScreenLayoutsTest.kt::theListLayoutPutsItsHeaderAboveAScrollingList`, `::theListLayoutPassesBackAndActionToItsHeader`, `::theListLayoutPassesOverlineAndActionsToItsHeader`, `::theBottomSlotSitsInTheBottomEndCorner` |
| COMP-122 | `ScreenLayoutsTest.kt::theFullBleedContentPlacesItselfInTheWholeArea` |
| COMP-123 | `ScreenLayoutsTest.kt::theFormLayoutCentresItsContentAboveTheOnePrimaryAction`, `::theFormLayoutHasNoHeaderWithoutATitle`, `::thePrimaryActionReportsATapAndCanBeDisabled`, `::theFormLayoutPassesBackAndActionToItsHeader`, `::theFormLayoutPassesOverlineAndActionsToItsHeader`, `::aHeaderBackWithoutATitleFails`, `::aHeaderActionWithoutATitleFails`, `::aHeaderOverlineWithoutATitleFails`, `::headerActionsWithoutATitleFail` |
| COMP-124 | `ScreenLayoutsTest.kt::theListLayoutDrawsItsBannerUnderTheHeaderAboveTheList`, `::theListScrollsUnderTheBannerWithoutMovingIt`, `::theFormLayoutDrawsItsBannerUnderTheHeader`, `::theFormLayoutDrawsItsBannerAtTheTopWithoutAHeader`, `::aLayoutsBannerIsAnnouncedAndTakesItsAction`; the COMP-255 screenshots |
| COMP-043 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/FeedbackScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/feedback/<mode>.png`) |
| COMP-044 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ProgressRingScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/progress-ring/<mode>.png`, and `176-<mode>.png`) |
| COMP-130 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/AlertDialogTest.kt::thePanelIsAChipFillWithDialogCornersAndPadding`, `::theTitleIsTitleFgAndTheBodyIsBelowIt`, `::thePanelIsAtLeastTheMinimumWidth`, `::thePanelIsAtMostTheMaximumWidth`, `::theDialogIsShownInAWindowOfItsOwn` |
| COMP-131 | `AlertDialogTest.kt::aSentenceBodyIsBodyDim`, `::contentReplacesTheSentence`, `::tallContentLeavesTheActionsInThePanel`, `::neitherTextNorContentFails`, `::bothTextAndContentFail` |
| COMP-132 | `AlertDialogTest.kt::cancelIsBeforeTheAffirmativeAtTheEndEdge`, `::theOrderMirrorsRightToLeft`, `::theAffirmativeIsAPrimaryButton`, `::aDestructiveAffirmativeIsADestructiveButton`, `::cancelIsDimBodyStrongOnThePanel`, `::withoutCancelTextTheAffirmativeIsAlone`, `::aDisabledAffirmativeIgnoresTapsAndIsDimmed` |
| COMP-133 | `AlertDialogTest.kt::theAffirmativeCallsOnConfirmOnce`, `::cancelCallsOnCancelOnce`, `::cancelWithoutOnCancelCallsOnDismissRequest`, `::backCallsOnDismissRequest`, `::aTapOutsideCallsOnDismissRequest`, `::nothingClosesTheDialogButTheCaller` |
| COMP-134 | `AlertDialogTest.kt::theDialogIsShownInAWindowOfItsOwn`, `::theTitleIsAHeadingAndEachActionAButton`, `::aBlankTitleFails`, `::aBlankConfirmTextFails`, `::aBlankCancelTextFails` |
| COMP-135 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/FeedbackContrastTest.kt::dialogTextReachesFourAndAHalf`, `::theDestructiveAffirmativeReachesFourAndAHalf` |
| COMP-136 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/AlertDialogTest.kt::aNumberFieldInThePanelRestsOnBg`, `::anUnselectedChipInThePanelRestsOnBgAndASelectedOneOnAccent`, `::aStepperButtonInThePanelRestsOnBg`, `::anUncheckedToggleInThePanelRestsOnBgAndACheckedOneOnAccent`, `::aDisabledInputInThePanelIsBgAtTheDisabledOpacityOverChip`, `::aTextFieldInThePanelRestsOnBg`, `::anUncheckedCheckboxInThePanelRestsOnBgAndACheckedOneOnAccent`, `::anUnselectedRadioButtonInThePanelRestsOnBgAndTheSelectedOneOnAccent`; `::cancelIsDimBodyStrongOnThePanel` (cancel stays `chip`); outside a dialog, `NumberFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndTheValueAreaWide`, `TextFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndAsWideAsAllowed`, `ChoiceChipsTest.kt::anUnselectedChipIsChipWithAnFgBodyLabel`, `SteppersTest.kt::eachButtonIsAChipCircleOfTheStepperSizeWithAnFgGlyph`, `ToggleTest.kt::anUncheckedToggleIsAChipTrackWithAnFgKnobAtTheStart`, `CheckboxTest.kt::anUncheckedCheckboxIsAChipBoxWithADimOutlineAndNoCheck`, `RadioGroupTest.kt::anUnselectedOptionIsAChipCircleWithADimOutline`; the COMP-043 and COMP-045 screenshots |
| COMP-137 | `FeedbackContrastTest.kt::anInputInTheDialogKeepsItsInkContrastOnBg` |
| COMP-140 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/UndoBarTest.kt::theBarIsAChipFillWithItsCornersAndPadding`, `::theMessageIsBodyFgAndTheActionBodyStrongFgAtTheEnd`, `::theBarIsAtLeastTheTouchTargetHigh`, `::theBarFillsTheListLayoutsBottomSlot`; `FeedbackContrastTest.kt::undoBarTextReachesFourAndAHalf` |
| COMP-141 | `UndoBarTest.kt::aTapOnTheActionCallsOnActionOnce`, `::theBarStaysUntilTheCallerRemovesIt` |
| COMP-142 | `UndoBarTest.kt::theMessageIsAPoliteLiveRegionAndTheActionAButton`, `::aBlankMessageFails`, `::aBlankActionLabelFails` |
| COMP-150 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ProgressRingTest.kt::theRingIsTheDiameterSquare`, `::theArcRunsClockwiseFromTwelve`, `::anEmptyFractionDrawsTheTrackOnly`, `::aFractionAboveOneIsTheWholeCircle`, `::aFractionBelowZeroIsTheTrackOnly`, `::theRingIsItsStrokeWideAndTheCentreIsClear`, `::theContentIsCentred` |
| COMP-151 | `ProgressRingTest.kt::theOuterRingMakesTheComponentLargerAndKeepsTheRing`, `::theOuterArcIsIdealOnALineTrack`, `::anEmptyOuterFractionDrawsItsTrackOnly`, `::aTickIsADimMarkOutsideTheOuterRing` |
| COMP-152 | `ProgressRingTest.kt::ticksWithoutAnOuterFractionFail`, `::aNaNFractionFails`, `::aNaNOuterFractionFails` |
| COMP-153 | `ProgressRingTest.kt::theRingReportsItsClampedFractionAsProgress`, `::aFractionInsideTheRangeIsReportedAsItIs`, `::theContentKeepsItsOwnNodes` |
| COMP-154 | `ProgressRingTest.kt::aRecoveryArcIsRecoveryOnTheChipTrack`, `::aNeutralArcIsNeutralOnTheChipTrack`, `::anAccentArcIsTheDefault`, `::theArcRoleLeavesTheOuterRingIdealOnLine`, `::eachArcRoleNamesItsColourRole`; the COMP-044 screenshots |
| COMP-155 | `FeedbackContrastTest.kt::aRingArcReachesThreeOnItsTrackOutsideTheKnownGaps`, `::theKnownRingGapsAreStillBelowThree` |
| COMP-156 | `ProgressRingTest.kt::aSmallerSizeDrawsTheRingInsideIt`, `::aParentsSmallerBoundsDrawTheRingInsideThem`, `::aSmallerSizeKeepsTheOuterRingAndTicksInsideIt`, `::aLargerSizeGrowsTheRingAndKeepsItsStroke`, `::aWideSizeFitsTheRingToItsHeight`; the COMP-044 176dp screenshots |
| COMP-160 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TextFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndAsWideAsAllowed`, `::theValueIsBodyFgFromTheStartEdge`, `::aDisabledFieldIsDimmedAndCannotBeFocusedOrEdited`; the `accent` cursor is checked by eye, as COMP-080's is |
| COMP-161 | `TextFieldTest.kt::thePlaceholderShowsOnlyWhileTheValueIsEmpty`, `::aDisabledPlaceholderIsDimmed`; its contrast, `dim` on `chip` and on `bg`: `FeedbackContrastTest.kt::dialogTextReachesFourAndAHalf`, `::anInputInTheDialogKeepsItsInkContrastOnBg` |
| COMP-162 | `TextFieldTest.kt::typedTextIsReportedAsItIs`, `::aChangeTheCallerIgnoresChangesNothingAndShowingItReportsNothing`, `::selectingOrReplacingWithTheSameTextReportsNothing` |
| COMP-163 | `TextFieldTest.kt::aSingleLineFieldStaysOneLine`, `::aMultiLineFieldWrapsAndGrowsFromMinLines`, `::minLinesBelowOneFails`, `::minLinesAboveOneOnASingleLineFails` |
| COMP-164 | `TextFieldTest.kt::theFieldAsksForTheTextKeyboardAndDone`, `::theFieldAsksForTheCallersKeyboard`, `::aMultiLineFieldWrapsAndGrowsFromMinLines` (a line break), `::theActionKeyCallsOnImeAction`, `::nextMovesFocusToTheNextField`, `::aPasswordKeyboardFails`, `::aNumberPasswordKeyboardFails` |
| COMP-165 | `TextFieldTest.kt::theFieldIsOneEditableNodeLabelledByItsDescription`, `::aBlankContentDescriptionFails`, `::aTapAnywhereOnTheFieldFocusesIt` |
| COMP-045 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SelectionScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/selection/<mode>.png`) |
| COMP-170 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/CheckboxTest.kt::aCheckedCheckboxIsAnAccentBoxWithAnOnAccentCheck`, `::anUncheckedCheckboxIsAChipBoxWithADimOutlineAndNoCheck` |
| COMP-171 | `CheckboxTest.kt::aTapReportsTheOppositeOfCheckedOnce`, `::aTapTheCallerIgnoresChangesNothing`, `::aCallerThatKeepsTheValueFlipsItAndShowingItReportsNothing` |
| COMP-172 | `CheckboxTest.kt::theCheckboxIsOneCheckboxNodeWithItsStateLabelAndEnabledState`, `::aBlankContentDescriptionFails` |
| COMP-173 | `CheckboxTest.kt::aCheckboxRowIsTheBoxThenABodyFgLabelAsWideAsAllowed`, `::aTapOnACheckboxRowsLabelReportsTheOppositeOfChecked`, `::aCheckboxRowTheCallerIgnoresChangesNothing`, `::aDisabledCheckboxRowIgnoresTapsAndDimsBoxAndLabel` |
| COMP-174 | `CheckboxTest.kt::aCheckboxRowIsOneCheckboxNodeWithItsLabelAsText`, `::aBlankLabelFails` |
| COMP-175 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/RadioGroupTest.kt::theSelectedOptionIsAnAccentCircleWithAnOnAccentDot`, `::anUnselectedOptionIsAChipCircleWithADimOutline`, `::optionsAreLaidOutInEqualColumnsWithNoGap`, `::noSelectedIndexSelectsNone` |
| COMP-176 | `RadioGroupTest.kt::aTapOnAnOptionsLabelReportsItsIndexOnce`, `::aTapOnTheSelectedOptionIsReported`, `::aCallerThatKeepsTheSelectionMovesItAndShowingItReportsNothing`, `::aDisabledGroupIgnoresTapsAndDrawsAtTheDisabledOpacity` |
| COMP-177 | `RadioGroupTest.kt::theOptionsAreRadioButtonsInASelectableGroup`, `::noOptionsFails`, `::aBlankOptionFails`, `::noColumnsFails`, `::aSelectedIndexOutsideTheOptionsFails` |
| COMP-178 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SelectionContrastTest.kt::theOutlineReachesThreeOnBgAndOnChip`, `::theMarkReachesThreeOnAccent`, `::theLabelReachesFourAndAHalfOnBgAndOnChip` |
| COMP-046 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SurfacesScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/surfaces/<mode>.png`) |
| COMP-180 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/DividerTest.kt::theDividerIsALineRuleOneThickAsWideAsAllowed`, `::theDividerAddsNoSpaceOfItsOwn`, `::theCallersPaddingIsTheSpaceAroundIt` |
| COMP-181 | `DividerTest.kt::theDividerAddsNoAccessibilityNode` |
| COMP-182 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/CardTest.kt::theCardIsAChipFillWithCardCornersAndNoOutline`, `::theContentIsAColumnPaddedMediumFromTheTopStart`, `::theCardWrapsItsContentUnlessTheModifierSizesIt` |
| COMP-183 | `CardTest.kt::aCardWithoutOnClickHasNoClickActionAndKeepsItsContentsNodes` |
| COMP-184 | `CardTest.kt::anUncheckedToggleInACardRestsOnBgAndACheckedOneOnAccent`, `::aFieldAndAStepperButtonInACardRestOnBg`; the COMP-046 screenshots |
| COMP-185 | `CardTest.kt::aTapAnywhereOnAClickableCardCallsOnClickOnce`, `::aClickableCardIsOneButtonNodeReadingItsContent`, `::aClickableCardHasTheMinimumTouchTarget`, `::aControlInAClickableCardKeepsItsOwnNodeAndTap`; the ripple is drawn only while pressed, so it is checked by eye |
| COMP-186 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SurfacesContrastTest.kt::textReachesFourAndAHalfOnACard`, `::chipAndLineDifferFromBg` |
| COMP-187 | `CardTest.kt::aSelectedCardDrawsAnAccentOutlineInsideItsEdge`, `::aCardThatIsNotSelectedHasNoOutline`, `::selectingACardDoesNotMoveItsContent`, `::anInputInASelectedCardStillRestsOnBg`; the COMP-255 screenshots |
| COMP-188 | `CardTest.kt::aSelectableClickableCardCarriesItsSelectedState`, `::aTapOnASelectableCardOnlyReportsIt`, `::aClickableCardWithoutSelectedCarriesNoSelectedState`, `::aSelectedCardWithoutOnClickAddsNoNode` |
| COMP-189 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SurfacesContrastTest.kt::theSelectedOutlineReachesThreeOnChipAndOnBg` |
| COMP-047 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ProgressScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/progress/<mode>.png`) |
| COMP-048 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/MenusScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/menus/<mode>.png`) |
| COMP-049 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/navigation/<mode>.png`) |
| COMP-190 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ProgressBarTest.kt::theBarIsAsWideAsAllowedAndItsHeightHigh`, `::theIndicatorFillsTheFractionFromTheStart`, `::anEmptyFractionDrawsTheTrackOnly`, `::aFractionAboveOneFillsTheBar`, `::aFractionBelowZeroIsTheTrackOnly`, `::theEndsAreRounded`, `::inARightToLeftLayoutTheIndicatorStartsAtTheRight` |
| COMP-191 | `ProgressBarTest.kt::aNaNFractionFails` |
| COMP-192 | `ProgressBarTest.kt::inACardTheTrackIsBg`, `::inADialogTheTrackIsBg`; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/LoadingSpinnerTest.kt::inACardTheTrackIsBg`; the COMP-047 screenshots |
| COMP-193 | `ProgressBarTest.kt::theBarReportsItsClampedFractionAsProgress`, `::aFractionInsideTheRangeIsReportedAsItIs`, `::theBarHasNoClickActionAndNoText` |
| COMP-194 | `LoadingSpinnerTest.kt::theSpinnerIsTheDiameterSquare`, `::whenItFirstDrawsTheArcRunsFromTwelveToThree`, `::theArcTurnsAQuarterEvery250ms`, `::theArcTurnsOnceASecondAndRepeats`, `::theRingIsItsStrokeWideAndTheCentreIsClear`, `::aSmallerSizeDrawsTheRingInsideIt`, `::aWideSizeFitsTheRingToItsHeight` |
| COMP-195 | `LoadingSpinnerTest.kt::theSpinnerReportsIndeterminateProgress`, `::theSpinnerHasNoClickActionAndNoText` |
| COMP-196 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ProgressContrastTest.kt::theIndicatorReachesThreeOnChipAndBgOutsideTheKnownGap`, `::theKnownGapIsStillBelowThree` |
| COMP-200 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/DropdownMenuTest.kt::aCollapsedMenuShowsNothing`, `::anExpandedMenuIsAPopupHoldingItsItems`, `::thePanelIsAChipFillWithMenuCornersAndADimOutline`, `::thePanelIsPaddedSmallAboveTheFirstItemAndBelowTheLast`, `::aNarrowMenuIsTheMinimumWidth`, `::thePanelIsAsWideAsItsWidestItem`, `::aWideMenuIsTheMaximumWidth`; the COMP-048 screenshots |
| COMP-201 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/MenuPositionTest.kt` (every test); `DropdownMenuTest.kt::theMenuOpensBelowItsAnchor` |
| COMP-202 | `DropdownMenuTest.kt::aTallMenuStopsAtTheWindowMarginAndScrolls` |
| COMP-203 | `DropdownMenuTest.kt::aTapOnAnItemCallsItsOnClickAndNothingElse`, `::theBackGestureCallsOnDismissRequestOnce`, `::aTapOutsideCallsOnDismissRequestOnce`, `::nothingClosesTheMenuButTheCaller` |
| COMP-204 | `DropdownMenuTest.kt::theMenuIsAFocusablePopup`, `::anExpandedMenuIsAPopupHoldingItsItems` |
| COMP-205 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/DropdownMenuItemTest.kt::anItemIsAsWideAsTheMenuATouchTargetHighWithItsTextAtThePadding`, `::theTextIsBodyFg`, `::aLeadingIconIsFgInTheSlotBeforeTheText`, `::aCheckedItemDrawsAnFgCheckInTheSlot`, `::anUncheckedItemKeepsTheSlotEmpty`, `::anIconAndACheckTogetherFail`, `::aBlankTextFails` |
| COMP-206 | `DropdownMenuItemTest.kt::aTapCallsOnClickOnce`, `::aTapOnACheckableItemCallsOnClickOnce`, `::aDisabledItemIgnoresTapsAndDrawsAtTheDisabledOpacity` |
| COMP-207 | `DropdownMenuItemTest.kt::anActionItemIsOneButtonNode`, `::aCheckableItemIsACheckboxNodeWithItsState`, `::anUncheckedItemIsOff` |
| COMP-208 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SelectFieldTest.kt::theFieldIsAChipFillAtLeastTheTouchTargetHighAndAsWideAsAllowed`, `::theSelectedLabelIsBodyFgAndTheArrowDimAtTheEnd`, `::aLongLabelWrapsAndTheFieldGrows`, `::inACardTheFieldIsBg`, `::inADialogTheFieldIsBg` |
| COMP-209 | `SelectFieldTest.kt::aTapOpensTheMenuAsWideAsTheFieldWithTheSelectedOptionChecked`, `::choosingAnOptionReportsItsIndexOnceAndClosesTheMenu`, `::choosingTheSelectedOptionReportsItToo`, `::theBackGestureClosesTheMenuWithoutReporting`, `::theFieldDrawsSelectedIndexAndNothingElse`, `::aDisabledFieldIgnoresTapsAndIsDimmed` |
| COMP-210 | `SelectFieldTest.kt::theFieldIsOneDropdownListNodeWithItsDescriptionAndValue`, `::theOptionsAreASelectableGroupOfRadioButtons`, `::aBlankDescriptionFails`, `::noOptionsFail`, `::aBlankOptionFails`, `::aSelectedIndexOutsideTheOptionsFails` |
| COMP-211 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/MenuContrastTest.kt::anItemsInkReachesFourAndAHalfOnThePanel`, `::theFieldsTextReachesFourAndAHalfOnBothRestingFills`, `::theOutlineAndTheArrowReachThreeOnChipAndBg` |
| COMP-220 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationBarLayoutTest.kt::theBarIsAChipRowAtTheBottomAndTheContentFillsTheRest`, `::theItemsShareTheRowEquallyWithSmallGaps`, `::theLayoutFillsItsSpaceWithBg`; the COMP-049 screenshots |
| COMP-221 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationBarLayoutInsetsTest.kt::theDispatchedInsetsReachTheComposition` (the fixture), `::theBarsItemsSitInsideTheInsetsWithChipBehindTheNavigationBar`, `::aScreenLayoutInsideEndsFlushWithTheBar` |
| COMP-222 | `NavigationBarLayoutTest.kt::aHiddenBarDrawsNothingAndTheContentFillsTheSpace`, `::theContentKeepsItsStateWhenTheBarIsHiddenAndShown`; `NavigationBarLayoutInsetsTest.kt::withTheBarHiddenAScreenLayoutInsetsItsOwnBottom` |
| COMP-223 | `NavigationBarLayoutTest.kt::fewerThanThreeItemsFail`, `::moreThanFiveItemsFail`, `::aSelectedIndexOutsideTheItemsFails`, `::aBlankLabelFails`, `::anItemWithoutASelectedIconShowsItsIconWhenSelected` |
| COMP-224 | `NavigationBarLayoutTest.kt::theSelectedItemIsAnAccentIndicatorWithItsSelectedIconInOnAccent`, `::anUnselectedItemHasNoIndicatorAndADimIcon`, `::theLabelIsMetaFgUnderTheIndicator`, `::aLongLabelStaysOnOneLine` |
| COMP-225 | `NavigationBarLayoutTest.kt::aTapReportsTheItemsIndexOnce`, `::aTapOnTheSelectedItemIsReportedToo`, `::theBarDrawsSelectedIndexAndNothingElse`, `::showingTheBarReportsNothing`, `::aNullSelectedIndexSelectsNoItem` |
| COMP-226 | `NavigationBarLayoutTest.kt::theBarIsASelectableGroupOfTabs`, `::eachItemIsOneTabNodeNamedByItsLabel` |
| COMP-227 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/BadgeTest.kt::aDotIsADestructiveCircleAtTheIconsTopEndCorner`, `::aCountIsItsNumberOnADestructivePillFromTheIconsCentre`, `::aCountAboveNinetyNineShowsNinetyNinePlus`, `::aCountsTextIsMetaInTheMoreContrastingOfFgAndBg`, `::aBadgeOnTheSelectedIndicatorKeepsItsChipRing`, `::aCountGrowsTowardTheStartInARightToLeftLayout` |
| COMP-228 | `BadgeTest.kt::anItemSaysItsBadgesDescriptionAndNotItsNumber`, `::aBlankDotDescriptionFails`, `::aBlankCountDescriptionFails`, `::aCountBelowOneFails` |
| COMP-229 | `BadgeTest.kt::aStatusIconButtonDrawsItsBadgeOutsideItsCircle`, `::aStatusIconButtonSaysItsDescriptionThenTheBadges`, `::aDisabledStatusIconButtonDimsItsBadge` |
| COMP-230 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationContrastTest.kt::theLabelReachesFourAndAHalfOnChip`, `::theIconsReachThree`, `::theIndicatorReachesThreeOnChipOutsideTheKnownGap`, `::theKnownGapIsStillBelowThree`, `::aBadgeReachesThreeOnItsRingAndOnBg`, `::aCountsTextReachesFourAndAHalf` |
| COMP-231 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationRailTest.kt::belowTheBreakpointTheLayoutIsABar`, `::atTheBreakpointTheLayoutIsARail`, `::theFormFollowsTheLayoutsOwnWidthNotTheWindows`, `::theContentKeepsItsStateWhenTheFormChanges`, `::aHiddenRailDrawsNothingAndTheContentFillsTheSpace`, `::theRailReportsTapsAndDrawsSelectedIndexAsTheBarDoes`; `test/controls.test.js` › *COMP-001* |
| COMP-232 | `NavigationRailTest.kt::theRailIsAChipColumnAtTheStartAndTheContentFillsTheRest`, `::theItemsStackAtTheTopOfTheRail`, `::inARightToLeftLayoutTheRailIsAtTheRight`, `::theSelectedItemIsDrawnAsInTheBar`, `::anUnselectedItemHasNoIndicatorAndADimIcon`, `::aLongLabelIsCutShortAtTheRailsWidth`, `::aShortRailScrollsToItsLastItem`; the COMP-235 screenshots |
| COMP-233 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationRailInsetsTest.kt::theDispatchedInsetsReachTheComposition` (the fixture), `::theRailsItemsSitInsideTheInsetsWithChipBehindTheBarsAtItsEdge`, `::aScreenLayoutBesideTheRailBeginsFlushWithIt` |
| COMP-234 | `NavigationRailTest.kt::theRailIsASelectableGroupOfTabsEachATouchTarget` |
| COMP-235 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/NavigationRailScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/navigation/rail-<mode>.png`) |
| COMP-240 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/DatePickerTest.kt::theDrumsFollowTheLocalesOrderUnderTheWrittenDate`, `::theDrumsFollowTheBritishOrder`, `::theDrumsAreSizedAndDrawnAsThePickersDrums`, `::theWrittenDateIsBodyInFg`; the COMP-248 screenshots |
| COMP-241 | `DatePickerTest.kt::scrollingTheDayDrumReportsTheDayInTheShownMonth`, `::theDayDrumHoldsTheDaysOfTheMonthOnShow`, `::aDayPastTheEndOfTheNewMonthBecomesItsLastDay`, `::aDateOutsideTheRangeBecomesItsNearerEnd` |
| COMP-242 | `DatePickerTest.kt::aDateOutsideTheRangeShowsAtTheNearerEndAndReportsNothing`, `::aMaxDateBeforeTheMinDateFails` |
| COMP-243 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TimePickerTest.kt::aTwentyFourHourPickerIsTwoDrumsAndAColon`, `::aTwelveHourPickerAddsThePeriodDrum`, `::theDefaultClockFollowsTheDevicesTwentyFourHourSetting`, `::theDefaultClockFollowsTheDevicesTwelveHourSetting`; the COMP-248 screenshots |
| COMP-244 | `TimePickerTest.kt::scrollingTheMinuteDrumKeepsTheHour`, `::theTwelveHourDrumKeepsTheHoursHalfOfTheDay`, `::movingThePeriodMovesTheTimeTwelveHours`, `::twelveIsNoonInPmAndMidnightInAm`, `::aTimeWithSecondsIsShownAndReportedAsItsMinute` |
| COMP-245 | `DatePickerTest.kt::showingThePickerAndDismissingItUntouchedReportsNothing`, `::eachDrumIsOneAdjustableNode`, `::aDateTheCallerChangesMovesTheDrums`, `::aDisabledPickerDoesNotScrollAndIsDimmed`, `::aBlankDayDescriptionFails`, `::aBlankMonthDescriptionFails`, `::aBlankYearDescriptionFails`; `TimePickerTest.kt::showingThePickerAndDismissingItUntouchedReportsNothing`, `::eachDrumIsOneAdjustableNode`, `::aTwentyFourHourDrumReadsItsHour`, `::aTimeTheCallerChangesMovesTheDrums`, `::aDisabledPickerDoesNotScrollAndIsDimmed`, `::aBlankHourDescriptionFails`, `::aBlankMinuteDescriptionFails`, `::aBlankPeriodDescriptionFails` |
| COMP-246 | `DatePickerTest.kt::aMonthScrolledOutOfTheRangeReturnsToTheRange`, `TimePickerTest.kt::aScrollTheCallerIgnoresReturnsTheDrum`, `DurationScrollPickerTest.kt::aScrollTheCallerIgnoresReturnsTheDrum` |
| COMP-247 | `DatePickerTest.kt::thePickerHasNoFillOfItsOwn`; `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PickersContrastTest.kt::fgReachesFourAndAHalfOnBgAndOnChip` |
| COMP-248 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PickersScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/pickers/<mode>.png`) |
| COMP-250 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/BannerTest.kt::theBannerIsARowWithCardCornersAsWideAsAllowed`, `::theIconTextAndActionAreLaidOutInOrder`, `::withoutAnActionTheTextIsPaddedMediumAtTheEnd`, `::theTextIsBodyInFgAndWraps`, `::aOneLineBannerIsATouchTargetTall` |
| COMP-251 | `BannerTest.kt::onAScreenTheBannerRestsOnChip`, `::inACardTheBannerRestsOnBg`, `::inADialogTheBannerRestsOnBg` |
| COMP-252 | `BannerTest.kt::theTonesAreInfoSuccessWarningAndError`, `::eachToneDrawsItsIconInItsRole`, `::theMarkInEachIconShowsTheFillBehindIt`, `::theDefaultToneIsInfo` |
| COMP-253 | `BannerTest.kt::theTextIsOnePoliteLiveRegionAndTheIconAddsNoNode`, `::theActionIsAButtonAndTheOnlyThingThatTakesATap`, `::aBlankTextFails`, `::aBlankActionLabelFails` |
| COMP-254 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/BannerContrastTest.kt::everyToneReachesThreeOnChipAndOnBg`, `::theTextReachesFourAndAHalfOnChipAndOnBg` |
| COMP-255 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/BannersScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/banners/<mode>.png`) |
| COMP-256 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/BannersPaletteScreenshotTest.kt::palettes`, `::accentsDark`, `::accentsLight` (Roborazzi, `docs/screenshots/components/banners/palettes.png` and `accents-<mode>.png`) |
| COMP-260 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TabRowTest.kt::theRowIsATouchTargetHighWithNoFillAndADividerAlongItsBottom`, `::theTabsShareTheRowEquallyWithNoGap`, `::eachLabelIsFgCentredInItsShare`, `::aLongLabelStaysOnOneLine` |
| COMP-261 | `TabRowTest.kt::theSelectedLabelIsBodyStrongAndTheOthersBody`, `::theSelectedTabDrawsAnAccentIndicatorAsWideAsItsLabel`, `::aShortLabelsIndicatorIsTheMinimumWidth`, `::anUnselectedTabDrawsNoIndicator` |
| COMP-262 | `TabRowTest.kt::fewerThanTwoTabsFail`, `::moreThanFourTabsFail`, `::aBlankLabelFails`, `::aSelectedIndexOutsideTheTabsFails` |
| COMP-263 | `TabRowTest.kt::aTapReportsTheTabsIndexOnce`, `::aTapOnTheSelectedTabIsReportedToo`, `::theRowDrawsSelectedIndexAndNothingElse`, `::showingTheRowReportsNothing` |
| COMP-264 | `TabRowTest.kt::theRowIsASelectableGroupOfTabs`, `::eachTabIsOneTabNodeNamedByItsLabel` |
| COMP-265 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TabsContrastTest.kt::theLabelsReachFourAndAHalfOnBgAndOnChip`, `::theIndicatorReachesThreeOnBgAndOnChip` |
| COMP-266 | `ScreenLayoutsTest.kt::theListLayoutDrawsItsTabsUnderTheBannerAboveTheList`, `::withoutABannerTheTabsAreUnderTheHeader`, `::theListScrollsUnderTheTabsWithoutMovingThem`, `::theListLayoutsTabsReportATap`, `::aNewTabShowsTheListFromItsTop`; the COMP-267 screenshots |
| COMP-267 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TabsScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/tabs/<mode>.png`) |
| COMP-268 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/TabsPaletteScreenshotTest.kt::palettes`, `::accentsDark`, `::accentsLight` (Roborazzi, `docs/screenshots/components/tabs/palettes.png` and `accents-<mode>.png`) |
| COMP-270 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/GridLayoutTest.kt::theGridLayoutFillsItsSpaceWithBg`, `::theGridLayoutPutsItsHeaderAboveAScrollingGrid`, `::theGridLayoutPassesBackOverlineAndActionsToItsHeader`, `::theGridLayoutDrawsItsBannerUnderTheHeaderAboveTheGrid`, `::theGridScrollsUnderTheBannerWithoutMovingIt`; `ScreenLayoutInsetsTest.kt::theGridLayoutKeepsItsContentInsideTheInsets` |
| COMP-271 | `GridLayoutTest.kt::aPhoneFitsFourSeventyTwoDpColumns`, `::theCountFollowsTheLayoutsOwnWidth`, `::aGridNarrowerThanOneCellHasOneColumn`, `::besideTheRailTheGridCountsTheWidthLeft` |
| COMP-272 | `GridLayoutTest.kt::aPhoneFitsFourSeventyTwoDpColumns` (padding and gaps), `::theLastRowEndsAPaddingAboveTheBottom` |
| COMP-273 | `GridLayoutTest.kt::aFullRowItemIsAsWideAsTheGrid`, `::theLayoutDrawsNothingAroundACell`, `::aCardCellIsSelectableToAScreenReader` |
| COMP-274 | `GridLayoutTest.kt::aMinCellWidthNarrowerThanATouchTargetFails`, `::aMinCellWidthOfATouchTargetIsAllowed` |
| COMP-275 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/GridScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/grid/<mode>.png`) |
| COMP-280 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SliderTest.kt::theSliderIsATouchTargetHighAsWideAsAllowedWithNoFill`, `::theTrackIsInsetByHalfTheThumbWithRoundedEnds`, `::theTrackIsAccentUpToTheThumbAndChipAfterIt`, `::theThumbIsAnAccentCircleCentredOnTheValuesStop`, `::theFirstAndLastValuesSitAtTheTracksEnds`, `::inARightToLeftLayoutTheStartIsTheRight`, `::inACardTheRestOfTheTrackIsBg`, `::inADialogTheRestOfTheTrackIsBg` |
| COMP-281 | `SliderTest.kt::aRangeOfOneValueFails`, `::anEmptyRangeFails`, `::aValueOutsideTheRangeFails`, `::aBlankContentDescriptionFails` |
| COMP-282 | `SliderTest.kt::aPressReportsTheNearestStop`, `::aPressOnTheThumbReportsNothing`, `::aDragReportsEachStopAsItPasses`, `::aDragTheCallerIgnoresReportsEachStopOnce`, `::aDragPastTheEndReportsTheLastStop`, `::aDragInARightToLeftLayoutRunsFromTheRight`, `::aVerticalDragInAScrollingColumnScrollsAndMovesNothing`, `::liftingTheFingerReportsNothing`, `::aPressDoesNotClickACardAroundTheSlider` |
| COMP-283 | `SliderTest.kt::aPressTheCallerIgnoresLeavesTheThumb`, `::aCallerThatKeepsTheValueMovesTheThumb`, `::showingTheSliderOrANewValueReportsNothing` |
| COMP-284 | `SliderTest.kt::theSliderIsOneNodeWithItsDescriptionValueAndRange`, `::setProgressReportsTheNearestWholeNumberInRange`, `::setProgressToTheValueReportsNothing`, `::theSliderHasTheMinimumTouchTarget` |
| COMP-285 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SliderContrastTest.kt::theThumbAndTrackReachThreeOnBgAndOnChip` |
| COMP-286 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SliderScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/slider/<mode>.png`) |
| COMP-287 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SliderPaletteScreenshotTest.kt::palettes`, `::accentsDark`, `::accentsLight` (Roborazzi, `docs/screenshots/components/slider/palettes.png` and `accents-<mode>.png`) |
| COMP-290 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PullToRefreshTest.kt::withoutRefreshNothingPullsOrIsOffered`, `::aBlankActionLabelFails` |
| COMP-291 | `PullToRefreshTest.kt::draggingBackUpShortensThePull`, `::aListScrolledDownScrollsBeforeItPulls`, `::aDragFromLowerDownScrollsToTheTopAndThenPulls`, `::aFlingToTheTopDoesNotPull`, `::nothingPullsWhileRefreshing`, `::theListDoesNotMoveDuringAPull` |
| COMP-292 | `PullToRefreshTest.kt::aPullToTheThresholdReportsOnceWhenTheFingerLifts`, `::aShorterPullReportsNothing`, `::nothingPullsWhileRefreshing`, `::showingTheLayoutOrChangingRefreshingReportsNothing` |
| COMP-293 | `PullToRefreshTest.kt::aPulledIndicatorComesDownWithTheFingerAndFillsWithThePull`, `::aFullPullDrawsTheWholeRing`, `::theIndicatorNeverDrawsOverTheTabs`, `::whileRefreshingTheSpinnerRestsWhereAFullPullLeavesIt`, `::theListDoesNotMoveDuringAPull`; `ScreenLayoutInsetsTest.kt::theListLayoutsRefreshIndicatorIsInsideTheInsets`; `test/controls.test.js` › *COMP-001* |
| COMP-294 | `PullToRefreshTest.kt::afterAPullNothingIsDrawnUntilTheCallerRefreshes`, `::whenRefreshingEndsTheSpinnerIsGone` |
| COMP-295 | `PullToRefreshTest.kt::theTitleOffersTheRefreshToAScreenReader`, `::whileRefreshingTheTitleOffersNoRefresh`, `::onlyTheSpinnerIsANode` |
| COMP-296 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PullToRefreshContrastTest.kt::theArcReachesThreeOnItsTrackAndTheDisc`, `::theOutlineReachesThreeOnBgAndChip` |
| COMP-297 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PullToRefreshScreenshotTest.kt` (one test per mode; Roborazzi, `docs/screenshots/components/pull-refresh/<mode>.png`) |
| COMP-298 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/PullToRefreshPaletteScreenshotTest.kt::palettes`, `::accentsDark`, `::accentsLight` (Roborazzi, `docs/screenshots/components/pull-refresh/palettes.png` and `accents-<mode>.png`) |
