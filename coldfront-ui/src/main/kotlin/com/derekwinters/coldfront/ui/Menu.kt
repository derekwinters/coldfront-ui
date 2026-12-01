package com.derekwinters.coldfront.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.Indication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

/**
 * A menu of actions or filters opened from a trigger (COMP-200 to COMP-204,
 * docs/spec/components.md): while [expanded], a popup holding a flat `chip` panel with
 * `radius.menu` corners and a `dim` outline, its [content] a column of [DropdownMenuItem]s (and,
 * where a menu needs them, an `AppText` line or a `HorizontalDivider`), 112 to 280dp wide.
 *
 * It is anchored to the layout it is placed in: put the trigger and the menu in one `Box`. It opens
 * below the anchor at its start edge, or wherever the window leaves room (COMP-201), and is never
 * taller than the window less `size.menu.margin` above and below; taller content scrolls.
 *
 * It never closes itself. The back gesture and a tap outside call [onDismissRequest]; an item's tap
 * calls that item's `onClick`. The menu is shown for as long as [expanded] is true. [modifier]
 * applies to the panel.
 */
@Composable
public fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    MenuPopup(expanded, onDismissRequest) { MenuPanel(modifier, content = content) }
}

/**
 * One row of a [DropdownMenu] (COMP-205 to COMP-207): [text] in `TextRole.Body` and `fg`, at least
 * `size.touch-target` high and as wide as the menu, with an optional leading slot holding
 * [leadingIcon], or a check when [checked] is true (kept empty when it is false). A tap calls
 * [onClick]; it does not close the menu. With [checked] it is a checkbox to a screen reader,
 * otherwise a button, named by [text], which must not be blank.
 */
@Composable
public fun DropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    checked: Boolean? = null,
    enabled: Boolean = true,
) {
    requireLabel(text, "a menu item's text")
    require(leadingIcon == null || checked == null) {
        "a menu item takes a leadingIcon or checked, not both: both draw in its leading slot"
    }
    val ink = ColdfrontTheme.colors.fg.forState(enabled)
    val leading: @Composable () -> Unit = {
        if (leadingIcon != null) {
            Image(imageVector = leadingIcon, contentDescription = null, colorFilter = ColorFilter.tint(ink))
        } else {
            CheckSlot(checked == true, ink)
        }
    }
    MenuRow(text, enabled, modifier, hasLeading = leadingIcon != null || checked != null, leading) { interactions, ripple ->
        if (checked == null) {
            Modifier.clickable(interactions, ripple, enabled = enabled, role = Role.Button, onClick = onClick)
        } else {
            Modifier.toggleable(checked, interactions, ripple, enabled = enabled, role = Role.Checkbox) { onClick() }
        }
    }
}

/**
 * A field that chooses one of [options] (COMP-208 to COMP-210): drawn as a `TextField` is, the
 * option at [selectedIndex] in `fg` and a `dim` arrow at the end. A tap opens a [DropdownMenu] as
 * wide as the field listing [options], the selected one checked; choosing one reports its index to
 * [onSelect], the selected option's included, and closes the menu. The back gesture and a tap
 * outside close it without reporting. The field draws [selectedIndex] and nothing else.
 * [contentDescription] names it for a screen reader; it must not be blank.
 */
@Composable
public fun SelectField(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    requireLabel(contentDescription, "a select field's contentDescription")
    require(options.isNotEmpty()) { "a select field needs at least one option" }
    options.forEach { requireLabel(it, "a select field's option") }
    require(selectedIndex in options.indices) {
        "a select field's selectedIndex must be one of the options' indices: $selectedIndex for ${options.size}"
    }
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }
    var fieldWidth by remember { mutableStateOf(0.dp) }
    val label = contentDescription
    Box(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SIZE_TOUCH_TARGET.dp)
                .onSizeChanged { fieldWidth = with(density) { it.width.toDp() } }
                .clip(RoundedCornerShape(RADIUS_FIELD.dp))
                .background(inputRestingFill().forState(enabled))
                .semantics { this.contentDescription = label }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = colors.fg),
                    enabled = enabled,
                    role = Role.DropdownList,
                ) { expanded = true }
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AppText(options[selectedIndex], Modifier.weight(1f), color = colors.fg.forState(enabled))
            DropArrow(colors.dim.forState(enabled))
        }
        MenuPopup(expanded, onDismissRequest = { expanded = false }) {
            MenuPanel(width = fieldWidth) {
                SelectOptions(options, selectedIndex) { index ->
                    expanded = false
                    onSelect(index)
                }
            }
        }
    }
}

/**
 * [SelectField]'s options as its menu lists them (COMP-209, COMP-210): a selectable group of radio
 * buttons, each an item with the check on [selectedIndex]. Drawn in place by the menus sheet.
 */
@Composable
internal fun SelectOptions(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val ink = ColdfrontTheme.colors.fg
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            MenuRow(option, true, Modifier, true, { CheckSlot(selected, ink) }) { interactions, ripple ->
                Modifier.selectable(selected, interactions, ripple, role = Role.RadioButton) { onSelect(index) }
            }
        }
    }
}

