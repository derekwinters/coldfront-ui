package com.derekwinters.coldfront.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import kotlin.math.abs

/**
 * Colours no brand uses, one per role a control draws with, so a test can tell from a pixel which
 * role it came from (COMP-024). `destructive` is a magenta on which `bg` contrasts more than `fg`,
 * so COMP-006's ink rule is visible.
 */
internal val TestColors = ColdfrontColors(
    bg = Color(0xFF202020),
    fg = Color(0xFFE0E0E0),
    dim = Color(0xFF808080),
    line = Color(0xFF00FF00),
    chip = Color(0xFF0000FF),
    accent = Color(0xFFFF0000),
    onAccent = Color(0xFFFFFF00),
    recovery = Color(0xFF00FFFF),
    neutral = Color(0xFF404040),
    destructive = Color(0xFFFF00FF),
    ideal = Color(0xFF606060),
    success = Color(0xFF008000),
    warning = Color(0xFFFFA500),
    points = Color(0xFFFFD700),
)

/** A 24dp icon that fills its whole box, so the pixel at its centre is exactly its tint. */
internal val SquareIcon: ImageVector = ImageVector.Builder("Square", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(0f, 0f); lineTo(24f, 0f); lineTo(24f, 24f); lineTo(0f, 24f); close()
    }
    .build()

/** A plus sign, for the components sheet. */
internal val PlusIcon: ImageVector = ImageVector.Builder("Plus", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(11f, 5f); lineTo(13f, 5f); lineTo(13f, 11f); lineTo(19f, 11f); lineTo(19f, 13f)
        lineTo(13f, 13f); lineTo(13f, 19f); lineTo(11f, 19f); lineTo(11f, 13f); lineTo(5f, 13f)
        lineTo(5f, 11f); lineTo(11f, 11f); close()
    }
    .build()

/** A play triangle, for the components sheet. */
internal val PlayIcon: ImageVector = ImageVector.Builder("Play", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) { moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close() }
    .build()

/** A gear-less "settings" stand-in: three bars, for the components sheet. */
internal val BarsIcon: ImageVector = ImageVector.Builder("Bars", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 8f); lineTo(4f, 8f); close()
        moveTo(4f, 11f); lineTo(20f, 11f); lineTo(20f, 13f); lineTo(4f, 13f); close()
        moveTo(4f, 16f); lineTo(20f, 16f); lineTo(20f, 18f); lineTo(4f, 18f); close()
    }
    .build()

/** [color] at the disabled opacity (COMP-023) over [behind], as the screen shows it. */
internal fun disabled(color: Color, behind: Color): Color = color.copy(alpha = 0.38f).compositeOver(behind)

/** Asserts [actual] is [expected] within [tolerance] of 255 per channel (anti-aliasing, rounding). */
internal fun assertColorNear(message: String, expected: Color, actual: Color, tolerance: Int = 3) {
    val channels = listOf(
        expected.red to actual.red,
        expected.green to actual.green,
        expected.blue to actual.blue,
    )
    assertTrue(
        "$message: expected $expected, got $actual",
        channels.all { (e, a) -> abs(e - a) * 255 <= tolerance },
    )
}

/** Asserts [actual] is [expected] within half a dp, the tolerance `ui-test`'s own bounds assertions use. */
internal fun assertDpNear(message: String, expected: Dp, actual: Dp) {
    assertTrue("$message: expected $expected, got $actual", abs(expected.value - actual.value) <= 0.5f)
}

/** The pixel [x] and [y] dp from the top left of the image. */
internal fun ImageBitmap.pixelAt(x: Dp, y: Dp, density: Float): Color =
    toPixelMap()[(x.value * density).toInt(), (y.value * density).toInt()]

/** The pixel at the centre of the image. */
internal fun ImageBitmap.centre(): Color = toPixelMap()[width / 2, height / 2]

/** How many pixels of the image's middle row are not [background]: the drawn width, in px. */
internal fun ImageBitmap.drawnWidthPx(background: Color): Int {
    val pixels = toPixelMap()
    return (0 until width).count { !near(pixels[it, height / 2], background) }
}

