package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `ProgressBar` (docs/spec/components.md, COMP-190 to COMP-193), inside a theme of [TestColors]
 * (COMP-024), laid out 200dp wide: 4dp high, so its middle row is 2dp down, and its rounded ends
 * are 2dp in from each side.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class ProgressBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(
        fraction: Float,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        surface: @Composable (@Composable () -> Unit) -> Unit = { it() },
    ) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                ColdfrontTheme(colors = colors) {
                    Box(Modifier.background(colors.bg).padding(16.dp)) {
                        surface { Box(Modifier.width(200.dp)) { ProgressBar(fraction, Modifier.testTag(BAR)) } }
                    }
                }
            }
        }
    }

    private fun bar(): ImageBitmap = composeRule.onNodeWithTag(BAR).captureNode()

    /** The colour in the middle row of [image], [x] dp from its left edge. */
    private fun assertAt(image: ImageBitmap, x: Double, expected: Color, what: String) =
        assertColorNear("$what at ${x}dp", expected, image.pixelAt(x.dp, 2.dp, density))

    // COMP-190
    @Test
    fun theBarIsAsWideAsAllowedAndItsHeightHigh() {
        show(0.5f)
        composeRule.onNodeWithTag(BAR).assertWidthIsEqualTo(200.dp).assertHeightIsEqualTo(4.dp)
    }

    // COMP-190: a quarter of 200dp is the first 50dp, in accent; the rest is the chip track.
    @Test
    fun theIndicatorFillsTheFractionFromTheStart() {
        show(0.25f)
        val image = bar()
        for (x in listOf(3.0, 25.0, 47.0)) assertAt(image, x, colors.accent, "indicator")
        for (x in listOf(53.0, 100.0, 197.0)) assertAt(image, x, colors.chip, "track")
    }

    // COMP-190
    @Test
    fun anEmptyFractionDrawsTheTrackOnly() {
        show(0f)
        val image = bar()
        for (x in listOf(3.0, 100.0, 197.0)) assertAt(image, x, colors.chip, "track")
    }

    // COMP-190
    @Test
    fun aFractionAboveOneFillsTheBar() {
        show(1.5f)
        val image = bar()
        for (x in listOf(3.0, 100.0, 197.0)) assertAt(image, x, colors.accent, "indicator")
    }

    // COMP-190
    @Test
    fun aFractionBelowZeroIsTheTrackOnly() {
        show(-0.5f)
        val image = bar()
        for (x in listOf(3.0, 100.0, 197.0)) assertAt(image, x, colors.chip, "track")
    }

    // COMP-190: the corners are cut by a 2dp radius, the indicator's start with them.
    @Test
    fun theEndsAreRounded() {
        show(0.5f)
        val image = bar()
        // A square corner would draw its corner pixel wholly accent (start) or chip (end); a 2dp
        // radius leaves it mostly uncovered, blended with bg by anti-aliasing.
        val start = image.pixelAt(0.dp, 0.dp, density)
        val end = image.pixelAt(199.6.dp, 0.dp, density)
        assertFalse("the start's corner pixel is $start, square", isNear(start, colors.accent, tolerance = 40))
        assertFalse("the end's corner pixel is $end, square", isNear(end, colors.chip, tolerance = 40))
        assertAt(image, 1.0, colors.accent, "the indicator's rounded start")
    }

    // COMP-190: the start edge is the right.
    @Test
    fun inARightToLeftLayoutTheIndicatorStartsAtTheRight() {
        show(0.25f, LayoutDirection.Rtl)
        val image = bar()
        for (x in listOf(153.0, 175.0, 197.0)) assertAt(image, x, colors.accent, "indicator")
        for (x in listOf(3.0, 100.0, 147.0)) assertAt(image, x, colors.chip, "track")
    }

    // COMP-191
    @Test
    fun aNaNFractionFails() = composeRule.assertFailsToCompose("fraction") { ProgressBar(Float.NaN) }

    // COMP-192: on a card the track is bg; the indicator stays accent.
    @Test
    fun inACardTheTrackIsBg() {
        show(0.25f, surface = { Card { it() } })
        val image = bar()
        assertAt(image, 25.0, colors.accent, "indicator")
        assertAt(image, 150.0, colors.bg, "track")
    }

    // COMP-192: on a dialog's panel the track is bg.
    @Test
    fun inADialogTheTrackIsBg() {
        show(0.25f, surface = { bar ->
            DialogPanel(
                title = "Syncing",
                confirmText = "Hide",
                onConfirm = {},
                onCancel = {},
                text = null,
                content = bar,
            )
        })
        val image = bar()
        assertAt(image, 25.0, colors.accent, "indicator")
        assertAt(image, 150.0, colors.bg, "track")
    }

    // COMP-193
    @Test
    fun theBarReportsItsClampedFractionAsProgress() {
        show(1.7f)
        val info = composeRule.onNodeWithTag(BAR).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(ProgressBarRangeInfo(1f, 0f..1f), info)
    }

    // COMP-193
    @Test
    fun aFractionInsideTheRangeIsReportedAsItIs() {
        show(0.4f)
        val info = composeRule.onNodeWithTag(BAR).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(ProgressBarRangeInfo(0.4f, 0f..1f), info)
    }

    // COMP-193
    @Test
    fun theBarHasNoClickActionAndNoText() {
        show(0.4f)
        val node = composeRule.onNodeWithTag(BAR).fetchSemanticsNode()
        val config = node.config
        assertFalse(hasClickAction().matches(node))
        assertFalse(SemanticsProperties.Text in config)
        assertFalse(SemanticsProperties.ContentDescription in config)
    }

    private companion object {
        const val BAR = "bar"
    }
}
