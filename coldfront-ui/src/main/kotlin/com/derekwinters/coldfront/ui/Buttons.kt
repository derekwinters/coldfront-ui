package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The single primary action of a screen — Start, Save (COMP-004, docs/spec/components.md): [text]
 * in `onAccent` on an `accent` fill.
 */
@Composable
public fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ColdfrontTheme.colors
    LabelledButton(text, onClick, modifier, enabled, fill = colors.accent, ink = colors.onAccent, dashedOutline = null)
}

/**
 * An optional or additive action — `+ Interval`, Skip (COMP-005): [text] in `dim` on a `chip` fill
 * with a dashed `line` outline.
 */
@Composable
public fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ColdfrontTheme.colors
    LabelledButton(text, onClick, modifier, enabled, fill = colors.chip, ink = colors.dim, dashedOutline = colors.line)
}

/**
 * A confirmed or saved-state deletion (COMP-006): [text] on a `destructive` fill, in whichever of
 * `fg` and `bg` contrasts more with it. Deleting something undo restores is not destructive.
 */
@Composable
public fun DestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ColdfrontTheme.colors
    val ink = moreContrasting(colors.fg, colors.bg, against = colors.destructive)
    LabelledButton(text, onClick, modifier, enabled, fill = colors.destructive, ink = ink, dashedOutline = null)
}

/**
 * Any other labelled action — Clear filters, Mark as read, Retry (COMP-007): [text] in `fg` with no
 * fill and no outline, over whatever is behind it, a screen's `bg` or a `chip` panel. It takes no
 * colour; a deletion is a [DestructiveButton].
 */
@Composable
public fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    LabelledButton(text, onClick, modifier, enabled, fill = Color.Transparent, ink = ColdfrontTheme.colors.fg, dashedOutline = null)
}

/**
 * The text buttons' one shape: at least `size.button.min-width` by `min-height`, `radius.button`
 * corners, [text] in `BodyStrong` padded `spacing.lg` by `spacing.sm` and centred. Also the dialog's
 * cancel (COMP-132), on the panel's own `chip`.
 */
@Composable
internal fun LabelledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    fill: Color,
    ink: Color,
    dashedOutline: Color?,
) {
    val spacing = ColdfrontTheme.spacing
    Control(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(RADIUS_BUTTON.dp),
        fill = fill,
        dashedOutline = dashedOutline,
        ink = ink,
        drawn = Modifier.defaultMinSize(minWidth = SIZE_BUTTON_MIN_WIDTH.dp, minHeight = SIZE_BUTTON_MIN_HEIGHT.dp),
    ) {
        AppText(
            text = text,
            modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
            role = TextRole.BodyStrong,
            color = ink.forState(enabled),
        )
    }
}
