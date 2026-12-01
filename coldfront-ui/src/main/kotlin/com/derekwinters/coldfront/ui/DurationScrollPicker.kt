package com.derekwinters.coldfront.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Duration entry (COMP-090 to COMP-095, docs/spec/components.md): a flick-scrub drum for [minutes]
 * and one for [seconds], joined by a fixed `:`, in `NumericRole.Inline`. The values given are the
 * drums' centre rows; a drum reports to [onDurationChange] only once the user has scrolled it and it
 * has settled, with the other unit's current value, so a picker shown and dismissed untouched
 * changes nothing. A drum stops at the ends of its range, and a value the caller changes moves it.
 * Each drum is one adjustable node for a screen reader, named [minutesDescription] or
 * [secondsDescription]; neither may be blank.
 */
@Composable
public fun DurationScrollPicker(
    minutes: Int,
    seconds: Int,
    onDurationChange: (minutes: Int, seconds: Int) -> Unit,
    minutesDescription: String,
    secondsDescription: String,
    modifier: Modifier = Modifier,
    minutesRange: IntRange = 0..59,
    secondsRange: IntRange = 0..59,
    enabled: Boolean = true,
) {
    requireLabel(minutesDescription, "a duration picker drum's description")
    requireLabel(secondsDescription, "a duration picker drum's description")
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        NumberDrum(minutes, minutesRange, minutesDescription, enabled) { onDurationChange(it, seconds) }
        NumericText(
            text = ":",
            role = NumericRole.Inline,
            modifier = Modifier.width(ColdfrontTheme.spacing.lg),
            color = ColdfrontTheme.colors.fg.forState(enabled),
            textAlign = TextAlign.Center,
        )
        NumberDrum(seconds, secondsRange, secondsDescription, enabled) { onDurationChange(minutes, it) }
    }
}

/**
 * A drum of [range]'s numbers, each row its value as two digits: the duration picker's two and the
 * time picker's minutes and 24-hour hours. [value] outside [range] shows at the nearer end (COMP-093).
 */
@Composable
internal fun NumberDrum(
    value: Int,
    range: IntRange,
    description: String,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
) {
    ScrollDrum(
        count = range.last - range.first + 1,
        index = value.coerceIn(range) - range.first,
        first = range.first,
        label = { (range.first + it).toString().padStart(2, '0') },
        spoken = { (range.first + it).toString() },
        description = description,
        enabled = enabled,
        width = SIZE_PICKER_DRUM_WIDTH.dp,
        onIndexChange = { onValueChange(range.first + it) },
    )
}

/** How many rows a drum shows: the centre row and one either side (COMP-090). */
private const val VISIBLE_ROWS = 3

/** A row one row or more from the centre is drawn at this fraction of its size (COMP-091). */
private const val DISTANT_SCALE = 0.7f

/**
 * The centre of a drum's viewport, in the coordinates of [LazyListLayoutInfo.visibleItemsInfo]'s
 * offsets. Those are measured from the end of the top content padding, so the centre is the midpoint
 * of the viewport's start (negative by that padding) and end, not half its height, which lands one
 * row low (Interval Trainer's #133).
 */
private fun LazyListLayoutInfo.viewportCentre(): Float = (viewportStartOffset + viewportEndOffset) / 2f

/** The index of the row nearest the drum's centre, or null before the first layout. */
private fun LazyListState.centredIndex(): Int? {
    val centre = layoutInfo.viewportCentre()
    return layoutInfo.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - centre) }?.index
}

