package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A progress ring (COMP-150 to COMP-155, docs/spec/components.md): a `chip` track
 * `size.progress-ring.diameter` across with a clockwise arc from 12 o'clock in the colour role
 * [arcRole] names (`accent` by default), [fraction] of the circle clamped to 0 to 1, and [content]
 * centred inside.
 *
 * With an [outerFraction], a thinner `line` ring just outside carries a clockwise `ideal` arc of
 * that fraction, and a short `dim` tick outside it at each of [outerTicks] (fractions of the
 * circle, 0 at 12 o'clock). The ring keeps its size and the component grows around it. Ticks need
 * an outer ring, and neither fraction may be NaN. The component reports [fraction], clamped, as
 * its progress.
 *
 * Those sizes are the default (COMP-156): given another size by [modifier] or a parent's bounds,
 * the ring draws to fit its smaller side, centred, with the same stroke widths.
 */
@Composable
public fun ProgressRing(
    fraction: Float,
    modifier: Modifier = Modifier,
    outerFraction: Float? = null,
    outerTicks: List<Float> = emptyList(),
    arcRole: ArcRole = ArcRole.Accent,
    content: @Composable BoxScope.() -> Unit,
) {
    require(!fraction.isNaN()) { "a progress ring's fraction must be a number, not NaN" }
    require(outerFraction?.isNaN() != true) { "a progress ring's outerFraction must be a number, not NaN" }
    require(outerFraction != null || outerTicks.isEmpty()) {
        "outerTicks are drawn on the outer ring: they need an outerFraction"
    }
    val colors = ColdfrontTheme.colors
    val inner = fraction.coerceIn(0f, 1f)
    val outer = outerFraction?.coerceIn(0f, 1f)
    // COMP-151: the room the outer ring and its ticks take on each side of the ring.
    val room = if (outer == null) 0 else SIZE_PROGRESS_RING_OUTER_GAP + BORDER_PROGRESS_RING_OUTER_WIDTH + SIZE_PROGRESS_RING_TICK_LENGTH
    Box(
        modifier = modifier
            .size((SIZE_PROGRESS_RING_DIAMETER + room * 2).dp)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(inner, 0f..1f) }
            .drawBehind {
                // COMP-156: the ring fits the bounds it is laid out at; only its diameter follows them.
                val edge = size.minDimension / 2 - room.dp.toPx()
                val stroke = BORDER_PROGRESS_RING_WIDTH.dp.toPx()
                ring(edge - stroke / 2, stroke, colors.chip, arcRole.color(colors), inner)
                if (outer != null) {
                    val outerStroke = BORDER_PROGRESS_RING_OUTER_WIDTH.dp.toPx()
                    val outerInside = edge + SIZE_PROGRESS_RING_OUTER_GAP.dp.toPx()
                    ring(outerInside + outerStroke / 2, outerStroke, colors.line, colors.ideal, outer)
                    val from = outerInside + outerStroke
                    val to = from + SIZE_PROGRESS_RING_TICK_LENGTH.dp.toPx()
                    outerTicks.forEach { tick ->
                        val angle = 2 * PI * tick - PI / 2
                        val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                        drawLine(
                            color = colors.dim,
                            start = center + direction * from,
                            end = center + direction * to,
                            strokeWidth = BORDER_PROGRESS_RING_TICK_WIDTH.dp.toPx(),
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * A [track] circle of stroke [stroke] whose centre line is [radius] from the centre, and over it a
 * clockwise [arc] from 12 o'clock with round caps, [fraction] of the circle. An empty fraction draws
 * no arc: a round cap on a zero-length arc would draw a dot.
 */
private fun DrawScope.ring(radius: Float, stroke: Float, track: Color, arc: Color, fraction: Float) {
    drawCircle(color = track, radius = radius, center = center, style = Stroke(width = stroke))
    if (fraction > 0f) {
        drawArc(
            color = arc,
            startAngle = -90f,
            sweepAngle = 360f * fraction,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

/** The colour role a [ProgressRing]'s arc is drawn in (COMP-154). */
public enum class ArcRole {
    /** `accent`, the default. */
    Accent,

    /** `recovery`. */
    Recovery,

    /** `neutral`. */
    Neutral,
    ;

    internal fun color(colors: ColdfrontColors): Color = when (this) {
        Accent -> colors.accent
        Recovery -> colors.recovery
        Neutral -> colors.neutral
    }
}
