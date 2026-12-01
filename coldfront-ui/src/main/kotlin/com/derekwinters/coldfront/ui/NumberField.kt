package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** COMP-081: the most digits a number field keeps. */
private const val MAX_DIGITS = 5

/**
 * A single-line whole-number field (COMP-080 to COMP-083, docs/spec/components.md): [value] in
 * `NumericRole.Stat` on a `chip` fill (`bg` inside a dialog, COMP-136) with `radius.field` corners, an optional unit [suffix] in
 * `Meta`, an `accent` cursor and the number keyboard. Only digits are kept, at most five, and
 * [onValueChange] hears the result only when it differs from [value]; whether the number is valid is
 * the caller's decision. The keyboard's action key is [imeAction]: it calls [onImeAction], then does
 * what the platform does (Done closes the keyboard, Next moves focus on). [contentDescription] names
 * the field for a screen reader; it must not be blank.
 */
@Composable
public fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
) {
    requireLabel(contentDescription, "a number field's contentDescription")
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val restingFill = inputRestingFill()
    val label = contentDescription
    BasicTextField(
        value = value,
        onValueChange = { typed ->
            val digits = typed.filter { it.isDigit() }.take(MAX_DIGITS)
            if (digits != value) onValueChange(digits)
        },
        modifier = modifier.semantics { this.contentDescription = label },
        enabled = enabled,
        textStyle = ColdfrontTheme.typography.numericStat.merge(TextStyle(color = colors.fg.forState(enabled))),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onAny = {
                onImeAction()
                defaultKeyboardAction(imeAction)
            },
        ),
        singleLine = true,
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { field ->
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = SIZE_TOUCH_TARGET.dp)
                    .clip(RoundedCornerShape(RADIUS_FIELD.dp))
                    .background(restingFill.forState(enabled))
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(SIZE_NUMBER_FIELD_VALUE_WIDTH.dp)) { field() }
                if (suffix != null) {
                    AppText(
                        text = suffix,
                        modifier = Modifier.padding(start = spacing.sm),
                        role = TextRole.Meta,
                        color = colors.dim.forState(enabled),
                    )
                }
            }
        },
    )
}
