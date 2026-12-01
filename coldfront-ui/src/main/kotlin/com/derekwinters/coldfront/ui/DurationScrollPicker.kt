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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
        ScrollDrum(minutes, minutesRange, minutesDescription, enabled) { onDurationChange(it, seconds) }
        NumericText(
            text = ":",
            role = NumericRole.Inline,
            modifier = Modifier.width(ColdfrontTheme.spacing.lg),
            color = ColdfrontTheme.colors.fg.forState(enabled),
            textAlign = TextAlign.Center,
        )
        ScrollDrum(seconds, secondsRange, secondsDescription, enabled) { onDurationChange(minutes, it) }
    }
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
 * One drum of [range]'s values (COMP-090 to COMP-095). The row drawn as selected and the row
 * reported as selected are measured from the same [viewportCentre], and a report follows only a
 * scroll that ends, never the drum appearing.
 */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ScrollDrum(
    value: Int,
    range: IntRange,
    description: String,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
) {
    val shown = value.coerceIn(range)
    val index = shown - range.first
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = index)
    val rowHeight = SIZE_PICKER_ROW.dp
    val rowHeightPx = with(LocalDensity.current) { rowHeight.toPx() }
    // The latest value and callback, not the ones captured when the effect below launched: the
    // callback closes over the other drum's current unit, and a stale one would write that back.
    val currentShown by rememberUpdatedState(shown)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    // Only a value other than the one on show is the user's choice: settling back where it was, or
    // where the caller just moved the drum, is not.
    val report = { settled: Int -> if (settled != currentShown) currentOnValueChange(settled) }
    val values = remember(range) { range.toList() }

    LaunchedEffect(listState, range) {
        snapshotFlow { listState.isScrollInProgress }
            // The first emission is the drum appearing, not a scroll ending.
            .drop(1)
            .filter { inProgress -> !inProgress }
            .collect { listState.centredIndex()?.let { report(range.first + it) } }
    }
    // COMP-094: a value the caller changes moves the drum, and reports nothing.
    LaunchedEffect(index) {
        val centred = listState.centredIndex()
        if (centred != null && centred != index) listState.scrollToItem(index)
    }

    LazyColumn(
        state = listState,
        flingBehavior = rememberSnapFlingBehavior(listState),
        modifier = Modifier
            .width(SIZE_PICKER_DRUM_WIDTH.dp)
            .height(rowHeight * VISIBLE_ROWS)
            .semantics {
                contentDescription = description
                stateDescription = shown.toString()
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = shown.toFloat(),
                    range = range.first.toFloat()..range.last.toFloat(),
                    steps = (range.last - range.first - 1).coerceAtLeast(0),
                )
                if (enabled) {
                    setProgress { asked ->
                        report(asked.roundToInt().coerceIn(range))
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
        items(values.size) { row ->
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
                    text = values[row].toString().padStart(2, '0'),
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
