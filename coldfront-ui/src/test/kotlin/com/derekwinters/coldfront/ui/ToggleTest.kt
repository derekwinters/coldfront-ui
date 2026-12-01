package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `Toggle` (docs/spec/components.md, COMP-050 to COMP-052, and COMP-022 to COMP-024), inside a
 * theme of [TestColors]. The 44 by 24dp track sits centred in a 48dp target: it spans x 2 to 46 and
 * y 12 to 36, and the 18dp knob is inset 3dp, so its centre is at x 14 (off) or 34 (on), y 24.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ToggleTest {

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

    private fun toggle(description: String) = composeRule.onNode(hasContentDescription(description) and isToggleable())

    // COMP-050
    @Test
    fun aCheckedToggleIsAnAccentTrackWithAnOnAccentKnobAtTheEnd() {
        show { Toggle(checked = true, onCheckedChange = {}, contentDescription = "Recovery") }
        val image = toggle("Recovery").captureNode()
        assertEquals("target width", 48f, image.width / density, 0.5f)
        assertEquals("target height", 48f, image.height / density, 0.5f)
        assertEquals("track width", 44f, image.drawnWidthPx(colors.bg) / density, 1.5f)
        assertEquals("track height", 24f, image.drawnHeightPx(14.dp, colors.bg, density) / density, 1.5f)
        assertColorNear("track", colors.accent, image.pixelAt(8.dp, 24.dp, density))
        assertColorNear("track under the off position", colors.accent, image.pixelAt(14.dp, 24.dp, density))
        assertColorNear("knob", colors.onAccent, image.pixelAt(34.dp, 24.dp, density))
        // A pill: the track's corner is not drawn.
        assertColorNear("rounded corner", colors.bg, image.pixelAt(3.dp, 13.dp, density))
    }

    // COMP-050
    @Test
    fun anUncheckedToggleIsAChipTrackWithAnFgKnobAtTheStart() {
        show { Toggle(checked = false, onCheckedChange = {}, contentDescription = "Recovery") }
        val image = toggle("Recovery").captureNode()
        assertEquals("track width", 44f, image.drawnWidthPx(colors.bg) / density, 1.5f)
        assertColorNear("knob", colors.fg, image.pixelAt(14.dp, 24.dp, density))
        assertColorNear("track under the on position", colors.chip, image.pixelAt(34.dp, 24.dp, density))
        assertColorNear("track", colors.chip, image.pixelAt(42.dp, 24.dp, density))
        // The knob is inset 3dp: its top edge is at y 15, inside the track's, which is at y 12.
        assertColorNear("above the knob", colors.chip, image.pixelAt(14.dp, 14.dp, density))
        assertColorNear("knob top", colors.fg, image.pixelAt(14.dp, 17.dp, density))
    }

    // COMP-051
    @Test
    fun aTapReportsTheOppositeOfCheckedOnce() {
        val reports = mutableListOf<Boolean>()
        show {
            Toggle(checked = false, onCheckedChange = { reports += it }, contentDescription = "Off one")
            Toggle(checked = true, onCheckedChange = { reports += it }, contentDescription = "On one")
        }
        toggle("Off one").performClick()
        toggle("On one").performClick()
        assertEquals(listOf(true, false), reports)
    }

    // COMP-051: the toggle draws `checked` and nothing else.
    @Test
    fun aTapTheCallerIgnoresChangesNothing() {
        show { Toggle(checked = false, onCheckedChange = {}, contentDescription = "Mute") }
        toggle("Mute").performClick()
        toggle("Mute").assertIsOff()
        assertColorNear("knob", colors.fg, toggle("Mute").captureNode().pixelAt(14.dp, 24.dp, density))
    }

    // COMP-051, and the invariant that a value control reports only what the user did.
    @Test
    fun aCallerThatKeepsTheValueFlipsItAndShowingItReportsNothing() {
        var checked by mutableStateOf(false)
        var reports = 0
        show { Toggle(checked = checked, onCheckedChange = { reports++; checked = it }, contentDescription = "Mute") }
        assertEquals("showing the toggle reported a change", 0, reports)
        toggle("Mute").performClick()
        toggle("Mute").assertIsOn()
        toggle("Mute").performClick()
        toggle("Mute").assertIsOff()
        assertEquals(2, reports)
    }

    // COMP-052
    @Test
    fun theToggleIsOneSwitchNodeWithItsStateLabelAndEnabledState() {
        show {
            Toggle(checked = true, onCheckedChange = {}, contentDescription = "Recovery")
            Toggle(checked = false, onCheckedChange = {}, contentDescription = "Mute", enabled = false)
        }
        val on = toggle("Recovery").fetchSemanticsNode().config
        assertEquals(Role.Switch, on[SemanticsProperties.Role])
        assertEquals(ToggleableState.On, on[SemanticsProperties.ToggleableState])
        assertEquals(listOf("Recovery"), on[SemanticsProperties.ContentDescription])
        toggle("Recovery").assertIsEnabled()
        val off = toggle("Mute").fetchSemanticsNode().config
        assertEquals(ToggleableState.Off, off[SemanticsProperties.ToggleableState])
        toggle("Mute").assertIsNotEnabled()
    }

    // COMP-052
    @Test
    fun aBlankContentDescriptionFails() =
        composeRule.assertFailsToCompose("contentDescription") { Toggle(checked = false, onCheckedChange = {}, contentDescription = " ") }

    // COMP-022, COMP-023: a disabled toggle ignores taps and draws at the disabled opacity.
    @Test
    fun aDisabledToggleIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        var reports = 0
        show { Toggle(checked = true, onCheckedChange = { reports++ }, contentDescription = "Recovery", enabled = false) }
        toggle("Recovery").performClick()
        assertEquals(0, reports)
        val image = toggle("Recovery").captureNode()
        val track = disabled(colors.accent, colors.bg)
        assertColorNear("track", track, image.pixelAt(8.dp, 24.dp, density))
        assertColorNear("knob", disabled(colors.onAccent, track), image.pixelAt(34.dp, 24.dp, density))
    }

    // COMP-022: 48dp to touch, and a tap above the 24dp track counts.
    @Test
    fun theToggleHasTheMinimumTouchTargetAndATapBesideTheTrackCounts() {
        var reports = 0
        show { Toggle(checked = false, onCheckedChange = { reports++ }, contentDescription = "Mute") }
        toggle("Mute").assertTouchTargetAtLeast(48.dp)
        toggle("Mute").performTouchInput { click(Offset(24.dp.toPx(), 2.dp.toPx())) }
        assertEquals(1, reports)
    }
}
