package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * `ProgressRing` (docs/spec/components.md, COMP-150 to COMP-153), inside a theme of [TestColors]
 * (COMP-024). The geometry is read from pixels probed at an angle (clockwise from 12 o'clock) and
 * a distance from the centre: the ring's stroke runs from 98 to 110dp out, its centre line at 104;
 * the outer ring's from 114 to 118, its centre line at 116; a tick from 118 to 122. Laid out at
 * Interval Trainer's 176dp (COMP-156), the ring's stroke runs from 76 to 88dp out, its centre line
 * at 82; with an outer ring, the ring's from 64 to 76, the outer ring's from 80 to 84 and a tick
 * from 84 to 88.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class ProgressRingTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(
        fraction: Float,
        outerFraction: Float? = null,
        outerTicks: List<Float> = emptyList(),
        arcRole: ArcRole? = null,
        size: Modifier = Modifier,
        parent: Modifier = Modifier,
        content: @Composable () -> Unit = {},
    ) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.bg).padding(16.dp)) {
                    Box(parent) {
                        val modifier = Modifier.testTag(RING).then(size)
                        if (arcRole == null) {
                            ProgressRing(fraction, modifier, outerFraction, outerTicks) { content() }
                        } else {
                            ProgressRing(fraction, modifier, outerFraction, outerTicks, arcRole) { content() }
                        }
                    }
                }
            }
        }
    }

    private fun ring(): ImageBitmap = composeRule.onNodeWithTag(RING).captureNode()

    /** The pixel [degrees] clockwise from 12 o'clock and [radius] dp from the centre of [image]. */
    private fun ImageBitmap.at(degrees: Double, radius: Double): Color {
        val angle = degrees * PI / 180
        val x = width / 2.0 / density + radius * sin(angle)
        val y = height / 2.0 / density - radius * cos(angle)
        return pixelAt(x.dp, y.dp, density)
    }

    private fun assertAt(image: ImageBitmap, degrees: Double, radius: Double, expected: Color, what: String) =
        assertColorNear("$what at ${degrees}° and ${radius}dp", expected, image.at(degrees, radius))

    // COMP-150
    @Test
    fun theRingIsTheDiameterSquare() {
        show(0.5f)
        composeRule.onNodeWithTag(RING).assertWidthIsEqualTo(220.dp).assertHeightIsEqualTo(220.dp)
    }

    // COMP-150: a quarter runs from 12 to 3 o'clock; the rest of the circle, and the quarter before
    // 12 o'clock (which a counter-clockwise arc would fill), is the track.
    @Test
    fun theArcRunsClockwiseFromTwelve() {
        show(0.25f)
        val image = ring()
        for (degrees in listOf(15.0, 45.0, 75.0)) assertAt(image, degrees, 104.0, colors.accent, "arc")
        for (degrees in listOf(120.0, 180.0, 225.0, 270.0, 315.0)) assertAt(image, degrees, 104.0, colors.chip, "track")
    }

    // COMP-150: no round-cap dot at 12 o'clock.
    @Test
    fun anEmptyFractionDrawsTheTrackOnly() {
        show(0f)
        val image = ring()
        for (degrees in listOf(0.0, 90.0, 180.0, 270.0)) assertAt(image, degrees, 104.0, colors.chip, "track")
    }

    // COMP-150
    @Test
    fun aFractionAboveOneIsTheWholeCircle() {
        show(1.5f)
        val image = ring()
        for (degrees in listOf(0.0, 90.0, 180.0, 270.0, 340.0)) assertAt(image, degrees, 104.0, colors.accent, "arc")
    }

    // COMP-150
    @Test
    fun aFractionBelowZeroIsTheTrackOnly() {
        show(-0.5f)
        val image = ring()
        for (degrees in listOf(0.0, 90.0, 270.0)) assertAt(image, degrees, 104.0, colors.chip, "track")
    }

    // COMP-150: the stroke is 12dp, ending at the ring's 110dp outer edge.
    @Test
    fun theRingIsItsStrokeWideAndTheCentreIsClear() {
        show(1f)
        val image = ring()
        assertAt(image, 45.0, 108.0, colors.accent, "outer part of the stroke")
        assertAt(image, 45.0, 100.0, colors.accent, "inner part of the stroke")
        assertAt(image, 45.0, 95.0, colors.bg, "inside the ring")
        assertAt(image, 45.0, 114.0, colors.bg, "outside the ring")
        assertAt(image, 0.0, 0.0, colors.bg, "the centre")
    }

    // COMP-150
    @Test
    fun theContentIsCentred() {
        show(0.5f) { Box(Modifier.size(20.dp).testTag(CONTENT)) }
        val ring = composeRule.onNodeWithTag(RING).getUnclippedBoundsInRoot()
        val content = composeRule.onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertDpNear("x", (ring.left + ring.right) / 2, (content.left + content.right) / 2)
        assertDpNear("y", (ring.top + ring.bottom) / 2, (content.top + content.bottom) / 2)
    }

    // COMP-151: 12dp more on each side; the ring is still 110dp out, then the 4dp gap.
    @Test
    fun theOuterRingMakesTheComponentLargerAndKeepsTheRing() {
        show(1f, outerFraction = 0f)
        composeRule.onNodeWithTag(RING).assertWidthIsEqualTo(244.dp).assertHeightIsEqualTo(244.dp)
        val image = ring()
        assertAt(image, 45.0, 104.0, colors.accent, "ring")
        assertAt(image, 45.0, 108.0, colors.accent, "ring's outer part")
        assertAt(image, 45.0, 112.0, colors.bg, "gap")
        assertAt(image, 45.0, 116.0, colors.line, "outer ring")
    }

    // COMP-151
    @Test
    fun theOuterArcIsIdealOnALineTrack() {
        show(0f, outerFraction = 0.5f)
        val image = ring()
        for (degrees in listOf(30.0, 90.0, 150.0)) assertAt(image, degrees, 116.0, colors.ideal, "outer arc")
        for (degrees in listOf(210.0, 270.0, 330.0)) assertAt(image, degrees, 116.0, colors.line, "outer track")
        assertAt(image, 90.0, 120.0, colors.bg, "outside the outer ring")
    }

    // COMP-151
    @Test
    fun anEmptyOuterFractionDrawsItsTrackOnly() {
        show(0f, outerFraction = 0f)
        val image = ring()
        for (degrees in listOf(0.0, 90.0, 180.0, 270.0)) assertAt(image, degrees, 116.0, colors.line, "outer track")
    }

    // COMP-151: ticks at 3 and 9 o'clock reach from the outer ring's edge to the component's.
    @Test
    fun aTickIsADimMarkOutsideTheOuterRing() {
        show(0f, outerFraction = 0f, outerTicks = listOf(0.25f, 0.75f))
        val image = ring()
        assertAt(image, 90.0, 120.0, colors.dim, "tick")
        assertAt(image, 270.0, 120.0, colors.dim, "tick")
        assertAt(image, 90.0, 116.0, colors.line, "outer ring under the tick")
        assertAt(image, 80.0, 120.0, colors.bg, "beside the tick")
        assertAt(image, 0.0, 120.0, colors.bg, "where there is no tick")
    }

    // COMP-152
    @Test
    fun ticksWithoutAnOuterFractionFail() = composeRule.assertFailsToCompose("outerTicks") {
        ProgressRing(0.5f, outerTicks = listOf(0.5f)) {}
    }

    // COMP-152
    @Test
    fun aNaNFractionFails() = composeRule.assertFailsToCompose("fraction") {
        ProgressRing(Float.NaN) {}
    }

    // COMP-152
    @Test
    fun aNaNOuterFractionFails() = composeRule.assertFailsToCompose("outerFraction") {
        ProgressRing(0.5f, outerFraction = Float.NaN) {}
    }

    // COMP-153
    @Test
    fun theRingReportsItsClampedFractionAsProgress() {
        show(1.7f, outerFraction = 0.3f)
        val info = composeRule.onNodeWithTag(RING).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(ProgressBarRangeInfo(1f, 0f..1f), info)
    }

    // COMP-153
    @Test
    fun aFractionInsideTheRangeIsReportedAsItIs() {
        show(0.4f)
        val info = composeRule.onNodeWithTag(RING).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(ProgressBarRangeInfo(0.4f, 0f..1f), info)
    }

    // COMP-153
    @Test
    fun theContentKeepsItsOwnNodes() {
        show(0.6f) { AppText("1,470") }
        val text = composeRule.onNodeWithText("1,470").fetchSemanticsNode()
        assertFalse(SemanticsProperties.ProgressBarRangeInfo in text.config)
    }

    // COMP-154: a quarter in recovery from 12 to 3 o'clock; the rest is still the chip track.
    @Test
    fun aRecoveryArcIsRecoveryOnTheChipTrack() {
        show(0.25f, arcRole = ArcRole.Recovery)
        val image = ring()
        for (degrees in listOf(15.0, 45.0, 75.0)) assertAt(image, degrees, 104.0, colors.recovery, "recovery arc")
        for (degrees in listOf(120.0, 225.0, 315.0)) assertAt(image, degrees, 104.0, colors.chip, "track")
    }

    // COMP-154
    @Test
    fun aNeutralArcIsNeutralOnTheChipTrack() {
        show(0.25f, arcRole = ArcRole.Neutral)
        val image = ring()
        for (degrees in listOf(15.0, 45.0, 75.0)) assertAt(image, degrees, 104.0, colors.neutral, "neutral arc")
        for (degrees in listOf(120.0, 225.0, 315.0)) assertAt(image, degrees, 104.0, colors.chip, "track")
    }

    // COMP-154: passing Accent draws what leaving the role out draws.
    @Test
    fun anAccentArcIsTheDefault() {
        show(0.25f, arcRole = ArcRole.Accent)
        val image = ring()
        for (degrees in listOf(15.0, 45.0, 75.0)) assertAt(image, degrees, 104.0, colors.accent, "accent arc")
        for (degrees in listOf(120.0, 225.0, 315.0)) assertAt(image, degrees, 104.0, colors.chip, "track")
    }

    // COMP-154: the role is the inner arc's only; the outer ring is still ideal on line.
    @Test
    fun theArcRoleLeavesTheOuterRingIdealOnLine() {
        show(0.5f, outerFraction = 0.5f, arcRole = ArcRole.Recovery)
        val image = ring()
        assertAt(image, 90.0, 104.0, colors.recovery, "ring")
        assertAt(image, 90.0, 116.0, colors.ideal, "outer arc")
        assertAt(image, 270.0, 116.0, colors.line, "outer track")
    }

    // COMP-154: each role reads its own colour role from the colours it is given.
    @Test
    fun eachArcRoleNamesItsColourRole() {
        assertEquals(listOf(ArcRole.Accent, ArcRole.Recovery, ArcRole.Neutral), ArcRole.entries)
        assertEquals(colors.accent, ArcRole.Accent.color(colors))
        assertEquals(colors.recovery, ArcRole.Recovery.color(colors))
        assertEquals(colors.neutral, ArcRole.Neutral.color(colors))
    }

    // COMP-156: at Interval Trainer's 176dp the ring's outer edge meets the bounds (88dp out) and
    // the stroke keeps its 12dp, from 76 to 88.
    @Test
    fun aSmallerSizeDrawsTheRingInsideIt() {
        show(1f, size = Modifier.size(176.dp))
        composeRule.onNodeWithTag(RING).assertWidthIsEqualTo(176.dp).assertHeightIsEqualTo(176.dp)
        val image = ring()
        for (degrees in listOf(0.0, 90.0, 180.0, 270.0)) {
            assertAt(image, degrees, 86.0, colors.accent, "outer part of the stroke")
            assertAt(image, degrees, 77.0, colors.accent, "inner part of the stroke")
        }
        assertAt(image, 45.0, 82.0, colors.accent, "the stroke's centre line")
        assertAt(image, 45.0, 73.0, colors.bg, "inside the ring")
    }

    // COMP-156: a parent's smaller bounds size the ring as the caller's own size does.
    @Test
    fun aParentsSmallerBoundsDrawTheRingInsideThem() {
        show(1f, parent = Modifier.size(176.dp))
        composeRule.onNodeWithTag(RING).assertWidthIsEqualTo(176.dp).assertHeightIsEqualTo(176.dp)
        val image = ring()
        assertAt(image, 90.0, 86.0, colors.accent, "outer part of the stroke")
        assertAt(image, 90.0, 77.0, colors.accent, "inner part of the stroke")
        assertAt(image, 90.0, 73.0, colors.bg, "inside the ring")
    }

    // COMP-156: with an outer ring the ticks' outer ends meet the bounds; the gap, the outer stroke
    // and the tick keep their widths and the ring shrinks inside them, to 76dp out.
    @Test
    fun aSmallerSizeKeepsTheOuterRingAndTicksInsideIt() {
        show(1f, outerFraction = 0f, outerTicks = listOf(0.25f, 0.75f), size = Modifier.size(176.dp))
        val image = ring()
        assertAt(image, 90.0, 86.5, colors.dim, "tick")
        assertAt(image, 270.0, 86.5, colors.dim, "tick")
        assertAt(image, 45.0, 82.0, colors.line, "outer ring")
        assertAt(image, 45.0, 78.0, colors.bg, "gap")
        assertAt(image, 45.0, 74.0, colors.accent, "ring's outer part")
        assertAt(image, 45.0, 66.0, colors.accent, "ring's inner part")
        assertAt(image, 45.0, 61.0, colors.bg, "inside the ring")
    }

    // COMP-156: a larger size grows the ring, still 12dp wide: 150dp out, the stroke from 138.
    @Test
    fun aLargerSizeGrowsTheRingAndKeepsItsStroke() {
        show(1f, size = Modifier.size(300.dp))
        composeRule.onNodeWithTag(RING).assertWidthIsEqualTo(300.dp)
        val image = ring()
        assertAt(image, 45.0, 148.0, colors.accent, "outer part of the stroke")
        assertAt(image, 45.0, 140.0, colors.accent, "inner part of the stroke")
        assertAt(image, 45.0, 135.0, colors.bg, "inside the ring")
    }

    // COMP-156: a size that is not square fits the ring to its smaller side, centred.
    @Test
    fun aWideSizeFitsTheRingToItsHeight() {
        show(1f, size = Modifier.size(width = 300.dp, height = 176.dp))
        composeRule.onNodeWithTag(RING).assertWidthIsEqualTo(300.dp).assertHeightIsEqualTo(176.dp)
        val image = ring()
        for (degrees in listOf(0.0, 90.0, 180.0, 270.0)) assertAt(image, degrees, 82.0, colors.accent, "ring")
        assertAt(image, 90.0, 92.0, colors.bg, "beside the ring")
        assertAt(image, 0.0, 0.0, colors.bg, "the centre")
    }

    private companion object {
        const val RING = "ring"
        const val CONTENT = "content"
    }
}
