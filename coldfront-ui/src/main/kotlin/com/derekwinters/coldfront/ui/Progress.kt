package com.derekwinters.coldfront.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * A progress bar (COMP-190 to COMP-193, docs/spec/components.md): as wide as it is allowed,
 * `size.progress-bar.height` high with rounded ends, an `accent` indicator from the start edge
 * [fraction] of its width (clamped to 0 to 1) over a track in the fill an input rests on: `chip` on
 * a screen, `bg` in a dialog or a card. It reports [fraction], clamped, as its progress; a NaN
 * fraction fails.
 *
 * It takes no colour: a status beside the progress is said in text. Drawn with Compose Foundation,
 * not Material's `LinearProgressIndicator`.
 */
@Composable
public fun ProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    require(!fraction.isNaN()) { "a progress bar's fraction must be a number, not NaN" }
    val accent = ColdfrontTheme.colors.accent
    val track = inputRestingFill()
    val filled = fraction.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SIZE_PROGRESS_BAR_HEIGHT.dp)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(filled, 0f..1f) }
            .clip(RoundedCornerShape(percent = 50))
            .drawBehind {
                drawRect(track)
                val width = size.width * filled
                val left = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                drawRect(accent, topLeft = Offset(left, 0f), size = Size(width, size.height))
            },
    )
}

/**
 * A loading spinner (COMP-192, COMP-194 and COMP-195, docs/spec/components.md): a ring
 * `size.loading-spinner.diameter` across with a track in the fill an input rests on and an `accent`
 * quarter arc that turns clockwise once a second, from 12 o'clock when it first draws. Given another
 * size by [modifier] or a parent's bounds, it draws to fit the smaller side, centred, with the same
 * stroke. It is announced as indeterminate progress and needs no description.
 *
 * It takes no colour. Drawn with Compose Foundation, not Material's `CircularProgressIndicator`.
 */
@Composable
public fun LoadingSpinner(modifier: Modifier = Modifier) {
    val accent = ColdfrontTheme.colors.accent
    val track = inputRestingFill()
    val turn by rememberInfiniteTransition(label = "LoadingSpinner").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SPINNER_TURN_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "turn",
    )
    Box(
        modifier = modifier
            .size(SIZE_LOADING_SPINNER_DIAMETER.dp)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .drawBehind {
                // COMP-194: the ring fits the bounds it is laid out at; only its diameter follows them.
                val stroke = BORDER_LOADING_SPINNER_WIDTH.dp.toPx()
                val radius = size.minDimension / 2 - stroke / 2
                drawCircle(color = track, radius = radius, center = center, style = Stroke(width = stroke))
                drawArc(
                    color = accent,
                    startAngle = -90f + 360f * turn,
                    sweepAngle = SPINNER_ARC_DEGREES,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            },
    )
}

/** COMP-194: one whole turn of the spinner's arc, at a constant speed. Behaviour, not a token. */
private const val SPINNER_TURN_MILLIS = 1000

/** COMP-194: the spinner's arc is a quarter of the circle. Behaviour, not a token. */
private const val SPINNER_ARC_DEGREES = 90f
