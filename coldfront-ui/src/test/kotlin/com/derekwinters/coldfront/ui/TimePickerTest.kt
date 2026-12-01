package com.derekwinters.coldfront.ui

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalTime
import kotlin.math.abs

/**
 * `TimePicker` (docs/spec/components.md, COMP-243 to COMP-246), inside a theme of [TestColors], in
 * Robolectric's default `en-US`.
 */
@RunWith(RobolectricTestRunner::class)
class TimePickerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors

    /** Shows a picker that owns its time the way a real caller does, recording each report. */
    private class Host(
        time: LocalTime,
        val is24Hour: Boolean? = false,
        val enabled: Boolean = true,
        val keeps: Boolean = true,
    ) {
        var time by mutableStateOf(time)
        var shown by mutableStateOf(true)
        val reports = mutableListOf<LocalTime>()
    }

    private fun show(host: Host) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                if (host.shown) {
                    val onTimeChange = { time: LocalTime ->
                        host.reports += time
                        if (host.keeps) host.time = time
                    }
                    val modifier = Modifier.background(colors.bg).testTag(PICKER)
                    if (host.is24Hour == null) {
                        TimePicker(host.time, onTimeChange, "Hour", "Minute", "AM or PM", modifier, enabled = host.enabled)
                    } else {
                        TimePicker(
                            time = host.time,
                            onTimeChange = onTimeChange,
                            hourDescription = "Hour",
                            minuteDescription = "Minute",
                            periodDescription = "AM or PM",
                            modifier = modifier,
                            is24Hour = host.is24Hour,
                            enabled = host.enabled,
                        )
                    }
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

    private fun swipeUpOneRow(text: String) {
        composeRule.onNodeWithText(text, useUnmergedTree = true).performTouchInput {
            swipeUp(startY = centerY, endY = centerY - rowPx, durationMillis = 500)
        }
        composeRule.waitForIdle()
    }

    /** Asserts [text] is the centre row of the drum named [description], level with the colon. */
    private fun assertCentred(text: String, description: String) {
        val drum = drumBounds(description)
        val row = bounds(text)
        assertTrue(
            "\"$text\" (centre y=${row.center.y}) is not the centre of the $description drum (y=${drum.center.y})",
            abs(row.center.y - drum.center.y) <= 1f && row.center.x in drum.left..drum.right,
        )
        assertEquals("level with the colon", bounds(":").center.y, row.center.y, 1f)
    }

    private fun state(description: String): String? =
        drum(description).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    private fun range(description: String) =
        drum(description).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]

    private fun setProgress(description: String, value: Float) {
        drum(description).performSemanticsAction(SemanticsActions.SetProgress) { it(value) }
        composeRule.waitForIdle()
    }

    private fun setTimeSetting(value: String) {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, value)
    }

    // COMP-245, and the invariant that a value control reports only what the user did.
    @Test
    fun showingThePickerAndDismissingItUntouchedReportsNothing() {
        val host = Host(LocalTime.of(19, 30))
        show(host)
        host.shown = false
        composeRule.waitForIdle()
        assertEquals("the picker reported a change nobody made", emptyList<LocalTime>(), host.reports)
    }

    // COMP-243: hour, colon, minute; 00 to 23 in two digits; drawn as the duration picker draws.
    @Test
    fun aTwentyFourHourPickerIsTwoDrumsAndAColon() {
        show(Host(LocalTime.of(7, 30), is24Hour = true))
        assertCentred("07", "Hour")
        assertCentred("30", "Minute")
        drum("AM or PM").assertDoesNotExist()
        assertEquals(0f..23f, range("Hour").range)
        val picker = composeRule.onNodeWithTag(PICKER).fetchSemanticsNode().boundsInRoot
        val (height, width) = with(composeRule.density) { (40.dp * 3).toPx() to (48.dp * 2 + 16.dp).toPx() }
        assertEquals("height", height, picker.height, 1f)
        assertEquals("width", width, picker.width, 1f)
        for (text in listOf("07", "30", ":")) {
            val style = composeRule.textStyleOf(text)
            assertEquals(text, ColdfrontTypography.Default.numericInline.fontSize, style.fontSize)
            assertEquals(text, ColdfrontTypography.Default.numericInline.fontFamily, style.fontFamily)
            assertEquals(text, colors.fg, style.color)
        }
    }

    // COMP-243: a 12-hour clock writes the hour without a leading zero and adds a 72dp period drum.
    @Test
    fun aTwelveHourPickerAddsThePeriodDrum() {
        show(Host(LocalTime.of(19, 30)))
        assertCentred("7", "Hour")
        assertCentred("30", "Minute")
        assertCentred("PM", "AM or PM")
        val period = drumBounds("AM or PM")
        with(composeRule.density) {
            assertEquals("period width", 72.dp.toPx(), period.width, 1f)
            assertEquals("minute to period", 8.dp.toPx(), period.left - drumBounds("Minute").right, 1f)
        }
        assertEquals(colors.fg, composeRule.textStyleOf("PM").color)
    }

    // COMP-243: by default the clock follows the device's 12- or 24-hour setting.
    @Test
    fun theDefaultClockFollowsTheDevicesTwentyFourHourSetting() {
        setTimeSetting("24")
        show(Host(LocalTime.of(19, 30), is24Hour = null))
        assertCentred("19", "Hour")
        drum("AM or PM").assertDoesNotExist()
    }

    // COMP-243
    @Test
    fun theDefaultClockFollowsTheDevicesTwelveHourSetting() {
        setTimeSetting("12")
        show(Host(LocalTime.of(19, 30), is24Hour = null))
        assertCentred("7", "Hour")
        assertCentred("PM", "AM or PM")
    }

    // COMP-244: a settled scroll of the minute drum keeps the hour.
    @Test
    fun scrollingTheMinuteDrumKeepsTheHour() {
        val host = Host(LocalTime.of(19, 30))
        show(host)
        swipeUpOneRow("30")
        assertEquals(1, host.reports.size)
        val reported = host.reports.single()
        assertEquals(19, reported.hour)
        assertNotEquals("the minute did not change", 30, reported.minute)
        assertCentred(reported.minute.toString().padStart(2, '0'), "Minute")
    }

    // COMP-244: on a 12-hour clock the hour drum keeps the hour's half of the day.
    @Test
    fun theTwelveHourDrumKeepsTheHoursHalfOfTheDay() {
        val host = Host(LocalTime.of(19, 30), keeps = false)
        show(host)
        setProgress("Hour", 8f)
        host.time = LocalTime.of(7, 30)
        composeRule.waitForIdle()
        setProgress("Hour", 8f)
        assertEquals(listOf(LocalTime.of(20, 30), LocalTime.of(8, 30)), host.reports)
    }

    // COMP-244: moving the period moves the time 12 hours.
    @Test
    fun movingThePeriodMovesTheTimeTwelveHours() {
        val host = Host(LocalTime.of(19, 30))
        show(host)
        setProgress("AM or PM", 0f)
        assertCentred("AM", "AM or PM")
        assertCentred("7", "Hour")
        setProgress("AM or PM", 1f)
        assertEquals(listOf(LocalTime.of(7, 30), LocalTime.of(19, 30)), host.reports)
    }

    // COMP-244: 12 is noon in PM and midnight in AM, and is the hour drum's first row.
    @Test
    fun twelveIsNoonInPmAndMidnightInAm() {
        val host = Host(LocalTime.of(12, 0))
        show(host)
        assertCentred("12", "Hour")
        assertCentred("PM", "AM or PM")
        assertEquals(0f, range("Hour").current)
        assertEquals("12", state("Hour"))
        host.time = LocalTime.of(0, 15)
        composeRule.waitForIdle()
        assertCentred("12", "Hour")
        assertCentred("AM", "AM or PM")
        host.time = LocalTime.of(15, 0)
        composeRule.waitForIdle()
        setProgress("Hour", 0f)
        assertEquals(listOf(LocalTime.of(12, 0)), host.reports)
    }

    // COMP-244: seconds are dropped: shown and reported to the minute.
    @Test
    fun aTimeWithSecondsIsShownAndReportedAsItsMinute() {
        val host = Host(LocalTime.of(19, 30, 45), is24Hour = true)
        show(host)
        assertEquals("30", state("Minute"))
        setProgress("Minute", 30f)
        assertEquals("setting the minute shown reports nothing", emptyList<LocalTime>(), host.reports)
        setProgress("Minute", 31f)
        assertEquals(listOf(LocalTime.of(19, 31)), host.reports)
    }

    // COMP-245: a time the caller changes moves the drums, and nothing is reported.
    @Test
    fun aTimeTheCallerChangesMovesTheDrums() {
        val host = Host(LocalTime.of(19, 30))
        show(host)
        host.time = LocalTime.of(8, 45)
        composeRule.waitForIdle()
        assertCentred("8", "Hour")
        assertCentred("45", "Minute")
        assertCentred("AM", "AM or PM")
        assertEquals(emptyList<LocalTime>(), host.reports)
    }

    // COMP-245: each drum is one adjustable node; the 12-hour hour and the period by row position.
    @Test
    fun eachDrumIsOneAdjustableNode() {
        show(Host(LocalTime.of(19, 30)))
        assertEquals("7", state("Hour"))
        assertEquals(7f, range("Hour").current)
        assertEquals(0f..11f, range("Hour").range)
        assertEquals("30", state("Minute"))
        assertEquals(0f..59f, range("Minute").range)
        assertEquals("PM", state("AM or PM"))
        assertEquals(1f, range("AM or PM").current)
        assertEquals(0f..1f, range("AM or PM").range)
        val row = composeRule.onNodeWithText("PM", useUnmergedTree = true).fetchSemanticsNode().config
        assertTrue("a row is hidden from accessibility services", row.contains(SemanticsProperties.InvisibleToUser))
    }

    // COMP-245, the 24-hour hour drum reads its value.
    @Test
    fun aTwentyFourHourDrumReadsItsHour() {
        show(Host(LocalTime.of(19, 30), is24Hour = true))
        assertEquals("19", state("Hour"))
        assertEquals(19f, range("Hour").current)
    }

    // COMP-246: a scroll the caller does not take returns the drum to the caller's time.
    @Test
    fun aScrollTheCallerIgnoresReturnsTheDrum() {
        val host = Host(LocalTime.of(19, 30), keeps = false)
        show(host)
        swipeUpOneRow("30")
        assertEquals(1, host.reports.size)
        assertCentred("30", "Minute")
        assertEquals("30", state("Minute"))
    }

    // COMP-245, COMP-023: a disabled picker does not scroll, cannot be set, and is dimmed.
    @Test
    fun aDisabledPickerDoesNotScrollAndIsDimmed() {
        val host = Host(LocalTime.of(19, 30), enabled = false)
        show(host)
        for (description in listOf("Hour", "Minute", "AM or PM")) {
            drum(description).assertIsNotEnabled()
            assertNull(drum(description).fetchSemanticsNode().config.getOrNull(SemanticsActions.SetProgress))
        }
        swipeUpOneRow("30")
        assertEquals(emptyList<LocalTime>(), host.reports)
        assertCentred("30", "Minute")
        val dimmed = colors.fg.copy(alpha = 0.38f)
        assertEquals(dimmed, composeRule.textStyleOf("PM").color)
        assertEquals(dimmed, composeRule.textStyleOf(":").color)
    }

    // COMP-245
    @Test
    fun aBlankHourDescriptionFails() = composeRule.assertFailsToCompose("description") {
        TimePicker(LocalTime.NOON, {}, hourDescription = "", minuteDescription = "Minute", periodDescription = "AM or PM")
    }

    // COMP-245
    @Test
    fun aBlankMinuteDescriptionFails() = composeRule.assertFailsToCompose("description") {
        TimePicker(LocalTime.NOON, {}, hourDescription = "Hour", minuteDescription = " ", periodDescription = "AM or PM")
    }

    // COMP-245: required on a 24-hour clock too, where the period drum is not drawn, since the
    // device's setting can change under the caller.
    @Test
    fun aBlankPeriodDescriptionFails() = composeRule.assertFailsToCompose("description") {
        TimePicker(LocalTime.NOON, {}, "Hour", "Minute", periodDescription = "", is24Hour = true)
    }

    private companion object {
        const val PICKER = "time-picker"
    }
}
