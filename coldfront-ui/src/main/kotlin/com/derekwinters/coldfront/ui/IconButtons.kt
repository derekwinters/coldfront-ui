package com.derekwinters.coldfront.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * An icon button in the **status** role (COMP-010, docs/spec/components.md): [icon] in `fg` on a
 * `chip` circle 38dp across (`size.icon-button.status`), in a 48dp touch target. [contentDescription]
 * is what a screen reader says; it must not be blank (COMP-013). A [badge], such as an unread count,
 * is drawn over the icon's top end corner, and a screen reader says it after [contentDescription]
 * (COMP-229).
 */
@Composable
public fun StatusIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    badge: Badge? = null,
) {
    val colors = ColdfrontTheme.colors
    IconControl(icon, contentDescription, onClick, modifier, enabled, SIZE_ICON_BUTTON_STATUS.dp, CircleShape, colors.chip, colors.fg, badge)
}

/**
 * An icon button in the **transport** role, the running-screen controls (COMP-011): [icon] in `fg`
 * on a `chip` circle 50dp across (`size.icon-button.transport`).
 */
@Composable
public fun TransportIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ColdfrontTheme.colors
    IconControl(icon, contentDescription, onClick, modifier, enabled, SIZE_ICON_BUTTON_TRANSPORT.dp, CircleShape, colors.chip, colors.fg)
}

/**
 * A floating action button (COMP-012): [icon] in `onAccent` on a flat `accent` square 56dp across
 * (`size.icon-button.fab`) with `radius.fab` corners.
 */
@Composable
public fun FabIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ColdfrontTheme.colors
    val shape = RoundedCornerShape(RADIUS_FAB.dp)
    IconControl(icon, contentDescription, onClick, modifier, enabled, SIZE_ICON_BUTTON_FAB.dp, shape, colors.accent, colors.onAccent)
}

/** The icon buttons' one shape: [icon] at its own size, centred on a [drawnSize] [shape]. */
@Composable
private fun IconControl(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    drawnSize: Dp,
    shape: Shape,
    fill: Color,
    ink: Color,
    badge: Badge? = null,
) {
    require(contentDescription.isNotBlank()) {
        "an icon button's contentDescription must not be blank: it is all a screen reader announces"
    }
    Control(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        fill = fill,
        dashedOutline = null,
        ink = ink,
        drawn = Modifier.size(drawnSize),
        overlay = {
            if (badge != null) BadgedIcon(badge, enabled, Modifier.align(Alignment.Center)) {}
        },
    ) {
        Image(
            imageVector = icon,
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(ink.forState(enabled)),
        )
    }
}