/** How many pixels of the column [x] dp from the left are not [background]: the drawn height. */
internal fun ImageBitmap.drawnHeightPx(x: Dp, background: Color, density: Float): Int {
    val pixels = toPixelMap()
    val column = (x.value * density).toInt()
    return (0 until height).count { !near(pixels[column, it], background) }
}

private fun near(a: Color, b: Color): Boolean = isNear(a, b, tolerance = 8)

/** Whether [a] and [b] are within [tolerance] of 255 on every channel. */
internal fun isNear(a: Color, b: Color, tolerance: Int): Boolean =
    abs(a.red - b.red) * 255 <= tolerance && abs(a.green - b.green) * 255 <= tolerance &&
        abs(a.blue - b.blue) * 255 <= tolerance

/**
 * The node as drawn: its root view drawn into a bitmap and cropped to the node's bounds, as
 * Roborazzi captures. `captureToImage` waits for a frame Robolectric never posts, so it times out.
 */
internal fun SemanticsNodeInteraction.captureNode(): ImageBitmap {
    val node = fetchSemanticsNode()
    val view = (node.root as ViewRootForTest).view
    val whole = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    view.draw(Canvas(whole))
    val bounds = node.boundsInRoot
    return Bitmap.createBitmap(
        whole,
        bounds.left.toInt(),
        bounds.top.toInt(),
        bounds.width.toInt(),
        bounds.height.toInt(),
    ).asImageBitmap()
}

/** The tolerance `ui-test`'s own bounds assertions use. */
private val TouchTolerance = 0.5.dp

/**
 * Asserts the node's touch bounds (`SemanticsNode.touchBoundsInRoot`) and its layout bounds are at
 * least [min] in both directions (COMP-022): the target is laid out, not only extended for touch.
 */
internal fun SemanticsNodeInteraction.assertTouchTargetAtLeast(min: Dp) {
    val node = fetchSemanticsNode()
    with(node.layoutInfo.density) {
        val touch = node.touchBoundsInRoot
        val layout = node.boundsInRoot
        for ((name, px) in listOf(
            "touch width" to touch.width, "touch height" to touch.height,
            "layout width" to layout.width, "layout height" to layout.height,
        )) {
            assertTrue("$name ${px.toDp()} is below $min", px.toDp() >= min - TouchTolerance)
        }
    }
}

/**
 * Composing [content] inside a theme of [TestColors] fails with an IllegalArgumentException whose
 * message mentions [mentioning] (COMP-013, COMP-052, COMP-062, COMP-064, COMP-074, COMP-083, COMP-095).
 */
internal fun ComposeContentTestRule.assertFailsToCompose(mentioning: String, content: @Composable () -> Unit) {
    val thrown = runCatching { setContent { ColdfrontTheme(colors = TestColors) { content() } } }.exceptionOrNull()
    val cause = generateSequence(thrown) { it.cause }.firstOrNull { it is IllegalArgumentException }
    assertTrue("expected an IllegalArgumentException, got $thrown", cause != null)
    assertTrue(cause!!.message.orEmpty(), cause.message.orEmpty().contains(mentioning))
}

/** The style the text node showing [text] was laid out in: what it rendered. */
internal fun ComposeContentTestRule.textStyleOf(text: String): TextStyle {
    val results = mutableListOf<TextLayoutResult>()
    onNodeWithText(text, useUnmergedTree = true)
        .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
    return results.single().layoutInput.style
}

/** Whether any pixel in the [x] by [y] dp window of the image is within [tolerance] of [color]. */
internal fun ImageBitmap.anyPixelNear(color: Color, x: IntRange, y: IntRange, density: Float, tolerance: Int): Boolean {
    val pixels = toPixelMap()
    return x.any { px -> y.any { py -> isNear(pixels[(px * density).toInt(), (py * density).toInt()], color, tolerance) } }
}