/**
 * The popup a menu is shown in (COMP-201 to COMP-204): nothing unless [expanded]; otherwise Compose
 * UI's focusable `Popup`, placed by [MenuPositionProvider], which reports the back gesture and a
 * tap outside to [onDismissRequest], with [content] no taller than the window less the margin
 * above and below.
 */
@Composable
internal fun MenuPopup(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    if (!expanded) return
    val margin = with(LocalDensity.current) { SIZE_MENU_MARGIN.dp.roundToPx() }
    val provider = remember(margin) { MenuPositionProvider(margin) }
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Box(
            Modifier.layout { measurable, constraints ->
                val limit = (constraints.maxHeight - 2 * margin).coerceAtLeast(0)
                val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = limit))
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            },
        ) { content() }
    }
}

/**
 * What a menu's popup holds (COMP-200): a `chip` panel with `radius.menu` corners and a `dim`
 * outline `border.menu.width` wide, its [content] a column padded `spacing.sm` above and below that
 * scrolls when it is taller than the panel may be. It is as wide as its widest child within
 * `size.menu.min-width` to `max-width`, or exactly [width] when given (a select field's menu).
 * Drawn in place by the menus sheet.
 */
@Composable
internal fun MenuPanel(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ColdfrontTheme.colors
    val shape = RoundedCornerShape(RADIUS_MENU.dp)
    val sizing = if (width != null) {
        Modifier.width(width)
    } else {
        Modifier.width(IntrinsicSize.Max).widthIn(min = SIZE_MENU_MIN_WIDTH.dp, max = SIZE_MENU_MAX_WIDTH.dp)
    }
    Column(
        modifier = modifier
            .then(sizing)
            .clip(shape)
            .background(colors.chip)
            .border(BORDER_MENU_WIDTH.dp, colors.dim, shape)
            .verticalScroll(rememberScrollState())
            .padding(vertical = ColdfrontTheme.spacing.sm),
        content = content,
    )
}

/**
 * A menu row (COMP-205): as wide as the menu, at least `size.touch-target` high, padded
 * `spacing.md` at both ends, [leading] in a `size.icon` slot when [hasLeading], then [text] in
 * `TextRole.Body` and `fg`. [action] makes it a button, a checkbox or a radio button, with the
 * `fg` ripple it is handed.
 */
@Composable
private fun MenuRow(
    text: String,
    enabled: Boolean,
    modifier: Modifier,
    hasLeading: Boolean,
    leading: @Composable () -> Unit,
    action: (MutableInteractionSource, Indication) -> Modifier,
) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val interactions = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SIZE_TOUCH_TARGET.dp)
            .then(action(interactions, ripple(color = colors.fg)))
            .padding(horizontal = spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        if (hasLeading) {
            Box(Modifier.size(SIZE_ICON.dp), contentAlignment = Alignment.Center) { leading() }
        }
        AppText(text, Modifier.weight(1f), color = colors.fg.forState(enabled))
    }
}

/** The leading slot of a checkable row: the check (COMP-170) in [ink] when [checked], else empty. */
@Composable
private fun CheckSlot(checked: Boolean, ink: Color) {
    Canvas(Modifier.size(SIZE_ICON.dp)) { if (checked) drawCheck(ink) }
}

/** [SelectField]'s arrow (COMP-208): Material's drop-down triangle in a `size.icon` square. */
@Composable
private fun DropArrow(color: Color) {
    Canvas(Modifier.size(SIZE_ICON.dp)) {
        val w = size.width
        val h = size.height
        val arrow = Path().apply {
            moveTo(w * 7f / 24f, h * 10f / 24f)
            lineTo(w * 17f / 24f, h * 10f / 24f)
            lineTo(w * 12f / 24f, h * 15f / 24f)
            close()
        }
        drawPath(arrow, color)
    }
}

/** Compose UI's hook for [menuPosition], at a margin of [margin] px. */
internal class MenuPositionProvider(private val margin: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = menuPosition(anchorBounds, windowSize, layoutDirection, popupContentSize, margin)
}

/**
 * Where a [menu]-sized menu opens against [anchor] in a [window], in px (COMP-201): below the
 * anchor with start edges aligned; else end edges aligned; else moved just inside the window. Above
 * the anchor when below would come within [margin] of the window's bottom and above leaves
 * [margin]; else at [margin] from the top.
 */
internal fun menuPosition(
    anchor: IntRect,
    window: IntSize,
    layoutDirection: LayoutDirection,
    menu: IntSize,
    margin: Int,
): IntOffset {
    val ltr = layoutDirection == LayoutDirection.Ltr
    val startAligned = if (ltr) anchor.left else anchor.right - menu.width
    val endAligned = if (ltr) anchor.right - menu.width else anchor.left
    val x = listOf(startAligned, endAligned).firstOrNull { it >= 0 && it + menu.width <= window.width }
        ?: startAligned.coerceIn(0, maxOf(0, window.width - menu.width))
    val below = anchor.bottom
    val above = anchor.top - menu.height
    val y = when {
        below + menu.height <= window.height - margin -> below
        above >= margin -> above
        else -> margin
    }
    return IntOffset(x, y)
}
