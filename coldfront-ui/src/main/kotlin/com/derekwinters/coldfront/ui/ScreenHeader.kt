package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A [ScreenHeader]'s back button (COMP-101): the library's back arrow, labelled
 * [contentDescription] for a screen reader, calling [onClick].
 */
public class ScreenHeaderBack(
    public val contentDescription: String,
    public val onClick: () -> Unit,
)

/**
 * The menu an icon [ScreenHeaderAction.Icon] opens (COMP-107): a `DropdownMenu` of [expanded],
 * [onDismissRequest] and [content], anchored to that action's button. The action's `onClick` is
 * where the caller sets [expanded]; neither the tap nor the menu changes it.
 */
public class ScreenHeaderMenu(
    public val expanded: Boolean,
    public val onDismissRequest: () -> Unit,
    public val content: @Composable ColumnScope.() -> Unit,
)

/**
 * An action a [ScreenHeader] shows at its end (COMP-102): an icon button or a text button. The
 * header takes up to three of these (COMP-105), never a slot, so everything in it is a button it
 * draws.
 */
public sealed interface ScreenHeaderAction {

    /**
     * A `StatusIconButton` of [icon], labelled [contentDescription], with [badge] over it, if any
     * (COMP-106), and [menu] anchored to it, if any (COMP-107).
     */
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
 * A screen's header (COMP-100 to COMP-109, docs/spec/components.md): [back], if any, then
 * [overline], if any, over [title], each one line, the title a heading, then the [actions], up to
 * three, at the end edge — a row padded `spacing.lg` by `spacing.md` and 72dp tall whatever it
 * holds. [action] is the one-action form, the same as `actions = listOf(action)`; passing both
 * fails. `ListLayout` and `FormLayout` draw it for a screen; call it directly only inside a
 * `FullBleedLayout`.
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
    ScreenHeaderRow(title, modifier, back, action, overline, actions, titleActions = emptyList())
}

/**
 * [ScreenHeader], its title also carrying [titleActions] for a screen reader: a `ListLayout`'s
 * refresh (COMP-295).
 */
@Composable
internal fun ScreenHeaderRow(
    title: String,
    modifier: Modifier,
    back: ScreenHeaderBack?,
    action: ScreenHeaderAction?,
    overline: String?,
    actions: List<ScreenHeaderAction>,
    titleActions: List<CustomAccessibilityAction>,
) {
    require(action == null || actions.isEmpty()) {
        "a ScreenHeader takes action or actions, not both: put the one action in actions"
    }
    val shown = if (action != null) listOf(action) else actions
    require(shown.size <= MAX_ACTIONS) { "a ScreenHeader holds at most three actions, got ${shown.size}" }
    require(overline == null || overline.isNotBlank()) {
        "a ScreenHeader's overline must not be blank: pass null for a screen with no context"
    }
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
        Column(Modifier.weight(1f)) {
            if (overline != null) OneLine(overline, TextRole.Meta, ColdfrontTheme.colors.dim, Modifier.fillMaxWidth())
            OneLine(
                title,
                TextRole.Title,
                ColdfrontTheme.colors.fg,
                Modifier.fillMaxWidth().semantics {
                    heading()
                    if (titleActions.isNotEmpty()) customActions = titleActions
                },
            )
        }
        if (shown.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(start = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                shown.forEach { HeaderAction(it) }
            }
        }
    }
}

/** At most three actions (COMP-105): what both apps' bars hold, and what leaves a title room. */
private const val MAX_ACTIONS = 3

/** One line of [role] text in [color], cut short with an ellipsis (COMP-100, COMP-104). */
@Composable
private fun OneLine(text: String, role: TextRole, color: Color, modifier: Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = ColdfrontTheme.typography.style(role).merge(TextStyle(color = color)),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** COMP-102, COMP-106, COMP-107: one action, with its badge and the menu anchored to it. */
@Composable
private fun HeaderAction(action: ScreenHeaderAction) {
    when (action) {
        is ScreenHeaderAction.Icon -> Box {
            StatusIconButton(
                icon = action.icon,
                contentDescription = action.contentDescription,
                onClick = action.onClick,
                enabled = action.enabled,
                badge = action.badge,
            )
            val menu = action.menu
            if (menu != null) {
                DropdownMenu(expanded = menu.expanded, onDismissRequest = menu.onDismissRequest, content = menu.content)
            }
        }
        is ScreenHeaderAction.TextAction -> HeaderTextAction(action)
    }
}

/** COMP-102's text action: the text buttons' shape (COMP-004) in `fg` on `chip`, no outline. */
@Composable
private fun HeaderTextAction(action: ScreenHeaderAction.TextAction) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Control(
        onClick = action.onClick,
        modifier = Modifier,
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
