package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import kotlin.math.abs

/**
 * `DatePicker` (docs/spec/components.md, COMP-240 to COMP-242 and COMP-245 to COMP-247), inside a
 * theme of [TestColors], in Robolectric's default `en-US` unless a test says otherwise.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DatePickerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors

    /** Shows a picker that owns its date the way a real caller does, recording each report. */
    private class Host(
        date: LocalDate,
        val range: ClosedRange<LocalDate> = LocalDate.of(1900, 1, 1)..LocalDate.of(2100, 12, 31),
        val enabled: Boolean = true,
        val keeps: Boolean = true,
    ) {
        var date by mutableStateOf(date)
        var shown by mutableStateOf(true)
        val reports = mutableListOf<LocalDate>()
    }

    private fun show(host: Host) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                if (host.shown) {
                    DatePicker(
                        date = host.date,
                        onDateChange = {
                            host.reports += it
                            if (host.keeps) host.date = it
                        },
                        dayDescription = "Day",
                        monthDescription = "Month",
                        yearDescription = "Year",
                        modifier = Modifier.background(colors.bg).testTag(PICKER),
                        range = host.range,
                        enabled = host.enabled,
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun bounds(text: String): Rect =
        composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun drum(description: String) = composeRule.onNode(hasContentDescription(description))

    private fun drumBounds(description: String): Rect = drum(description).fetchSemanticsNode().boundsInRoot

    private val rowPx get() = with(composeRule.density) { 40.dp.toPx() }

    private fun swipe(text: String, up: Boolean, rows: Float = 1f) {
        composeRule.onNodeWithText(text, useUnmergedTree = true).performTouchInput {
            if (up) swipeUp(startY = centerY, endY = centerY - rowPx * rows, durationMillis = 500)
            else swipeDown(startY = centerY, endY = centerY + rowPx * rows, durationMillis = 500)
        }
        composeRule.waitForIdle()
    }

    /** Asserts [text] is the centre row of the drum named [description]. */
    private fun assertCentred(text: String, description: String) {
        val drum = drumBounds(description)
        val row = bounds(text)
        assertTrue(
            "\"$text\" (centre y=${row.center.y}) is not the centre of the $description drum (y=${drum.center.y})",
            abs(row.center.y - drum.center.y) <= 1f && row.center.x in drum.left..drum.right,
        )
    }

    private fun state(description: String): String? =
        drum(description).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    // COMP-245, and the invariant that a value control reports only what the user did.
    @Test
    fun showingThePickerAndDismissingItUntouchedReportsNothing() {
        val host = Host(LocalDate.of(2026, 12, 8))
        show(host)
        host.shown = false
        composeRule.waitForIdle()
        assertEquals("the picker reported a change nobody made", emptyList<LocalDate>(), host.reports)
    }

    // COMP-240: en-US writes the month, the day, then the year, under the date in full.
    @Test
    fun theDrumsFollowTheLocalesOrderUnderTheWrittenDate() {
        show(Host(LocalDate.of(2026, 12, 8)))
        assertCentred("Dec", "Month")
        assertCentred("08", "Day")
        assertCentred("2026", "Year")
        val (month, day, year) = listOf("Month", "Day", "Year").map { drumBounds(it).center.x }
        assertTrue("en-US order is month, day, year: $month, $day, $year", month < day && day < year)
        val written = bounds("Tuesday, December 8, 2026")
        assertTrue("the written date is above the drums", written.bottom <= drumBounds("Day").top + 0.5f)
        val picker = composeRule.onNodeWithTag(PICKER).fetchSemanticsNode().boundsInRoot
        assertEquals("the written date is centred", picker.center.x, written.center.x, 1f)
        assertEquals("the drums are centred", picker.center.x, (drumBounds("Month").left + drumBounds("Year").right) / 2, 1f)
    }

    // COMP-240: en-GB writes the day, the month, then the year.
    @Config(qualifiers = "en-rGB")
    @Test
    fun theDrumsFollowTheBritishOrder() {
        show(Host(LocalDate.of(2026, 12, 8)))
        val (day, month, year) = listOf("Day", "Month", "Year").map { drumBounds(it).center.x }
        assertTrue("en-GB order is day, month, year: $day, $month, $year", day < month && month < year)
        composeRule.onNodeWithText("Tuesday, 8 December 2026", useUnmergedTree = true).assertExists()
    }

    // COMP-240: 48dp, 72dp and 48dp drums, spacing.sm apart, three 40dp rows of numeric inline in fg.
    @Test
    fun theDrumsAreSizedAndDrawnAsThePickersDrums() {
        show(Host(LocalDate.of(2026, 12, 8)))
        val density = composeRule.density
        for ((description, width) in listOf("Day" to 48.dp, "Month" to 72.dp, "Year" to 48.dp)) {
            val drum = drumBounds(description)
            with(density) {
                assertEquals("$description width", width.toPx(), drum.width, 1f)
                assertEquals("$description height", (40.dp * 3).toPx(), drum.height, 1f)
            }
        }
        val gap = with(density) { 8.dp.toPx() }
        assertEquals("month to day", gap, drumBounds("Day").left - drumBounds("Month").right, 1f)
        assertEquals("day to year", gap, drumBounds("Year").left - drumBounds("Day").right, 1f)
        for (text in listOf("08", "Dec", "2026")) {
            val style = composeRule.textStyleOf(text)
            assertEquals(text, ColdfrontTypography.Default.numericInline.fontSize, style.fontSize)
            assertEquals(text, ColdfrontTypography.Default.numericInline.fontFamily, style.fontFamily)
            assertEquals(text, colors.fg, style.color)
        }
    }

    // COMP-240: the date in full is body text in fg, spacing.sm above the drums.
    @Test
    fun theWrittenDateIsBodyInFg() {
        show(Host(LocalDate.of(2026, 12, 8)))
        val text = "Tuesday, December 8, 2026"
        val style = composeRule.textStyleOf(text)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
        assertEquals(colors.fg, style.color)
        val gap = drumBounds("Day").top - bounds(text).bottom
        assertEquals("written date to drums", with(composeRule.density) { 8.dp.toPx() }, gap, 1f)
    }

    // COMP-241: a settled scroll of the day drum reports that day in the month and year shown.
    @Test
    fun scrollingTheDayDrumReportsTheDayInTheShownMonth() {
        val host = Host(LocalDate.of(2026, 12, 8))
        show(host)
        swipe("08", up = true)
        assertEquals(1, host.reports.size)
        val reported = host.reports.single()
        assertNotEquals("the day did not change", 8, reported.dayOfMonth)
        assertEquals(12, reported.monthValue)
        assertEquals(2026, reported.year)
        assertCentred(reported.dayOfMonth.toString().padStart(2, '0'), "Day")
    }

    // COMP-241, COMP-245: the day drum holds the shown month's days, the year drum the range's years.
    @Test
    fun theDayDrumHoldsTheDaysOfTheMonthOnShow() {
        val host = Host(LocalDate.of(2026, 2, 10), range = LocalDate.of(2020, 1, 1)..LocalDate.of(2030, 12, 31))
        show(host)
        assertEquals(1f..28f, drum("Day").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].range)
        assertEquals(2020f..2030f, drum("Year").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].range)
        host.date = LocalDate.of(2028, 2, 10)
        composeRule.waitForIdle()
        assertEquals(1f..29f, drum("Day").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].range)
    }

    // COMP-241: 31 January moved to February is its last day.
    @Test
    fun aDayPastTheEndOfTheNewMonthBecomesItsLastDay() {
        val host = Host(LocalDate.of(2026, 1, 31))
        show(host)
        drum("Month").performSemanticsAction(SemanticsActions.SetProgress) { it(2f) }
        composeRule.waitForIdle()
        drum("Year").performSemanticsAction(SemanticsActions.SetProgress) { it(2028f) }
        composeRule.waitForIdle()
        host.date = LocalDate.of(2028, 1, 31)
        composeRule.waitForIdle()
        drum("Month").performSemanticsAction(SemanticsActions.SetProgress) { it(2f) }
        assertEquals(
            listOf(LocalDate.of(2026, 2, 28), LocalDate.of(2028, 2, 28), LocalDate.of(2028, 2, 29)),
            host.reports,
        )
    }

    // COMP-241: a date outside the range becomes its nearer end.
    @Test
    fun aDateOutsideTheRangeBecomesItsNearerEnd() {
        val host = Host(LocalDate.of(2026, 12, 8), range = LocalDate.of(2026, 12, 1)..LocalDate.of(2027, 6, 30), keeps = false)
        show(host)
        drum("Year").performSemanticsAction(SemanticsActions.SetProgress) { it(2027f) }
        drum("Day").performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        drum("Month").performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        assertEquals(
            listOf(LocalDate.of(2027, 6, 30), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1)),
            host.reports,
        )
    }

    // COMP-242: a date before the range shows as its start, and nothing is reported.
    @Test
    fun aDateOutsideTheRangeShowsAtTheNearerEndAndReportsNothing() {
        val host = Host(LocalDate.of(2026, 11, 15), range = LocalDate.of(2026, 12, 1)..LocalDate.of(2100, 12, 31))
        show(host)
        assertCentred("Dec", "Month")
        assertCentred("01", "Day")
        composeRule.onNodeWithText("Tuesday, December 1, 2026", useUnmergedTree = true).assertExists()
        assertEquals(emptyList<LocalDate>(), host.reports)
    }

    // COMP-242
    @Test
    fun aRangeEndingBeforeItStartsFails() = composeRule.assertFailsToCompose("range") {
        DatePicker(
            LocalDate.of(2026, 12, 8), {}, "Day", "Month", "Year",
            range = LocalDate.of(2027, 1, 1)..LocalDate.of(2026, 1, 1),
        )
    }

    // COMP-246: a month scrolled before the range reports the range's start, and the drums show it.
    @Test
    fun aMonthScrolledOutOfTheRangeReturnsToTheRange() {
        val host = Host(LocalDate.of(2026, 12, 8), range = LocalDate.of(2026, 12, 1)..LocalDate.of(2100, 12, 31))
        show(host)
        swipe("Dec", up = false)
        assertEquals(listOf(LocalDate.of(2026, 12, 1)), host.reports)
        assertCentred("Dec", "Month")
        assertCentred("01", "Day")
        assertEquals("December", state("Month"))
    }

    // COMP-245: a date the caller changes moves the drums, and nothing is reported.
    @Test
    fun aDateTheCallerChangesMovesTheDrums() {
        val host = Host(LocalDate.of(2026, 12, 8))
        show(host)
        host.date = LocalDate.of(2031, 3, 17)
        composeRule.waitForIdle()
        assertCentred("Mar", "Month")
        assertCentred("17", "Day")
        assertCentred("2031", "Year")
        composeRule.onNodeWithText("Monday, March 17, 2031", useUnmergedTree = true).assertExists()
        assertEquals(emptyList<LocalDate>(), host.reports)
    }

    // COMP-245: each drum is one adjustable node with its description, spoken value and range.
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun eachDrumIsOneAdjustableNode() {
        show(Host(LocalDate.of(2026, 12, 8)))
        assertEquals("8", state("Day"))
        assertEquals("December", state("Month"))
        assertEquals("2026", state("Year"))
        val day = drum("Day").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(8f, day.current)
        assertEquals(1f..31f, day.range)
        val month = drum("Month").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(12f, month.current)
        assertEquals(1f..12f, month.range)
        assertEquals(10, month.steps)
        val year = drum("Year").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(2026f, year.current)
        assertEquals(1900f..2100f, year.range)
        val row = composeRule.onNodeWithText("Dec", useUnmergedTree = true).fetchSemanticsNode().config
        assertTrue("a row is hidden from accessibility services", row.contains(SemanticsProperties.InvisibleToUser))
    }

    // COMP-245, COMP-023: a disabled picker does not scroll, cannot be set, and is dimmed.
    @Test
    fun aDisabledPickerDoesNotScrollAndIsDimmed() {
        val host = Host(LocalDate.of(2026, 12, 8), enabled = false)
        show(host)
        for (description in listOf("Day", "Month", "Year")) {
            drum(description).assertIsNotEnabled()
            assertNull(drum(description).fetchSemanticsNode().config.getOrNull(SemanticsActions.SetProgress))
        }
        swipe("08", up = true)
        assertEquals(emptyList<LocalDate>(), host.reports)
        assertCentred("08", "Day")
        val dimmed = colors.fg.copy(alpha = 0.38f)
        assertEquals(dimmed, composeRule.textStyleOf("Dec").color)
        assertEquals(dimmed, composeRule.textStyleOf("Tuesday, December 8, 2026").color)
    }

    // COMP-247: nothing is drawn behind the drums, so a chip panel shows through.
    @Test
    fun thePickerHasNoFillOfItsOwn() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.chip)) {
                    DatePicker(LocalDate.of(2026, 12, 8), {}, "Day", "Month", "Year", Modifier.testTag(PICKER))
                }
            }
        }
        composeRule.waitForIdle()
        val image = composeRule.onNodeWithTag(PICKER).captureNode()
        val density = composeRule.density.density
        val corner = image.toPixelMapCorner(density)
        assertColorNear("the picker's bottom start corner", colors.chip, corner)
    }

    // COMP-245
    @Test
    fun aBlankDayDescriptionFails() = composeRule.assertFailsToCompose("description") {
        DatePicker(LocalDate.of(2026, 12, 8), {}, dayDescription = " ", monthDescription = "Month", yearDescription = "Year")
    }

    // COMP-245
    @Test
    fun aBlankMonthDescriptionFails() = composeRule.assertFailsToCompose("description") {
        DatePicker(LocalDate.of(2026, 12, 8), {}, dayDescription = "Day", monthDescription = "", yearDescription = "Year")
    }

    // COMP-245
    @Test
    fun aBlankYearDescriptionFails() = composeRule.assertFailsToCompose("description") {
        DatePicker(LocalDate.of(2026, 12, 8), {}, dayDescription = "Day", monthDescription = "Month", yearDescription = "")
    }

    /** The pixel 2dp in from the image's bottom start corner: beside the drums, under the date. */
    private fun androidx.compose.ui.graphics.ImageBitmap.toPixelMapCorner(density: Float) =
        toPixelMap()[(2 * density).toInt(), height - (2 * density).toInt()]

    private companion object {
        const val PICKER = "date-picker"
    }
}