/**
 * One drum of [count] rows, [index] the row on show (COMP-090 to COMP-095, COMP-245, COMP-246):
 * every scroll picker's drums. Row `i` draws [label] of `i`; to accessibility services the drum is
 * one adjustable node, named [description], saying [spoken] of the row on show, with range
 * information running from [first] for row 0. The row drawn as selected and the row reported as
 * selected are measured from the same [viewportCentre], a report follows only a scroll that ends or
 * a set-progress action, never the drum appearing, and a drum left on a row the caller did not take
 * moves back to [index].
 */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun ScrollDrum(
    count: Int,
    index: Int,
    first: Int,
    label: (Int) -> String,
    spoken: (Int) -> String,
    description: String,
    enabled: Boolean,
    width: Dp,
    onIndexChange: (Int) -> Unit,
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = index)
    val rowHeight = SIZE_PICKER_ROW.dp
    val rowHeightPx = with(LocalDensity.current) { rowHeight.toPx() }
    // The latest row and callback, not the ones captured when the effect below launched: a callback
    // closes over the other drums' current units, and a stale one would write those back.
    val currentIndex by rememberUpdatedState(index)
    val currentOnIndexChange by rememberUpdatedState(onIndexChange)
    // Only a row other than the one on show is the user's choice: settling back where it was, or
    // where the caller just moved the drum, is not.
    val report = { settled: Int -> if (settled != currentIndex) currentOnIndexChange(settled) }
    // Counts the scrolls that ended, so the effect below runs after each, even when the caller kept
    // its value and the index did not change (COMP-246).
    var settles by remember { mutableIntStateOf(0) }

    LaunchedEffect(listState, count) {
        snapshotFlow { listState.isScrollInProgress }
            // The first emission is the drum appearing, not a scroll ending.
            .drop(1)
            .filter { inProgress -> !inProgress }
            .collect {
                listState.centredIndex()?.let { report(it) }
                settles++
            }
    }
    // COMP-094, COMP-246: the drum shows the caller's row, whether the caller moved it or did not
    // take the row the user left it on; neither reports.
    LaunchedEffect(index, settles) {
        val centred = listState.centredIndex()
        if (centred != null && centred != index) listState.scrollToItem(index)
    }

    LazyColumn(
        state = listState,
        flingBehavior = rememberSnapFlingBehavior(listState),
        modifier = Modifier
            .width(width)
            .height(rowHeight * VISIBLE_ROWS)
            .semantics {
                contentDescription = description
                stateDescription = spoken(index)
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = (first + index).toFloat(),
                    range = first.toFloat()..(first + count - 1).toFloat(),
                    steps = (count - 2).coerceAtLeast(0),
                )
                if (enabled) {
                    setProgress { asked ->
                        report((asked.roundToInt() - first).coerceIn(0, count - 1))
                        true
                    }
                } else {
                    disabled()
                }
            },
        contentPadding = PaddingValues(vertical = rowHeight * (VISIBLE_ROWS / 2)),
        userScrollEnabled = enabled,
    ) {
        // `items(count)`, not the inline `itemsIndexed`, whose inlined key handling no drum uses.
        items(count) { row ->
            // COMP-091: full size and opacity at the centre, easing linearly to
            // opacity.picker-distant and DISTANT_SCALE one row away. Read in composition, so the
            // row recomposes as the drum scrolls.
            val layoutInfo = listState.layoutInfo
            val centre = layoutInfo.viewportCentre()
            val itemCentre = layoutInfo.visibleItemsInfo.firstOrNull { it.index == row }?.let { it.offset + it.size / 2f } ?: centre
            val near = 1f - (abs(itemCentre - centre) / rowHeightPx).coerceIn(0f, 1f)
            val alpha = OPACITY_PICKER_DISTANT + (1f - OPACITY_PICKER_DISTANT) * near
            val scale = DISTANT_SCALE + (1f - DISTANT_SCALE) * near
            Box(
                modifier = Modifier.fillMaxWidth().height(rowHeight),
                contentAlignment = Alignment.Center,
            ) {
                NumericText(
                    text = label(row),
                    role = NumericRole.Inline,
                    // The layer before the semantics, so the row's bounds are the scaled ones.
                    modifier = Modifier
                        .graphicsLayer {
                            this.alpha = alpha
                            scaleX = scale
                            scaleY = scale
                        }
                        .semantics { invisibleToUser() },
                    color = ColdfrontTheme.colors.fg.forState(enabled),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
