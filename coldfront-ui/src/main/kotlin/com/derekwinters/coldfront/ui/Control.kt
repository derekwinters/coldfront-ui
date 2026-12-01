package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * What every control shares (COMP-020 to COMP-023, docs/spec/components.md): a target at least
 * `size.touch-target` in both directions that takes the whole click, as one `Button` node, around
 * the drawn part — [shape] filled with [fill], optionally outlined with [dashedOutline] — which
 * shows the ripple. A disabled control draws its colours at `opacity.disabled`.
 *
 * The click is on the outer target, not the drawn part, so a control drawn smaller than 48dp still
 * lays out and takes 48dp (COMP-022); the ripple is on the drawn part, so it follows its shape.
 */
@Composable
internal fun Control(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    shape: Shape,
    fill: Color,
    dashedOutline: Color?,
    ink: Color,
    drawn: Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    ControlFrame(
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        fill = fill,
        dashedOutline = dashedOutline,
        ink = ink,
        drawn = drawn,
        action = { interactions ->
            Modifier.clickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
        },
        overlay = overlay,
        content = content,
    )
}

/**
 * [Control]'s frame for any kind of input: the touch target, at least `size.touch-target` in both
 * directions, carries [action] (a click, a toggle, a selection) and its semantics, and the drawn
 * part inside it shows the ripple for the interactions [action] reports. [overlay] is drawn over
 * the drawn part in the target, unclipped by its shape: a status button's badge (COMP-229).
 */
@Composable
internal fun ControlFrame(
    modifier: Modifier,
    enabled: Boolean,
    shape: Shape,
    fill: Color,
    dashedOutline: Color?,
    ink: Color,
    drawn: Modifier,
    action: (MutableInteractionSource) -> Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val target = SIZE_TOUCH_TARGET.dp
    Box(
        modifier = modifier
            .sizeIn(minWidth = target, minHeight = target)
            .then(action(interactions)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = drawn
                .clip(shape)
                .background(fill.forState(enabled))
                .then(dashedOutline?.let { Modifier.dashedOutline(it.forState(enabled), shape) } ?: Modifier)
                .indication(interactions, ripple(color = ink)),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
        overlay()
    }
}

/**
 * Whether the content sits on a `chip` surface: true only inside [AlertDialog]'s panel and a
 * [Card], which provide it (COMP-136, COMP-184). Internal, so no screen can ask for that fill
 * outside one.
 */
internal val LocalOnChipSurface = staticCompositionLocalOf { false }

/**
 * The fill an input rests on: `chip` on a screen, `bg` on a `chip` surface such as a dialog's panel,
 * so the input is one step off what it sits on either way (COMP-136).
 */
@Composable
internal fun inputRestingFill(): Color {
    val colors = ColdfrontTheme.colors
    return if (LocalOnChipSurface.current) colors.bg else colors.chip
}

/** A description a screen reader can say: [description] must not be blank, or [what] fails. */
internal fun requireLabel(description: String, what: String) {
    require(description.isNotBlank()) { "$what must not be blank: it is all a screen reader announces" }
}

/**
 * [this] colour as a control in that state draws it: unchanged, or its alpha scaled by
 * `opacity.disabled` (COMP-023), so a transparent fill stays transparent.
 */
internal fun Color.forState(enabled: Boolean): Color = if (enabled) this else copy(alpha = alpha * OPACITY_DISABLED)

/**
 * A dashed outline of [shape] in [color], `border.dashed.*`, drawn just inside the edge so the
 * clip keeps all of it (COMP-005). Neither `Modifier.border` nor `BorderStroke` has a dashed form.
 */
private fun Modifier.dashedOutline(color: Color, shape: Shape): Modifier = drawWithContent {
    drawContent()
    val width = BORDER_DASHED_WIDTH.dp.toPx()
    val outline = shape.createOutline(Size(size.width - width, size.height - width), layoutDirection, this)
    val dashes = PathEffect.dashPathEffect(floatArrayOf(BORDER_DASHED_DASH.dp.toPx(), BORDER_DASHED_GAP.dp.toPx()))
    translate(left = width / 2, top = width / 2) {
        drawPath(Path().apply { addOutline(outline) }, color, style = Stroke(width = width, pathEffect = dashes))
    }
}
