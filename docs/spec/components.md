# Components (`COMP`)

The controls every app builds its screens from, merged from Simple Water's and Interval Trainer's
`Buttons.kt`, `IconButtons.kt` and `PrimaryButtonColors.kt` (their `DS-001` to `DS-007` and
`DS-091`). The two apps' files are the same apart from the primary button's colours, which the
shared roles now carry (`accent` and `onAccent`, [Colour](color.md)). Today the page covers the
buttons; the other components of the roadmap (#14) add their sections here.

Every component reads its colours from `ColdfrontTheme.colors`, its padding from
`ColdfrontTheme.spacing`, its text from `ColdfrontTheme.typography` and its sizes from the control
tokens below, so a brand preset or an app's own `ColdfrontColors` reaches all of them.

---

## Invariants

> **Invariant — an app builds from these, never from Material's controls.** A primary, secondary
> or destructive action is `PrimaryButton`, `SecondaryButton` or `DestructiveButton`, and an
> icon-only action one of the three icon buttons. Material 3 is an `implementation` dependency
> (decision 9 in #1), so Material's `Button`, `IconButton` and `FloatingActionButton` are not on an
> app's compile classpath at all; the components draw with Compose Foundation and use Material only
> for the ripple.

> **Invariant — a component names no colour and no size.** Fill, ink and outline are colour roles;
> padding is the spacing scale; text is a `TextRole`; every other dimension and the disabled
> opacity are control tokens (§1). A literal `Color(…)` or `….dp` in a component is a second
> source that will drift.

> **Invariant — every icon-only control is labelled.** An icon button's `contentDescription` is a
> required `String`, with no default, no nullable type and no overload without it, and a blank one
> fails rather than reaching a screen reader as silence.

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

  The status size is below the touch target and the others are at least as large: the point of
  COMP-022 is that a smaller drawn control still gets the full target.

- **COMP-002** `dist/web/tokens.css` declares a custom property per control token beside the
  spacing scale (TOK-040), a dimension in px and the opacity as a number (`--size-touch-target:
  48px`, `--opacity-disabled: 0.38`), and `dist/web/tokens.js` exports `size`, `radius`, `border`
  and `opacity` (TOK-041).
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

There is no `onDestructive` colour role. Simple Water and Interval Trainer draw this text in `fg`,
which is light in their dark-only themes; in a light mode `fg` is near-black, and on Stretch's dark
`destructive` (a pale pink) light text fails. Taking the more contrasting of `fg` and `bg` keeps
every preset legible without a fifteenth role.

## 3. Icon buttons

- **COMP-010** `StatusIconButton(icon, contentDescription, onClick, modifier = Modifier,
  enabled = true)` draws `icon` (an `ImageVector`, at its own size) tinted `fg`, centred on a
  `chip` circle `size.icon-button.status` across, centred in its touch target.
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

- **COMP-020** A click calls `onClick` once. A disabled control ignores clicks.
- **COMP-021** Each control is one node to accessibility services: role `Button`, its text or
  content description, and its enabled state (a disabled control reports itself disabled).
- **COMP-022** Each control measures at least `size.touch-target` wide and high, whatever it
  draws, and a click anywhere in that area reaches `onClick`: a `StatusIconButton` drawn 38dp
  across is 48dp to touch, and a click in its corner, outside the circle, counts.
- **COMP-023** A disabled control draws its fill, outline and ink at `opacity.disabled` over what
  is behind it. Its shape and size do not change. (Simple Water and Interval Trainer dim a disabled
  icon button's icon to `dim` instead, and their text buttons by opacity; one rule now covers all
  six.)
- **COMP-024** Every colour is read from `ColdfrontTheme.colors` and every padding from
  `ColdfrontTheme.spacing` when the control draws: an app's own `ColdfrontColors` and `Spacing`
  reach every control.

## 5. The components sheet

- **COMP-040** A components sheet per brand and mode — on `bg`, the three text buttons enabled and
  then disabled, and the three icon buttons enabled and then disabled — rendered inside
  `ColdfrontTheme(brand, darkTheme)`, is a committed screenshot, verified on every pull request.

| | Dark | Light |
| --- | --- | --- |
| interval | ![interval buttons, dark](../screenshots/components/buttons/interval-dark.png) | ![interval buttons, light](../screenshots/components/buttons/interval-light.png) |
| water | ![water buttons, dark](../screenshots/components/buttons/water-dark.png) | ![water buttons, light](../screenshots/components/buttons/water-light.png) |
| stretch | ![stretch buttons, dark](../screenshots/components/buttons/stretch-dark.png) | ![stretch buttons, light](../screenshots/components/buttons/stretch-light.png) |
| chores | ![chores buttons, dark](../screenshots/components/buttons/chores-dark.png) | ![chores buttons, light](../screenshots/components/buttons/chores-light.png) |
| vocabulary | ![vocabulary buttons, dark](../screenshots/components/buttons/vocabulary-dark.png) | ![vocabulary buttons, light](../screenshots/components/buttons/vocabulary-light.png) |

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
| COMP-010 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::statusIconButtonIsAChipCircleOfItsSizeWithAnFgIcon` |
| COMP-011 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::transportIconButtonIsAChipCircleOfItsSizeWithAnFgIcon` |
| COMP-012 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::fabIconButtonIsAnAccentSquareOfItsSizeWithAnOnAccentIcon` |
| COMP-013 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/IconButtonsTest.kt::contentDescriptionLabelsTheClickableNode`, `::aBlankContentDescriptionFailsForStatus`, `::aBlankContentDescriptionFailsForTransport`, `::aBlankContentDescriptionFailsForFab` |
| COMP-020 | `ButtonsTest.kt::aClickCallsOnClickOnce`, `::aDisabledButtonIgnoresClicks`; `IconButtonsTest.kt::aClickCallsOnClickOnce`, `::aDisabledIconButtonIgnoresClicks` |
| COMP-021 | `ButtonsTest.kt::eachButtonIsOneButtonNodeWithItsEnabledState`; `IconButtonsTest.kt::eachIconButtonIsOneButtonNodeWithItsEnabledState` |
| COMP-022 | `ButtonsTest.kt::everyButtonHasTheMinimumTouchTarget`; `IconButtonsTest.kt::everyIconButtonHasTheMinimumTouchTarget`, `::aClickOutsideTheDrawnCircleStillCounts` |
| COMP-023 | `ButtonsTest.kt::aDisabledButtonDrawsFillAndInkAtTheDisabledOpacity`; `IconButtonsTest.kt::aDisabledIconButtonDrawsFillAndIconAtTheDisabledOpacity` |
| COMP-024 | Every colour test above draws inside `ColdfrontTheme(colors = …)` with a set of colours no brand uses; `ButtonsTest.kt::paddingComesFromTheThemesSpacing` |
| COMP-040 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/ButtonsScreenshotTest.kt` (one test per brand and mode; Roborazzi, `docs/screenshots/components/buttons/<brand>-<mode>.png`) |
