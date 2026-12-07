package com.derekwinters.coldfront.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/**
 * A mark on an icon (COMP-227, COMP-228, docs/spec/components.md): a [Dot] that says something
 * needs attention, or a [Count]. Both are `destructive`, ringed in `chip`, and say their
 * [contentDescription] to a screen reader; the number a count draws is not read on its own.
 */
public sealed interface Badge {

    /** What a screen reader says for the badge, such as "3 chores due now". Never blank. */
    public val contentDescription: String

    /** A dot, `size.badge.dot` across, on the icon's top end corner. */
    public class Dot(override val contentDescription: String) : Badge {
        init {
            requireLabel(contentDescription, "a badge's contentDescription")
        }
    }

    /** [count], or `99+` above 99, on a pill from the icon's centre. [count] is at least 1. */
    public class Count(public val count: Int, override val contentDescription: String) : Badge {
        init {
            requireLabel(contentDescription, "a badge's contentDescription")
            require(count >= 1) { "a badge's count must be at least 1, not $count: with nothing to count, pass no badge" }
        }
    }
}

/**
 * One destination of a [NavigationBarLayout] (COMP-223): its [label], its [icon], the
 * [selectedIcon] it shows while selected (by default [icon]) and an optional [badge]. [label] names
 * the item to a screen reader and must not be blank.
 */
public class NavigationBarItem(
    public val label: String,
    public val icon: ImageVector,
    public val selectedIcon: ImageVector = icon,
    public val badge: Badge? = null,
) {
    init {
        requireLabel(label, "a navigation bar item's label")
    }
}

/**
 * The navigation bar around an app's screens (COMP-220 to COMP-226): [content] — the app's
 * navigation host, each screen in it one of the screen layouts — fills the space above a `chip`
 * bar of three to five [items], [selectedIndex] (or none) selected. A tap on an item reports its
 * index to [onSelect], the selected item's included; the caller owns the selection.
 *
 * The bar's items lie inside the bottom and side system-bar insets, its fill runs down behind the
 * navigation bar, and the bottom inset is consumed for [content], so a screen layout inside ends at
 * the bar (COMP-221). With [barVisible] false there is no bar and [content] fills the space; it
 * keeps its state either way.
 *
 * From `size.navigation-rail.breakpoint` (600dp) of its own width up, the layout draws the same
 * items as a rail down its start edge instead (COMP-231 to COMP-234): the rail's items lie inside
 * the top, bottom and start insets, its fill runs behind those bars, and the start inset is
 * consumed for [content], which fills the space beside it. [content] keeps its state when the form
 * changes.
 */
@Composable
public fun NavigationBarLayout(
    items: List<NavigationBarItem>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    barVisible: Boolean = true,
    content: @Composable () -> Unit,
) {
    require(items.size in 3..5) { "a navigation bar takes three to five items, not ${items.size}" }
    require(selectedIndex == null || selectedIndex in items.indices) {
        "a navigation bar's selectedIndex must be one of the items' indices or null: $selectedIndex for ${items.size}"
    }
    BoxWithConstraints(modifier.fillMaxSize().background(ColdfrontTheme.colors.bg)) {
        val rail = maxWidth >= SIZE_NAVIGATION_RAIL_BREAKPOINT.dp
        val consumed = if (rail) WindowInsetsSides.Start else WindowInsetsSides.Bottom
        // One layout for both forms, the content always its first child, so it keeps its place in
        // the composition (and its state) when the bar is hidden or the form changes (COMP-222, COMP-231).
        Layout(
            content = {
                Box(if (barVisible) Modifier.consumeWindowInsets(WindowInsets.systemBars.only(consumed)) else Modifier) {
                    content()
                }
                if (barVisible) {
                    if (rail) NavigationRail(items, selectedIndex, onSelect) else NavigationBar(items, selectedIndex, onSelect)
                }
            },
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val navigation = measurables.getOrNull(1)?.measure(
                if (rail) Constraints(maxWidth = width, minHeight = height, maxHeight = height)
                else Constraints(minWidth = width, maxWidth = width, maxHeight = height),
            )
            val railWidth = if (rail) navigation?.width ?: 0 else 0
            val barHeight = if (rail) 0 else navigation?.height ?: 0
            val screens = measurables[0].measure(Constraints.fixed(width - railWidth, height - barHeight))
            layout(width, height) {
                screens.placeRelative(railWidth, 0)
                navigation?.placeRelative(0, if (rail) 0 else height - barHeight)
            }
        }
    }
}

