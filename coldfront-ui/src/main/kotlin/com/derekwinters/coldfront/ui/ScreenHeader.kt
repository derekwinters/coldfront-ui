package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A [ScreenHeader]'s back button (COMP-101): the library's back arrow, labelled
 * [contentDescription] for a screen reader, calling [onClick].
 */
public class ScreenHeaderBack(
    public val contentDescription: String,
    public val onClick: () -> Unit,
)

/** Stub. */
public class ScreenHeaderMenu(
    public val expanded: Boolean,
    public val onDismissRequest: () -> Unit,
    public val content: @Composable ColumnScope.() -> Unit,
)

/**
 * The one action a [ScreenHeader] may show at its end (COMP-102): an icon button or a text
 * button. The header takes one of these, never a list or a slot, so it cannot hold two.
 */
public sealed interface ScreenHeaderAction {

    /** A `StatusIconButton` of [icon], labelled [contentDescription]. */
    public class Icon(
        public val icon: ImageVector,
        public val contentDescription: String,
        public val onClick: () -> Unit,
        public val enabled: Boolean = true,
        public val badge: Badge? = null,
        public val menu: ScreenHeaderMenu? = null,
    ) : ScreenHeaderAction

    /** [label] in `BodyStrong` and `fg` on a `chip` fill, with the text buttons' shape — Save. */
    public class TextAction(
        public val label: String,
        public val onClick: () -> Unit,
        public val enabled: Boolean = true,
    ) : ScreenHeaderAction
}

/**
 * A screen's header (COMP-100 to COMP-103, docs/spec/components.md): [back], if any, then [title]
 * in `TextRole.Title` as a heading, then [action], if any, at the end edge — a row padded
 * `spacing.lg` by `spacing.md` and 72dp tall whatever it holds. `ListLayout` and `FormLayout` draw
 * it for a screen; call it directly only inside a `FullBleedLayout`.
 */
@Composable
public fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    back: ScreenHeaderBack? = null,
    action: ScreenHeaderAction? = null,
    overline: String? = null,
    actions: List<ScreenHeaderAction> = emptyList(),
) {
    val spacing = ColdfrontTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg, vertical = spacing.md)
            .heightIn(min = SIZE_TOUCH_TARGET.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (back != null) {
            StatusIconButton(
                icon = BackArrow,
                contentDescription = back.contentDescription,
                onClick = back.onClick,
                modifier = Modifier.padding(end = spacing.sm),
            )
        }
        AppText(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            role = TextRole.Title,
        )
        when (action) {
            is ScreenHeaderAction.Icon -> StatusIconButton(
                icon = action.icon,
                contentDescription = action.contentDescription,
                onClick = action.onClick,
                modifier = Modifier.padding(start = spacing.sm),
                enabled = action.enabled,
            )
            is ScreenHeaderAction.TextAction -> HeaderTextAction(action, Modifier.padding(start = spacing.sm))
            null -> Unit
        }
    }
}

/** COMP-102's text action: the text buttons' shape (COMP-004) in `fg` on `chip`, no outline. */
@Composable
private fun HeaderTextAction(action: ScreenHeaderAction.TextAction, modifier: Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Control(
        onClick = action.onClick,
        modifier = modifier,
        enabled = action.enabled,
        shape = RoundedCornerShape(RADIUS_BUTTON.dp),
        fill = colors.chip,
        dashedOutline = null,
        ink = colors.fg,
        drawn = Modifier.defaultMinSize(minWidth = SIZE_BUTTON_MIN_WIDTH.dp, minHeight = SIZE_BUTTON_MIN_HEIGHT.dp),
    ) {
        AppText(
            text = action.label,
            modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
            role = TextRole.BodyStrong,
            color = colors.fg.forState(action.enabled),
        )
    }
}

/**
 * The back arrow (COMP-101): `size.icon` across, pointing to the start, mirrored in a
 * right-to-left layout. Its black fill is never seen: `StatusIconButton` tints it `fg`.
 */
internal val BackArrow: ImageVector = ImageVector.Builder(
    name = "ColdfrontBackArrow",
    defaultWidth = SIZE_ICON.dp,
    defaultHeight = SIZE_ICON.dp,
    // The path's own coordinate grid, Material's 24 units, whatever size the icon is drawn at.
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = true,
).path(fill = SolidColor(Color.Black)) {
    // A shaft from the right edge to the head, and a head whose tip is at the left edge.
    moveTo(20f, 11f)
    lineTo(7.83f, 11f)
    lineTo(13.42f, 5.41f)
    lineTo(12f, 4f)
    lineTo(4f, 12f)
    lineTo(12f, 20f)
    lineTo(13.41f, 18.59f)
    lineTo(7.83f, 13f)
    lineTo(20f, 13f)
    close()
}.build()
