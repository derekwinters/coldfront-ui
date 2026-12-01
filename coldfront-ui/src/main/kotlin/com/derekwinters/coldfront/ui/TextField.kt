package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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

/**
 * A field for free text (COMP-160 to COMP-165, docs/spec/components.md), built as [NumberField] is:
 * [value] in `TextRole.Body` and `fg` on a `chip` fill (`bg` inside a dialog, COMP-136) with
 * `radius.field` corners, as wide as it is allowed, with an `accent` cursor. [placeholder], if any,
 * is drawn in `dim` while [value] is empty. Typed text is reported as it is, and [onValueChange]
 * hears it only when it differs from [value]; whether it is valid is the caller's decision.
 *
 * One line by default; with [singleLine] false the text wraps and the field grows, never shorter
 * than [minLines] lines, and the action key inserts a line break unless [imeAction] says otherwise.
 * The keyboard is [keyboardType]; a password keyboard fails, since this field draws its text in
 * clear. Any other action key calls [onImeAction], then does what the platform does.
 * [contentDescription] names the field for a screen reader; it must not be blank.
 */
@Composable
public fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = if (singleLine) ImeAction.Done else ImeAction.Default,
    onImeAction: () -> Unit = {},
) {
    requireLabel(contentDescription, "a text field's contentDescription")
    require(minLines >= 1) { "a text field's minLines must be at least 1, not $minLines" }
    require(!singleLine || minLines == 1) { "a single-line text field's minLines must be 1, not $minLines" }
    require(keyboardType != KeyboardType.Password && keyboardType != KeyboardType.NumberPassword) {
        "a text field cannot take a password keyboard: it draws its text in clear"
    }
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val body = ColdfrontTheme.typography.body
    val restingFill = inputRestingFill()
    val label = contentDescription
    BasicTextField(
        value = value,
        onValueChange = { typed -> if (typed != value) onValueChange(typed) },
        modifier = modifier.semantics { this.contentDescription = label },
        enabled = enabled,
        textStyle = body.merge(TextStyle(color = colors.fg.forState(enabled))),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onAny = {
                onImeAction()
                defaultKeyboardAction(imeAction)
            },
        ),
        singleLine = singleLine,
        minLines = minLines,
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { field ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = SIZE_TOUCH_TARGET.dp)
                    .clip(RoundedCornerShape(RADIUS_FIELD.dp))
                    .background(restingFill.forState(enabled))
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(Modifier.fillMaxWidth()) {
                    if (placeholder != null && value.isEmpty()) {
                        AppText(text = placeholder, color = colors.dim.forState(enabled))
                    }
                    field()
                }
            }
        },
    )
}
