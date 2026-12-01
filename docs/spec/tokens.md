# Tokens (`TOK`)

The design tokens of the Android library: named values every component and every app builds
from, instead of literal numbers. Each token family is a Kotlin type in
`com.derekwinters.coldfront.ui`, read from composition through a `CompositionLocal`.

So far this page covers the spacing scale. Colour roles and typography follow (#5, #6), and the
shared token source that generates both the Kotlin and the web values arrives in #4.

---

## Invariants

> **Invariant — a token is read from composition, never copied.** A component reads the spacing
> scale through `LocalSpacing.current`; it does not import a default or repeat a literal `dp`
> value. An app that provides its own `Spacing` therefore reaches every component.

> **Invariant — the scale is the whole vocabulary.** Padding and gaps come from the six named
> steps below. A component that needs a value outside the scale is a change to this page, not a
> literal in the component.

## 1. Spacing

The 4dp-base spacing scale, merged unchanged from the `Spacing` type that Simple Water and
Interval Trainer each carry (their `DS-040`).

- **TOK-001** `Spacing()` holds six steps with these defaults: `xs` 4dp, `sm` 8dp, `md` 12dp,
  `lg` 16dp, `xl` 20dp, `xxl` 24dp. `Spacing.Default` is that default scale.
- **TOK-002** Every default step is a positive multiple of 4dp, and the steps strictly increase
  from `xs` to `xxl`.
- **TOK-003** `Spacing` is a value: two scales with the same steps are equal, and `copy` changes
  one step and keeps the rest.
- **TOK-010** `LocalSpacing` is the `CompositionLocal` the scale is read from. With no provider
  above it, `LocalSpacing.current` is `Spacing.Default`.
- **TOK-011** A `Spacing` provided with `CompositionLocalProvider(LocalSpacing provides …)` is the
  one `LocalSpacing.current` returns below it.
- **TOK-020** A specimen of the scale, read from `LocalSpacing` — one row per step with its name,
  a square the size of the step, a bar four times its width and its value — is a committed
  screenshot, verified on every pull request:

![The spacing scale specimen: six bars, xs 4dp to xxl 24dp](../screenshots/tokens/spacing-scale.png)

`ColdfrontTheme` (#5) will provide the scale alongside the colour roles, so an app sets it once at
its root.

---

## Traceability

| ID | Test |
| --- | --- |
| TOK-001 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::defaultStepsAreTheFourDpScale` |
| TOK-002 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::defaultStepsArePositiveMultiplesOfFourAndStrictlyIncrease` |
| TOK-003 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingTest.kt::scalesWithTheSameStepsAreEqual`, `::copyChangesOnlyTheNamedStep` |
| TOK-010 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/LocalSpacingTest.kt::withoutAProviderTheDefaultScaleIsRead` |
| TOK-011 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/LocalSpacingTest.kt::aProvidedScaleIsReadBelowItsProvider` |
| TOK-020 | `coldfront-ui/src/test/kotlin/com/derekwinters/coldfront/ui/SpacingScreenshotTest.kt::spacingScale` (Roborazzi, `docs/screenshots/tokens/spacing-scale.png`) |
