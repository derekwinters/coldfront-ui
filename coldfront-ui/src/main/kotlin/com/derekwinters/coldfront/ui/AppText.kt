package com.derekwinters.coldfront.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign

/**
 * Text in one of the [TextRole]s (TYPE-040): its style from `ColdfrontTheme.typography`, drawn in
 * `fg` (`Title`, `Body`, `BodyStrong`) or `dim` (`Meta`, `Section`). A specified [color] replaces
 * the role's, such as `accent` for a "Goal met" line.
 */
@Composable
public fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    role: TextRole = TextRole.Body,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    val colors = ColdfrontTheme.colors
    val roleColor = when (role) {
        TextRole.Title, TextRole.Body, TextRole.BodyStrong -> colors.fg
        TextRole.Meta, TextRole.Section -> colors.dim
    }
    DrawnText(text, modifier, ColdfrontTheme.typography.style(role), if (color.isSpecified) color else roleColor, textAlign)
}

/**
 * A value — a volume, a weight, a count, a time — in one of the [NumericRole]s (TYPE-041):
 * JetBrains Mono with tabular figures, drawn in `fg` unless [color] is specified.
 */
@Composable
public fun NumericText(
    text: String,
    role: NumericRole,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    val drawn = if (color.isSpecified) color else ColdfrontTheme.colors.fg
    DrawnText(text, modifier, ColdfrontTheme.typography.style(role), drawn, textAlign)
}

@Composable
private fun DrawnText(text: String, modifier: Modifier, style: TextStyle, color: Color, textAlign: TextAlign) {
    BasicText(text = text, modifier = modifier, style = style.merge(TextStyle(color = color, textAlign = textAlign)))
}
