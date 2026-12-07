package com.derekwinters.coldfront.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `Slider` (docs/spec/components.md, COMP-280 to COMP-284), inside a theme of [TestColors], laid out
 * 220dp wide on a `recovery` box so the slider's lack of a fill shows. It is 48dp high, so its
 * middle row is 24dp down; the 20dp thumb insets the 4dp track by 10dp at each end, so the track
 * runs from x 10 to 210 and y 22 to 26, and over the range 0 to 10 the stop for `k` is at x
 * 10 + 20k: 0 at 10, 3 at 70, 5 at 110, 10 at 210.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class SliderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private val reported = mutableListOf<Int>()

    /** Shows one slider over 0 to 10 at [value], 220dp wide, reporting into [reported]; [keep] passes each report back. */
    private fun show(
        value: Int = 0,
        keep: Boolean = false,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        surface: @Composable (@Composable () -> Unit) -> Unit = { it() },
    ) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                ColdfrontTheme(colors = colors) {
                    var current by remember { mutableIntStateOf(value) }
                    Box(Modifier.background(colors.recovery)) {
                        surface {
                            Box(Modifier.width(220.dp)) {
                                Slider(
                                    value = current,
                                    onValueChange = { reported += it; if (keep) current = it },
                                    range = 0..10,
                                    contentDescription = "Move",
                                    modifier = Modifier.testTag(SLIDER),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun slider() = composeRule.onNodeWithTag(SLIDER)

    private fun image(): ImageBitmap = slider().captureNode()

    private fun assertAt(image: ImageBitmap, x: Double, y: Double, expected: Color, what: String) =
        assertColorNear("$what at ($x, $y)dp", expected, image.pixelAt(x.dp, y.dp, density))

    /** Presses at [x] dp along the slider's middle row and lifts. */
    private fun press(x: Dp, y: Dp = 24.dp) = slider().performTouchInput {
        down(Offset(x.toPx(), y.toPx()))
        up()
    }

    /** Presses at the first of [xs] dp, moves through the rest along the middle row, and lifts. */
    private fun drag(vararg xs: Double) = slider().performTouchInput {
        down(Offset(xs.first().dp.toPx(), centerY))
        xs.drop(1).forEach { moveTo(Offset(it.dp.toPx(), centerY)) }
        up()
    }

    // COMP-280
    @Test
    fun theSliderIsATouchTargetHighAsWideAsAllowedWithNoFill() {
        show(value = 5)
        val bounds = slider().getUnclippedBoundsInRoot()
        assertDpNear("width", 220.dp, bounds.right - bounds.left)
        assertDpNear("height", 48.dp, bounds.bottom - bounds.top)
        val image = image()
        assertAt(image, 4.0, 4.0, colors.recovery, "no fill, top start")
        assertAt(image, 160.0, 40.0, colors.recovery, "no fill, under the track")
        assertAt(image, 160.0, 19.0, colors.recovery, "no fill, over the track")
    }

    // COMP-280: the track runs from 10 to 210, with 2dp rounded ends.
    @Test
    fun theTrackIsInsetByHalfTheThumbWithRoundedEnds() {
        show(value = 5)
        val image = image()
        assertAt(image, 6.0, 24.0, colors.recovery, "before the track")
        assertAt(image, 12.0, 24.0, colors.accent, "the track's start")
        assertAt(image, 208.0, 24.0, colors.chip, "the track's end")
        assertAt(image, 214.0, 24.0, colors.recovery, "after the track")
        // A square end would draw its corner pixel wholly in the track's colour.
        val start = image.pixelAt(10.dp, 22.dp, density)
        val end = image.pixelAt(209.6.dp, 22.dp, density)
        assertFalse("the start's corner pixel is $start, square", isNear(start, colors.accent, tolerance = 40))
        assertFalse("the end's corner pixel is $end, square", isNear(end, colors.chip, tolerance = 40))
    }

    // COMP-280: 3 of 0 to 10 is at x 70.
    @Test
    fun theTrackIsAccentUpToTheThumbAndChipAfterIt() {
        show(value = 3)
        val image = image()
        for (x in listOf(20.0, 50.0)) assertAt(image, x, 24.0, colors.accent, "the track before the thumb")
        for (x in listOf(90.0, 150.0, 200.0)) assertAt(image, x, 24.0, colors.chip, "the track after the thumb")
        assertAt(image, 150.0, 21.0, colors.recovery, "over the track")
        assertAt(image, 150.0, 27.0, colors.recovery, "under the track")
    }

    // COMP-280: the 20dp thumb is centred on x 70, y 24, so it spans x 60 to 80 and y 14 to 34.
    @Test
    fun theThumbIsAnAccentCircleCentredOnTheValuesStop() {
        show(value = 3)
        val image = image()
        assertAt(image, 70.0, 16.0, colors.accent, "the thumb's top")
        assertAt(image, 70.0, 32.0, colors.accent, "the thumb's bottom")
        assertAt(image, 62.0, 24.0, colors.accent, "the thumb's start")
        assertAt(image, 78.0, 24.0, colors.accent, "the thumb's end")
        assertAt(image, 70.0, 11.0, colors.recovery, "above the thumb")
        assertAt(image, 70.0, 37.0, colors.recovery, "below the thumb")
        // Outside the circle, inside its bounding square: round, not square.
        assertAt(image, 61.5, 15.5, colors.recovery, "the thumb's top start corner")
        assertAt(image, 78.5, 32.5, colors.recovery, "the thumb's bottom end corner")
    }

    // COMP-280
    @Test
    fun theFirstAndLastValuesSitAtTheTracksEnds() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.background(colors.recovery)) {
                    for ((tag, value) in listOf("first" to 0, "last" to 10)) {
                        Box(Modifier.width(220.dp)) {
                            Slider(value, {}, 0..10, "Move", Modifier.testTag(tag))
                        }
                    }
                }
            }
        }
        val first = composeRule.onNodeWithTag("first").captureNode()
        assertAt(first, 10.0, 16.0, colors.accent, "the first value's thumb")
        assertAt(first, 2.0, 24.0, colors.accent, "the first value's thumb at the start")
        assertAt(first, 30.0, 24.0, colors.chip, "the track after the first value")
        val last = composeRule.onNodeWithTag("last").captureNode()
        assertAt(last, 210.0, 16.0, colors.accent, "the last value's thumb")
        assertAt(last, 218.0, 24.0, colors.accent, "the last value's thumb at the end")
        assertAt(last, 30.0, 24.0, colors.accent, "the track before the last value")
        assertAt(last, 190.0, 24.0, colors.accent, "the track before the last value, near it")
    }

    // COMP-280: 3 of 0 to 10 is 70dp from the right, at x 150.
    @Test
    fun inARightToLeftLayoutTheStartIsTheRight() {
        show(value = 3, layoutDirection = LayoutDirection.Rtl)
        val image = image()
        assertAt(image, 150.0, 16.0, colors.accent, "the thumb")
        assertAt(image, 70.0, 16.0, colors.recovery, "where the thumb is left to right")
        for (x in listOf(170.0, 200.0)) assertAt(image, x, 24.0, colors.accent, "the track before the thumb")
        for (x in listOf(20.0, 100.0, 130.0)) assertAt(image, x, 24.0, colors.chip, "the track after the thumb")
    }

    // COMP-280: in a card the rest of the track is bg; the thumb and the track up to it stay accent.
    @Test
    fun inACardTheRestOfTheTrackIsBg() {
        show(value = 3, surface = { Card { it() } })
        val image = image()
        assertAt(image, 50.0, 24.0, colors.accent, "the track before the thumb")
        assertAt(image, 70.0, 16.0, colors.accent, "the thumb")
        assertAt(image, 150.0, 24.0, colors.bg, "the track after the thumb")
        assertAt(image, 150.0, 40.0, colors.chip, "the card behind the slider")
    }

    // COMP-280: in a dialog's panel the rest of the track is bg.
    @Test
    fun inADialogTheRestOfTheTrackIsBg() {
        show(value = 3, surface = { slider ->
            DialogPanel(title = "Jump to a move", confirmText = "Go", onConfirm = {}, onCancel = {}, content = slider)
        })
        val image = image()
        assertAt(image, 50.0, 24.0, colors.accent, "the track before the thumb")
        assertAt(image, 150.0, 24.0, colors.bg, "the track after the thumb")
    }

    // COMP-281
    @Test
    fun aRangeOfOneValueFails() = composeRule.assertFailsToCompose("range") { Slider(0, {}, 0..0, "Move") }

    // COMP-281
    @Test
    fun anEmptyRangeFails() = composeRule.assertFailsToCompose("range") { Slider(5, {}, 10..1, "Move") }

    // COMP-281
    @Test
    fun aValueOutsideTheRangeFails() = composeRule.assertFailsToCompose("value") { Slider(11, {}, 0..10, "Move") }

    // COMP-281
    @Test
    fun aBlankContentDescriptionFails() =
        composeRule.assertFailsToCompose("contentDescription") { Slider(3, {}, 0..10, " ") }

    // COMP-282: x 134 is 6.2 stops along: the nearest is 6.
    @Test
    fun aPressReportsTheNearestStop() {
        show(value = 0)
        press(134.dp)
        assertEquals(listOf(6), reported)
    }

    // COMP-282: x 72 is 3.1 stops along, the value's own stop.
    @Test
    fun aPressOnTheThumbReportsNothing() {
        show(value = 3)
        press(72.dp)
        assertEquals(emptyList<Int>(), reported)
    }

    // COMP-282: each stop once, as the finger reaches it, and nothing while it stays within one.
    @Test
    fun aDragReportsEachStopAsItPasses() {
        show(value = 0, keep = true)
        drag(10.0, 30.0, 35.0, 50.0, 55.0, 70.0, 90.0, 110.0)
        assertEquals(listOf(1, 2, 3, 4, 5), reported)
    }

    // COMP-282: a caller that ignores the reports still hears each stop once, not once per pointer event.
    @Test
    fun aDragTheCallerIgnoresReportsEachStopOnce() {
        show(value = 0)
        drag(10.0, 30.0, 35.0, 40.0, 50.0, 55.0)
        assertEquals(listOf(1, 2), reported)
    }

    // COMP-282: beyond the track's end is the last stop; before its start, the first.
    @Test
    fun aDragPastTheEndReportsTheLastStop() {
        show(value = 5, keep = true)
        drag(110.0, 400.0, -60.0)
        assertEquals(listOf(10, 0), reported)
    }

    // COMP-282: right to left, the first stop is at the right, x 210, and 1 at x 190.
    @Test
    fun aDragInARightToLeftLayoutRunsFromTheRight() {
        show(value = 0, keep = true, layoutDirection = LayoutDirection.Rtl)
        drag(210.0, 190.0, 170.0)
        assertEquals(listOf(1, 2), reported)
    }

    // COMP-282: the press reports; the column takes the vertical drag; the move along after it is not the slider's.
    @Test
    fun aVerticalDragInAScrollingColumnScrollsAndMovesNothing() {
        val scroll = ScrollState(0)
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                var current by remember { mutableIntStateOf(0) }
                Column(Modifier.height(300.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(100.dp))
                    Box(Modifier.width(220.dp)) {
                        Slider(current, { reported += it; current = it }, 0..10, "Move", Modifier.testTag(SLIDER))
                    }
                    Spacer(Modifier.height(1000.dp))
                }
            }
        }
        slider().performTouchInput {
            down(Offset(70.dp.toPx(), centerY))
            for (step in 1..6) moveTo(Offset(70.dp.toPx(), centerY - (20 * step).dp.toPx()))
            for (step in 1..4) moveTo(Offset((70 + 30 * step).dp.toPx(), centerY - 120.dp.toPx()))
            up()
        }
        assertEquals(listOf(3), reported)
        assertTrue("the column did not scroll: ${scroll.value}", scroll.value > 0)
    }

    // COMP-282: the drag's last stop is all; lifting the finger adds nothing.
    @Test
    fun liftingTheFingerReportsNothing() {
        show(value = 0, keep = true)
        drag(10.0, 50.0)
        assertEquals(listOf(2), reported)
        composeRule.waitForIdle()
        assertEquals(listOf(2), reported)
    }

    // COMP-282: the slider consumes the press, so the card around it is not clicked.
    @Test
    fun aPressDoesNotClickACardAroundTheSlider() {
        var cardClicks = 0
        show(value = 0, surface = { Card(onClick = { cardClicks++ }) { it() } })
        press(134.dp)
        assertEquals(listOf(6), reported)
        assertEquals(0, cardClicks)
    }

    // COMP-283
    @Test
    fun aPressTheCallerIgnoresLeavesTheThumb() {
        show(value = 3)
        press(150.dp)
        assertEquals(listOf(7), reported)
        val image = image()
        assertAt(image, 70.0, 16.0, colors.accent, "the thumb, where it was")
        assertAt(image, 150.0, 16.0, colors.recovery, "where the press was")
    }

    // COMP-283
    @Test
    fun aCallerThatKeepsTheValueMovesTheThumb() {
        show(value = 3, keep = true)
        press(150.dp)
        assertEquals(listOf(7), reported)
        val image = image()
        assertAt(image, 150.0, 16.0, colors.accent, "the thumb, moved")
        assertAt(image, 70.0, 16.0, colors.recovery, "where the thumb was")
    }

    // COMP-283, and the invariant that a value control reports only what the user did.
    @Test
    fun showingTheSliderOrANewValueReportsNothing() {
        var value by mutableIntStateOf(3)
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.width(220.dp)) {
                    Slider(value, { reported += it }, 0..10, "Move", Modifier.testTag(SLIDER))
                }
            }
        }
        composeRule.waitForIdle()
        value = 8
        composeRule.waitForIdle()
        assertEquals(emptyList<Int>(), reported)
        assertColorNear("the thumb at 8", colors.accent, image().pixelAt(170.dp, 16.dp, density))
    }

    // COMP-284
    @Test
    fun theSliderIsOneNodeWithItsDescriptionValueAndRange() {
        show(value = 3)
        val node = composeRule.onNode(hasContentDescription("Move")).fetchSemanticsNode()
        assertEquals(SLIDER, node.config[SemanticsProperties.TestTag])
        assertEquals(listOf("Move"), node.config[SemanticsProperties.ContentDescription])
        assertEquals("3", node.config[SemanticsProperties.StateDescription])
        assertEquals(ProgressBarRangeInfo(3f, 0f..10f, steps = 9), node.config[SemanticsProperties.ProgressBarRangeInfo])
        assertTrue("no set-progress action", SemanticsActions.SetProgress in node.config)
        assertTrue("the slider has children", node.children.isEmpty())
    }

    // COMP-284: the nearest whole number, clamped to the range.
    @Test
    fun setProgressReportsTheNearestWholeNumberInRange() {
        show(value = 3)
        for (target in listOf(4f, 5.6f, 2.4f, 20f, -3f)) {
            slider().performSemanticsAction(SemanticsActions.SetProgress) { it(target) }
        }
        assertEquals(listOf(4, 6, 2, 10, 0), reported)
    }

    // COMP-284: an increment at the end of the range, or a target that rounds to the value, reports nothing.
    @Test
    fun setProgressToTheValueReportsNothing() {
        show(value = 10)
        slider().performSemanticsAction(SemanticsActions.SetProgress) { it(10.3f) }
        slider().performSemanticsAction(SemanticsActions.SetProgress) { it(11f) }
        slider().performSemanticsAction(SemanticsActions.SetProgress) { it(9.6f) }
        assertEquals(emptyList<Int>(), reported)
    }

    // COMP-284, COMP-022: a press at the very top of the target, away from the track, still counts.
    @Test
    fun theSliderHasTheMinimumTouchTarget() {
        show(value = 0)
        slider().assertTouchTargetAtLeast(48.dp)
        press(110.dp, y = 1.dp)
        assertEquals(listOf(5), reported)
    }

    private companion object {
        const val SLIDER = "slider"
    }
}
