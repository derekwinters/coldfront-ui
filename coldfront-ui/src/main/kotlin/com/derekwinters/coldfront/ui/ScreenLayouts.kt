package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * The four screen layouts (COMP-120 to COMP-123 and COMP-270, docs/spec/components.md §13 and §26). Each fills the
 * space it is given with `bg`, behind the system bars too, and pads its content by the system-bar
 * insets inside that background; `systemBarsPadding` also consumes them, so content that pads for
 * the bars again adds nothing. Nothing else in an app applies the system-bar insets.
 */

/**
 * The **list** layout (COMP-121): a [ScreenHeader] of [title], [back], [action], [overline] and
 * [actions], under it [banner], if any (COMP-124), under that [tabs], if any, a [TabRow] that stays
 * put while the list scrolls and shows the list from its top when the selection changes (COMP-266),
 * and below them a lazy list of [content], which [refresh], if given, lets the user pull down to
 * reload, with a screen reader's action for the same on the title (COMP-290). [bottomSlot] — a FAB, or a bottom action that
 * sizes itself — is drawn over the list in the bottom end corner, `spacing.lg` from both edges.
 * For a collection of like items browsed top to bottom and acted on one at a time.
 */
@Composable
public fun ListLayout(
    title: String,
    modifier: Modifier = Modifier,
    back: ScreenHeaderBack? = null,
    action: ScreenHeaderAction? = null,
    bottomSlot: (@Composable () -> Unit)? = null,
    overline: String? = null,
    actions: List<ScreenHeaderAction> = emptyList(),
    banner: ScreenBanner? = null,
    tabs: ScreenTabs? = null,
    refresh: ScreenRefresh? = null,
    content: LazyListScope.() -> Unit,
) {
    if (refresh != null) requireLabel(refresh.actionLabel, "a ScreenRefresh's actionLabel")
    ScreenBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeaderRow(
                title = title,
                modifier = Modifier,
                back = back,
                action = action,
                overline = overline,
                actions = actions,
                titleActions = refreshTitleActions(refresh),
            )
            LayoutBanner(banner)
            if (tabs != null) TabRow(tabs.labels, tabs.selectedIndex, tabs.onSelect)
            PullableList(refresh, Modifier.weight(1f).fillMaxWidth()) {
                // A new tab is another view: its list starts at the top, with a scroll state of its own (COMP-266).
                key(tabs?.selectedIndex) {
                    LazyColumn(modifier = Modifier.fillMaxSize(), content = content)
                }
            }
        }
        if (bottomSlot != null) {
            Box(Modifier.align(Alignment.BottomEnd).padding(ColdfrontTheme.spacing.lg)) { bottomSlot() }
        }
    }
}

/**
 * The **grid** layout (COMP-270 to COMP-274): a [ScreenHeader] of [title], [back], [overline] and
 * [actions], under it [banner], if any (COMP-124), and below them a lazy grid of [content] with as
 * many columns as fit the layout's own width at [minCellWidth] each (at least one), padded
 * `spacing.lg` and `spacing.sm` apart. A cell is the caller's: the layout draws nothing around it,
 * and an item spanning `maxLineSpan` takes a whole row. For a collection of like items seen side
 * by side and picked by sight, such as a bingo card or a profile picker. A [minCellWidth] narrower
 * than the touch target fails.
 */
@Composable
public fun GridLayout(
    title: String,
    minCellWidth: Dp,
    modifier: Modifier = Modifier,
    back: ScreenHeaderBack? = null,
    overline: String? = null,
    actions: List<ScreenHeaderAction> = emptyList(),
    banner: ScreenBanner? = null,
    content: LazyGridScope.() -> Unit,
) {
    require(minCellWidth >= SIZE_TOUCH_TARGET.dp) {
        "a GridLayout's minCellWidth must be at least the ${SIZE_TOUCH_TARGET}dp touch target, not $minCellWidth"
    }
    val spacing = ColdfrontTheme.spacing
    ScreenBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(title = title, back = back, overline = overline, actions = actions)
            LayoutBanner(banner)
            // Adaptive: the count follows the grid's own width, so beside a rail it is the width left (COMP-271).
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minCellWidth),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                content = content,
            )
        }
    }
}

/**
 * The **full-bleed** layout (COMP-122): a free composition with no header and no list. [content]
 * fills the area inside the system bars and places its parts with `align`. For a screen that is
 * one focal element, such as a running countdown.
 */
@Composable
public fun FullBleedLayout(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    ScreenBackground(modifier, content)
}

/**
 * The **form** layout (COMP-123): a [ScreenHeader] when [headerTitle] is given, [content] centred
 * both ways below it and [banner], if any (COMP-124), and one [PrimaryButton] of [primaryActionText] at the bottom. For a screen
 * that asks the user to read or confirm something and take exactly one next step. A [headerBack],
 * [headerAction], [headerOverline] or [headerActions] without a [headerTitle] fails: there is no
 * header to put it in.
 */
@Composable
public fun FormLayout(
    primaryActionText: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    headerTitle: String? = null,
    headerBack: ScreenHeaderBack? = null,
    headerAction: ScreenHeaderAction? = null,
    primaryActionEnabled: Boolean = true,
    headerOverline: String? = null,
    headerActions: List<ScreenHeaderAction> = emptyList(),
    banner: ScreenBanner? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    require(headerTitle != null || (headerBack == null && headerAction == null && headerOverline == null && headerActions.isEmpty())) {
        "a FormLayout's headerBack, headerAction, headerOverline and headerActions need a headerTitle: " +
            "without one there is no header"
    }
    val spacing = ColdfrontTheme.spacing
    ScreenBackground(modifier) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (headerTitle != null) {
                ScreenHeader(
                    title = headerTitle,
                    back = headerBack,
                    action = headerAction,
                    overline = headerOverline,
                    actions = headerActions,
                )
            }
            LayoutBanner(banner)
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                content = content,
            )
            PrimaryButton(
                text = primaryActionText,
                onClick = onPrimaryAction,
                modifier = Modifier.padding(spacing.lg),
                enabled = primaryActionEnabled,
            )
        }
    }
}

/**
 * COMP-124: a layout's [banner], if any, under its header and above its content, padded
 * `spacing.lg` at the sides and `spacing.sm` above and below. Not part of the list, so it does not
 * scroll; no inset of its own.
 */
@Composable
private fun LayoutBanner(banner: ScreenBanner?) {
    if (banner == null) return
    val spacing = ColdfrontTheme.spacing
    Banner(
        text = banner.text,
        modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
        tone = banner.tone,
        action = banner.action,
    )
}

/** COMP-120: `bg` over the whole space, and [content] inside the system bars, which it consumes. */
@Composable
private fun ScreenBackground(modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColdfrontTheme.colors.bg)
            .systemBarsPadding(),
        content = content,
    )
}
