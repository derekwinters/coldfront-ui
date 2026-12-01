package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs

/**
 * `DurationScrollPicker` (docs/spec/components.md, COMP-090 to COMP-095), inside a theme of
 * [TestColors]. Interval Trainer's `DurationScrollPickerTest` is the starting point: its #133 found
 * a drum that drew the row after the given value as selected and reported that neighbour the moment
 * it appeared, so a 30-second interval became 31 by being looked at.
 */
@RunWith(RobolectricTestRunner::class)
class DurationScrollPickerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors

    /** Shows a picker that owns its duration the way a real caller does, recording each report. */
    private class Host(
        minutes: Int,
        seconds: Int,
        val minutesRange: IntRange = 0..59,
        val secondsRange: IntRange = 0..59,
        val enabled: Boolean = true,
        val keeps: Boolean = true,
    ) {
        var minutes by mutableIntStateOf(minutes)
        var seconds by mutableIntStateOf(seconds)
        var shown by mutableStateOf(true)
        val reports = mutableListOf<Pair<Int, Int>>()
    }

    private fun show(host: Host) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                if (host.shown) {
                    DurationScrollPicker(
                        minutes = host.minutes,
                        seconds = host.seconds,
                        onDurationChange = { m, s ->
                            host.reports += m to s
                            if (host.keeps) {
                                host.minutes = m
                                host.seconds = s
                            }
                        },
                        minutesDescription = "Minutes",
                        secondsDescription = "Seconds",
                        modifier = Modifier.background(colors.bg).testTag(PICKER),
                        minutesRange = host.minutesRange,
                        secondsRange = host.secondsRange,
                        enabled = host.enabled,
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun bounds(text: String): Rect =
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private val rowPx get() = with(composeRule.density) { 40.dp.toPx() }

    private fun swipe(text: String, up: Boolean, rows: Float = 1f) {
        composeRule.onNodeWithText(text, useUnmergedTree = true).performTouchInput {
            if (up) swipeUp(startY = centerY, endY = centerY - rowPx * rows, durationMillis = 500)
            else swipeDown(startY = centerY, endY = centerY + rowPx * rows, durationMillis = 500)
        }
        composeRule.waitForIdle()
    }

    private fun drum(description: String) = composeRule.onNode(hasContentDescription(description))

    /** Asserts [text] is a drum's centre row: level with the colon. */
    private fun assertCentred(text: String) {
        val colon = bounds(":")
        val row = bounds(text)
        assertTrue(
            "\"$text\" (centre y=${row.center.y}) is not level with the colon (centre y=${colon.center.y})",
            abs(row.center.y - colon.center.y) <= 1f,
        )
    }

    // COMP-092, and the invariant that a value control reports only what the user did.
    @Test
    fun showingThePickerAndDismissingItUntouchedReportsNothing() {
        val host = Host(minutes = 0, seconds = 30)
        show(host)
        host.shown = false
        composeRule.waitForIdle()
        assertEquals("the picker reported a change nobody made", emptyList<Pair<Int, Int>>(), host.reports)
    }

    // COMP-091: the given value is the centred, full-size row; its neighbours are 0.7 of its size.
    @Test
    fun theGivenValueIsTheCentredFullSizeRow() {
        show(Host(minutes = 0, seconds = 30))
        assertCentred("30")
        assertCentred("00")
        val selected = bounds("30")
        for (neighbour in listOf("29", "31")) {
            assertEquals("\"$neighbour\" scale", 0.7f, bounds(neighbour).height / selected.height, 0.03f)
        }
        assertEquals("one row above", -rowPx, bounds("29").center.y - selected.center.y, 1f)
    }

    // COMP-092: a scroll that settles reports the centred row with the other unit's current value.
    @Test
    fun scrollingOneDrumAndThenTheOtherKeepsTheFirstDrumsUnit() {
        val host = Host(minutes = 0, seconds = 30)
        show(host)
        swipe("30", up = true)
        val secondsAfterFirstScroll = host.seconds
        assertNotEquals("scrolling the seconds drum did not change the seconds", 30, secondsAfterFirstScroll)
        assertEquals("scrolling the seconds drum changed the minutes", 0, host.minutes)
        assertCentred(secondsAfterFirstScroll.toString().padStart(2, '0'))

        swipe("00", up = true)
        assertNotEquals("scrolling the minutes drum did not change the minutes", 0, host.minutes)
        assertEquals(
            "scrolling the minutes drum overwrote the seconds with a stale value; reports were ${host.reports}",
            secondsAfterFirstScroll,
            host.seconds,
        )
        assertEquals(2, host.reports.size)
    }

    // COMP-090: three 40dp rows tall, two 48dp drums and a spacing.lg colon wide.
    @Test
    fun thePickerIsSizedAsOneField() {
        show(Host(minutes = 0, seconds = 30))
        val picker = composeRule.onNodeWithTag(PICKER).fetchSemanticsNode().boundsInRoot
        val (height, width) = with(composeRule.density) { (40.dp * 3).toPx() to (48.dp * 2 + 16.dp).toPx() }
        assertEquals("height", height, picker.height, 1f)
        assertEquals("width", width, picker.width, 1f)
    }

    // COMP-090: the digits and the colon are NumericRole.Inline in fg, never a larger role scaled.
    @Test
    fun theDigitsAndTheColonAreNumericInline() {
        show(Host(minutes = 0, seconds = 30))
        for (text in listOf("30", "00", ":")) {
            val style = composeRule.textStyleOf(text)
            assertEquals(text, ColdfrontTypography.Default.numericInline.fontSize, style.fontSize)
            assertEquals(text, ColdfrontTypography.Default.numericInline.fontFamily, style.fontFamily)
            assertEquals(text, colors.fg, style.color)
        }
    }

    // COMP-093: a drum stops at the start of its range; it does not wrap round to 59.
    @Test
    fun aDrumStopsAtTheEndOfItsRange() {
        val host = Host(minutes = 0, seconds = 30)
        show(host)
        swipe("00", up = false, rows = 3f)
        assertEquals(emptyList<Pair<Int, Int>>(), host.reports)
        assertCentred("00")
        composeRule.onNodeWithText("59", useUnmergedTree = true).assertDoesNotExist()
    }

    // COMP-093: a value outside the range shows at the nearer end and reports nothing.
    @Test
    fun aValueOutsideTheRangeShowsAtTheNearerEnd() {
        val host = Host(minutes = 0, seconds = 75)
        show(host)
        assertCentred("59")
        assertEquals(emptyList<Pair<Int, Int>>(), host.reports)
    }

    // COMP-094: a value the caller changes moves the drum, and nothing is reported.
    @Test
    fun aValueTheCallerChangesMovesTheDrum() {
        val host = Host(minutes = 0, seconds = 30)
        show(host)
        host.seconds = 10
        host.minutes = 4
        composeRule.waitForIdle()
        assertCentred("10")
        assertCentred("04")
        assertEquals(emptyList<Pair<Int, Int>>(), host.reports)
    }

    // COMP-094, COMP-246: a scroll the caller does not take returns the drum to the caller's value.
    @Test
    fun aScrollTheCallerIgnoresReturnsTheDrum() {
        val host = Host(minutes = 0, seconds = 30, keeps = false)
        show(host)
        swipe("30", up = true)
        assertEquals(1, host.reports.size)
        assertCentred("30")
        assertEquals("30", drum("Seconds").fetchSemanticsNode().config[SemanticsProperties.StateDescription])
    }

    // COMP-095: each drum is one adjustable node with its description, state and range.
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun eachDrumIsOneAdjustableNode() {
        show(Host(minutes = 2, seconds = 30, minutesRange = 0..9))
        val seconds = drum("Seconds").fetchSemanticsNode().config
        assertEquals("30", seconds[SemanticsProperties.StateDescription])
        val secondsRange = seconds[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(30f, secondsRange.current)
        assertEquals(0f..59f, secondsRange.range)
        assertEquals(58, secondsRange.steps)
        val minutes = drum("Minutes").fetchSemanticsNode().config
        assertEquals("2", minutes[SemanticsProperties.StateDescription])
        assertEquals(0f..9f, minutes[SemanticsProperties.ProgressBarRangeInfo].range)
        // The rows are hidden from accessibility services; only the drum is read.
        val row = composeRule.onNodeWithText("30", useUnmergedTree = true).fetchSemanticsNode().config
        assertTrue(row.contains(SemanticsProperties.InvisibleToUser))
    }

    // COMP-095: set-progress reports the value asked for, rounded and clamped, as the user's choice.
    @Test
    fun setProgressReportsTheValueAskedForClampedToTheRange() {
        val host = Host(minutes = 0, seconds = 30, keeps = false)
        show(host)
        drum("Seconds").performSemanticsAction(SemanticsActions.SetProgress) { it(44.6f) }
        drum("Minutes").performSemanticsAction(SemanticsActions.SetProgress) { it(80f) }
        drum("Seconds").performSemanticsAction(SemanticsActions.SetProgress) { it(30f) }
        assertEquals(listOf(0 to 45, 59 to 30), host.reports)
    }

    // COMP-095, COMP-094: a caller that keeps a set-progress value moves the drum to it.
    @Test
    fun setProgressThatTheCallerKeepsMovesTheDrum() {
        val host = Host(minutes = 0, seconds = 30)
        show(host)
        drum("Seconds").performSemanticsAction(SemanticsActions.SetProgress) { it(45f) }
        composeRule.waitForIdle()
        assertEquals(listOf(0 to 45), host.reports)
        assertCentred("45")
        assertEquals("45", drum("Seconds").fetchSemanticsNode().config[SemanticsProperties.StateDescription])
    }

    // COMP-095, COMP-023: a disabled picker does not scroll, cannot be set, and is dimmed.
    @Test
    fun aDisabledPickerDoesNotScrollAndIsDimmed() {
        val host = Host(minutes = 0, seconds = 30, enabled = false)
        show(host)
        drum("Seconds").assertIsNotEnabled()
        assertNull(drum("Seconds").fetchSemanticsNode().config.getOrNull(SemanticsActions.SetProgress))
        swipe("30", up = true)
        assertEquals(emptyList<Pair<Int, Int>>(), host.reports)
        assertCentred("30")
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("30").color)
    }

    // COMP-095
    @Test
    fun aBlankMinutesDescriptionFails() = composeRule.assertFailsToCompose("description") {
        DurationScrollPicker(0, 30, { _, _ -> }, minutesDescription = "", secondsDescription = "Seconds")
    }

    // COMP-095
    @Test
    fun aBlankSecondsDescriptionFails() = composeRule.assertFailsToCompose("description") {
        DurationScrollPicker(0, 30, { _, _ -> }, minutesDescription = "Minutes", secondsDescription = " ")
    }

    private companion object {
        const val PICKER = "duration-picker"
    }
}
