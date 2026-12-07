package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A horizontal rule between rows or sections (COMP-180 and COMP-181, docs/spec/components.md): as
 * wide as it is allowed, `border.divider.width` high, in `line`. It has no space of its own: the
 * space around it is [modifier]'s padding. It is nothing to a screen reader.
 *
 * Drawn with Compose Foundation, not Material's `HorizontalDivider`.
 */
@Composable
public fun HorizontalDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BORDER_DIVIDER_WIDTH.dp)
            .background(ColdfrontTheme.colors.line),
    )
}

/**
 * A surface that groups content (COMP-182 to COMP-185, docs/spec/components.md): a flat `chip` fill
 * with `radius.card` corners, [content] a column padded `spacing.md` on every side. It is as large
 * as its content unless [modifier] sizes it. An input inside it rests on `bg`, as in a dialog.
 *
 * With [onClick], a tap anywhere on it calls [onClick], it is at least `size.touch-target` in both
 * directions, and it is one `Button` node reading its content's text; a control inside it keeps its
 * own node and tap. Without, it adds nothing to accessibility services.
 *
 * With [selected] `true` it draws an `accent` outline `border.selection.width` wide inside its edge
 * (COMP-187); nothing else moves. A clickable card whose [selected] is not `null` also tells a
 * screen reader whether it is selected (COMP-188); a card without [onClick] tells it nothing.
 *
 * It has no elevation, colour or shape of its own to choose (the invariant on surfaces). Drawn
 * with Compose Foundation, not Material's `Card`.
 */
@Composable
public fun Card(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selected: Boolean? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ColdfrontTheme.colors
    val target = SIZE_TOUCH_TARGET.dp
    val shape = RoundedCornerShape(RADIUS_CARD.dp)
    val action = if (onClick == null) {
        Modifier
    } else {
        Modifier
            .sizeIn(minWidth = target, minHeight = target)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.fg),
                role = Role.Button,
                onClick = onClick,
            )
            .then(if (selected == null) Modifier else Modifier.semantics { this.selected = selected })
    }
    val outline = if (selected == true) Modifier.border(BORDER_SELECTION_WIDTH.dp, colors.accent, shape) else Modifier
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.chip)
            .then(outline)
            .then(action)
            .padding(ColdfrontTheme.spacing.md),
    ) {
        CompositionLocalProvider(LocalOnChipSurface provides true) { content() }
    }
}
