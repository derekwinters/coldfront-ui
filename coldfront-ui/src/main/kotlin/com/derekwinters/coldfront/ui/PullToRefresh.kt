package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A list that can be pulled to refresh, which `ListLayout` takes as its `refresh` (COMP-290 to
 * COMP-295, docs/spec/components.md §28). [refreshing] is the caller's: whether a refresh it
 * started is still running, which the layout shows as a spinner over the top of the list. A pull
 * past the threshold reports to [onRefresh] when the finger lifts, unless [refreshing]; the layout
 * never refreshes, stops or shows anything on its own. [actionLabel] names the same refresh as an
 * action a screen reader offers on the header's title ("Refresh games"); it must not be blank.
 */
public class ScreenRefresh(
    public val refreshing: Boolean,
    public val onRefresh: () -> Unit,
    public val actionLabel: String,
)

/** COMP-295: the title's custom action for [refresh], none while it is refreshing or absent. */
internal fun refreshTitleActions(refresh: ScreenRefresh?): List<CustomAccessibilityAction> =
    if (refresh == null || refresh.refreshing) {
        emptyList()
    } else {
        listOf(CustomAccessibilityAction(refresh.actionLabel) { refresh.onRefresh(); true })
    }

/**
 * COMP-291 to COMP-294: [list], clipped to [modifier]'s bounds, and with [refresh] the pull and
 * its indicator over the top of it. Without [refresh] it is the list alone, in the same place in
 * the composition, so the list keeps its state when `refresh` comes and goes.
 */
@Composable
internal fun PullableList(refresh: ScreenRefresh?, modifier: Modifier, list: @Composable () -> Unit) {
    val density = LocalDensity.current
    val threshold = with(density) { SIZE_PULL_REFRESH_THRESHOLD.dp.toPx() }
    val disc = with(density) { SIZE_PULL_REFRESH_INDICATOR.dp.roundToPx() }
    val refreshing by rememberUpdatedState(refresh?.refreshing ?: false)
    val onRefresh by rememberUpdatedState(refresh?.onRefresh ?: {})
    val thresholdPx by rememberUpdatedState(threshold)
    val connection = remember { PullConnection({ refreshing }, { onRefresh() }, { thresholdPx }) }
    Box(modifier.clipToBounds().then(if (refresh != null) Modifier.nestedScroll(connection) else Modifier)) {
        list()
        if (refresh != null && (refresh.refreshing || connection.pull > 0f)) {
            RefreshIndicator(
                progress = connection.pull / threshold,
                refreshing = refresh.refreshing,
                // COMP-293: the disc's bottom edge is the pull below the list's top, or a full pull's while refreshing.
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, (if (refreshing) thresholdPx else connection.pull).roundToInt() - disc) },
            )
        }
    }
}

/**
 * COMP-291 and COMP-292: a drag the list does not take at its top pulls by half of it, up to the
 * threshold; a drag back up undoes the pull before the list scrolls; lifting the finger at the
 * threshold reports once. Only a finger pulls, and nothing pulls while refreshing.
 */
private class PullConnection(
    private val refreshing: () -> Boolean,
    private val onRefresh: () -> Unit,
    private val threshold: () -> Float,
) : NestedScrollConnection {

    var pull by mutableFloatStateOf(0f)
        private set

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y >= 0f || pull <= 0f) return Offset.Zero
        val taken = max(available.y, -pull / PULL_PER_FINGER)
        pull = max(0f, pull + taken * PULL_PER_FINGER)
        return Offset(0f, taken)
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y <= 0f || refreshing()) return Offset.Zero
        pull = min(threshold(), pull + available.y * PULL_PER_FINGER)
        return Offset(0f, available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (pull <= 0f) return Velocity.Zero
        val armed = pull >= threshold()
        pull = 0f
        if (armed && !refreshing()) onRefresh()
        return available
    }
}

/** COMP-291: the pull is half the finger's travel, Material's drag multiplier. Behaviour, not a token. */
private const val PULL_PER_FINGER = 0.5f

/**
 * COMP-293: the indicator, a `chip` disc `size.pull-refresh.indicator` across with a `dim` outline,
 * around a ring inset `spacing.xs`: the [LoadingSpinner] while [refreshing], otherwise an `accent`
 * arc [progress] of the way round from 12 o'clock over a track. The disc is a `chip` surface, so
 * the track is `bg`. Drawn alone by the pull-to-refresh sheets.
 */
@Composable
internal fun RefreshIndicator(progress: Float, refreshing: Boolean, modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    Box(
        modifier = modifier
            .size(SIZE_PULL_REFRESH_INDICATOR.dp)
            .clip(CircleShape)
            .background(colors.chip)
            .border(BORDER_PULL_REFRESH_WIDTH.dp, colors.dim, CircleShape)
            .padding(ColdfrontTheme.spacing.xs),
    ) {
        CompositionLocalProvider(LocalOnChipSurface provides true) {
            if (refreshing) LoadingSpinner(Modifier.fillMaxSize()) else PullRing(progress)
        }
    }
}

/** COMP-293: the spinner's ring, held still, its arc [progress] of the circle from 12 o'clock. */
@Composable
private fun PullRing(progress: Float) {
    val accent = ColdfrontTheme.colors.accent
    val track = inputRestingFill()
    Box(
        Modifier.fillMaxSize().drawBehind {
            val stroke = BORDER_LOADING_SPINNER_WIDTH.dp.toPx()
            val radius = size.minDimension / 2 - stroke / 2
            drawCircle(color = track, radius = radius, center = center, style = Stroke(width = stroke))
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        },
    )
}
