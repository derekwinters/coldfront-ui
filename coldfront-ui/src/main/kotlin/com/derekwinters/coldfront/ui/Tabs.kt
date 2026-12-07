package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A screen's tabs, which `ListLayout` draws under its header and banner (COMP-266): a [TabRow] of
 * [labels], [selectedIndex] selected, reporting a tap to [onSelect].
 */
public class ScreenTabs(
    public val labels: List<String>,
    public val selectedIndex: Int,
    public val onSelect: (Int) -> Unit,
)

/**
 * A row of two to four tabs that switch one screen between views of the same kind of thing
 * (COMP-260 to COMP-264, docs/spec/components.md §25), such as a games lobby's Active and Finished.
 * Each tab is an equal share of the row, its label `fg` on one line; the [selectedIndex] tab's label
 * is `BodyStrong` over a 3dp `accent` indicator as wide as the label, and a `line` divider runs
 * under the whole row. The row has no fill of its own.
 *
 * A tap reports the tab's index to [onSelect], the selected tab's included; the caller owns the
 * selection and shows the selected view under the row. The row holds no content, pager or swipe.
 * To a screen reader it is a selectable group of `Tab` nodes, each named by its label. No label may
 * be blank. Drawn with Compose Foundation, not Material's `TabRow`.
 */
@Composable
public fun TabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(tabs.size in 2..4) { "a tab row takes two to four tabs, not ${tabs.size}" }
    tabs.forEach { requireLabel(it, "a tab's label") }
    require(selectedIndex in tabs.indices) {
        "a tab row's selectedIndex must be one of the tabs' indices: $selectedIndex for ${tabs.size}"
    }
    Box(modifier.fillMaxWidth().height(SIZE_TOUCH_TARGET.dp)) {
        HorizontalDivider(Modifier.align(Alignment.BottomStart))
        Row(Modifier.fillMaxSize().selectableGroup()) {
            tabs.forEachIndexed { index, label ->
                Tab(label, selected = index == selectedIndex, onClick = { onSelect(index) }, Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

/** COMP-260, COMP-261, COMP-263, COMP-264: one tab, its label centred over its indicator. */
@Composable
private fun Tab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = ColdfrontTheme.colors
    Box(
        modifier = modifier
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.fg),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = ColdfrontTheme.spacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        // As wide as the label (or the indicator's minimum), so the indicator matches the label.
        Box(Modifier.width(IntrinsicSize.Max).fillMaxHeight()) {
            BasicText(
                text = label,
                modifier = Modifier.align(Alignment.Center),
                style = ColdfrontTheme.typography.style(if (selected) TextRole.BodyStrong else TextRole.Body)
                    .merge(TextStyle(color = colors.fg)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(min = SIZE_TAB_INDICATOR_MIN_WIDTH.dp)
                        .fillMaxWidth()
                        .height(SIZE_TAB_INDICATOR_HEIGHT.dp)
                        .background(colors.accent, CircleShape),
                )
            }
        }
    }
}
