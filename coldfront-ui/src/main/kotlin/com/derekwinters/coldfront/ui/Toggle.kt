package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * An on/off switch (COMP-050 to COMP-052, docs/spec/components.md): a pill track
 * (`size.toggle.width` by `size.toggle.height`) with a round knob (`size.toggle.knob`), an `accent`
 * track and `onAccent` knob at the end when [checked], a `chip` track (`bg` in a dialog, COMP-136)
 * and `fg` knob at the start when not. A tap reports `!checked` to [onCheckedChange]; the toggle draws [checked] and nothing else.
 * [contentDescription] is what a screen reader says, with the on or off state; it must not be blank.
 */
@Composable
public fun Toggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    requireLabel(contentDescription, "a toggle's contentDescription")
    val colors = ColdfrontTheme.colors
    val knob = if (checked) colors.onAccent else colors.fg
    val inset = ((SIZE_TOGGLE_HEIGHT - SIZE_TOGGLE_KNOB) / 2f).dp
    val label = contentDescription
    ControlFrame(
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(percent = 50),
        fill = if (checked) colors.accent else inputRestingFill(),
        dashedOutline = null,
        ink = knob,
        drawn = Modifier.size(width = SIZE_TOGGLE_WIDTH.dp, height = SIZE_TOGGLE_HEIGHT.dp),
        action = { interactions ->
            Modifier
                .semantics { this.contentDescription = label }
                .toggleable(
                    value = checked,
                    interactionSource = interactions,
                    indication = null,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                )
        },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(
                Modifier
                    .padding(inset)
                    .size(SIZE_TOGGLE_KNOB.dp)
                    .background(knob.forState(enabled), CircleShape),
            )
        }
    }
}