/** COMP-220, COMP-221: the `chip` bar, its row of items inside the bottom and side insets. */
@Composable
private fun NavigationBar(items: List<NavigationBarItem>, selectedIndex: Int?, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColdfrontTheme.colors.chip)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .height(SIZE_NAVIGATION_BAR_HEIGHT.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ColdfrontTheme.spacing.sm),
    ) {
        items.forEachIndexed { index, item ->
            NavigationItem(item, selected = index == selectedIndex, onClick = { onSelect(index) }, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/**
 * COMP-232, COMP-233: the `chip` rail, its column of items at the top inside the top, bottom and
 * start insets, scrolling when they do not fit.
 */
@Composable
private fun NavigationRail(items: List<NavigationBarItem>, selectedIndex: Int?, onSelect: (Int) -> Unit) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(ColdfrontTheme.colors.chip)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
            .width(SIZE_NAVIGATION_RAIL_WIDTH.dp)
            .selectableGroup()
            .verticalScroll(rememberScrollState())
            .padding(vertical = spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        items.forEachIndexed { index, item ->
            NavigationItem(
                item,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                Modifier.size(SIZE_NAVIGATION_RAIL_WIDTH.dp, SIZE_NAVIGATION_RAIL_ITEM_HEIGHT.dp),
            )
        }
    }
}

/** COMP-224 to COMP-226: the indicator and icon, and the label under them, as one tab. */
@Composable
private fun NavigationItem(item: NavigationBarItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = ColdfrontTheme.colors
    val interactions = remember { MutableInteractionSource() }
    Column(
        modifier = modifier.selectable(
            selected = selected,
            interactionSource = interactions,
            indication = null,
            role = Role.Tab,
            onClick = onClick,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(SIZE_NAVIGATION_BAR_INDICATOR_WIDTH.dp, SIZE_NAVIGATION_BAR_INDICATOR_HEIGHT.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(if (selected) colors.accent else Color.Transparent)
                    .indication(interactions, ripple(color = if (selected) colors.onAccent else colors.fg)),
            )
            BadgedIcon(item.badge, enabled = true) {
                Image(
                    imageVector = if (selected) item.selectedIcon else item.icon,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(if (selected) colors.onAccent else colors.dim),
                )
            }
        }
        Spacer(Modifier.height(ColdfrontTheme.spacing.xs))
        BasicText(
            text = item.label,
            style = ColdfrontTheme.typography.style(TextRole.Meta).merge(TextStyle(color = colors.fg)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A `size.icon` square holding [icon], with [badge] over it, unclipped (COMP-227): the icon
 * buttons and the navigation bar's items draw their icons through it.
 */
@Composable
internal fun BadgedIcon(badge: Badge?, enabled: Boolean, modifier: Modifier = Modifier, icon: @Composable () -> Unit) {
    Box(modifier.size(SIZE_ICON.dp), contentAlignment = Alignment.Center) {
        icon()
        if (badge != null) BadgeMark(badge, enabled)
    }
}

/** COMP-227: the badge, `destructive` with a `chip` ring outside its edge, placed on the icon. */
@Composable
private fun BoxScope.BadgeMark(badge: Badge, enabled: Boolean) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val ring = colors.chip.forState(enabled)
    val ringed = Modifier
        .clearAndSetSemantics { contentDescription = badge.contentDescription }
        .drawBehind {
            val width = BORDER_BADGE_WIDTH.dp.toPx()
            drawRoundRect(
                color = ring,
                topLeft = Offset(-width, -width),
                size = Size(size.width + 2 * width, size.height + 2 * width),
                cornerRadius = CornerRadius(size.height / 2 + width),
            )
        }
        .background(colors.destructive.forState(enabled), CircleShape)
    when (badge) {
        is Badge.Dot -> Box(Modifier.align(Alignment.TopEnd).size(SIZE_BADGE_DOT.dp).then(ringed))
        is Badge.Count -> Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                // The icon's square would cap the badge at 24dp; a count is as wide as its digits.
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .offset(x = SIZE_ICON.dp / 2, y = -spacing.xs)
                .then(ringed)
                .defaultMinSize(minWidth = SIZE_BADGE_COUNT.dp, minHeight = SIZE_BADGE_COUNT.dp)
                .padding(horizontal = spacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            val ink = moreContrasting(colors.fg, colors.bg, against = colors.destructive)
            BasicText(
                text = if (badge.count > 99) "99+" else badge.count.toString(),
                style = ColdfrontTheme.typography.style(TextRole.Meta)
                    .merge(TextStyle(color = ink.forState(enabled), textAlign = TextAlign.Center)),
                maxLines = 1,
            )
        }
    }
}
