package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * The bar shown after something was removed (COMP-140 to COMP-142, docs/spec/components.md): a
 * full-width `chip` bar with [message], announced politely by a screen reader, and one action,
 * [actionLabel], which calls [onAction]. It goes in a `ListLayout`'s bottom slot. It never hides
 * itself: how long it is shown is the caller's decision. Neither text may be blank.
 */
@Composable
public fun UndoBar(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    requireLabel(message, "the undo bar's message")
    requireLabel(actionLabel, "the undo bar's action label")
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SIZE_TOUCH_TARGET.dp)
            .clip(RoundedCornerShape(RADIUS_UNDO_BAR.dp))
            .background(colors.chip)
            .padding(start = spacing.lg, end = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(
            text = message,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = spacing.sm)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        TextButton(actionLabel, onAction, Modifier, enabled = true, fill = colors.chip, ink = colors.fg, dashedOutline = null)
    }
}
