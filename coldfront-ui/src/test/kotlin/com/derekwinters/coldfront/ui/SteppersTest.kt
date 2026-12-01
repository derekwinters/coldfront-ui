package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `ValueStepper` and `CountStepper` (docs/spec/components.md, COMP-060 to COMP-064, and COMP-022
 * to COMP-024), inside a theme of [TestColors]. A stepper button is a 26dp circle centred in a 48dp
 * target: it spans 11 to 37dp in both directions.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SteppersTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun button(description: String) = composeRule.onNode(hasContentDescription(description) and hasClickAction())

    @Composable
    private fun TimeStepper(
        label: String = "08:00",
        onDecrement: () -> Unit = {},
        onIncrement: () -> Unit = {},
        decrementEnabled: Boolean = true,
        incrementEnabled: Boolean = true,
        modifier: Modifier = Modifier,
    ) = ValueStepper(
        label = label,
        onDecrement = onDecrement,
        onIncrement = onIncrement,
        decrementDescription = "Earlier",
        incrementDescription = "Later",
        modifier = modifier,
        decrementEnabled = decrementEnabled,
        incrementEnabled = incrementEnabled,
    )

    /** A count stepper whose caller keeps every reported count, recording each. */
    private class Host(count: Int) {
        var count by mutableIntStateOf(count)
        val reports = mutableListOf<Int>()
    }

    private fun showCount(host: Host, range: IntRange = 1..99, step: Int = 1, enabled: Boolean = true) = show {
        CountStepper(
            count = host.count,
            onCountChange = { host.reports += it; host.count = it },
            decrementDescription = "Fewer rounds",
            incrementDescription = "More rounds",
            range = range,
            step = step,
            enabled = enabled,
        )
    }

    // COMP-060: each button is a chip circle 26dp across with its glyph in fg, in a 48dp target.
    @Test
    fun eachButtonIsAChipCircleOfTheStepperSizeWithAnFgGlyph() {
        show { TimeStepper() }
        for (description in listOf("Earlier", "Later")) {
            val image = button(description).captureNode()
            assertEquals("$description target", 48f, image.width / density, 0.5f)
            assertEquals("$description drawn", 26f, image.drawnHeightPx(24.dp, colors.bg, density) / density, 1.5f)
            assertColorNear("$description fill", colors.chip, image.pixelAt(16.dp, 18.dp, density))
            assertColorNear("$description corner", colors.bg, image.pixelAt(12.dp, 12.dp, density))
            assertTrue(
                "$description: no fg glyph near the circle's centre",
                image.anyPixelNear(colors.fg, 18..30, 18..30, density, tolerance = 60),
            )
        }
    }

    // COMP-060: the label is NumericRole.Stat in fg, padded spacing.sm either side between the buttons.
    @Test
    fun theLabelIsNumericStatPaddedBetweenTheButtons() {
        show { TimeStepper(modifier = Modifier.testTag("stepper")) }
        val style = composeRule.textStyleOf("08:00")
        assertEquals(ColdfrontTypography.Default.numericStat.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.numericStat.fontFamily, style.fontFamily)
        assertEquals(colors.fg, style.color)
        val stepper = composeRule.onNodeWithTag("stepper").fetchSemanticsNode().boundsInRoot
        val label = composeRule.onNodeWithText("08:00", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertEquals("two 48dp buttons and 8dp either side of the label", 48f + 48f + 8f + 8f, (stepper.width - label.width) / density, 1f)
        assertEquals("8dp after the minus button", 48f + 8f, (label.left - stepper.left) / density, 1f)
    }

    // COMP-061
    @Test
    fun eachButtonReportsItsOwnTapOnce() {
        val taps = mutableListOf<String>()
        show { TimeStepper(onDecrement = { taps += "-" }, onIncrement = { taps += "+" }) }
        button("Earlier").performClick()
        button("Later").performClick()
        button("Later").performClick()
        assertEquals(listOf("-", "+", "+"), taps)
    }

    // COMP-061, COMP-023
    @Test
    fun aDisabledButtonIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        val taps = mutableListOf<String>()
        show { TimeStepper(onDecrement = { taps += "-" }, onIncrement = { taps += "+" }, decrementEnabled = false) }
        button("Earlier").performClick()
        button("Later").performClick()
        assertEquals(listOf("+"), taps)
        val image = button("Earlier").captureNode()
        assertColorNear("disabled fill", disabled(colors.chip, colors.bg), image.pixelAt(16.dp, 18.dp, density))
        assertColorNear("enabled fill", colors.chip, button("Later").captureNode().pixelAt(16.dp, 18.dp, density))
    }

    // COMP-062: a Button node labelled by its description, not its glyph, with its enabled state.
    @Test
    fun eachButtonIsOneButtonNodeLabelledByItsDescription() {
        show { TimeStepper(incrementEnabled = false) }
        for (description in listOf("Earlier", "Later")) {
            val config = button(description).fetchSemanticsNode().config
            assertEquals(Role.Button, config[SemanticsProperties.Role])
            assertEquals(listOf(description), config[SemanticsProperties.ContentDescription])
            assertNull("$description reads its glyph", config.getOrNull(SemanticsProperties.Text))
        }
        button("Earlier").assertIsEnabled()
        button("Later").assertIsNotEnabled()
    }

    // COMP-062
    @Test
    fun theLabelIsAPoliteLiveRegion() {
        show { TimeStepper() }
        val config = composeRule.onNodeWithText("08:00").fetchSemanticsNode().config
        assertEquals(LiveRegionMode.Polite, config[SemanticsProperties.LiveRegion])
    }

    // COMP-062
    @Test
    fun aBlankDecrementDescriptionFails() = composeRule.assertFailsToCompose("description") {
        ValueStepper("1", {}, {}, decrementDescription = "", incrementDescription = "More")
    }

    // COMP-062
    @Test
    fun aBlankIncrementDescriptionFails() = composeRule.assertFailsToCompose("description") {
        CountStepper(1, {}, decrementDescription = "Fewer", incrementDescription = "  ")
    }

    // COMP-022
    @Test
    fun eachButtonHasTheMinimumTouchTargetAndATapOutsideTheCircleCounts() {
        var taps = 0
        show { TimeStepper(onIncrement = { taps++ }) }
        button("Earlier").assertTouchTargetAtLeast(48.dp)
        button("Later").assertTouchTargetAtLeast(48.dp)
        button("Later").performTouchInput { click(Offset(2.dp.toPx(), 2.dp.toPx())) }
        assertEquals(1, taps)
    }

    // COMP-063: the label is the count; − and + report count ∓ 1.
    @Test
    fun countStepperShowsTheCountAndStepsByOne() {
        val host = Host(4)
        showCount(host)
        composeRule.onNodeWithText("4").assertExists()
        button("More rounds").performClick()
        composeRule.onNodeWithText("5").assertExists()
        button("Fewer rounds").performClick()
        button("Fewer rounds").performClick()
        composeRule.onNodeWithText("3").assertExists()
        assertEquals(listOf(5, 4, 3), host.reports)
    }

    // COMP-063: a step larger than the room left is clamped to the range.
    @Test
    fun countStepperStepsByStepClampedToTheRange() {
        val host = Host(9)
        showCount(host, range = 1..10, step = 3)
        button("More rounds").performClick()
        button("Fewer rounds").performClick()
        button("Fewer rounds").performClick()
        button("Fewer rounds").performClick()
        assertEquals(listOf(10, 7, 4, 1), host.reports)
    }

    // COMP-064, and the invariant that a value control reports only what the user did.
    @Test
    fun countStepperDisablesEachButtonAtItsEndAndShowingItReportsNothing() {
        val host = Host(1)
        showCount(host, range = 1..3)
        assertEquals("showing the stepper reported a change", emptyList<Int>(), host.reports)
        button("Fewer rounds").assertIsNotEnabled()
        button("More rounds").assertIsEnabled()
        button("Fewer rounds").performClick()
        button("More rounds").performClick()
        button("More rounds").performClick()
        button("More rounds").assertIsNotEnabled()
        button("Fewer rounds").assertIsEnabled()
        button("More rounds").performClick()
        assertEquals(listOf(2, 3), host.reports)
    }

    // COMP-064: a count above the range shows as it is, and − reports the nearer end.
    @Test
    fun aCountAboveTheRangeStepsDownToItsEnd() {
        val host = Host(150)
        showCount(host)
        composeRule.onNodeWithText("150").assertExists()
        button("More rounds").assertIsNotEnabled()
        button("Fewer rounds").performClick()
        assertEquals(listOf(99), host.reports)
    }

    // COMP-064: a count below the range: + reports the nearer end.
    @Test
    fun aCountBelowTheRangeStepsUpToItsEnd() {
        val host = Host(-5)
        showCount(host, range = 0..10)
        button("Fewer rounds").assertIsNotEnabled()
        button("More rounds").performClick()
        assertEquals(listOf(0), host.reports)
    }

    // COMP-064
    @Test
    fun aDisabledCountStepperDisablesBothButtons() {
        val host = Host(5)
        showCount(host, enabled = false)
        button("Fewer rounds").assertIsNotEnabled()
        button("More rounds").assertIsNotEnabled()
        button("Fewer rounds").performClick()
        button("More rounds").performClick()
        assertEquals(emptyList<Int>(), host.reports)
        assertEquals("the count's ink", colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("5").color)
    }

    // COMP-064: a count at an end of its range is not disabled, only its button is.
    @Test
    fun aCountAtAnEndKeepsItsInk() {
        showCount(Host(1))
        assertEquals(colors.fg, composeRule.textStyleOf("1").color)
    }

    // COMP-064
    @Test
    fun anEmptyRangeFails() = composeRule.assertFailsToCompose("range") {
        CountStepper(1, {}, "Fewer", "More", range = 1..0)
    }

    // COMP-064
    @Test
    fun aStepBelowOneFails() = composeRule.assertFailsToCompose("step") {
        CountStepper(1, {}, "Fewer", "More", step = 0)
    }
}
