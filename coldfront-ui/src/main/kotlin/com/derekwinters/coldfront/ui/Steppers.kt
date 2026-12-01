package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * A `−`/`+` stepper around a formatted [label] (COMP-060 to COMP-062, docs/spec/components.md), for a
 * value that is not a plain count, such as a time of day in 30-minute steps. The caller owns the
 * value, the step and the label: the stepper reports taps to [onDecrement] and [onIncrement] only,
 * and each button can be disabled at the end of the caller's range. [decrementDescription] and
 * [incrementDescription] are what a screen reader says for the buttons; neither may be blank.
 */
@Composable
public fun ValueStepper(
    label: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decrementDescription: String,
    incrementDescription: String,
    modifier: Modifier = Modifier,
    decrementEnabled: Boolean = true,
    incrementEnabled: Boolean = true,
) {
    Stepper(label, onDecrement, onIncrement, decrementDescription, incrementDescription, modifier, decrementEnabled, incrementEnabled, labelEnabled = true)
}

/** [ValueStepper]'s row, with its label drawn at `opacity.disabled` unless [labelEnabled]. */
@Composable
private fun Stepper(
    label: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decrementDescription: String,
    incrementDescription: String,
    modifier: Modifier,
    decrementEnabled: Boolean,
    incrementEnabled: Boolean,
    labelEnabled: Boolean,
) {
    requireLabel(decrementDescription, "a stepper button's description")
    requireLabel(incrementDescription, "a stepper button's description")
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        StepperButton(MINUS, decrementDescription, decrementEnabled, onDecrement)
        NumericText(
            text = label,
            role = NumericRole.Stat,
            modifier = Modifier
                .padding(horizontal = ColdfrontTheme.spacing.sm)
                .semantics { liveRegion = LiveRegionMode.Polite },
            color = ColdfrontTheme.colors.fg.forState(labelEnabled),
            textAlign = TextAlign.Center,
        )
        StepperButton(PLUS, incrementDescription, incrementEnabled, onIncrement)
    }
}

/**
 * A `−`/`+` stepper for a whole-number [count] (COMP-063, COMP-064): a [ValueStepper] whose label is
 * the count, dimmed with the buttons when not [enabled]. `−` reports `count - step` and `+` reports `count + step` to [onCountChange], each
 * clamped to [range]; each button is disabled at its end of the range, and both when [enabled] is
 * false. [range] must not be empty and [step] must be at least 1.
 */
@Composable
public fun CountStepper(
    count: Int,
    onCountChange: (Int) -> Unit,
    decrementDescription: String,
    incrementDescription: String,
    modifier: Modifier = Modifier,
    range: IntRange = 1..99,
    step: Int = 1,
    enabled: Boolean = true,
) {
    require(!range.isEmpty()) { "a count stepper's range must not be empty: $range" }
    require(step >= 1) { "a count stepper's step must be at least 1: $step" }
    Stepper(
        label = count.toString(),
        onDecrement = { onCountChange((count - step).coerceIn(range)) },
        onIncrement = { onCountChange((count + step).coerceIn(range)) },
        decrementDescription = decrementDescription,
        incrementDescription = incrementDescription,
        modifier = modifier,
        decrementEnabled = enabled && count > range.first,
        incrementEnabled = enabled && count < range.last,
        labelEnabled = enabled,
    )
}

/** U+2212 MINUS SIGN, as wide as the plus. */
private const val MINUS = "−"
private const val PLUS = "+"

/**
 * One stepper button (COMP-060, COMP-062): [glyph] in `BodyStrong` and `fg` on a `chip` circle (`bg` in a dialog, COMP-136)
 * `size.stepper-button` across, in a 48dp target, labelled [description] rather than its glyph.
 */
@Composable
private fun StepperButton(glyph: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = ColdfrontTheme.colors
    Control(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = description },
        enabled = enabled,
        shape = CircleShape,
        fill = inputRestingFill(),
        dashedOutline = null,
        ink = colors.fg,
        drawn = Modifier.size(SIZE_STEPPER_BUTTON.dp),
    ) {
        AppText(
            text = glyph,
            modifier = Modifier.clearAndSetSemantics {},
            role = TextRole.BodyStrong,
            color = colors.fg.forState(enabled),
        )
    }
}
