package com.derekwinters.coldfront.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * A slider over the whole numbers of [range] (COMP-280 to COMP-284, docs/spec/components.md), such
 * as a replay's move: a track as wide as it is allowed, `accent` up to an `accent` round thumb at
 * [value]'s stop and the input resting fill after it (`chip` on a screen, `bg` in a card or a
 * dialog), in a row a touch target high.
 *
 * A press reports the stop nearest it to [onValueChange], and a drag along the slider reports each
 * new stop under the finger as it reaches it; nothing is reported when the finger lifts, when the
 * slider is shown, or for the stop it is already drawing. The slider draws [value] and nothing
 * else. To a screen reader it is one node named by [contentDescription], saying its value as the
 * number, which increment and decrement move by one. [range] must hold at least two numbers,
 * [value] must be in it and [contentDescription] must not be blank. Drawn with Compose Foundation,
 * not Material's `Slider`.
 */
@Composable
public fun Slider(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    require(range.first < range.last) { "a slider's range must hold at least two whole numbers, not $range" }
    require(value in range) { "a slider's value must be in its range: $value is not in $range" }
    requireLabel(contentDescription, "a slider's contentDescription")
    val accent = ColdfrontTheme.colors.accent
    val rest = inputRestingFill()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val first = range.first
    val last = range.last
    val current by rememberUpdatedState(value)
    val report by rememberUpdatedState(onValueChange)
    val label = contentDescription
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SIZE_TOUCH_TARGET.dp)
            .semantics(mergeDescendants = true) {
                this.contentDescription = label
                stateDescription = value.toString()
                progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), first.toFloat()..last.toFloat(), steps = last - first - 1)
                setProgress { target ->
                    val stop = target.roundToInt().coerceIn(first, last)
                    if (stop != value) onValueChange(stop)
                    stop != value
                }
            }
            .pointerInput(first, last, rtl) {
                val inset = SIZE_SLIDER_THUMB.dp.toPx() / 2
                fun stopAt(x: Float): Int {
                    val along = ((x - inset) / (size.width - 2 * inset)).coerceIn(0f, 1f)
                    val fraction = if (rtl) 1f - along else along
                    return first + (fraction * (last - first)).roundToInt()
                }
                awaitEachGesture {
                    // COMP-282: a stop is reported when it differs from the last one this gesture
                    // reported, or at first from the value drawn when the finger went down; the
                    // caller's value may not have come back between two pointer events.
                    val down = awaitFirstDown()
                    var reported = current
                    val offer = { stop: Int -> if (stop != reported) { reported = stop; report(stop) } }
                    down.consume()
                    offer(stopAt(down.position.x))
                    val moved = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    if (moved != null) {
                        offer(stopAt(moved.position.x))
                        horizontalDrag(moved.id) { change ->
                            change.consume()
                            offer(stopAt(change.position.x))
                        }
                    }
                }
            }
            .drawBehind {
                val inset = SIZE_SLIDER_THUMB.dp.toPx() / 2
                val trackHeight = SIZE_SLIDER_TRACK_HEIGHT.dp.toPx()
                val length = size.width - 2 * inset
                val fraction = (value - first).toFloat() / (last - first)
                val thumbX = inset + length * (if (rtl) 1f - fraction else fraction)
                val top = center.y - trackHeight / 2
                val corners = CornerRadius(trackHeight / 2)
                drawRoundRect(rest, Offset(inset, top), Size(length, trackHeight), corners)
                val activeStart = if (rtl) thumbX else inset
                val activeEnd = if (rtl) size.width - inset else thumbX
                drawRoundRect(accent, Offset(activeStart, top), Size(activeEnd - activeStart, trackHeight), corners)
                drawCircle(accent, radius = inset, center = Offset(thumbX, center.y))
            },
    )
}
