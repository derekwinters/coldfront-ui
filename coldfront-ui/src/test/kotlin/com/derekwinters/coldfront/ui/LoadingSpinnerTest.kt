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
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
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
 * `LoadingSpinner` (docs/spec/components.md, COMP-192, COMP-194 and COMP-195), inside a theme of
 * [TestColors] (COMP-024), with the test clock advanced by hand so the arc's turn is known. The
 * geometry is read from pixels probed at an angle (clockwise from 12 o'clock) and a distance from
 * the centre: at the default 40dp the stroke runs from 16 to 20dp out, its centre line at 18; laid
 * out at 24dp, from 8 to 12, its centre line at 10.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class LoadingSpinnerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    @Before
    fun pauseTheClock() {
        composeRule.mainClock.autoAdvance = false
    }

    private fun show(
        size: Modifier = Modifier,
        surface: @Composable (@Composable () -> Unit) -> Unit = { it() },
    ) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.bg).padding(16.dp)) {
                    surface { LoadingSpinner(Modifier.testTag(SPINNER).then(size)) }
                }
            }
        }
        // The first frame starts the turn; time is counted from it.
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun spinner(): ImageBitmap = composeRule.onNodeWithTag(SPINNER).captureNode()

    /** The pixel [degrees] clockwise from 12 o'clock and [radius] dp from the centre of [image]. */
    private fun ImageBitmap.at(degrees: Double, radius: Double): Color {
        val angle = degrees * PI / 180
        val x = width / 2.0 / density + radius * sin(angle)
        val y = height / 2.0 / density - radius * cos(angle)
        return pixelAt(x.dp, y.dp, density)
    }

    private fun assertAt(image: ImageBitmap, degrees: Double, radius: Double, expected: Color, what: String) =
        assertColorNear("$what at ${degrees}° and ${radius}dp", expected, image.at(degrees, radius))

    /** The arc covers the quarter centred on [arcMiddle]; the three other quarters are track. */
    private fun assertArcCentredOn(arcMiddle: Double, radius: Double = 18.0, track: Color = colors.chip) {
        val image = spinner()
        assertAt(image, arcMiddle, radius, colors.accent, "arc")
        for (quarter in 1..3) assertAt(image, (arcMiddle + quarter * 90) % 360, radius, track, "track")
    }

    // COMP-194
    @Test
    fun theSpinnerIsTheDiameterSquare() {
        show()
        composeRule.onNodeWithTag(SPINNER).assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(40.dp)
    }

    // COMP-194: from 12 to 3 o'clock, so the middle of the arc is at 45°.
    @Test
    fun whenItFirstDrawsTheArcRunsFromTwelveToThree() {
        show()
        assertArcCentredOn(45.0)
    }

    // COMP-194: a quarter turn in 250ms, then another.
    @Test
    fun theArcTurnsAQuarterEvery250ms() {
        show()
        composeRule.mainClock.advanceTimeBy(250)
        assertArcCentredOn(135.0)
        composeRule.mainClock.advanceTimeBy(250)
        assertArcCentredOn(225.0)
    }

    // COMP-194: one turn a second, for as long as it is composed.
    @Test
    fun theArcTurnsOnceASecondAndRepeats() {
        show()
        composeRule.mainClock.advanceTimeBy(1000)
        assertArcCentredOn(45.0)
        composeRule.mainClock.advanceTimeBy(1750)
        assertArcCentredOn(315.0)
    }

    // COMP-194: the stroke is 4dp, ending at the ring's 20dp outer edge.
    @Test
    fun theRingIsItsStrokeWideAndTheCentreIsClear() {
        show()
        val image = spinner()
        assertAt(image, 45.0, 19.0, colors.accent, "outer part of the stroke")
        assertAt(image, 45.0, 17.0, colors.accent, "inner part of the stroke")
        assertAt(image, 225.0, 19.0, colors.chip, "outer part of the track")
        assertAt(image, 225.0, 17.0, colors.chip, "inner part of the track")
        assertAt(image, 45.0, 14.0, colors.bg, "inside the ring")
        assertAt(image, 0.0, 0.0, colors.bg, "the centre")
    }

    // COMP-194: a 24dp spinner draws a 24dp ring with the same 4dp stroke.
    @Test
    fun aSmallerSizeDrawsTheRingInsideIt() {
        show(size = Modifier.size(24.dp))
        composeRule.onNodeWithTag(SPINNER).assertWidthIsEqualTo(24.dp).assertHeightIsEqualTo(24.dp)
        assertArcCentredOn(45.0, radius = 10.0)
        val image = spinner()
        assertAt(image, 45.0, 11.0, colors.accent, "outer part of the stroke")
        assertAt(image, 45.0, 9.0, colors.accent, "inner part of the stroke")
        assertAt(image, 45.0, 7.0, colors.bg, "inside the ring")
    }

    // COMP-194: 80 by 40dp fits the ring to the 40dp height, centred, with bg either side.
    @Test
    fun aWideSizeFitsTheRingToItsHeight() {
        show(size = Modifier.size(width = 80.dp, height = 40.dp))
        assertArcCentredOn(45.0)
        val image = spinner()
        assertAt(image, 90.0, 30.0, colors.bg, "beside the ring")
        assertAt(image, 270.0, 30.0, colors.bg, "beside the ring")
    }

    // COMP-192: in a card the track is bg; the arc stays accent.
    @Test
    fun inACardTheTrackIsBg() {
        show(surface = { Card { it() } })
        assertArcCentredOn(45.0, track = colors.bg)
    }

    // COMP-195
    @Test
    fun theSpinnerReportsIndeterminateProgress() {
        show()
        val info = composeRule.onNodeWithTag(SPINNER).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(ProgressBarRangeInfo.Indeterminate, info)
    }

    // COMP-195
    @Test
    fun theSpinnerHasNoClickActionAndNoText() {
        show()
        val node = composeRule.onNodeWithTag(SPINNER).fetchSemanticsNode()
        assertFalse(hasClickAction().matches(node))
        assertFalse(SemanticsProperties.Text in node.config)
        assertFalse(SemanticsProperties.ContentDescription in node.config)
    }

    private companion object {
        const val SPINNER = "spinner"
    }
}
